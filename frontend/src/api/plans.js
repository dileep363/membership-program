import client from './client';

export const getPlansOverview = () => client.get('/plans/overview').then((r) => r.data);
export const getPlans = () => client.get('/plans').then((r) => r.data);
export const getPlanTiers = (planId) => client.get(`/plans/${planId}/tiers`).then((r) => r.data);
export const getTiers = () => client.get('/tiers').then((r) => r.data);
export const getTierBenefits = (tierId) => client.get(`/tiers/${tierId}/benefits`).then((r) => r.data);
