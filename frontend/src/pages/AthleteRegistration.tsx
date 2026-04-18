import React, { useState } from 'react';
import { useLocation } from 'react-router-dom';
import { Shield, AlertCircle, CheckCircle2 } from 'lucide-react';
import { useLanguage } from '../context/LanguageContext';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { Card } from '../components/ui/Card';
import { LanguageSwitcher } from '../components/ui/LanguageSwitcher';
import { translations } from '../translations';
import { registerAthlete, ApiError } from '../lib/api';

export function AthleteRegistration() {
  const location = useLocation();
  const { t } = useLanguage();
  const token = new URLSearchParams(location.search).get('token');
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);
  const [fieldErrors, setFieldErrors] = useState({
    firstName: '', lastName: '', dob: '', email: '',
  });

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setError('');

    const formData = new FormData(e.currentTarget);
    const { firstName, lastName, dob, email } =
      Object.fromEntries(formData) as Record<string, string>;

    const errors = { firstName: '', lastName: '', dob: '', email: '' };
    if (!firstName?.trim()) errors.firstName = 'fieldRequired';
    if (!lastName?.trim()) errors.lastName = 'fieldRequired';
    if (!email?.trim()) errors.email = 'fieldRequired';
    if (!dob) {
      errors.dob = 'fieldRequired';
    } else {
      const year = new Date(dob).getFullYear();
      if (year < 1900 || year > new Date().getFullYear()) errors.dob = 'dobOutOfRange';
    }

    setFieldErrors(errors);
    if (Object.values(errors).some(v => v)) return;

    setIsLoading(true);
    try {
      await registerAthlete(token!, {
        firstName,
        lastName,
        dateOfBirth: dob,
        email,
      });
      setSuccess(true);
    } catch (err) {
      if (err instanceof ApiError && err.status === 403) {
        setError(t('registrationLinkExpired'));
      } else {
        setError(t('unexpectedError'));
      }
    } finally {
      setIsLoading(false);
    }
  };

  if (!token) {
    return (
      <div className="min-h-screen bg-zinc-50 flex items-center justify-center p-4">
        <Card className="max-w-md w-full text-center">
          <AlertCircle className="w-12 h-12 text-red-500 mx-auto mb-4" />
          <h2 className="text-xl font-bold mb-2">{t('invalidLink')}</h2>
          <p className="text-zinc-500">{t('invalidLinkDesc')}</p>
        </Card>
      </div>
    );
  }

  if (success) {
    return (
      <div className="min-h-screen bg-zinc-50 flex items-center justify-center p-4">
        <Card className="max-w-md w-full text-center">
          <div className="w-16 h-16 bg-emerald-100 text-emerald-600 rounded-full flex items-center justify-center mx-auto mb-6">
            <CheckCircle2 className="w-8 h-8" />
          </div>
          <h2 className="text-2xl font-bold mb-2">{t('regComplete')}</h2>
          <p className="text-zinc-600">{t('regCompleteDesc')}</p>
        </Card>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-zinc-50 py-12 px-4">
      <div className="max-w-2xl mx-auto">
        <div className="flex justify-end mb-4">
          <LanguageSwitcher />
        </div>
        <div className="text-center mb-12">
          <div className="w-12 h-12 bg-black rounded-xl flex items-center justify-center mx-auto mb-4">
            <Shield className="w-7 h-7 text-white" />
          </div>
          <h1 className="text-3xl font-bold mb-2">{t('memberRegistration')}</h1>
          <p className="text-zinc-500">{t('memberRegDesc')}</p>
        </div>

        <Card>
          <form onSubmit={handleSubmit} className="space-y-6" noValidate>
            <div className="grid md:grid-cols-2 gap-4">
              <Input label={t('firstName')} name="firstName" required error={fieldErrors.firstName ? t(fieldErrors.firstName as keyof typeof translations.en) : undefined} />
              <Input label={t('lastName')} name="lastName" required error={fieldErrors.lastName ? t(fieldErrors.lastName as keyof typeof translations.en) : undefined} />
            </div>
            <div className="grid md:grid-cols-2 gap-4">
              <Input label={t('dob')} name="dob" type="date" required min="1900-01-01" max={new Date().toISOString().split('T')[0]} error={fieldErrors.dob ? t(fieldErrors.dob as keyof typeof translations.en) : undefined} />
              <Input label={t('email')} name="email" type="email" required error={fieldErrors.email ? t(fieldErrors.email as keyof typeof translations.en) : undefined} />
            </div>

            {error && (
              <div className="p-4 bg-red-50 border border-red-100 rounded-xl flex items-center gap-3 text-red-700 text-sm">
                <AlertCircle className="w-5 h-5 flex-shrink-0" />
                {error}
              </div>
            )}

            <Button className="w-full py-4 text-lg" isLoading={isLoading}>
              {t('submitRegistration')}
            </Button>
            <p className="text-center text-xs text-zinc-400">
              {t('regAgreement')}
            </p>
          </form>
        </Card>
      </div>
    </div>
  );
}
