import type {
  AdminUser,
  Appointment,
  AppointmentSlot,
  Availability,
  AuthUser,
  Doctor,
  Medication,
  MedicalRecord,
} from './types'

const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api')
  .replace(/\/+$/, '')

async function request<T>(
  path: string,
  token?: string,
  options: RequestInit = {},
): Promise<T> {
  const headers = new Headers(options.headers)
  if (options.body) headers.set('Content-Type', 'application/json')
  if (token) headers.set('Authorization', `Bearer ${token}`)

  const response = await fetch(`${apiBaseUrl}${path}`, { ...options, headers })
  const contentType = response.headers.get('content-type') || ''
  const payload = contentType.includes('application/json')
    ? await response.json()
    : undefined

  if (!response.ok) {
    const message = payload && typeof payload.message === 'string'
      ? payload.message
      : `Request failed (${response.status})`
    throw new Error(message)
  }

  return payload as T
}

const json = (method: string, value?: unknown): RequestInit => ({
  method,
  ...(value === undefined ? {} : { body: JSON.stringify(value) }),
})

export const api = {
  async register(input: {
    fullName: string
    email: string
    password: string
    phoneNumber: string
  }) {
    return request<{ id: string; fullName: string; email: string; role: string }>(
      '/auth/register',
      undefined,
      json('POST', input),
    )
  },

  login(email: string, password: string) {
    return request<AuthUser>('/auth/login', undefined, json('POST', { email, password }))
  },

  doctors() {
    return request<Doctor[]>('/doctors')
  },

  doctorSlots(doctorId: string, from: string, to: string) {
    const query = new URLSearchParams({ from, to })
    return request<AppointmentSlot[]>(`/doctors/${doctorId}/slots?${query}`)
  },

  appointments(token: string, role: 'PATIENT' | 'DOCTOR') {
    const path = role === 'PATIENT' ? '/patients/me/appointments' : '/doctors/me/appointments'
    return request<Appointment[]>(path, token)
  },

  bookAppointment(token: string, doctorProfileId: string, startAt: string, reason: string) {
    return request<Appointment>(
      '/appointments',
      token,
      json('POST', { doctorProfileId, startAt, reason }),
    )
  },

  cancelAppointment(token: string, appointmentId: string) {
    return request<Appointment>(`/appointments/${appointmentId}/cancel`, token, json('POST'))
  },

  patientRecords(token: string) {
    return request<MedicalRecord[]>('/patients/me/records', token)
  },

  doctorPatientRecords(token: string, patientId: string) {
    return request<MedicalRecord[]>(`/doctors/me/patients/${patientId}/records`, token)
  },

  doctorAvailability(token: string) {
    return request<Availability[]>('/doctors/me/availability', token)
  },

  addAvailability(
    token: string,
    input: { dayOfWeek: string; startTime: string; endTime: string; slotDurationMinutes: number },
  ) {
    return request<Availability>('/doctors/me/availability', token, json('POST', input))
  },

  removeAvailability(token: string, availabilityId: string) {
    return request<void>(`/doctors/me/availability/${availabilityId}`, token, {
      method: 'DELETE',
    })
  },

  completeAppointment(
    token: string,
    appointmentId: string,
    input: {
      diagnosis: string
      notes: string
      prescriptionInstructions: string
      medications: Omit<Medication, 'id'>[]
    },
  ) {
    return request<MedicalRecord>(
      `/doctors/me/appointments/${appointmentId}/complete`,
      token,
      json('POST', input),
    )
  },

  adminUsers(token: string) {
    return request<AdminUser[]>('/admin/users', token)
  },

  createDoctor(
    token: string,
    input: {
      fullName: string
      email: string
      password: string
      specialization: string
      qualifications: string
      licenseNumber: string
      phoneNumber: string
      biography: string
      consultationFee: number | null
      yearsOfExperience: number | null
    },
  ) {
    return request<Doctor>('/admin/doctors', token, json('POST', input))
  },

  setUserEnabled(token: string, userId: string, enabled: boolean) {
    return request<AdminUser>(
      `/admin/users/${userId}/enabled`,
      token,
      json('PATCH', { enabled }),
    )
  },
}
