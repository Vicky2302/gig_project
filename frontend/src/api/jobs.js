import api from './client';

export const listJobs = (params = {}) => api.get('/jobs', { params });
export const getJob = (id) => api.get(`/jobs/${id}`);
export const createJob = (data) => api.post('/jobs', data);
export const updateJob = (id, data) => api.put(`/jobs/${id}`, data);
export const cancelJob = (id) => api.put(`/jobs/${id}/cancel`);
export const deleteJob = (id) => api.delete(`/jobs/${id}`);
export const startJob = (id) => api.put(`/jobs/${id}/start`);
export const completeJob = (id) => api.put(`/jobs/${id}/complete`);
export const getMyWorkGiverJobs = (scope) =>
  api.get('/work-givers/me/jobs', { params: scope ? { scope } : {} });
export const getMyWorkerJobs = (scope) =>
  api.get('/workers/me/jobs', { params: scope ? { scope } : {} });
