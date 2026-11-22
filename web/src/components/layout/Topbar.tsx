import React from 'react';
import { Calendar, Building2, User } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

export const Topbar: React.FC = () => {
  const { session } = useAuth();
  const todayFormatted = new Intl.DateTimeFormat('en-IN', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  }).format(new Date());

  return (
    <header className="h-16 bg-white border-b border-[#E3EAE7] px-6 flex items-center justify-between sticky top-0 z-20">
      {/* Left: PHC Node Context */}
      <div className="flex items-center gap-4">
        <div className="flex items-center gap-2 text-sm text-[#252B29] font-medium">
          <Building2 className="w-4 h-4 text-[#00695c]" />
          <span>{session?.phcName || 'Primary Health Centre'}</span>
        </div>
        <span className="text-[#CDD8D3]">|</span>
        <div className="flex items-center gap-1.5 text-xs text-[#66716D]">
          <Calendar className="w-3.5 h-3.5 text-[#87918D]" />
          <span>{todayFormatted}</span>
        </div>
      </div>

      {/* Right: Neutral Database Overview & Identity */}
      <div className="flex items-center gap-4">
        <div className="flex items-center gap-2 px-3 py-1 rounded-full bg-[#F5F7F6] border border-[#E3EAE7]">
          <span className="w-2 h-2 rounded-full bg-[#668F78]" />
          <span className="text-[11px] font-mono uppercase tracking-wider text-[#3e4946] font-medium">
            DATABASE OVERVIEW
          </span>
        </div>

        <div className="flex items-center gap-2.5 pl-3 border-l border-[#E3EAE7]">
          <div className="w-8 h-8 rounded-full bg-[#00695c] text-white flex items-center justify-center text-xs font-medium">
            <User className="w-4 h-4" />
          </div>
          <div className="hidden sm:block text-left">
            <span className="block text-xs font-semibold text-[#252B29] leading-tight">
              {session?.name || 'Medical Officer Demo'}
            </span>
            <span className="block text-[10px] text-[#66716D] leading-tight">
              Medical Officer
            </span>
          </div>
        </div>
      </div>
    </header>
  );
};
