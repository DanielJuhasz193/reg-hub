import { Modal } from './Modal';
import { Button } from './Button';
import { useLanguage } from '../../context/LanguageContext';

interface ConfirmModalProps {
  isOpen: boolean;
  onClose: () => void;
  onConfirm: () => void;
  title: string;
  description: string;
  confirmVariant?: 'primary' | 'danger';
  isLoading?: boolean;
}

export function ConfirmModal({
  isOpen,
  onClose,
  onConfirm,
  title,
  description,
  confirmVariant = 'danger',
  isLoading = false,
}: ConfirmModalProps) {
  const { t } = useLanguage();
  return (
    <Modal isOpen={isOpen} onClose={onClose} title={title}>
      <div className="space-y-6">
        <p className="text-sm text-zinc-600">{description}</p>
        <div className="flex gap-3">
          <Button
            className={`flex-1${confirmVariant === 'danger' ? ' bg-red-600 hover:bg-red-700 text-white' : ''}`}
            onClick={onConfirm}
            isLoading={isLoading}
          >
            {t('confirm')}
          </Button>
          <Button
            className="flex-1 bg-zinc-100 text-zinc-800 hover:bg-zinc-200"
            onClick={onClose}
          >
            {t('cancel')}
          </Button>
        </div>
      </div>
    </Modal>
  );
}
