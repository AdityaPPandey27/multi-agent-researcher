export enum ModelType {
  OPENAI = 'OPENAI',
  OLLAMA = 'OLLAMA'
}

export enum JobStatus {
  PENDING = 'PENDING',
  RESEARCHING = 'RESEARCHING',
  FACT_CHECKING = 'FACT_CHECKING',
  SUMMARIZING = 'SUMMARIZING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED'
}

export interface ResearchRequest {
  topic: string;
  modelType: ModelType;
}

export interface JobResponse {
  jobId: string;
  topic: string;
  status: JobStatus;
  message: string;
}

export interface ReportResponse {
  reportId: string;
  markdownContent: string;
  confidenceScore: number;
  citations: string[];
  generatedAt: string;
}