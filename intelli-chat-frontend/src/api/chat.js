import apiClient from './client';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

export const chatApi = {
  send(message) {
    const request = { message };
    return apiClient.post('/chat', request);
  },

  sendWithConversation(conversationId, message) {
    const request = { message };
    return apiClient.post(`/chat/conversation/${conversationId}`, request);
  },

  stream(message) {
    const params = new URLSearchParams({ message });
    return `${API_BASE_URL}/chat/stream?${params.toString()}`;
  },

  streamWithConversation(conversationId, message) {
    const params = new URLSearchParams({ message });
    return `${API_BASE_URL}/chat/conversation/${conversationId}/stream?${params.toString()}`;
  },

  stopStream(conversationId) {
    return apiClient.post(`/chat/conversation/${conversationId}/stop`);
  }
};

export default chatApi;