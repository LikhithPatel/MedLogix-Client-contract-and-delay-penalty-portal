// One small wrapper around fetch. All backend calls go through here.
async function request(path, options) {
  const res = await fetch(`/api${path}`, options);
  const body = await res.json().catch(() => null);
  if (!res.ok) throw new Error(body?.error || `Request failed (${res.status})`);
  return body;
}

const json = (method, data) => ({
  method,
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify(data),
});

export const api = {
  summary: () => request('/reports/summary'),
  vendors: () => request('/reports/vendors'),
  deliveries: () => request('/deliveries'),
  audit: () => request('/audit'),
  rejected: () => request('/rejected'),
  addDelivery: (d) => request('/deliveries', json('POST', d)),
  importFile: (file) => {
    const form = new FormData();
    form.append('file', file);
    return request('/deliveries/import', { method: 'POST', body: form });
  },
  importSample: () => request('/deliveries/import-sample', { method: 'POST' }),
  updateActual: (id, actualAt) => request(`/deliveries/${id}/actual`, json('PATCH', { actualAt })),
};
