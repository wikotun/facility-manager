<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { api, ApiError } from '../api/client'
import type { Area, PMFrequency, PMTask } from '../api/types'

const FREQUENCIES: PMFrequency[] = [
  'DAILY',
  'WEEKLY',
  'MONTHLY',
  'QUARTERLY',
  'SEMIANNUAL',
  'ANNUAL',
  'OEM_DEFINED',
  'AS_NEEDED',
]

const tasks = ref<PMTask[]>([])
const areas = ref<Area[]>([])
const formOpen = ref(false)
const error = ref<string | null>(null)

const plannedActivity = ref('')
const frequency = ref<PMFrequency>('MONTHLY')
const areaId = ref('')

function load() {
  api<{ pmTasks: PMTask[] }>('/pm-tasks').then((res) => (tasks.value = res.pmTasks))
}

onMounted(() => {
  load()
  api<{ areas: Area[] }>('/areas').then((res) => (areas.value = res.areas))
})

async function handleSubmit() {
  if (!plannedActivity.value.trim()) {
    error.value = 'Enter the planned activity first'
    return
  }
  error.value = null
  try {
    await api('/pm-tasks', {
      method: 'POST',
      body: JSON.stringify({
        plannedActivity: plannedActivity.value,
        frequency: frequency.value,
        areaId: areaId.value || undefined,
      }),
    })
    plannedActivity.value = ''
    formOpen.value = false
    load()
  } catch (err) {
    error.value = err instanceof ApiError ? err.message : 'Could not create PM task'
  }
}

async function markComplete(id: string) {
  await api(`/pm-tasks/${id}/complete`, { method: 'POST', body: JSON.stringify({}) })
  load()
}

function humanize(value: string) {
  return value.replaceAll('_', ' ')
}

function isOverdue(nextDue: string | null) {
  return nextDue ? new Date(nextDue).getTime() < Date.now() : false
}
</script>

<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center">
      <h2>Preventive maintenance schedule</h2>
      <button class="btn" @click="formOpen = !formOpen">
        {{ formOpen ? 'Cancel' : 'New PM task' }}
      </button>
    </div>

    <form v-if="formOpen" class="card" @submit.prevent="handleSubmit">
      <div class="form-row">
        <label>Planned activity</label>
        <input v-model="plannedActivity" />
      </div>
      <div class="form-row">
        <label>Area / zone</label>
        <select v-model="areaId">
          <option value="">Unspecified</option>
          <option v-for="a in areas" :key="a.id" :value="a.id">{{ a.name }}</option>
        </select>
      </div>
      <div class="form-row">
        <label>Frequency</label>
        <select v-model="frequency">
          <option v-for="f in FREQUENCIES" :key="f" :value="f">{{ humanize(f) }}</option>
        </select>
      </div>
      <p v-if="error" class="error-text">{{ error }}</p>
      <button class="btn" type="submit">Save PM task</button>
    </form>

    <div class="card">
      <p v-if="tasks.length === 0">No PM tasks scheduled yet.</p>
      <div v-for="t in tasks" :key="t.id" class="list-item">
        <div>
          <h3>
            {{ t.plannedActivity }}
            <span v-if="isOverdue(t.nextDue)" class="badge hold" style="margin-left: 8px">Overdue</span>
          </h3>
          <div class="meta">
            {{ humanize(t.frequency) }} &middot; {{ t.area?.name ?? 'No area' }} &middot;
            {{ t.nextDue ? `next due ${new Date(t.nextDue).toLocaleDateString()}` : 'no fixed interval' }}
          </div>
          <div class="meta">
            {{
              t.completions.length > 0
                ? `last completed ${new Date(t.completions[0].completedAt).toLocaleDateString()}`
                : 'never completed'
            }}
          </div>
        </div>
        <button class="btn secondary" @click="markComplete(t.id)">Mark complete</button>
      </div>
    </div>
  </div>
</template>
