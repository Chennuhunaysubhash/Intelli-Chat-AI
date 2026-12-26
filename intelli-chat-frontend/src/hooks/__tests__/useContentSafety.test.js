import { describe, it, expect } from 'vitest';
import {
  getCategoryConfig,
  getCategoryColor,
  getCategoryBgColor,
  getCategoryLabel,
  getCategorySeverity,
  getAllCategories,
  isBlockedContent,
} from '../useContentSafety';

describe('useContentSafety', () => {
  describe('getCategoryConfig', () => {
    it('returns config for SAFE category', () => {
      const config = getCategoryConfig('SAFE');
      expect(config.label).toBe('Safe');
      expect(config.severity).toBe('info');
    });

    it('returns config for SEXUAL_EXPLICIT category', () => {
      const config = getCategoryConfig('SEXUAL_EXPLICIT');
      expect(config.label).toBe('Sexual Explicit');
      expect(config.severity).toBe('critical');
    });

    it('returns default config for unknown category', () => {
      const config = getCategoryConfig('UNKNOWN');
      expect(config.label).toBe('Other Harmful');
      expect(config.severity).toBe('medium');
    });
  });

  describe('getCategoryColor', () => {
    it('returns correct color for each category', () => {
      expect(getCategoryColor('SAFE')).toBe('var(--success)');
      expect(getCategoryColor('SEXUAL_EXPLICIT')).toBe('#ef4444');
      expect(getCategoryColor('CYBERATTACK_INSTRUCTIONS')).toBe('#f59e0b');
    });
  });

  describe('getCategoryBgColor', () => {
    it('returns correct background color', () => {
      expect(getCategoryBgColor('SAFE')).toBe('var(--success-bg)');
      expect(getCategoryBgColor('SEXUAL_EXPLICIT')).toBe('rgba(239, 68, 68, 0.1)');
    });
  });

  describe('getCategoryLabel', () => {
    it('returns human-readable labels', () => {
      expect(getCategoryLabel('SAFE')).toBe('Safe');
      expect(getCategoryLabel('SEXUAL_EXPLICIT')).toBe('Sexual Explicit');
      expect(getCategoryLabel('PROMPT_INJECTION')).toBe('Prompt Injection');
    });
  });

  describe('getCategorySeverity', () => {
    it('returns correct severity levels', () => {
      expect(getCategorySeverity('SAFE')).toBe('info');
      expect(getCategorySeverity('SEXUAL_EXPLICIT')).toBe('critical');
      expect(getCategorySeverity('CYBERATTACK_INSTRUCTIONS')).toBe('high');
      expect(getCategorySeverity('OTHER_HARMFUL')).toBe('medium');
    });
  });

  describe('getAllCategories', () => {
    it('returns all categories except SAFE', () => {
      const categories = getAllCategories();
      expect(categories).not.toContain('SAFE');
      expect(categories.length).toBe(13);
      expect(categories).toContain('SEXUAL_EXPLICIT');
      expect(categories).toContain('PROMPT_INJECTION');
    });
  });

  describe('isBlockedContent', () => {
    it('returns false for SAFE', () => {
      expect(isBlockedContent('SAFE')).toBe(false);
    });

    it('returns true for all other categories', () => {
      expect(isBlockedContent('SEXUAL_EXPLICIT')).toBe(true);
      expect(isBlockedContent('HATE_SPEECH')).toBe(true);
      expect(isBlockedContent('PROMPT_INJECTION')).toBe(true);
    });
  });
});