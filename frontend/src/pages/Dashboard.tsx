import { useState, useEffect, useCallback } from 'react';
import { CheckCircle2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import { Card } from '../components/ui/Card';
import { Pagination } from '../components/ui/Pagination';
import { cn, formatDate } from '../lib/utils';
import { submissionsApi } from '../lib/api';
import type { SubmissionResponse } from '../types/api';

export function Dashboard() {
  const { authFetch } = useAuth();
  const { t, language } = useLanguage();
  const [records, setRecords] = useState<SubmissionResponse[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [isLoading, setIsLoading] = useState(true);

  const fetchSubmissions = useCallback(() => {
    submissionsApi.list(authFetch, page)
      .then(data => {
        setRecords(data.content);
        setTotalPages(data.totalPages);
        setTotalElements(data.totalElements);
        setIsLoading(false);
      })
      .catch(() => { setRecords([]); setIsLoading(false); });
  }, [authFetch, page]);

  useEffect(() => { fetchSubmissions(); }, [fetchSubmissions]);

  const resultBadge = (result: SubmissionResponse['result']) => {
    const label = result === 'SUCCESS'
      ? t('resultSuccess')
      : result === 'VALIDATION_ERROR'
        ? t('resultValidationError')
        : t('resultRegistrationError');
    const color = result === 'SUCCESS'
      ? 'bg-emerald-50 text-emerald-700'
      : result === 'VALIDATION_ERROR'
        ? 'bg-amber-50 text-amber-700'
        : 'bg-red-50 text-red-700';
    return (
      <span className={cn('inline-block px-2 py-0.5 rounded text-xs font-medium', color)}>
        {label}
      </span>
    );
  };

  return (
    <div className="space-y-8">
      <header>
        <h1 className="text-3xl font-bold tracking-tight">{t('dashboard')}</h1>
        <p className="text-zinc-500">{t('overview')}</p>
      </header>

      <div className="grid md:grid-cols-3 gap-6">
        <Card className="relative overflow-hidden">
          <div className="absolute top-0 right-0 p-4 opacity-10">
            <CheckCircle2 className="w-16 h-16" />
          </div>
          <p className="text-sm font-medium text-zinc-500 uppercase tracking-wider mb-1">{t('totalRegistrations')}</p>
          <div className="flex items-baseline gap-2">
            <span className="text-4xl font-bold">{isLoading ? '...' : totalElements}</span>
            <span className="text-sm text-zinc-400 font-medium">{t('athletes')}</span>
          </div>
        </Card>
      </div>

      <Card title={t('recentActivity')}>
        {records.length === 0 ? (
          <p className="py-8 text-center text-zinc-500">{t('noRecentActivity')}</p>
        ) : (
          <>
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-zinc-100 text-left text-zinc-500">
                  <th className="pb-2 pr-4 font-medium">{t('name')}</th>
                  <th className="pb-2 pr-4 font-medium">{t('status')}</th>
                  <th className="pb-2 font-medium">{t('date')}</th>
                </tr>
              </thead>
              <tbody>
                {records.map((r) => (
                  <tr key={`${r.name}-${r.submittedAt}`} className="border-b border-zinc-50 last:border-0">
                    <td className="py-2 pr-4 font-medium">{r.name}</td>
                    <td className="py-2 pr-4">{resultBadge(r.result)}</td>
                    <td className="py-2 text-zinc-500">{formatDate(r.submittedAt, language)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            {totalPages > 1 && (
              <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
            )}
          </>
        )}
      </Card>
    </div>
  );
}
