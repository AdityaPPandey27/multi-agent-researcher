import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Search, Sparkles } from 'lucide-react';
import { jobsApi } from '@/services/apiClient';
import { ModelType } from '@/types/api.types';

const ResearchDashboard: React.FC = () => {
  const navigate = useNavigate();
  const [topic, setTopic] = useState('');
  const [model, setModel] = useState<ModelType>(ModelType.OPENAI);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!topic.trim()) return;

    setIsLoading(true);
    setError(null);

    try {
      const response = await jobsApi.startJob({ topic, modelType: model });
      navigate(`/job/${response.jobId}`);
    } catch (err) {
      setError('Failed to start research job. Please check your backend connection.');
      setIsLoading(false);
    }
  };

  return (
    <div className="flex flex-col items-center justify-center min-h-[80vh] px-4">
      <div className="w-full max-w-2xl space-y-8 text-center">
        <div className="space-y-4">
          <div className="mx-auto w-12 h-12 bg-primary-100 text-primary-600 rounded-xl flex items-center justify-center shadow-sm">
            <Sparkles size={24} />
          </div>
          <h1 className="text-4xl font-semibold text-gray-900 tracking-tight">What would you like to research?</h1>
          <p className="text-gray-500 text-lg">Our autonomous agents will scrape, fact-check, and synthesize a report for you.</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4 text-left">
          <div className="relative group shadow-sm transition-shadow focus-within:shadow-md rounded-2xl">
            <div className="absolute inset-y-0 left-4 flex items-center pointer-events-none">
              <Search className="h-5 w-5 text-gray-400 group-focus-within:text-primary-500 transition-colors" />
            </div>
            <input
              type="text"
              className="block w-full pl-12 pr-4 py-4 bg-surface border border-border rounded-2xl text-gray-900 placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-primary-500/20 focus:border-primary-500 transition-all text-lg"
              placeholder="e.g., The impact of quantum computing on cryptography..."
              value={topic}
              onChange={(e) => setTopic(e.target.value)}
              disabled={isLoading}
              autoFocus
            />
          </div>

          <div className="flex items-center justify-between px-2">
            <div className="flex items-center gap-2">
              <label className="text-sm font-medium text-gray-600">Model:</label>
              <select 
                value={model}
                onChange={(e) => setModel(e.target.value as ModelType)}
                className="text-sm bg-surface border border-border rounded-lg px-3 py-1.5 text-gray-700 focus:outline-none focus:border-primary-500"
                disabled={isLoading}
              >
                <option value={ModelType.OPENAI}>OpenAI (GPT-4o)</option>
                <option value={ModelType.OLLAMA}>Ollama (Local Llama 3)</option>
              </select>
            </div>

            <button
              type="submit"
              disabled={isLoading || !topic.trim()}
              className="inline-flex items-center justify-center px-6 py-2.5 border border-transparent text-sm font-medium rounded-lg shadow-sm text-white bg-gray-900 hover:bg-gray-800 focus:outline-none disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
              {isLoading ? 'Initializing Agents...' : 'Start Research'}
            </button>
          </div>
          
          {error && <p className="text-red-500 text-sm mt-2 text-center">{error}</p>}
        </form>
      </div>
    </div>
  );
};

export default ResearchDashboard;