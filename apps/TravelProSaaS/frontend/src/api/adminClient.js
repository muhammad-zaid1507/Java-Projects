import axios from 'axios';

// Separate axios instance for the platform admin console - uses its own token key
// and redirects to /admin/login (not the agency /login) on auth failure.
const adminClient = axios.create({
  baseURL: '/api',
});

adminClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('travelpro_platform_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

adminClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('travelpro_platform_token');
      localStorage.removeItem('travelpro_platform_admin');
      if (window.location.pathname !== '/admin/login') {
        window.location.href = '/admin/login';
      }
    }
    return Promise.reject(error);
  }
);

export default adminClient;
