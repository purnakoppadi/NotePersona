const API_BASE = import.meta.env.VITE_API_BASE_URL || '';

export const TOKEN_STORAGE_KEY = 'notepersona_token';
export const USER_STORAGE_KEY = 'notepersona_user';

let unauthorizedHandler = null;

export function setUnauthorizedHandler(handler) {
  unauthorizedHandler = handler;
}

export function getStoredToken() {
  try {
    return localStorage.getItem(TOKEN_STORAGE_KEY) || '';
  } catch {
    return '';
  }
}

export function clearStoredAuth() {
  try {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
    localStorage.removeItem(USER_STORAGE_KEY);
  } catch {
    // Ignore storage access errors
  }
}

async function request(path, options = {}) {
  const { skipAuth = false, ...fetchOptions } = options;
  const isFormData = fetchOptions.body instanceof FormData;
  const headers = isFormData
    ? { ...(fetchOptions.headers || {}) }
    : { 'Content-Type': 'application/json', ...(fetchOptions.headers || {}) };

  const token = skipAuth ? '' : getStoredToken();
  if (token && !headers.Authorization) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...fetchOptions,
    headers,
  });

  const data = await response.json().catch(() => ({}));

  if (response.status === 401 && !skipAuth) {
    clearStoredAuth();
    if (unauthorizedHandler) {
      unauthorizedHandler();
    } else if (
      typeof window !== 'undefined' &&
      !['/login', '/register'].includes(window.location.pathname)
    ) {
      window.location.assign('/login');
    }
  }

  if (!response.ok) {
    const detailText = Array.isArray(data.details)
      ? data.details.map((d) => d.message).join(' ')
      : '';
    const err = new Error(
      [data.error || 'Request failed.', detailText].filter(Boolean).join(' ')
    );
    err.status = response.status;
    throw err;
  }

  return data;
}

export function checkHealth() {
  return request('/api/health', { skipAuth: true });
}

export function loginUser(payload) {
  return request('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(payload),
    skipAuth: true,
  });
}

export function registerUser(payload) {
  return request('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload),
    skipAuth: true,
  });
}

export function fetchCurrentUser() {
  return request('/api/auth/me');
}

export function generateNote(payload) {
  return request('/api/notes/generate', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export function generateNoteFromMedia(formData) {
  return request('/api/notes/generate-from-media', {
    method: 'POST',
    body: formData,
  });
}

export function fetchProfile() {
  return request('/api/profile');
}

export function updateProfile(payload) {
  return request('/api/profile', {
    method: 'PUT',
    body: JSON.stringify(payload),
  });
}

export function cloneStyle(payload) {
  return request('/api/profile/clone-style', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export function fetchNotes({ subject, tag, search, days } = {}) {
  const params = new URLSearchParams();
  if (subject && subject !== 'All') params.set('subject', subject);
  if (tag) params.set('tag', tag);
  if (search && search.trim()) params.set('search', search.trim());
  if (days) params.set('days', String(days));
  const qs = params.toString();
  return request(`/api/notes${qs ? `?${qs}` : ''}`);
}

export function saveNote(payload) {
  return request('/api/notes', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export function deleteNote(id) {
  return request(`/api/notes/${id}`, {
    method: 'DELETE',
  });
}

export function regenerateNote(id, payload) {
  return request(`/api/notes/${id}/regenerate`, {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export function fetchRevisionDeck({ limit = 5, subject, days } = {}) {
  const params = new URLSearchParams();
  if (limit) params.set('limit', String(limit));
  if (subject && subject !== 'All') params.set('subject', subject);
  if (days) params.set('days', String(days));
  const qs = params.toString();
  return request(`/api/notes/revision-deck${qs ? `?${qs}` : ''}`);
}

export function markNoteRevised(id) {
  return request(`/api/notes/${id}/revise`, {
    method: 'PATCH',
  });
}
