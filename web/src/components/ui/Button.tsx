import React from 'react';

interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'outline' | 'ghost' | 'danger';
  size?: 'sm' | 'md' | 'lg';
  loading?: boolean;
  icon?: React.ReactNode;
}

export const Button: React.FC<ButtonProps> = ({
  children,
  variant = 'primary',
  size = 'md',
  loading = false,
  icon,
  className = '',
  disabled,
  ...props
}) => {
  const baseClasses = 'inline-flex items-center justify-center font-medium transition-colors focus:outline-none focus:ring-2 focus:ring-offset-1 focus:ring-[#168477] disabled:opacity-50 disabled:cursor-not-allowed select-none';

  const sizeClasses = {
    sm: 'h-8 px-3 text-xs rounded-md gap-1.5',
    md: 'h-[38px] px-4 text-sm rounded-md gap-2',
    lg: 'h-11 px-5 text-base rounded-lg gap-2.5',
  }[size];

  const variantClasses = {
    primary: 'bg-[#00695c] hover:bg-[#00574D] active:bg-[#004C43] text-white shadow-none border border-transparent',
    secondary: 'bg-[#F0F7F5] hover:bg-[#E6F1EF] text-[#004f45] border border-[#CDD8D3]',
    outline: 'bg-transparent hover:bg-[#F1F5F3] text-[#252B29] border border-[#CDD8D3]',
    ghost: 'bg-transparent hover:bg-[#F1F5F3] text-[#66716D] border border-transparent',
    danger: 'bg-transparent hover:bg-[#ffdad6] text-[#ba1a1a] border border-[#ffdad6]',
  }[variant];

  return (
    <button
      className={`${baseClasses} ${sizeClasses} ${variantClasses} ${className}`}
      disabled={disabled || loading}
      {...props}
    >
      {loading ? (
        <span className="w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin" />
      ) : (
        icon && <span className="flex-shrink-0">{icon}</span>
      )}
      <span className="inline-flex items-center justify-center gap-1.5 whitespace-nowrap">{children}</span>
    </button>
  );
};
