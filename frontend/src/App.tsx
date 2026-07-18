import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate, Link } from 'react-router-dom';
import ResearchDashboard from './features/research/ResearchDashboard';
import WorkflowViewer from './features/live-workflow/WorkflowViewer';
import { ShieldCheck } from 'lucide-react';

const App: React.FC = () => {
  return (
    <Router>
      <div className="flex flex-col min-h-screen">
        <header className="sticky top-0 z-10 bg-surface/80 backdrop-blur-md border-b border-border px-6 py-4 flex items-center justify-between">
          <Link to="/" className="flex items-center gap-2 hover:opacity-80 transition-opacity">
            <div className="w-8 h-8 bg-gray-900 rounded-md flex items-center justify-center">
              <ShieldCheck size={20} className="text-white" />
            </div>
            <h1 className="font-semibold text-lg tracking-tight">AI Research Node</h1>
          </Link>
        </header>

        <main className="flex-1 bg-background">
          <Routes>
            <Route path="/" element={<ResearchDashboard />} />
            <Route path="/job/:jobId" element={<WorkflowViewer />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
};

export default App;