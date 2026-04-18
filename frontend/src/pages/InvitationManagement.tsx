import { useState, useEffect, useCallback, useRef } from 'react';
import { Plus, Copy, Check, Trash2, QrCode, Loader2 } from 'lucide-react';
import { QRCodeSVG } from 'qrcode.react';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import { Button } from '../components/ui/Button';
import { Card } from '../components/ui/Card';
import { ConfirmModal } from '../components/ui/ConfirmModal';
import { formatDate } from '../lib/utils';
import { invitationApi } from '../lib/api';
import type { InvitationResponse } from '../types/api';

const registrationUrl = (jwt: string) =>
  `${window.location.origin}/register?token=${jwt}`;

export function InvitationManagement() {
  const { authFetch } = useAuth();
  const { t, language } = useLanguage();
  const [link, setLink] = useState<InvitationResponse | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isCreating, setIsCreating] = useState(false);
  const [isRevokeModalOpen, setIsRevokeModalOpen] = useState(false);
  const [isRevoking, setIsRevoking] = useState(false);
  const [copied, setCopied] = useState(false);
  const copyTimeoutRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  useEffect(() => {
    return () => {
      if (copyTimeoutRef.current) clearTimeout(copyTimeoutRef.current);
    };
  }, []);

  const fetchLink = useCallback(async () => {
    try {
      const data = await invitationApi.get(authFetch);
      setLink(data);
    } catch {
      // session expiry handled by authFetch; other errors leave previous state
    } finally {
      setIsLoading(false);
    }
  }, [authFetch]);

  useEffect(() => { fetchLink(); }, [fetchLink]);

  const handleCreate = async () => {
    setIsCreating(true);
    try {
      await invitationApi.create(authFetch);
      await fetchLink();
    } catch {
      // authFetch handles session expiry; network errors silently ignored
    } finally {
      setIsCreating(false);
    }
  };

  const handleRevoke = async () => {
    if (!link) return;
    setIsRevoking(true);
    try {
      await invitationApi.revoke(authFetch, link.id);
      setLink(null);
      setIsRevokeModalOpen(false);
    } catch {
      // authFetch handles session expiry; network errors silently ignored
    } finally {
      setIsRevoking(false);
    }
  };

  const copyToClipboard = () => {
    if (!link) return;
    navigator.clipboard.writeText(registrationUrl(link.token));
    setCopied(true);
    if (copyTimeoutRef.current) clearTimeout(copyTimeoutRef.current);
    copyTimeoutRef.current = setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="space-y-8">
      <header className="flex justify-between items-end">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">{t('registrationLink')}</h1>
          <p className="text-zinc-500">{t('linkDescription')}</p>
        </div>
        {!link && !isLoading && (
          <Button onClick={handleCreate} isLoading={isCreating}>
            <Plus className="w-4 h-4" /> {t('createLink')}
          </Button>
        )}
      </header>

      {isLoading ? (
        <div className="flex justify-center py-12"><Loader2 className="w-8 h-8 animate-spin text-zinc-300" /></div>
      ) : link ? (
        <div className="grid md:grid-cols-3 gap-8">
          <div className="md:col-span-2 space-y-6">
            <Card title={t('activeLink')}>
              <div className="space-y-6">
                <div className="p-4 bg-zinc-50 border border-zinc-200 rounded-xl flex items-center gap-3">
                  <div className="flex-1 truncate font-mono text-sm text-zinc-600">{registrationUrl(link.token)}</div>
                  <Button variant="secondary" onClick={copyToClipboard} className="shrink-0">
                    {copied ? <Check className="w-4 h-4 text-emerald-500" /> : <Copy className="w-4 h-4" />}
                    {copied ? t('copyToClipboard') : t('copyLink')}
                  </Button>
                </div>

                <div className="flex items-center gap-6 text-sm">
                  <div>
                    <p className="text-zinc-400 font-bold uppercase tracking-widest text-[10px] mb-1">{t('status')}</p>
                    <div className="flex items-center gap-1.5 text-emerald-600 font-semibold">
                      <div className="w-2 h-2 bg-emerald-500 rounded-full animate-pulse" />
                      {t('active')}
                    </div>
                  </div>
                  <div>
                    <p className="text-zinc-400 font-bold uppercase tracking-widest text-[10px] mb-1">{t('expiresOn')}</p>
                    <p className="font-semibold">{formatDate(link.validUntil, language)}</p>
                  </div>
                </div>

                <div className="pt-4 border-t border-zinc-100 flex gap-3">
                  <Button variant="danger" onClick={() => setIsRevokeModalOpen(true)}>
                    <Trash2 className="w-4 h-4" /> {t('revokeLink')}
                  </Button>
                </div>
              </div>
            </Card>
          </div>

          <Card title={t('qrCode')}>
            <div className="flex flex-col items-center justify-center gap-4 py-4">
              <QRCodeSVG
                value={registrationUrl(link.token)}
                size={160}
                bgColor="#ffffff"
                fgColor="#18181b"
                level="M"
              />
              <p className="text-xs text-center text-zinc-500">{t('qrDescription')}</p>
            </div>
          </Card>
        </div>
      ) : (
        <Card>
          <div className="flex flex-col items-center justify-center py-12 text-center">
            <div className="w-16 h-16 bg-zinc-50 rounded-full flex items-center justify-center mb-4">
              <QrCode className="w-8 h-8 text-zinc-300" />
            </div>
            <h3 className="text-lg font-bold mb-1">{t('noActiveLink')}</h3>
            <p className="text-zinc-500 mb-6 max-w-xs">{t('noActiveLinkDesc')}</p>
            <Button onClick={handleCreate} isLoading={isCreating}>
              {t('createLinkNow')}
            </Button>
          </div>
        </Card>
      )}

      <ConfirmModal
        isOpen={isRevokeModalOpen}
        onClose={() => setIsRevokeModalOpen(false)}
        onConfirm={handleRevoke}
        title={t('revokeConfirmTitle')}
        description={t('revokeConfirmDesc')}
        isLoading={isRevoking}
      />
    </div>
  );
}
