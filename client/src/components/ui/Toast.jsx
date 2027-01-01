// Short messages in the corner of the screen. Use toast.success('Saved') or toast.error('Not saved').
import { CheckCircle2, CircleAlert } from 'lucide-react';
import { Toaster } from 'sonner';
import { useTheme } from '@/context/ThemeContext';

export { toast } from 'sonner';

// App.jsx shows this area once, so every screen can use toast()
export default function ToastArea() {
  const { theme } = useTheme();

  return (
    <Toaster
      theme={theme}
      position="bottom-right"
      icons={{
        success: <CheckCircle2 className="size-5 text-success" />,
        error: <CircleAlert className="size-5 text-error" />,
      }}
      style={{
        '--normal-bg': 'var(--card)',
        '--normal-text': 'var(--foreground)',
        '--normal-border': 'var(--border)',
        '--border-radius': '8px',
        fontFamily: 'inherit',
      }}
    />
  );
}
