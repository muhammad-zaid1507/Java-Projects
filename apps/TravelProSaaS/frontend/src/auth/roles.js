/**
 * Which agency roles can see which screens. AGENT is the front-desk role: books
 * tickets/visas/hotels and manages customers, but has no visibility into money owed,
 * payments recorded, or agency-wide financial reports - that's OWNER/MANAGER/ACCOUNTANT.
 */
export const SCREEN_ROLES = {
  // Dashboard shows financial totals (sales/profit/receivable/payable), so it's
  // gated the same as the other money screens - agents land on Bookings instead.
  dashboard: ['OWNER', 'MANAGER', 'ACCOUNTANT'],
  customers: ['OWNER', 'MANAGER', 'AGENT', 'ACCOUNTANT'],
  suppliers: ['OWNER', 'MANAGER', 'AGENT', 'ACCOUNTANT'],
  bookings: ['OWNER', 'MANAGER', 'AGENT', 'ACCOUNTANT'],
  payments: ['OWNER', 'MANAGER', 'ACCOUNTANT'],
  ledger: ['OWNER', 'MANAGER', 'ACCOUNTANT'],
  reports: ['OWNER', 'MANAGER', 'ACCOUNTANT'],
  team: ['OWNER', 'MANAGER'],
};

/** Where a role should land after login / when hitting a restricted screen. */
export function homeFor(role) {
  return canAccess('dashboard', role) ? '/' : '/bookings';
}

export function canAccess(screen, role) {
  const allowed = SCREEN_ROLES[screen];
  return !allowed || allowed.includes(role);
}
