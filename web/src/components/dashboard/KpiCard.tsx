import React from 'react';
import { Card } from '../ui/Card';

interface KpiCardProps {
  title: string;
  value: number | string;
  subtitle?: string;
  icon?: React.ReactNode;
  tags?: { label: string; count: number; variant?: 'emergency' | 'urgent' | 'timely' }[];
  loading?: boolean;
}

export const KpiCard: React.FC<KpiCardProps> = ({
  title,
  value,
  subtitle,
  icon,
  tags,
  loading = false,
}) => {
  return (
    <Card className="flex flex-col justify-between h-[156px] relative overflow-hidden bg-white shadow-sm border border-[#E3EAE7]">
      <div className="flex items-start justify-between">
        <span className="text-xs font-medium text-[#66716D]">{title}</span>
        {icon && (
          <div className="w-8 h-8 rounded-lg bg-[#F5F7F6] flex items-center justify-center text-[#66716D]">
            {icon}
          </div>
        )}
      </div>

      <div>
        {loading ? (
          <div className="h-8 w-24 bg-[#e5f0eb] animate-pulse rounded my-1" />
        ) : (
          <div className="font-mono text-3xl font-semibold text-[#252B29] leading-none mb-2 tracking-tight">
            {value}
          </div>
        )}

        {tags && tags.length > 0 && (
          <div className="flex items-center gap-1.5 flex-wrap mt-1">
            {tags.map((tag, idx) => {
              const colorClasses = {
                emergency: 'text-[#C66D6D] bg-[#ffdad6]/60 border-[#ffdad6]',
                urgent: 'text-[#D5A34D] bg-[#fff3db] border-[#ffe2a8]',
                timely: 'text-[#477E9B] bg-[#e6f4fa] border-[#cbe8f5]',
              }[tag.variant || 'timely'];

              return (
                <span
                  key={idx}
                  className={`text-[10px] font-mono px-1.5 py-0.5 rounded border ${colorClasses}`}
                >
                  {tag.label}: {tag.count}
                </span>
              );
            })}
          </div>
        )}

        {subtitle && !tags && (
          <p className="text-[11px] text-[#87918D] truncate font-sans">
            {subtitle}
          </p>
        )}
      </div>
    </Card>
  );
};
