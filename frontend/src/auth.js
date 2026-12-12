// Stores the logged-in user (and JWT token) in localStorage

const KEY = 'hospital_user'

export function saveUser(user) {
  localStorage.setItem(KEY, JSON.stringify(user))
}

export function getUser() {
  const raw = localStorage.getItem(KEY)
  return raw ? JSON.parse(raw) : null
}

export function logout() {
  localStorage.removeItem(KEY)
}

export function isAdmin() {
  return getUser()?.role === 'ADMIN'
}
