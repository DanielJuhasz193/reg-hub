import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useLanguage } from '../context/LanguageContext';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { Card } from '../components/ui/Card';
import { changePassword, ApiError } from '../lib/api';

export function SetupPasswordPage() {
  const navigate = useNavigate();
  const { t } = useLanguage();
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    const token = localStorage.getItem('temp_token');
    const userId = localStorage.getItem('temp_user_id');
    if (!token || !userId) {
      navigate('/login', { replace: true });
    }
  }, [navigate]);

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setIsLoading(true);
    setError('');

    const token = localStorage.getItem('temp_token');
    const userId = localStorage.getItem('temp_user_id');
    if (!token || !userId) {
      navigate('/login', { replace: true });
      return;
    }

    const formData = new FormData(e.currentTarget);
    const password = formData.get('password') as string;

    try {
      await changePassword(userId, token, password);
      localStorage.removeItem('temp_token');
      localStorage.removeItem('temp_user_id');
      navigate('/login');
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.message);
      } else {
        setError(t('unexpectedError'));
      }
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-zinc-50 flex items-center justify-center p-4">
      <Card className="max-w-md w-full">
        <h2 className="text-2xl font-bold mb-2">{t('setYourPassword')}</h2>
        <p className="text-zinc-500 mb-6">{t('firstLoginDesc')}</p>

        <form onSubmit={handleSubmit} className="space-y-4">
          <Input label={t('newPassword')} name="password" type="password" placeholder="Min 8 characters" minLength={8} required />
          {error && <p className="text-sm text-red-500">{error}</p>}
          <Button className="w-full py-3" isLoading={isLoading}>
            {t('updatePassword')}
          </Button>
        </form>
      </Card>
    </div>
  );
}
