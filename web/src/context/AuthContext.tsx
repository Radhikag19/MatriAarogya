import React, { createContext, useContext, useState, useEffect } from 'react';

export interface MOSession {
  email: string;
  name: string;
  role: string;
  phcName: string;
  loggedInAt: string;
}

interface AuthContextType {
  session: MOSession | null;
  isAuthenticated: boolean;
  login: (emailOrId: string, password: string) => { success: boolean; error?: string };
  logout: () => void;
}

const SESSION_STORAGE_KEY = 'matriaarogya_mo_session';

const DEMO_EMAIL = 'doctor@matriaarogya.demo';
const DEMO_ID = 'MO-14-7589';
const DEMO_PASSWORD = 'MO2026';

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [session, setSession] = useState<MOSession | null>(() => {
    try {
      const stored = sessionStorage.getItem(SESSION_STORAGE_KEY);
      return stored ? JSON.parse(stored) : null;
    } catch {
      return null;
    }
  });

  useEffect(() => {
    if (session) {
      sessionStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(session));
    } else {
      sessionStorage.removeItem(SESSION_STORAGE_KEY);
    }
  }, [session]);

  const login = (emailOrId: string, password: string) => {
    const cleanId = emailOrId.trim();
    const cleanPass = password.trim();

    const isEmailValid = cleanId.toLowerCase() === DEMO_EMAIL.toLowerCase();
    const isIdValid = cleanId.toUpperCase() === DEMO_ID.toUpperCase();

    if ((isEmailValid || isIdValid) && cleanPass === DEMO_PASSWORD) {
      const newSession: MOSession = {
        email: cleanId,
        name: 'Medical Officer Demo',
        role: 'Medical Officer',
        phcName: 'Primary Health Centre',
        loggedInAt: new Date().toISOString(),
      };
      setSession(newSession);
      return { success: true };
    }

    return {
      success: false,
      error: 'Invalid demonstration credentials. Please use the simulated demo credentials indicated below.',
    };
  };

  const logout = () => {
    setSession(null);
    sessionStorage.removeItem(SESSION_STORAGE_KEY);
  };

  return (
    <AuthContext.Provider
      value={{
        session,
        isAuthenticated: !!session,
        login,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = (): AuthContextType => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
