import React, { useState, useEffect, useCallback } from 'react';
import { KeyRound, Plus, Trash2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { Card } from '../components/ui/Card';
import { Modal } from '../components/ui/Modal';
import { ConfirmModal } from '../components/ui/ConfirmModal';
import { Pagination } from '../components/ui/Pagination';
import { cn } from '../lib/utils';
import { usersApi } from '../lib/api';
import type { UserResponse, UserCreateResponse } from '../types/api';

export function UserManagement() {
  const { authFetch, user: currentUser } = useAuth();
  const { t } = useLanguage();
  const [users, setUsers] = useState<UserResponse[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [isLoading, setIsLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [newUserData, setNewUserData] = useState<UserCreateResponse | null>(null);
  const [nameError, setNameError] = useState('');
  const [showDeleted, setShowDeleted] = useState(false);
  const [pendingResetUserId, setPendingResetUserId] = useState<string | null>(null);
  const [resetCredentials, setResetCredentials] = useState<UserCreateResponse | null>(null);
  const [pendingDeleteUserId, setPendingDeleteUserId] = useState<string | null>(null);
  const [isDeleting, setIsDeleting] = useState(false);

  const fetchUsers = useCallback(async () => {
    try {
      const data = await usersApi.list(authFetch, page);
      setUsers(data.content);
      setTotalPages(data.totalPages);
    } catch {
      // session expiry handled by authFetch; network errors leave previous state
    } finally {
      setIsLoading(false);
    }
  }, [authFetch, page]);

  useEffect(() => { fetchUsers(); }, [fetchUsers]);

  const handleCreateUser = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const formData = new FormData(e.currentTarget);
    const data = Object.fromEntries(formData) as Record<string, string>;
    if (!data.name?.trim()) { setNameError(t('fieldRequired')); return; }
    setNameError('');

    try {
      const result = await usersApi.create(authFetch, { name: data.name, role: data.role });
      setNewUserData(result);
      await fetchUsers();
    } catch {
      // session expiry handled by authFetch; network errors silently ignored
    }
  };

  const handleResetPassword = async (userId: string) => {
    try {
      const result = await usersApi.resetPassword(authFetch, userId);
      setResetCredentials(result);
      setPendingResetUserId(null);
      await fetchUsers();
    } catch {
      // session expiry handled by authFetch; network errors silently ignored
    }
  };

  const handleDeleteUser = async () => {
    if (!pendingDeleteUserId) return;
    setIsDeleting(true);
    try {
      await usersApi.delete(authFetch, pendingDeleteUserId);
      setPendingDeleteUserId(null);
      await fetchUsers();
    } catch {
      // session expiry handled by authFetch; network errors silently ignored
    } finally {
      setIsDeleting(false);
    }
  };

  return (
    <div className="space-y-8">
      <header className="flex justify-between items-end">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">{t('userManagement')}</h1>
          <p className="text-zinc-500">{t('userManagementDesc')}</p>
        </div>
        {currentUser?.role === 'ADMIN' && (
          <Button onClick={() => { setNewUserData(null); setNameError(''); setIsModalOpen(true); }}>
            <Plus className="w-4 h-4" /> {t('addUser')}
          </Button>
        )}
      </header>

      <Card className="overflow-hidden">
        <table className="w-full text-left">
          <thead className="bg-zinc-50 border-b border-zinc-100">
            <tr>
              <th className="px-6 py-3 text-xs font-bold text-zinc-400 uppercase tracking-widest">{t('name')}</th>
              <th className="px-6 py-3 text-xs font-bold text-zinc-400 uppercase tracking-widest">{t('username')}</th>
              <th className="px-6 py-3 text-xs font-bold text-zinc-400 uppercase tracking-widest">{t('role')}</th>
              <th className="px-6 py-3 text-xs font-bold text-zinc-400 uppercase tracking-widest">{t('status')}</th>
              <th className="px-6 py-3 text-xs font-bold text-zinc-400 uppercase tracking-widest text-right">{t('actions')}</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-zinc-100">
            {(showDeleted ? users : users.filter(u => u.status !== 'DELETED')).map((user) => (
              <tr key={user.id} className={cn(user.status === 'DELETED' && 'opacity-50')}>
                <td className="px-6 py-4">
                  <div className="font-semibold text-zinc-900">{user.name}</div>
                </td>
                <td className="px-6 py-4 font-mono text-sm text-zinc-500">{user.username}</td>
                <td className="px-6 py-4">
                  <span className={cn(
                    'px-2 py-1 rounded-md text-[10px] font-bold uppercase tracking-wider',
                    user.role === 'ADMIN' ? 'bg-black text-white' : 'bg-zinc-100 text-zinc-600'
                  )}>
                    {user.role}
                  </span>
                </td>
                <td className="px-6 py-4">
                  <span className={cn(
                    'flex items-center gap-1.5 text-xs font-medium',
                    user.status === 'ACTIVE' ? 'text-emerald-600' :
                    user.status === 'PENDING' ? 'text-amber-600' : 'text-zinc-400'
                  )}>
                    <div className={cn(
                      'w-1.5 h-1.5 rounded-full',
                      user.status === 'ACTIVE' ? 'bg-emerald-500' :
                      user.status === 'PENDING' ? 'bg-amber-500' : 'bg-zinc-400'
                    )} />
                    {user.status === 'PENDING' ? t('pending') : user.status === 'DELETED' ? t('deleted') : user.status}
                  </span>
                </td>
                <td className="px-6 py-4 text-right">
                  {currentUser?.role === 'ADMIN' && user.id !== currentUser.id && user.status !== 'DELETED' && (
                    <div className="inline-flex gap-1">
                      <button
                        onClick={() => setPendingResetUserId(user.id)}
                        className="p-2 text-zinc-400 hover:text-amber-600 transition-colors"
                        title={t('resetPassword')}
                      >
                        <KeyRound className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => setPendingDeleteUserId(user.id)}
                        className="p-2 text-zinc-400 hover:text-red-600 transition-colors"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {users.filter(u => u.status === 'DELETED').length > 0 && (
          <div className="px-6 pb-4">
            <button
              onClick={() => setShowDeleted(p => !p)}
              className="text-xs text-zinc-400 hover:text-zinc-600 mt-2"
            >
              {showDeleted ? t('hideDeleted') : t('showDeleted', { count: String(users.filter(u => u.status === 'DELETED').length) })}
            </button>
          </div>
        )}
        {!isLoading && totalPages > 1 && (
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        )}
      </Card>

      <Modal isOpen={!!pendingResetUserId} onClose={() => setPendingResetUserId(null)} title={t('resetPasswordConfirmTitle')}>
        <div className="space-y-6">
          <p className="text-sm text-zinc-600">{t('resetPasswordConfirmDesc')}</p>
          <div className="flex gap-3">
            <Button className="flex-1" onClick={() => pendingResetUserId && handleResetPassword(pendingResetUserId)}>
              {t('resetPassword')}
            </Button>
            <Button className="flex-1 bg-zinc-100 text-zinc-800 hover:bg-zinc-200" onClick={() => setPendingResetUserId(null)}>
              {t('cancel')}
            </Button>
          </div>
        </div>
      </Modal>

      <Modal isOpen={!!resetCredentials} onClose={() => setResetCredentials(null)} title={t('resetPasswordTitle')}>
        <div className="space-y-6">
          <div className="p-4 bg-amber-50 border border-amber-100 rounded-xl text-amber-800 text-sm">
            {t('resetPasswordSuccess')}
          </div>
          <div className="space-y-4">
            <div className="p-3 bg-zinc-50 border border-zinc-200 rounded-lg">
              <p className="text-[10px] font-bold text-zinc-400 uppercase mb-1">{t('username')}</p>
              <p className="font-mono font-bold">{resetCredentials?.username}</p>
            </div>
            <div className="p-3 bg-zinc-50 border border-zinc-200 rounded-lg">
              <p className="text-[10px] font-bold text-zinc-400 uppercase mb-1">{t('tempPassword')}</p>
              <p className="font-mono font-bold">{resetCredentials?.password}</p>
            </div>
          </div>
          <Button className="w-full" onClick={() => setResetCredentials(null)}>{t('done')}</Button>
        </div>
      </Modal>

      <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title={t('addUser')}>
        {newUserData ? (
          <div className="space-y-6">
            <div className="p-4 bg-emerald-50 border border-emerald-100 rounded-xl text-emerald-800 text-sm">
              {t('userCreatedSuccess')}
            </div>
            <div className="space-y-4">
              <div className="p-3 bg-zinc-50 border border-zinc-200 rounded-lg">
                <p className="text-[10px] font-bold text-zinc-400 uppercase mb-1">{t('username')}</p>
                <p className="font-mono font-bold">{newUserData.username}</p>
              </div>
              <div className="p-3 bg-zinc-50 border border-zinc-200 rounded-lg">
                <p className="text-[10px] font-bold text-zinc-400 uppercase mb-1">{t('tempPassword')}</p>
                <p className="font-mono font-bold">{newUserData.password}</p>
              </div>
            </div>
            <Button className="w-full" onClick={() => setIsModalOpen(false)}>{t('done')}</Button>
          </div>
        ) : (
          <form onSubmit={handleCreateUser} className="space-y-4">
            <Input label={t('fullName')} name="name" placeholder="e.g. Maria Szabo" error={nameError} />
            <div className="space-y-1.5">
              <label className="text-sm font-medium text-zinc-700">{t('role')}</label>
              <select name="role" className="w-full px-3 py-2 bg-white border border-zinc-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-black/5 focus:border-black transition-all">
                <option value="OPERATOR">Operator</option>
                <option value="ADMIN">Admin</option>
              </select>
            </div>
            <Button className="w-full py-3">{t('addUser')}</Button>
          </form>
        )}
      </Modal>

      <ConfirmModal
        isOpen={!!pendingDeleteUserId}
        onClose={() => setPendingDeleteUserId(null)}
        onConfirm={handleDeleteUser}
        title={t('deleteUserConfirmTitle')}
        description={t('deleteUserConfirmDesc')}
        isLoading={isDeleting}
      />
    </div>
  );
}
