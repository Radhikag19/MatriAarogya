import React from 'react';
import { FileText } from 'lucide-react';

interface EmptyStateProps {
  title: string;
  message: string;
  icon?: React.ReactNode;
  className?: string;
}

export const EmptyState: React.FC<EmptyStateProps> = ({
  title,
  message,
  icon,
  className = '',
}) => {
  return (
    <div className={`p-8 text-center rounded-xl bg-[#F5F7F6] border border-[#E3EAE7] space-y-2 ${className}`}>
      <div className="inline-flex items-center justify-center w-10 h-10 rounded-full bg-[#e5f0eb] text-[#66716D] mb-1">
        {icon || <FileText className="w-5 h-5" />}
      </div>
      <h4 className="text-sm font-medium text-[#252B29]">{title}</h4>
      <p className="text-xs text-[#87918D] max-w-sm mx-auto">{message}</p>
    </div>
  );
};
