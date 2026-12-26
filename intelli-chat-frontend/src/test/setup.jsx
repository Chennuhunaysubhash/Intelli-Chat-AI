import '@testing-library/jest-dom';
import { vi } from 'vitest';

vi.mock('lucide-react', () => {
  const icons = {};
  const iconNames = [
    'Bot', 'User', 'Copy', 'Check', 'Send', 'Mic', 'Paperclip', 'Square', 'X',
    'MessageSquare', 'Trash2', 'MoreVertical', 'Search', 'Edit2', 'Pin', 'PinOff',
    'ChevronLeft', 'ChevronRight', 'ChevronDown', 'ChevronUp', 'Loader2',
    'Shield', 'AlertTriangle', 'Info', 'AlertCircle', 'Zap', 'Braces',
    'FileCode', 'Globe', 'Terminal', 'Database', 'RefreshCw', 'Code', 'Brain',
    'CheckCircle', 'AlertCircle'
  ];

  iconNames.forEach(name => {
    icons[name] = ({ size, className, style, ...props }) => (
      <svg data-testid={`icon-${name.toLowerCase()}`} size={size} className={className} style={style} {...props} />
    );
  });

  return icons;
});

Object.defineProperty(window, 'crypto', {
  value: {
    randomUUID: () => 'test-uuid-' + Math.random().toString(36).substr(2, 9),
  },
});

Object.defineProperty(HTMLTextAreaElement.prototype, 'scrollHeight', {
  configurable: true,
  value: 24,
});