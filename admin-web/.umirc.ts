import { defineConfig } from '@umijs/max';

const apiTarget = process.env.HMS_ADMIN_PROXY_TARGET || 'http://localhost:8080';

export default defineConfig({
  antd: {},
  access: {},
  // Enable the Umi runtime state plugin so src/app.tsx can export getInitialState.
  initialState: {},
  model: {},
  request: {},
  layout: {
    title: 'HMS Admin',
  },
  routes: [
    { path: '/login', component: './Login', layout: false },
    { path: '/', redirect: '/dashboard' },
    { path: '/dashboard', name: 'Dashboard', component: './Dashboard', access: 'canDashboard' },
    { path: '/system/users', name: 'Users', component: './System/Users', access: 'canManageUsers' },
    { path: '/system/roles', name: 'Roles', component: './System/Roles', access: 'canManageRoles' },
    { path: '/hotel/rooms', name: 'Rooms', component: './Hotel/Rooms', access: 'canViewRooms' },
    { path: '/exchange/import-export', name: 'Import / Export', component: './Exchange/ImportExport', access: 'canImportExport' },
    { path: '/system/audit', name: 'Audit', component: './System/Audit', access: 'canAudit' }
  ],
  proxy: {
    '/api': {
      target: apiTarget,
      changeOrigin: true
    }
  },
  esbuildMinifyIIFE: true,
  npmClient: 'npm'
});
