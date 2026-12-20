export interface PageResult<T> {
  items: T[]
  page: number
  size: number
  total: number
}

export type AppointmentStatus = 'PENDING' | 'CONFIRMED' | 'COMPLETED' | 'CANCELLED'

export interface AdminUserRow {
  id: number
  phone: string
  name: string | null
  age: number | null
  sex: 'MALE' | 'FEMALE' | 'UNKNOWN' | null
  status: string
  unitIds: number[]
  createdAt: string
}

export interface AdminAppointmentRow {
  id: number
  userId: number
  userName: string | null
  userPhone: string | null
  location: string
  hospital: string
  physician: string
  type: string
  contactNumber: string
  familyMember: string
  note: string | null
  scheduledAt: string
  status: AppointmentStatus
  createdAt: string
}

export type FeedbackStatus = 'OPEN' | 'REPLIED'

export interface AdminDashboardRecent {
  id: number
  userName: string | null
  hospital: string
  scheduledAt: string
  status: AppointmentStatus
}

export interface AdminDashboardSummary {
  userCount: number
  pendingAppointments: number
  todayVisionRecords: number
  openFeedback: number
  recentAppointments: AdminDashboardRecent[]
}

export interface AdminFeedbackRow {
  id: number
  userId: number
  userName: string | null
  userPhone: string | null
  type: 'SUGGESTION' | 'COMPLAINT'
  content: string
  status: FeedbackStatus
  reply: string | null
  handledBy: number | null
  handledAt: string | null
  createdAt: string
}
