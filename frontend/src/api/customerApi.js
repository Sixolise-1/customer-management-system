import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1/customers',
})

export function extractApiError(err) {
  const data = err?.response?.data
  return {
    status: data?.status || err?.response?.status || 500,
    message: data?.message || 'Something went wrong. Please try again.',
    fieldErrors: data?.fieldErrors || {},
  }
}

export const customerApi = {
  getAll: async (params) => {
    const { data } = await api.get('', { params })
    return data
  },

  getById: async (id) => {
    const { data } = await api.get(`/${id}`)
    return data
  },

  create: async (payload) => {
    const { data } = await api.post('', payload)
    return data
  },

  update: async (id, payload) => {
    const { data } = await api.put(`/${id}`, payload)
    return data
  },

  remove: async (id) => {
    await api.delete(`/${id}`)
  },

  getInsights: async () => {
    const { data } = await api.get('/insights')
    return data
  },
}