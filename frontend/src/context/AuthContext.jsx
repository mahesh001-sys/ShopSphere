import { useCallback, useMemo, useState } from 'react'

import AuthContext from './authContext'
import api from '../services/api'

const TOKEN_KEY = 'shopsphere_token'
const USER_KEY = 'shopsphere_user'

function getStoredUser() {
  try {
    const storedUser = localStorage.getItem(USER_KEY)
    return storedUser ? JSON.parse(storedUser) : null
  } catch {
    localStorage.removeItem(USER_KEY)
    return null
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(getStoredUser)
  const [token, setToken] = useState(
    () => localStorage.getItem(TOKEN_KEY),
  )

  const saveAuthentication = useCallback((authData) => {
    if (!authData?.token || !authData?.userId) {
      throw new Error('Invalid authentication response from server.')
    }

    const userData = {
      userId: authData.userId,
      fullName: authData.fullName,
      email: authData.email,
      role: authData.role,
    }

    localStorage.setItem(TOKEN_KEY, authData.token)
    localStorage.setItem(USER_KEY, JSON.stringify(userData))

    setToken(authData.token)
    setUser(userData)

    return userData
  }, [])

  const login = useCallback(async (credentials) => {
    const response = await api.post('/auth/login', credentials)
    return saveAuthentication(response.data)
  }, [saveAuthentication])

  const register = useCallback(async (registrationData) => {
    const response = await api.post('/auth/register', registrationData)
    return saveAuthentication(response.data)
  }, [saveAuthentication])

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)

    setToken(null)
    setUser(null)
  }, [])

  const value = useMemo(
    () => ({
      user,
      isAuthenticated: Boolean(user && token),
      isAdmin: user?.role === 'ADMIN',
      login,
      register,
      logout,
    }),
    [user, token, login, register, logout],
  )

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}

export default AuthProvider