import client from './client';

export const createPlan = (data) =>
  client.post('/admin/plans', data).then((r) => r.data);

export const createTier = (data) =>
  client.post('/admin/tiers', data).then((r) => r.data);

export const setPricing = (planId, tierId, price) =>
  client.put(`/admin/pricing/${planId}/${tierId}`, { price }).then((r) => r.data);

export const addTierCriteria = (tierId, data) =>
  client.post(`/admin/tiers/${tierId}/criteria`, data).then((r) => r.data);

export const addTierBenefit = (tierId, data) =>
  client.post(`/admin/tiers/${tierId}/benefits`, data).then((r) => r.data);
