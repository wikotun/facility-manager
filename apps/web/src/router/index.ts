import { createRouter, createWebHistory } from 'vue-router'
import DashboardView from '../views/DashboardView.vue'
import WorkOrdersView from '../views/WorkOrdersView.vue'
import WalkthroughsView from '../views/WalkthroughsView.vue'
import PmScheduleView from '../views/PmScheduleView.vue'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'dashboard', component: DashboardView },
    { path: '/work-orders', name: 'work-orders', component: WorkOrdersView },
    { path: '/walkthroughs', name: 'walkthroughs', component: WalkthroughsView },
    { path: '/pm-schedule', name: 'pm-schedule', component: PmScheduleView },
  ],
})
