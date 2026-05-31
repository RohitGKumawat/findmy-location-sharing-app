import { api } from './client.js';

export const findmyApi = {
  friends: () => api.get('/friends').then((r) => r.data),
  pending: () => api.get('/friends/pending').then((r) => r.data),
  invite: (email) => api.post('/friends/invite', { email }).then((r) => r.data),
  accept: (id) => api.post(`/friends/${id}/accept`).then((r) => r.data),
  reject: (id) => api.post(`/friends/${id}/reject`).then((r) => r.data),
  block: (id) => api.post(`/friends/${id}/block`).then((r) => r.data),

  startSharing: (payload) => api.post('/sharing/start', payload).then((r) => r.data),
  stopSharing: (id) => api.delete(`/sharing/${id}/stop`).then((r) => r.data),
  mySharing: () => api.get('/sharing/me').then((r) => r.data),

  updateLocation: (payload) => api.post('/location', payload).then((r) => r.data),
  latestLocation: (id) => api.get(`/location/latest/${id}`).then((r) => r.data),
  history: (userId, date) => api.get('/location/history', { params: { userId, date } }).then((r) => r.data),

  getPrivacy: () => api.get('/privacy').then((r) => r.data),
  updatePrivacy: (payload) => api.put('/privacy', payload).then((r) => r.data),

  geofences: () => api.get('/geofences').then((r) => r.data),
  createGeofence: (payload) => api.post('/geofences', payload).then((r) => r.data),
  deleteGeofence: (id) => api.delete(`/geofences/${id}`).then((r) => r.data)
};
