const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080'

export async function apiGet(path) {
  const res = await fetch(API_URL + path)
  const data = await res.json().catch(() => ({}))
  if (!res.ok) {
    throw new Error(data.message || 'Request failed (' + res.status + ')')
  }
  return data
}
