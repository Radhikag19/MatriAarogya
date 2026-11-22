import React from 'react';
import { Outlet } from 'react-router-dom';

export const PublicLayout: React.FC = () => {
  return (
    <div className="min-h-screen bg-[#f1fcf7] flex flex-col">
      <Outlet />
    </div>
  );
};
