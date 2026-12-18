<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { api, ApiError } from '../api/client'
import type { Area, Walkthrough, WalkthroughResult } from '../api/types'

const RESULTS: WalkthroughResult[] = ['PASS', 'NEEDS_ATTENTION', 'NOT_CHECKED', 'NOT_APPLICABLE']

const items = ref<Walkthrough[]>([])
const areas = ref<Area[]>([])
const formOpen = ref(false)
const error = ref<string | null>(null)

const itemToReview = ref('')
const areaId = ref('')
const result = ref<WalkthroughResult>('PASS')
const observation = ref('')
const areaRestricted = ref(false)

function load() {
  api<{ walkthroughs: Walkthrough[] }>('/walkthroughs').then((res) => (items.value = res.walkthroughs))
}

onMounted(() => {
  load()
  api<{ areas: Area[] }>('/areas').then((res) => (areas.value = res.areas))
})

async function handleSubmit() {
  if (!itemToReview.value.trim()) {
    error.value = 'Enter the item being reviewed first'
    return
  }
  error.value = null
  try {
    await api('/walkthroughs', {
      method: 'POST',
      body: JSON.stringify({
        itemToReview: itemToReview.value,
        areaId: areaId.value || undefined,
        result: result.value,
        observation: observation.value || undefined,
        areaRestricted: areaRestricted.value,
        createWorkOrder: result.value === 'NEEDS_ATTENTION',
      }),
    })
    itemToReview.value = ''
    observation.value = ''
    areaRestricted.value = false
    result.value = 'PASS'
    formOpen.value = false
    load()
  } catch (err) {
    error.value = err instanceof ApiError ? err.message : 'Could not save walkthrough entry'
  }
}

function humanize(value: string) {
  return value.replaceAll('_', ' ')
}
</script>

<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center">
      <h2>Daily walkthrough</h2>
      <button class="btn" @click="formOpen = !formOpen">
        {{ formOpen ? 'Cancel' : 'Log a check' }}
      </button>
    </div>

    <form v-if="formOpen" class="card" @submit.prevent="handleSubmit">
      <div class="form-row">
        <label>Item to review</label>
        <input v-model="itemToReview" />
      </div>
      <div class="form-row">
        <label>Area / zone</label>
        <select v-model="areaId">
          <option value="">Unspecified</option>
          <option v-for="a in areas" :key="a.id" :value="a.id">{{ a.name }}</option>
        </select>
      </div>
      <div class="form-row">
        <label>Result</label>
        <select v-model="result">
          <option v-for="r in RESULTS" :key="r" :value="r">{{ humanize(r) }}</option>
        </select>
      </div>
      <template v-if="result === 'NEEDS_ATTENTION'">
        <div class="form-row">
          <label>Observation</label>
          <textarea v-model="observation" rows="2" />
        </div>
        <div class="form-row">
          <label>
            <input type="checkbox" v-model="areaRestricted" style="margin-right: 8px" />
            Restrict this area/asset from guest use
          </label>
        </div>
        <p style="font-size: 13px; color: var(--sz-text-muted)">
          A linked work order will be created automatically from this finding.
        </p>
      </template>
      <p v-if="error" class="error-text">{{ error }}</p>
      <button class="btn" type="submit">Save entry</button>
    </form>

    <div class="card">
      <p v-if="items.length === 0">No walkthrough entries yet.</p>
      <div v-for="w in items" :key="w.id" class="list-item">
        <div>
          <h3>{{ w.itemToReview }}</h3>
          <div class="meta">
            {{ humanize(w.result) }} &middot; {{ w.area?.name ?? 'No area' }} &middot; checked by
            {{ w.checkedBy.name }}
            <template v-if="w.workOrder"> &middot; linked to work order #{{ w.workOrder.taskNumber }}</template>
          </div>
          <div v-if="w.observation" class="meta">{{ w.observation }}</div>
        </div>
      </div>
    </div>
  </div>
</template>
