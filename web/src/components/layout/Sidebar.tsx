import React from 'react';
import { NavLink } from 'react-router-dom';
import {
  Activity,
  ShieldAlert,
  Users,
  LogOut,
  Stethoscope,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

interface SidebarProps {
  collapsed?: boolean;
  onToggleCollapse?: () => void;
}

export const Sidebar: React.FC<SidebarProps> = ({ collapsed = false }) => {
  const { session, logout } = useAuth();

  return (
    <aside
      className={`fixed top-0 left-0 bottom-0 bg-[#ffffff] border-r border-[#E3EAE7] flex flex-col justify-between z-30 transition-all duration-200 ${
        collapsed ? 'w-[72px]' : 'w-[248px]'
      }`}
    >
      {/* Top Branding */}
      <div>
        <div className="h-16 px-5 border-b border-[#E3EAE7] flex items-center gap-3">
          <div className="w-9 h-9 rounded-lg bg-[#00695c] flex items-center justify-center text-white flex-shrink-0 shadow-sm">
            <Stethoscope className="w-5 h-5 text-white" />
          </div>
          {!collapsed && (
            <div className="overflow-hidden">
              <span className="font-semibold text-sm tracking-tight text-[#131e1b] block truncate">
                MatriAarogya
              </span>
              <span className="text-[10px] uppercase font-mono tracking-wider text-[#66716D] block truncate">
                Maternal Surveillance
              </span>
            </div>
          )}
        </div>

        {/* Navigation Section */}
        <div className="p-3 space-y-6">
          <div>
            {!collapsed && (
              <p className="px-3 text-[10px] font-mono uppercase tracking-wider text-[#87918D] mb-2 font-medium">
                Primary Surveillance
              </p>
            )}
            <nav className="space-y-1">
              <NavLink
                to="/dashboard/overview"
                className={({ isActive }) =>
                  `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                    isActive
                      ? 'bg-[#E6F1EF] text-[#004f45] font-semibold'
                      : 'text-[#66716D] hover:bg-[#F1F5F3] hover:text-[#252B29]'
                  }`
                }
              >
                <Activity className="w-4 h-4 flex-shrink-0 text-[#00695c]" />
                {!collapsed && <span>PHC Overview</span>}
              </NavLink>

              <NavLink
                to="/dashboard/risk-surveillance"
                className={({ isActive }) =>
                  `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                    isActive
                      ? 'bg-[#E6F1EF] text-[#004f45] font-semibold'
                      : 'text-[#66716D] hover:bg-[#F1F5F3] hover:text-[#252B29]'
                  }`
                }
              >
                <ShieldAlert className="w-4 h-4 flex-shrink-0 text-[#00695c]" />
                {!collapsed && <span>Risk Surveillance</span>}
              </NavLink>

              <NavLink
                to="/dashboard/patients"
                className={({ isActive }) =>
                  `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                    isActive
                      ? 'bg-[#E6F1EF] text-[#004f45] font-semibold'
                      : 'text-[#66716D] hover:bg-[#F1F5F3] hover:text-[#252B29]'
                  }`
                }
              >
                <Users className="w-4 h-4 flex-shrink-0 text-[#00695c]" />
                {!collapsed && <span>Patient Directory</span>}
              </NavLink>
            </nav>
          </div>
        </div>
      </div>

      {/* Bottom Profile & Logout */}
      <div className="p-3 border-t border-[#E3EAE7] bg-[#F5F7F6]">
        {!collapsed ? (
          <div className="flex items-center justify-between gap-2 p-2 rounded-lg bg-white border border-[#E3EAE7]">
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-8 h-8 rounded-full bg-[#00695c] text-white flex items-center justify-center font-semibold text-xs flex-shrink-0">
                MO
              </div>
              <div className="min-w-0">
                <p className="text-xs font-semibold text-[#252B29] truncate">
                  {session?.name || 'Medical Officer'}
                </p>
                <p className="text-[10px] text-[#66716D] truncate">
                  {session?.phcName || 'Primary Health Centre'}
                </p>
              </div>
            </div>
            <button
              onClick={logout}
              title="Logout Session"
              className="p-1.5 text-[#66716D] hover:text-[#ba1a1a] hover:bg-[#ffdad6]/40 rounded transition-colors"
            >
              <LogOut className="w-4 h-4" />
            </button>
          </div>
        ) : (
          <div className="flex justify-center">
            <button
              onClick={logout}
              title="Logout Session"
              className="p-2 text-[#66716D] hover:text-[#ba1a1a] hover:bg-[#ffdad6]/40 rounded-lg transition-colors"
            >
              <LogOut className="w-4 h-4" />
            </button>
          </div>
        )}
      </div>
    </aside>
  );
};
