import React from 'react';

interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
  helperText?: string;
  leftIcon?: React.ReactNode;
  rightElement?: React.ReactNode;
}

export const Input: React.FC<InputProps> = ({
  label,
  error,
  helperText,
  leftIcon,
  rightElement,
  id,
  className = '',
  ...props
}) => {
  const inputId = id || (label ? label.toLowerCase().replace(/\s+/g, '-') : undefined);

  return (
    <div className="w-full space-y-1.5">
      {label && (
        <label htmlFor={inputId} className="block text-xs font-medium text-[#252B29]">
          {label}
        </label>
      )}
      <div className="relative flex items-center">
        {leftIcon && (
          <div className="absolute left-3 text-[#87918D] pointer-events-none flex items-center">
            {leftIcon}
          </div>
        )}
        <input
          id={inputId}
          className={`w-full h-[40px] px-3 ${leftIcon ? 'pl-9' : ''} ${
            rightElement ? 'pr-10' : ''
          } bg-white text-sm text-[#252B29] placeholder-[#87918D] border rounded-lg transition-colors focus:outline-none focus:ring-2 focus:ring-[#168477] focus:border-[#00695c] ${
            error ? 'border-[#C66D6D]' : 'border-[#CDD8D3]'
          } ${className}`}
          {...props}
        />
        {rightElement && (
          <div className="absolute right-3 flex items-center">
            {rightElement}
          </div>
        )}
      </div>
      {error && <p className="text-xs text-[#C66D6D]">{error}</p>}
      {!error && helperText && <p className="text-xs text-[#87918D]">{helperText}</p>}
    </div>
  );
};
