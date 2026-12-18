import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';

const api = axios.create({
  baseURL: API_BASE_URL,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('placement_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !window.location.pathname.startsWith('/login')) {
      localStorage.removeItem('placement_token');
      localStorage.removeItem('placement_user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const extractErrorMessage = (error, fallback = 'Something went wrong. Please try again.') => {
  const data = error?.response?.data;
  if (!data) return error?.message || fallback;
  if (data.fieldErrors && typeof data.fieldErrors === 'object') {
    const firstErr = Object.values(data.fieldErrors)[0];
    if (firstErr) return `${data.message || 'Validation error'}: ${firstErr}`;
  }
  return data.message || fallback;
};

export const downloadAuthorizedFile = async (url, defaultFilename) => {
  // Normalize /api prefix if api baseURL already includes /api
  const normalizedUrl = url.startsWith('/api/') ? url.slice(4) : url;
  const response = await api.get(normalizedUrl, { responseType: 'blob' });
  const disposition = response.headers['content-disposition'];
  let filename = defaultFilename;
  if (disposition) {
    const match = disposition.match(/filename="?([^"]+)"?/i);
    if (match?.[1]) filename = match[1];
  }
  const blobUrl = window.URL.createObjectURL(new Blob([response.data]));
  const link = document.createElement('a');
  link.href = blobUrl;
  link.setAttribute('download', filename);
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(blobUrl);
};

export default api;
