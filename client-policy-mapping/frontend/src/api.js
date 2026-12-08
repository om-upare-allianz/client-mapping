// Thin fetch wrapper: throws { message, errors } so forms can show field-level problems
async function request(path, options) {
  let res
  try {
    res = await fetch(`/api${path}`, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    })
  } catch {
    throw { message: 'Cannot reach the server. Check that the backend is running on port 8080.', errors: {} }
  }
  if (res.status === 204) return null
  const body = await res.json().catch(() => null)
  if (!res.ok) throw { message: body?.message ?? 'Request failed.', errors: body?.errors ?? {} }
  return body
}

export const getClients = () => request('/clients')
export const getPolicyTypes = () => request('/policy-types')
export const getMappings = (clientId) => request(`/mappings${clientId ? `?clientId=${clientId}` : ''}`)
export const createMapping = (data) => request('/mappings', { method: 'POST', body: JSON.stringify(data) })
export const updateMapping = (id, data) => request(`/mappings/${id}`, { method: 'PUT', body: JSON.stringify(data) })
export const deleteMapping = (id) => request(`/mappings/${id}`, { method: 'DELETE' })
