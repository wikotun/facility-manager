export type Role = 'MAINTENANCE' | 'LEADERSHIP' | 'ADMIN'

export interface User {
  id: string
  name: string
  email: string
  role: Role
}

export interface Area {
  id: string
  name: string
}

export interface Asset {
  id: string
  name: string
  areaId: string | null
}

export type WorkType =
  | 'CORRECTIVE_REPAIR'
  | 'PREVENTIVE_MAINTENANCE'
  | 'INSPECTION'
  | 'CLEANING'
  | 'VENDOR_SERVICE'
  | 'OTHER'

export type Priority = 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW'

export type WorkOrderStatus =
  | 'OPEN'
  | 'IN_PROGRESS'
  | 'WAITING_ON_PARTS'
  | 'WAITING_ON_VENDOR'
  | 'ON_HOLD'
  | 'COMPLETED'
  | 'CANCELLED'

export interface WorkOrder {
  id: string
  taskNumber: number
  description: string
  workType: WorkType
  priority: Priority
  safetyHold: boolean
  status: WorkOrderStatus
  area: Area | null
  asset: Asset | null
  assignedTo: User | null
  reportedBy: User
  reportedAt: string
  safetyHoldApproval: { approvedAt: string; notes: string | null } | null
}

export type WalkthroughResult = 'PASS' | 'NEEDS_ATTENTION' | 'NOT_CHECKED' | 'NOT_APPLICABLE'

export interface Walkthrough {
  id: string
  itemToReview: string
  result: WalkthroughResult
  observation: string | null
  areaRestricted: boolean
  area: Area | null
  checkedBy: User
  checkedAt: string
  workOrder: { id: string; taskNumber: number } | null
}

export type PMFrequency =
  | 'DAILY'
  | 'WEEKLY'
  | 'MONTHLY'
  | 'QUARTERLY'
  | 'SEMIANNUAL'
  | 'ANNUAL'
  | 'OEM_DEFINED'
  | 'AS_NEEDED'

export type PMStatus = 'SCHEDULED' | 'DUE' | 'IN_PROGRESS' | 'COMPLETED' | 'DEFERRED'

export interface PMTask {
  id: string
  plannedActivity: string
  frequency: PMFrequency
  status: PMStatus
  nextDue: string | null
  area: Area | null
  asset: Asset | null
  completions: { completedAt: string }[]
}

export interface DashboardSnapshot {
  totalWorkItems: number
  open: number
  inProgress: number
  waitingOnParts: number
  waitingOnVendor: number
  completed: number
  outstandingSafetyHolds: number
  totalLaborHours: number
  overduePmTasks: number
}
