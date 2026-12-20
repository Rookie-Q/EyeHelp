import { createContext, useContext, useMemo, useState, type ReactNode } from 'react'
import { apiFetch, setAccessToken } from '../api/client'

export type AdminRole = 'ADMIN' | 'MANAGER'

export interface AdminProfile {
  id: number
  username: string
  displayName: string
  role: AdminRole
}

interface LoginResponse {
  accessToken: string
  expiresIn: number
  admin: AdminProfile
}

interface StoredSession {
  token: string
  admin: AdminProfile
}

const STORAGE_KEY = 'eyehelp.admin.session'

function readStoredSession(): StoredSession | null {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY)
    if (!raw) {
      return null
    }
    const parsed = JSON.parse(raw) as StoredSession
    if (!parsed?.token || !parsed.admin) {
      return null
    }
    setAccessToken(parsed.token)
    return parsed
  } catch {
    return null
  }
}

interface AuthContextValue {
  token: string | null
  admin: AdminProfile | null
  login: (username: string, password: string) => Promise<void>
  logout: () => Promise<void>
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<StoredSession | null>(() => readStoredSession())

  const value = useMemo<AuthContextValue>(
    () => ({
      token: session?.token ?? null,
      admin: session?.admin ?? null,
      async login(username, password) {
        const result = await apiFetch<LoginResponse>('/admin/auth/login', {
          method: 'POST',
          body: JSON.stringify({ username, password }),
        })
        const next: StoredSession = { token: result.accessToken, admin: result.admin }
        setAccessToken(next.token)
        sessionStorage.setItem(STORAGE_KEY, JSON.stringify(next))
        setSession(next)
      },
      async logout() {
        setAccessToken(null)
        sessionStorage.removeItem(STORAGE_KEY)
        setSession(null)
      },
    }),
    [session],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const value = useContext(AuthContext)
  if (!value) {
    throw new Error('useAuth must be used inside AuthProvider')
  }
  return value
}
