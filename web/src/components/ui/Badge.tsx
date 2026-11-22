import React from 'react';

interface BadgeProps {
  children: React.ReactNode;
  variant?: 'emergency' | 'urgent' | 'timely' | 'low' | 'neutral' | 'info';
  size?: 'sm' | 'md';
  className?: string;
}

export const Badge: React.FC<BadgeProps> = ({
  children,
  variant = 'neutral',
  size = 'md',
  className = '',
}) => {
  const variantClasses = {
    emergency: 'text-[#C66D6D] bg-[#ffdad6]/60 border-[#ffdad6] font-semibold',
    urgent: 'text-[#D5A34D] bg-[#fff3db] border-[#ffe2a8] font-semibold',
    timely: 'text-[#477E9B] bg-[#e6f4fa] border-[#cbe8f5]',
    low: 'text-[#254d39] bg-[#e8f3ee] border-[#b4e0c6]',
    neutral: 'text-[#66716D] bg-[#F5F7F6] border-[#E3EAE7]',
    info: 'text-[#2b6480] bg-[#eaf4fa] border-[#bedef0]',
  }[variant];

  const sizeClasses = size === 'sm' ? 'px-2 py-0.5 text-[11px]' : 'px-2.5 py-1 text-xs';

  return (
    <span
      className={`inline-flex items-center rounded border font-mono tracking-wide ${sizeClasses} ${variantClasses} ${className}`}
    >
      {children}
    </span>
  );
};
