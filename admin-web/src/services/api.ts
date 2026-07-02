// Uses the configured API base when the app is deployed behind a non-root proxy.
const API_BASE = process.env.UMI_APP_API_BASE || '';

function resolveApiUrl(url: string): string {
  if (/^https?:\/\//.test(url) || !API_BASE || url.startsWith('/api')) {
    return url;
  }
  return `${API_BASE}${url.startsWith('/') ? url : `/${url}`}`;
}

export async function api<T>(url: string, options?: any): Promise<T> {
  const token = localStorage.getItem('hms_token');
  const response = await fetch(resolveApiUrl(url), {
    method: options?.method ?? 'GET',
    body: options?.data ? JSON.stringify(options.data) : options?.body,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options?.headers || {})
    }
  });
  const res = await response.json();
  if (!response.ok || res.code !== 0) {
    throw new Error(res.message || 'Request failed');
  }
  return res.data;
}
