import axios from 'axios';

// Single axios instance for the whole app. Requests go to /api (proxied to the
// backend in dev). The auth token is attached automatically from localStorage.
const client = axios.create({
  baseURL: '/api',
});

client.interceptors.request.use((config) => {
  const token = localStorage.getItem('travelpro_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// On 401 (expired/invalid token) send the user back to login.
client.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('travelpro_token');
      localStorage.removeItem('travelpro_user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

/** Pulls a human-readable message out of a backend error response. */
export function errorMessage(err, fallback = 'Something went wrong') {
  return err?.response?.data?.message || err?.message || fallback;
}

/**
 * Downloads a file from an authenticated endpoint. A plain <a href> can't send the
 * Authorization header, so we fetch the bytes as a blob and trigger a save.
 */
export async function downloadFile(url, filename, params) {
  const res = await client.get(url, { responseType: 'blob', params });
  const blobUrl = window.URL.createObjectURL(new Blob([res.data]));
  const a = document.createElement('a');
  a.href = blobUrl;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  window.URL.revokeObjectURL(blobUrl);
}

export default client;
