import client from './client';

export const recordOrderEvent = (data) =>
  client.post('/orders/events', data).then((r) => r.data);

export const getOrderHistory = (userId) =>
  client.get(`/orders/history/${userId}`).then((r) => r.data);
