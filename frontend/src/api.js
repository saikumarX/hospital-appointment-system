import { getUser, logout } from './auth'

// One helper for every backend call. It adds "Authorization: Bearer <token>".
export async function api(path, { method = 'GET', body } = {}) {
  const headers = { 'Content-Type': 'application/json' }
  const user = getUser()
  if (user?.token) {
    headers.Authorization = `Bearer ${user.token}`
  }

  let response
  try {
    response = await fetch(`/api${path}`, {
      method,
      headers,
      body: body ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new Error('Cannot reach the server. Is the API Gateway running on port 8080?')
  }

  // Token expired or invalid -> send the user back to login
  if (response.status === 401 && user && !path.startsWith('/auth')) {
    logout()
    window.location.href = '/login'
    return null
  }

  if (response.status === 204) return null

  const text = await response.text()
  const data = text ? safeJson(text) : null

  if (!response.ok) {
    const message = data?.message || `Request failed (${response.status})`
    throw new Error(message)
  }
  return data
}

function safeJson(text) {
  try {
    return JSON.parse(text)
  } catch {
    return { message: text }
  }
}
