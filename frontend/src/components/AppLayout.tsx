import React, { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { LayoutDashboard, Users, QrCode, LogOut, Shield, User as UserIcon, Clock } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import { LanguageSwitcher } from './ui/LanguageSwitcher';
import { cn } from '../lib/utils';

function SessionExpiryBadge() {
  const { sessionExpiresAt, logout } = useAuth();
  const { t } = useLanguage();
  const [secondsLeft, setSecondsLeft] = useState<number | null>(null);

  useEffect(() => {
    if (!sessionExpiresAt) return;

    const update = () => {
      const remaining = Math.max(0, Math.floor((sessionExpiresAt.getTime() - Date.now()) / 1000));
      setSecondsLeft(remaining);
      if (remaining === 0) logout('expired');
    };

    update();
    const id = setInterval(update, 1000);
    return () => clearInterval(id);
  }, [sessionExpiresAt, logout]);

  if (secondsLeft === null) return null;

  const minutes = Math.floor(secondsLeft / 60);
  const seconds = secondsLeft % 60;
  const formatted = `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;

  const colorClass =
    secondsLeft <= 60
      ? 'text-red-600 bg-red-50'
      : secondsLeft <= 300
        ? 'text-amber-600 bg-amber-50'
        : 'text-zinc-500 bg-zinc-50';

  return (
    <div className={cn('flex items-center gap-2 px-3 py-2 rounded-lg text-xs font-medium mb-2', colorClass)}>
      <Clock className="w-3.5 h-3.5 flex-shrink-0" />
      <span>{t('sessionExpiresIn')} {formatted}</span>
    </div>
  );
}

export function AppLayout({ children }: { children: React.ReactNode }) {
  const { user, org, logout } = useAuth();
  const { t } = useLanguage();
  const location = useLocation();

  const navItems = [
    { label: t('dashboard'), icon: LayoutDashboard, path: '/dashboard' },
    { label: t('registrationLink'), icon: QrCode, path: '/invitations' },
    { label: t('userManagement'), icon: Users, path: '/users' },
  ];

  return (
    <div className="min-h-screen bg-zinc-50 flex">
      {/* Sidebar */}
      <aside className="w-64 bg-white border-r border-zinc-200 flex flex-col">
        <div className="p-6 border-b border-zinc-100">
          <div className="flex items-center justify-between mb-4">
            <div className="flex items-center gap-2">
              <div className="w-8 h-8 bg-black rounded-lg flex items-center justify-center">
                <Shield className="w-5 h-5 text-white" />
              </div>
              <span className="font-bold text-xl tracking-tight">{t('appName')}</span>
            </div>
          </div>
          <p className="text-xs text-zinc-500 font-medium truncate">{org?.name}</p>
        </div>

        <nav className="flex-1 p-4 space-y-1">
          {navItems.map((item) => (
            <Link
              key={item.path}
              to={item.path}
              className={cn(
                'flex items-center gap-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors',
                location.pathname === item.path
                  ? 'bg-zinc-100 text-black'
                  : 'text-zinc-500 hover:bg-zinc-50 hover:text-zinc-900'
              )}
            >
              <item.icon className="w-4 h-4" />
              {item.label}
            </Link>
          ))}
        </nav>

        <div className="p-4 border-t border-zinc-100">
          <div className="flex justify-end mb-3">
            <LanguageSwitcher />
          </div>
          <div className="flex items-center gap-3 px-3 py-2 mb-2">
            <div className="w-8 h-8 bg-zinc-100 rounded-full flex items-center justify-center">
              <UserIcon className="w-4 h-4 text-zinc-600" />
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-semibold truncate">{user?.name}</p>
              <p className="text-xs text-zinc-500 uppercase tracking-wider">
                {user?.role === 'ADMIN' ? 'ADMIN' : 'OPERATOR'}
              </p>
            </div>
          </div>
          <SessionExpiryBadge />
          <button
            onClick={() => logout('manual')}
            className="w-full flex items-center gap-3 px-3 py-2 rounded-lg text-sm font-medium text-red-600 hover:bg-red-50 transition-colors"
          >
            <LogOut className="w-4 h-4" />
            {t('signOut')}
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <main className="flex-1 overflow-auto">
        <div className="max-w-5xl mx-auto p-8">{children}</div>
      </main>
    </div>
  );
}
