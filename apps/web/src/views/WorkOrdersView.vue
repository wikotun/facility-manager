<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { api, ApiError } from '../api/client'
import { useAuthStore } from '../stores/auth'
import type { Area, Asset, Priority, WorkOrder, WorkOrderStatus, WorkType } from '../api/types'

const auth = useAuthStore()

const WORK_TYPES: WorkType[] = [
  'CORRECTIVE_REPAIR',
  'PREVENTIVE_MAINTENANCE',
  'INSPECTION',
  'CLEANING',
  'VENDOR_SERVICE',
  'OTHER',
]
const PRIORITIES: Priority[] = ['CRITICAL', 'HIGH', 'MEDIUM', 'LOW']
const STATUSES: WorkOrderStatus[] = [
  'OPEN',
  'IN_PROGRESS',
  'WAITING_ON_PARTS',
  'WAITING_ON_VENDOR',
  'ON_HOLD',
  'COMPLETED',
  'CANCELLED',
]

const orders = ref<WorkOrder[]>([])
const areas = ref<Area[]>([])
const assets = ref<Asset[]>([])
const formOpen = ref(false)
const error = ref<string | null>(null)
const actionError = ref<string | null>(null)

const description = ref('')
const workType = ref<WorkType>('CORRECTIVE_REPAIR')
const priority = ref<Priority>('MEDIUM')
const safetyHold = ref(false)
const areaId = ref('')

function load() {
  api<{ workOrders: WorkOrder[] }>('/work-orders').then((res) => (orders.value = res.workOrders))
}

onMounted(() => {
  load()
  api<{ areas: Area[] }>('/areas').then((res) => (areas.value = res.areas))
  api<{ assets: Asset[] }>('/assets').then((res) => (assets.value = res.assets))
})

async function handleCreate() {
  if (!description.value.trim()) {
    error.value = 'Enter a description first'
    return
  }
  error.value = null
  try {
    await api('/work-orders', {
      method: 'POST',
      body: JSON.stringify({
        description: description.value,
        workType: workType.value,
        priority: priority.value,
        safetyHold: safetyHold.value,
        areaId: areaId.value || undefined,
      }),
    })
    description.value = ''
    safetyHold.value = false
    formOpen.value = false
    load()
  } catch (err) {
    error.value = err instanceof ApiError ? err.message : 'Could not create work order'
  }
}

async function updateStatus(id: string, status: WorkOrderStatus) {
  actionError.value = null
  try {
    await api(`/work-orders/${id}`, { method: 'PATCH', body: JSON.stringify({ status }) })
    load()
  } catch (err) {
    actionError.value = err instanceof ApiError ? err.message : 'Could not update status'
  }
}

async function approveSafetyHold(id: string) {
  actionError.value = null
  try {
    await api(`/work-orders/${id}/safety-hold-approval`, {
      method: 'POST',
      body: JSON.stringify({ notes: 'Approved to return to service' }),
    })
    load()
  } catch (err) {
    actionError.value = err instanceof ApiError ? err.message : 'Could not approve safety hold'
  }
}

function humanize(value: string) {
  return value.replaceAll('_', ' ')
}
</script>

<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center">
      <h2>Work log</h2>
      <button class="btn" @click="formOpen = !formOpen">
        {{ formOpen ? 'Cancel' : 'New work order' }}
      </button>
    </div>

    <form v-if="formOpen" class="card" @submit.prevent="handleCreate">
      <div class="form-row">
        <label>Issue / task description</label>
        <textarea v-model="description" rows="3" />
      </div>
      <div class="form-row">
        <label>Area / zone</label>
        <select v-model="areaId">
          <option value="">Unspecified</option>
          <option v-for="a in areas" :key="a.id" :value="a.id">{{ a.name }}</option>
        </select>
      </div>
      <div class="form-row">
        <label>Work type</label>
        <select v-model="workType">
          <option v-for="w in WORK_TYPES" :key="w" :value="w">{{ humanize(w) }}</option>
        </select>
      </div>
      <div class="form-row">
        <label>Priority</label>
        <select v-model="priority">
          <option v-for="p in PRIORITIES" :key="p" :value="p">{{ p }}</option>
        </select>
      </div>
      <div class="form-row">
        <label>
          <input type="checkbox" v-model="safetyHold" style="margin-right: 8px" />
          Safety hold &mdash; take this out of guest use
        </label>
      </div>
      <p v-if="error" class="error-text">{{ error }}</p>
      <button class="btn" type="submit">Save work order</button>
    </form>

    <p v-if="actionError" class="error-text">{{ actionError }}</p>

    <div class="card">
      <p v-if="orders.length === 0">No work orders yet.</p>
      <div v-for="o in orders" :key="o.id" class="list-item">
        <div>
          <h3>
            #{{ o.taskNumber }} {{ o.description }}
            <span v-if="o.safetyHold && !o.safetyHoldApproval" class="badge hold" style="margin-left: 8px">
              Safety hold
            </span>
          </h3>
          <div class="meta">
            <span class="badge" :class="`priority-${o.priority}`">{{ o.priority }}</span>
            {{ o.area?.name ?? 'No area' }} &middot; {{ humanize(o.workType) }} &middot;
            reported by {{ o.reportedBy.name }}
          </div>
          <div v-if="o.safetyHold && o.safetyHoldApproval" class="meta">
            Safety hold approved {{ new Date(o.safetyHoldApproval.approvedAt).toLocaleString() }}
          </div>
        </div>
        <div style="display: flex; flex-direction: column; gap: 6px; align-items: flex-end">
          <select :value="o.status" @change="updateStatus(o.id, ($event.target as HTMLSelectElement).value as WorkOrderStatus)">
            <option v-for="s in STATUSES" :key="s" :value="s">{{ humanize(s) }}</option>
          </select>
          <button
            v-if="o.safetyHold && !o.safetyHoldApproval && auth.isLeadership"
            class="btn secondary"
            @click="approveSafetyHold(o.id)"
          >
            Approve to reopen
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
