import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Shield, CheckCircle2, ArrowRight, Eye, EyeOff } from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { Card } from '../components/ui/Card';
import { LanguageSwitcher } from '../components/ui/LanguageSwitcher';
import { translations } from '../translations';
import { createOrganization, ApiError } from '../lib/api';
import type { OrgCreateResponse } from '../types/api';

export function LandingPage() {
  const navigate = useNavigate();
  const { t } = useLanguage();
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');
  const [successData, setSuccessData] = useState<OrgCreateResponse | null>(null);
  const [fieldErrors, setFieldErrors] = useState({ orgName: '', adminName: '', password: '' });
  const [showPassword, setShowPassword] = useState(false);

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setError('');
    setFieldErrors({ orgName: '', adminName: '', password: '' });

    const formData = new FormData(e.currentTarget);
    const { orgName, adminName, password } = Object.fromEntries(formData) as Record<string, string>;

    const errors = { orgName: '', adminName: '', password: '' };
    if (!orgName.trim()) errors.orgName = 'fieldRequired';
    if (!adminName.trim()) errors.adminName = 'fieldRequired';
    if (password.length < 8) errors.password = 'passwordTooShort';
    if (Object.values(errors).some(Boolean)) { setFieldErrors(errors); return; }

    setIsLoading(true);
    try {
      const result = await createOrganization({
        name: orgName,
        organizationAdmin: { name: adminName, password },
      });
      setSuccessData(result);
    } catch (err) {
      if (err instanceof ApiError && err.status === 409) {
        setError(t('orgAlreadyExists'));
      } else {
        setError(t('unexpectedError'));
      }
    } finally {
      setIsLoading(false);
    }
  };

  if (successData) {
    return (
      <div className="min-h-screen bg-zinc-50 flex items-center justify-center p-4">
        <Card className="max-w-md w-full text-center">
          <div className="w-16 h-16 bg-emerald-100 text-emerald-600 rounded-full flex items-center justify-center mx-auto mb-6">
            <CheckCircle2 className="w-8 h-8" />
          </div>
          <h2 className="text-2xl font-bold mb-2">{t('orgRegistered')}</h2>
          <p className="text-zinc-600 mb-8">{t('orgRegisteredDesc', { name: successData.name })}</p>

          <div className="bg-zinc-50 border border-zinc-200 rounded-xl p-4 mb-8 text-left">
            <p className="text-xs font-bold text-zinc-400 uppercase tracking-widest mb-1">{t('username')}</p>
            <p className="text-xl font-mono font-bold text-black">{successData.username}</p>
          </div>

          <Button className="w-full" onClick={() => navigate('/login')}>
            {t('goToLogin')} <ArrowRight className="w-4 h-4" />
          </Button>
        </Card>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-zinc-50 flex items-center justify-center px-6 py-12">
      <div className="max-w-5xl w-full grid md:grid-cols-2 gap-16 items-center">
        <div>
          <div className="flex items-center justify-between mb-6">
            <div className="flex items-center gap-2">
              <div className="w-10 h-10 bg-black rounded-xl flex items-center justify-center">
                <Shield className="w-6 h-6 text-white" />
              </div>
              <span className="font-bold text-2xl tracking-tight">{t('appName')}</span>
            </div>
            <LanguageSwitcher />
          </div>
          <h1 className="text-5xl font-bold tracking-tight mb-6 leading-tight">
            {t('tagline')}
          </h1>
          <p className="text-lg text-zinc-600 mb-8">
            {t('description')}
          </p>
          <div className="flex items-center gap-4 text-sm font-medium text-zinc-500">
            <div className="flex items-center gap-1.5">
              <CheckCircle2 className="w-4 h-4 text-emerald-500" />
              {t('secureIsolation')}
            </div>
            <div className="flex items-center gap-1.5">
              <CheckCircle2 className="w-4 h-4 text-emerald-500" />
              {t('selfServiceLinks')}
            </div>
          </div>
        </div>

        <Card className="w-full">
          <h2 className="text-xl font-bold mb-6">{t('registerOrg')}</h2>
          <form onSubmit={handleSubmit} noValidate className="space-y-4">
            <Input
              label={t('orgName')}
              name="orgName"
              placeholder={t('placeholderOrgName')}
              error={fieldErrors.orgName ? t(fieldErrors.orgName as keyof typeof translations.en) : undefined}
            />
            <Input
              label={t('adminFullName')}
              name="adminName"
              placeholder={t('placeholderAdminName')}
              error={fieldErrors.adminName ? t(fieldErrors.adminName as keyof typeof translations.en) : undefined}
            />
            <Input
              label={t('password')}
              name="password"
              type={showPassword ? 'text' : 'password'}
              placeholder={t('placeholderPassword')}
              error={fieldErrors.password ? t(fieldErrors.password as keyof typeof translations.en) : undefined}
              rightElement={
                <button type="button" onClick={() => setShowPassword(p => !p)} className="text-zinc-400 hover:text-zinc-600">
                  {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                </button>
              }
            />
            {error && <p className="text-sm text-red-500">{error}</p>}
            <Button className="w-full py-3" isLoading={isLoading}>
              {t('createOrg')}
            </Button>
            <p className="text-center text-sm text-zinc-500 mt-4">
              {t('alreadyHaveAccount')} <Link to="/login" className="text-black font-semibold hover:underline">{t('logIn')}</Link>
            </p>
          </form>
        </Card>
      </div>
    </div>
  );
}
