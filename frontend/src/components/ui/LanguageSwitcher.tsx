import { useLanguage } from '../../context/LanguageContext';
import { cn } from '../../lib/utils';

export function LanguageSwitcher() {
  const { language, setLanguage } = useLanguage();

  return (
    <div className="flex items-center gap-1 bg-zinc-100 p-1 rounded-lg">
      <button
        onClick={() => setLanguage('en')}
        className={cn(
          'px-2 py-1 text-[10px] font-bold rounded-md transition-all',
          language === 'en' ? 'bg-white text-black shadow-sm' : 'text-zinc-400 hover:text-zinc-600'
        )}
      >
        EN
      </button>
      <button
        onClick={() => setLanguage('hu')}
        className={cn(
          'px-2 py-1 text-[10px] font-bold rounded-md transition-all',
          language === 'hu' ? 'bg-white text-black shadow-sm' : 'text-zinc-400 hover:text-zinc-600'
        )}
      >
        HU
      </button>
    </div>
  );
}
