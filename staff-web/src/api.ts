export type RoomStatus = 'VACANT_CLEAN' | 'VACANT_DIRTY' | 'OCCUPIED' | 'OCCUPIED_DIRTY' | 'CLEANING' | 'MAINTENANCE' | 'OUT_OF_SERVICE' | 'RESERVED';

export type Room = {
  id: number;
  hotelId: number;
  buildingId: number;
  floorId: number;
  roomTypeId: number;
  roomNo: string;
  status: RoomStatus;
  remark?: string;
};

export type CurrentUser = {
  id: number;
  username: string;
  displayName: string;
  admin: boolean;
  permissions: string[];
};

const API_BASE = import.meta.env.VITE_API_BASE || '/api';
const WS_BASE = import.meta.env.VITE_WS_BASE || '/ws';
const token = () => localStorage.getItem('hms_staff_token');

function resolveApiUrl(url: string): string {
  if (/^https?:\/\//.test(url) || url.startsWith('/api')) {
    return url;
  }
  return `${API_BASE}${url.startsWith('/') ? url : `/${url}`}`;
}

export function websocketUrl(path: string): string {
  const normalized = path.startsWith(WS_BASE) ? path : `${WS_BASE}${path.startsWith('/') ? path : `/${path}`}`;
  const url = new URL(normalized, window.location.origin);
  url.protocol = url.protocol === 'https:' ? 'wss:' : 'ws:';
  return url.toString();
}

export async function api<T>(url: string, options: RequestInit = {}): Promise<T> {
  const response = await fetch(resolveApiUrl(url), {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token() ? { Authorization: `Bearer ${token()}` } : {}),
      ...(options.headers || {})
    }
  });
  const payload = await response.json();
  if (!response.ok || payload.code !== 0) {
    throw new Error(payload.message || 'Request failed');
  }
  return payload.data;
}

export const has = (user: CurrentUser | undefined, permission: string) => Boolean(user?.admin || user?.permissions?.includes(permission));
