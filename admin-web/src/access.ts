export default function access(initialState: any) {
  const permissions = new Set(initialState?.currentUser?.permissions ?? []);
  const has = (permission: string) => permissions.has(permission) || initialState?.currentUser?.admin;
  return {
    canDashboard: has('hotel:room:list'),
    canManageUsers: has('system:user:list'),
    canManageRoles: has('system:role:list'),
    canViewRooms: has('hotel:room:list'),
    canImportExport: has('hotel:room:import') || has('hotel:room:export') || has('system:user:import'),
    canAudit: has('system:audit:list')
  };
}
