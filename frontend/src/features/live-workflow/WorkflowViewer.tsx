import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { JobResponse, JobStatus, ReportResponse } from '@/types/api.types';
import { reportsApi } from '@/services/apiClient';
import { Loader2, Search, CheckCircle, Database, Edit3 } from 'lucide-react';
import ReportView from '../reports/ReportView';

const STEPS = [
  { status: JobStatus.PENDING, label: 'Initializing', icon: Database },
  { status: JobStatus.RESEARCHING, label: 'Research Agent', icon: Search },
  { status: JobStatus.FACT_CHECKING, label: 'Fact Checker Agent', icon: CheckCircle },
  { status: JobStatus.SUMMARIZING, label: 'Summarizer Agent', icon: Edit3 },
];

const WorkflowViewer: React.FC = () => {
  const { jobId } = useParams<{ jobId: string }>();
  const [jobState, setJobState] = useState<JobResponse | null>(null);
  const [report, setReport] = useState<ReportResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!jobId) return;

    // Connect to Spring Boot SSE Endpoint
    const eventSource = new EventSource(`/api/v1/jobs/${jobId}/stream`);

    eventSource.addEventListener('job-progress', (event) => {
      const data: JobResponse = JSON.parse(event.data);
      setJobState(data);

      if (data.status === JobStatus.COMPLETED || data.status === JobStatus.FAILED) {
        eventSource.close();
        if (data.status === JobStatus.COMPLETED) {
          fetchReport(jobId);
        } else {
          setError(data.message);
        }
      }
    });

    eventSource.onerror = () => {
      setError('Lost connection to workflow stream.');
      eventSource.close();
    };

    return () => eventSource.close();
  }, [jobId]);

  const fetchReport = async (id: string) => {
    try {
      const data = await reportsApi.getReport(id);
      setReport(data);
    } catch (err) {
      setError('Workflow completed, but failed to fetch the final report.');
    }
  };

  const getStepStatus = (stepStatus: JobStatus) => {
    if (!jobState) return 'waiting';
    const currentIndex = STEPS.findIndex(s => s.status === jobState.status);
    const stepIndex = STEPS.findIndex(s => s.status === stepStatus);
    
    if (jobState.status === JobStatus.COMPLETED) return 'completed';
    if (stepIndex < currentIndex) return 'completed';
    if (stepIndex === currentIndex) return 'active';
    return 'waiting';
  };

  if (report) {
    return (
      <div className="py-8 px-4">
        <ReportView report={report} />
      </div>
    );
  }

  return (
    <div className="max-w-3xl mx-auto py-16 px-4">
      <div className="bg-surface border border-border rounded-2xl shadow-sm p-8">
        <h2 className="text-xl font-semibold mb-8">Agent Workflow Executing...</h2>
        
        {error ? (
          <div className="p-4 bg-red-50 text-red-600 rounded-lg border border-red-100">
            {error}
          </div>
        ) : (
          <div className="space-y-8">
            {STEPS.map((step, idx) => {
              const status = getStepStatus(step.status);
              const Icon = step.icon;
              
              return (
                <div key={idx} className={`flex items-start gap-4 transition-opacity duration-500 ${status === 'waiting' ? 'opacity-40' : 'opacity-100'}`}>
                  <div className={`mt-1 flex-shrink-0 w-8 h-8 rounded-full flex items-center justify-center border-2 
                    ${status === 'active' ? 'border-primary-500 text-primary-600 bg-primary-50' : 
                      status === 'completed' ? 'border-gray-900 bg-gray-900 text-white' : 
                      'border-gray-200 text-gray-400'}`}>
                    {status === 'active' ? <Loader2 size={16} className="animate-spin" /> : 
                     status === 'completed' ? <CheckCircle size={16} /> : 
                     <Icon size={16} />}
                  </div>
                  <div>
                    <h3 className={`font-medium ${status === 'active' ? 'text-gray-900' : 'text-gray-600'}`}>
                      {step.label}
                    </h3>
                    {status === 'active' && jobState?.message && (
                      <p className="text-sm text-gray-500 mt-1 animate-pulse">{jobState.message}</p>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
};

export default WorkflowViewer;