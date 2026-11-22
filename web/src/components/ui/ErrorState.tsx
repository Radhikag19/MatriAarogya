import React from 'react';
import { AlertCircle } from 'lucide-react';
import { Button } from './Button';

interface ErrorStateProps {
  title?: string;
  message: string;
  onRetry?: () => void;
  className?: string;
}

export const ErrorState: React.FC<ErrorStateProps> = ({
  title = 'Failed to load clinical data',
  message,
  onRetry,
  className = '',
}) => {
  return (
    <div className={`p-6 rounded-xl bg-[#fff8f7] border border-[#ffdad6] text-center space-y-3 ${className}`}>
      <div className="inline-flex items-center justify-center w-10 h-10 rounded-full bg-[#ffdad6] text-[#ba1a1a]">
        <AlertCircle className="w-5 h-5" />
      </div>
      <div>
        <h4 className="text-sm font-semibold text-[#131e1b]">{title}</h4>
        <p className="text-xs text-[#66716D] mt-1 max-w-md mx-auto">{message}</p>
      </div>
      {onRetry && (
        <Button variant="outline" size="sm" onClick={onRetry}>
          Retry Request
        </Button>
      )}
    </div>
  );
};
