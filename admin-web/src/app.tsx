import { history } from '@umijs/max';
import type { RunTimeLayoutConfig } from '@umijs/max';
import { api } from '@/services/api';
import './global.less';

type CurrentUser = {
  admin?: boolean;
  displayName?: string;
  permissions?: string[];
};

type InitialState = {
  currentUser?: CurrentUser;
};

export async function getInitialState(): Promise<InitialState> {
  const token = localStorage.getItem('hms_token');
  if (!token || history.location.pathname === '/login') {
    return {};
  }
  try {
    const currentUser = await api<CurrentUser>('/api/system/me');
    return { currentUser };
  } catch {
    localStorage.removeItem('hms_token');
    history.replace('/login');
    return {};
  }
}

export const layout: RunTimeLayoutConfig = ({ initialState }) => ({
  title: 'HMS Admin',
  logo: false,
  menu: { locale: false },
  token: {
    sider: { colorMenuBackground: '#18221f', colorTextMenu: '#dfe9e4', colorTextMenuSelected: '#ffffff' },
    header: { colorBgHeader: '#f6f4ee' }
  },
  avatarProps: {
    title: initialState?.currentUser?.displayName ?? 'User'
  },
  logout: () => {
    localStorage.removeItem('hms_token');
    history.replace('/login');
  }
});
