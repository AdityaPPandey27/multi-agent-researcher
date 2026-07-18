import axios from 'axios';
import { ResearchRequest, JobResponse, ReportResponse } from '../types/api.types';

const apiClient = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

export const jobsApi = {
  startJob: async (data: ResearchRequest): Promise<JobResponse> => {
    const response = await apiClient.post<JobResponse>('/jobs', data);
    return response.data;
  },
};

export const reportsApi = {
  getReport: async (jobId: string): Promise<ReportResponse> => {
    const response = await apiClient.get<ReportResponse>(`/reports/${jobId}`);
    return response.data;
  },
};