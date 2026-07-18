import React from 'react';
import { ReportResponse } from '@/types/api.types';
import { ShieldCheck, Link as LinkIcon, FileText } from 'lucide-react';

interface ReportViewProps {
  report: ReportResponse;
}

const formatMarkdown = (text: string) => {
  // A lightweight markdown formatter for our LLM output
  let html = text
    .replace(/^### (.*$)/gim, '<h3 className="text-xl font-semibold mt-6 mb-3">$1</h3>')
    .replace(/^## (.*$)/gim, '<h2 className="text-2xl font-bold mt-8 mb-4 border-b pb-2">$1</h2>')
    .replace(/^# (.*$)/gim, '<h1 className="text-3xl font-extrabold mt-8 mb-6">$1</h1>')
    .replace(/\*\*(.*)\*\*/gim, '<strong>$1</strong>')
    .replace(/\n/gim, '<br />')
    .replace(/- (.*)/gim, '<li className="ml-4 list-disc">$1</li>');
  
  return { __html: html };
};

const ReportView: React.FC<ReportViewProps> = ({ report }) => {
  const scorePercent = Math.round(report.confidenceScore * 100);
  
  let scoreColor = 'bg-red-100 text-red-800 border-red-200';
  if (scorePercent >= 80) scoreColor = 'bg-green-100 text-green-800 border-green-200';
  else if (scorePercent >= 50) scoreColor = 'bg-yellow-100 text-yellow-800 border-yellow-200';

  return (
    <div className="max-w-4xl mx-auto space-y-8 animate-in fade-in slide-in-from-bottom-4 duration-700">
      <div className="flex items-center justify-between border-b border-border pb-6">
        <div className="flex items-center gap-3">
          <div className="p-2 bg-primary-50 rounded-lg text-primary-600">
            <FileText size={24} />
          </div>
          <h1 className="text-2xl font-bold tracking-tight">Final Research Report</h1>
        </div>
        
        <div className={`flex items-center gap-2 px-4 py-1.5 rounded-full border text-sm font-medium ${scoreColor}`}>
          <ShieldCheck size={16} />
          <span>{scorePercent}% Confidence Score</span>
        </div>
      </div>

      <div 
        className="prose prose-gray max-w-none text-gray-800 leading-relaxed"
        dangerouslySetInnerHTML={formatMarkdown(report.markdownContent)} 
      />

      {report.citations.length > 0 && (
        <div className="mt-12 p-6 bg-gray-50 rounded-2xl border border-border">
          <h3 className="text-lg font-semibold mb-4 flex items-center gap-2 text-gray-900">
            <LinkIcon size={18} /> Sources & Citations
          </h3>
          <ul className="space-y-3">
            {report.citations.map((url, idx) => (
              <li key={idx} className="flex items-start gap-2 text-sm text-gray-600">
                <span className="text-gray-400 font-mono mt-0.5">[{idx + 1}]</span>
                <a href={url} target="_blank" rel="noopener noreferrer" className="hover:text-primary-600 hover:underline break-all">
                  {url}
                </a>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
};

export default ReportView;