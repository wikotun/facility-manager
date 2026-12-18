<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api } from '../api/client'
import type { DashboardSnapshot } from '../api/types'

const snapshot = ref<DashboardSnapshot | null>(null)

onMounted(() => {
  api<DashboardSnapshot>('/dashboard').then((res) => (snapshot.value = res))
})

const tiles = computed(() => {
  const s = snapshot.value
  if (!s) return []
  return [
    { label: 'Total work items', value: s.totalWorkItems },
    { label: 'Open', value: s.open },
    { label: 'In progress', value: s.inProgress },
    { label: 'Waiting on parts', value: s.waitingOnParts },
    { label: 'Waiting on vendor', value: s.waitingOnVendor },
    { label: 'Completed', value: s.completed },
    { label: 'Outstanding safety holds', value: s.outstandingSafetyHolds, danger: s.outstandingSafetyHolds > 0 },
    { label: 'Total logged labor hours', value: s.totalLaborHours },
    { label: 'Overdue PM tasks', value: s.overduePmTasks, danger: s.overduePmTasks > 0 },
  ]
})
</script>

<template>
  <div>
    <h2>Maintenance snapshot</h2>
    <p style="color: var(--sz-text-muted); margin-top: -8px">
      Live counts from the work log and PM schedule &mdash; no manual formulas.
    </p>
    <div v-if="!snapshot">Loading...</div>
    <div v-else class="kpi-grid">
      <div v-for="t in tiles" :key="t.label" class="kpi" :class="{ danger: t.danger }">
        <div class="value">{{ t.value }}</div>
        <div class="label">{{ t.label }}</div>
      </div>
    </div>
    <div v-if="snapshot && snapshot.outstandingSafetyHolds > 0" class="card" style="border-color: var(--sz-red); margin-top: 16px">
      <strong>Reminder:</strong> safety holds must be reviewed with park leadership before
      returning restricted equipment or zones to use.
    </div>
  </div>
</template>
