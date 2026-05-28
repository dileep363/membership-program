import client from './client';

export const createSubscription = (data) =>
  client.post('/subscriptions', data).then((r) => r.data);

export const getSubscription = (userId) =>
  client.get(`/subscriptions/${userId}`).then((r) => r.data);

export const upgradeSubscription = (id, newTierId) =>
  client.put(`/subscriptions/${id}/upgrade`, { newTierId }).then((r) => r.data);

export const downgradeSubscription = (id, newTierId) =>
  client.put(`/subscriptions/${id}/downgrade`, { newTierId }).then((r) => r.data);

export const cancelSubscription = (id) =>
  client.delete(`/subscriptions/${id}/cancel`).then((r) => r.data);
