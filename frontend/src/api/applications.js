import api from './client';

export const applyForJob = (jobId, data) => api.post(`/jobs/${jobId}/applications`, data);
export const withdrawApplication = (applicationId) => api.delete(`/applications/${applicationId}`);
export const getMyApplications = () => api.get('/workers/me/applications');
export const getJobApplications = (jobId) => api.get(`/jobs/${jobId}/applications`);
export const acceptApplication = (applicationId) => api.put(`/applications/${applicationId}/accept`);
export const rejectApplication = (applicationId) => api.put(`/applications/${applicationId}/reject`);
