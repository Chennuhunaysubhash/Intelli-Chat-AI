import apiClient from './client';

export const conversationApi = {
  list: (params = {}) => apiClient.get('/conversations', { params }),

  get: (id) => apiClient.get(`/conversations/${id}`),

  create: (title) => apiClient.post('/conversations', { title }),

  update: (id, title) => apiClient.put(`/conversations/${id}`, { title }),

  delete: (id) => apiClient.delete(`/conversations/${id}`),

  pin: (id) => apiClient.post(`/conversations/${id}/pin`),

  unpin: (id) => apiClient.delete(`/conversations/${id}/pin`),

  getMessages: (id) => apiClient.get(`/conversations/${id}/messages`),
};

export default conversationApi;