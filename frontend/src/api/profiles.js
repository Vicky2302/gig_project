import api from './client';

export const getWorkerProfile = () => api.get('/workers/me');
export const updateWorkerProfile = (data) => api.put('/workers/me', data);
export const getWorkerSkills = () => api.get('/workers/skills');
export const addWorkerSkill = (skillId) => api.post('/workers/me/skills', { skillId });
export const removeWorkerSkill = (skillId) => api.delete(`/workers/me/skills/${skillId}`);

export const getWorkGiverProfile = () => api.get('/work-givers/me');
export const updateWorkGiverProfile = (data) => api.put('/work-givers/me', data);
