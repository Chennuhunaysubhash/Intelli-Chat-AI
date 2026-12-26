import { useEffect, useCallback } from 'react';

export function useKeyboardShortcuts(shortcuts) {
  useEffect(() => {
    const handleKeyDown = (e) => {
      const { ctrlKey, metaKey, shiftKey, altKey, key } = e;
      const modifier = ctrlKey || metaKey;
      
      for (const [combo, callback] of Object.entries(shortcuts)) {
        const keys = combo.toLowerCase().split('+');
        const hasModifier = keys.includes('ctrl') || keys.includes('meta');
        const hasShift = keys.includes('shift');
        const hasAlt = keys.includes('alt');
        const mainKey = keys.find(k => !['ctrl', 'meta', 'shift', 'alt'].includes(k));
        
        if (
          (hasModifier === modifier) &&
          (hasShift === shiftKey) &&
          (hasAlt === altKey) &&
          (mainKey === key.toLowerCase())
        ) {
          e.preventDefault();
          callback(e);
          break;
        }
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [shortcuts]);
}