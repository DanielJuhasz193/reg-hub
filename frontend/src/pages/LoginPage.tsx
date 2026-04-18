import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Shield, Eye, EyeOff, Clock } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { Card } from '../components/ui/Card';
import { LanguageSwitcher } from '../components/ui/LanguageSwitcher';
import { translations } from '../translations';
import { login as apiLogin, ApiError } from '../lib/api';

export function LoginPage() {
  const { login } = useAuth();
  const { t } = useLanguage();
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({ username: '', password: '' });
  const [showPassword, setShowPassword] = useState(false);
  const [sessionExpiredBanner, setSessionExpiredBanner] = useState(false);

  useEffect(() => {
    const reason = sessionStorage.getItem('logoutReason');
    if (reason === 'expired') setSessionExpiredBanner(true);
    sessionStorage.removeItem('logoutReason');
  }, []);

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setError('');
    setFieldErrors({ username: '', password: '' });

    const formData = new FormData(e.currentTarget);
    const data = Object.fromEntries(formData) as Record<string, string>;

    const errors = { username: '', password: '' };
    if (!data.username?.trim()) errors.username = 'fieldRequired';
    if (!data.password) errors.password = 'fieldRequired';
    if (Object.values(errors).some(Boolean)) { setFieldErrors(errors); return; }

    setIsLoading(true);
    try {
      const result = await apiLogin({ username: data.username, password: data.password });

      if (result.mustChangePassword) {
        localStorage.setItem('temp_token', result.accessToken);
        localStorage.setItem('temp_user_id', result.user.id);
        navigate('/setup-password');
      } else {
        login({ token: result.accessToken, user: result.user, org: result.org });
        navigate('/dashboard');
      }
    } catch (err) {
      if (err instanceof ApiError && (err.status === 401 || err.status === 403)) {
        setError(t('invalidCredentials'));
      } else {
        setError(t('unexpectedError'));
      }
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-zinc-50 flex flex-col items-center justify-center p-4 gap-4">
      <div className="w-full max-w-md flex justify-end">
        <LanguageSwitcher />
      </div>
      <Card className="max-w-md w-full">
        <div className="text-center mb-8">
          <div className="w-12 h-12 bg-black rounded-xl flex items-center justify-center mx-auto mb-4">
            <Shield className="w-7 h-7 text-white" />
          </div>
          <h2 className="text-2xl font-bold">{t('welcomeBack')}</h2>
          <p className="text-zinc-500">{t('signInToManage')}</p>
        </div>

        {sessionExpiredBanner && (
          <div className="mb-6 flex items-center gap-2 p-3 bg-amber-50 border border-amber-200 rounded-lg text-amber-800 text-sm">
            <Clock className="w-4 h-4 flex-shrink-0" />
            {t('sessionExpired')}
          </div>
        )}

        <form onSubmit={handleSubmit} noValidate className="space-y-4">
          <Input
            label={t('username')}
            name="username"
            placeholder={t('placeholderUsername')}
            error={fieldErrors.username ? t(fieldErrors.username as keyof typeof translations.en) : undefined}
          />
          <Input
            label={t('password')}
            name="password"
            type={showPassword ? 'text' : 'password'}
            error={fieldErrors.password ? t(fieldErrors.password as keyof typeof translations.en) : undefined}
            rightElement={
              <button type="button" onClick={() => setShowPassword(p => !p)} className="text-zinc-400 hover:text-zinc-600">
                {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            }
          />
          {error && <p className="text-sm text-red-500">{error}</p>}
          <Button className="w-full py-3" isLoading={isLoading}>
            {t('signIn')}
          </Button>
          <p className="text-center text-sm text-zinc-500 mt-4">
            {t('newOrg')} <Link to="/" className="text-black font-semibold hover:underline">{t('registerHere')}</Link>
          </p>
        </form>
      </Card>
    </div>
  );
}
