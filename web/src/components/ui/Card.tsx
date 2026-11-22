import React from 'react';

interface CardProps extends React.HTMLAttributes<HTMLDivElement> {
  variant?: 'default' | 'muted' | 'accent';
  hoverEffect?: boolean;
}

export const Card: React.FC<CardProps> = ({
  children,
  variant = 'default',
  hoverEffect = false,
  className = '',
  ...props
}) => {
  const bgClasses = {
    default: 'bg-white border border-[#E3EAE7]',
    muted: 'bg-[#F5F7F6] border border-[#E3EAE7]',
    accent: 'bg-[#F0F7F5] border border-[#CDD8D3]',
  }[variant];

  const hoverClass = hoverEffect ? 'hover:border-[#CDD8D3] transition-all' : '';

  return (
    <div className={`rounded-xl p-5 ${bgClasses} ${hoverClass} ${className}`} {...props}>
      {children}
    </div>
  );
};
