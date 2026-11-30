import api from './client';

export function rateWorker(jobId, payload) {
  return api.post(`/jobs/${jobId}/ratings`, payload);
}

export function getUserRatings(userId) {
  return api.get(`/users/${userId}/ratings`);
}

export function getJobRatings(jobId) {
  return api.get(`/jobs/${jobId}/ratings`);
}
