import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

class ApiClient {
  constructor() {
    this.client = axios.create({
      baseURL: API_BASE_URL,
      headers: {
        'Content-Type': 'application/json',
      },
      timeout: 120000,
    });

    this.setupInterceptors();
  }

  setupInterceptors() {
    this.client.interceptors.request.use(
      (config) => {
        const requestId = crypto.randomUUID();
        config.headers.set('X-Request-ID', requestId);
        config.metadata = { startTime: Date.now(), requestId };
        return config;
      },
      (error) => Promise.reject(error)
    );

    this.client.interceptors.response.use(
      (response) => {
        const config = response.config;
        if (config.metadata) {
          const duration = Date.now() - config.metadata.startTime;
          if (response.data?.meta) {
            response.data.meta.processingTimeMs = duration;
            response.data.meta.requestId = config.metadata.requestId;
          }
        }
        return response;
      },
      (error) => {
        let errorMessage = 'Network error occurred';
        let errorCode = 'NETWORK_ERROR';
        let errorDetails = null;

        if (error.response?.data?.error) {
          const apiError = error.response.data.error;
          const msg = apiError.message;
          errorMessage = typeof msg === 'string' ? msg : (msg?.message ? String(msg.message) : JSON.stringify(msg));
          errorCode = apiError.code || 'SERVER_ERROR';
          errorDetails = apiError.details;
        } else if (error.response?.data?.message) {
          // Handle case where error is directly in response.data.message
          const msg = error.response.data.message;
          errorMessage = typeof msg === 'string' ? msg : (msg?.message ? String(msg.message) : JSON.stringify(msg));
          errorCode = error.response.data.code || 'SERVER_ERROR';
          errorDetails = error.response.data.details;
        } else if (error.code === 'ECONNABORTED') {
          errorCode = 'TIMEOUT';
          errorMessage = 'Request timeout';
        } else if (!error.response) {
          errorCode = 'NETWORK_ERROR';
          errorMessage = 'Unable to connect to server';
        } else if (error.response.status === 401) {
          errorCode = 'UNAUTHORIZED';
          errorMessage = 'Unauthorized';
        } else if (error.response.status === 403) {
          errorCode = 'FORBIDDEN';
          errorMessage = 'Forbidden';
        } else if (error.response.status === 404) {
          errorCode = 'NOT_FOUND';
          errorMessage = 'Not found';
        } else if (error.response.status >= 500) {
          errorCode = 'SERVER_ERROR';
          errorMessage = 'Server error';
        } else {
          errorMessage = error.message || 'Network error occurred';
        }

        const enhancedError = new Error(errorMessage);
        enhancedError.code = errorCode;
        enhancedError.details = errorDetails;
        enhancedError.status = error.response?.status;

        return Promise.reject(enhancedError);
      }
    );
  }

  get(url, config) {
    return this.client.get(url, config);
  }

  post(url, data, config) {
    return this.client.post(url, data, config);
  }

  put(url, data, config) {
    return this.client.put(url, data, config);
  }

  delete(url, config) {
    return this.client.delete(url, config);
  }

  getClient() {
    return this.client;
  }
}

export const apiClient = new ApiClient();
export default apiClient;