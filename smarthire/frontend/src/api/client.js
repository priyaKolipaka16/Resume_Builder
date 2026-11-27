// Central API client. Contract: see docs/API.md.
const BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');
const TOKEN_KEY = 'smarthire.token';

export function getToken() {
  try {
    return localStorage.getItem(TOKEN_KEY);
  } catch {
    return null;
  }
}

export function setToken(token) {
  try {
    if (token) localStorage.setItem(TOKEN_KEY, token);
    else localStorage.removeItem(TOKEN_KEY);
  } catch {
    /* storage unavailable: the session just will not persist */
  }
}

export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

async function request(path, { method = 'GET', body, form } = {}) {
  const headers = {};
  const token = getToken();
  if (token) headers.Authorization = `Bearer ${token}`;

  let payload;
  if (form) {
    payload = form; // the browser sets the multipart boundary
  } else if (body !== undefined) {
    headers['Content-Type'] = 'application/json';
    payload = JSON.stringify(body);
  }

  let res;
  try {
    res = await fetch(`${BASE_URL}${path}`, { method, headers, body: payload });
  } catch {
    throw new ApiError(0, 'Cannot reach the server. Check your connection and that the backend is running.');
  }

  let data = null;
  const text = await res.text();
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = null;
    }
  }
  if (!res.ok) {
    const message = (data && data.message) || `The server returned an error (${res.status}).`;
    throw new ApiError(res.status, message);
  }
  return data;
}

export const api = {
  register: (body) => request('/api/auth/register', { method: 'POST', body }),
  verifyEmail: (body) => request('/api/auth/verify-email', { method: 'POST', body }),
  resendEmailOtp: (body) => request('/api/auth/resend-email-otp', { method: 'POST', body }),
  login: (body) => request('/api/auth/login', { method: 'POST', body }),
  forgotPassword: (body) => request('/api/auth/forgot-password', { method: 'POST', body }),
  resetPassword: (body) => request('/api/auth/reset-password', { method: 'POST', body }),
  me: () => request('/api/auth/me'),
  sendPhoneOtp: () => request('/api/auth/send-phone-otp', { method: 'POST' }),
  verifyPhone: (body) => request('/api/auth/verify-phone', { method: 'POST', body }),
  getProfile: () => request('/api/profile'),
  saveProfile: (body) => request('/api/profile', { method: 'PUT', body }),
  uploadResume: (file) => {
    const form = new FormData();
    form.append('file', file);
    return request('/api/resumes', { method: 'POST', form });
  },
  latestResume: () => request('/api/resumes/latest'),
  recommendations: () => request('/api/recommendations'),
};