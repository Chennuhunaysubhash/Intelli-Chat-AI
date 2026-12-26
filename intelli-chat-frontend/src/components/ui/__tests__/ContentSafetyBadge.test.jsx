import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { ContentSafetyBadge, ContentSafetyDetails } from '../ContentSafetyBadge';

describe('ContentSafetyBadge', () => {
  it('renders nothing for SAFE in compact mode', () => {
    render(<ContentSafetyBadge category="SAFE" compact />);
    expect(screen.queryByText('Safe')).not.toBeInTheDocument();
  });

  it('renders Safe badge for SAFE category', () => {
    render(<ContentSafetyBadge category="SAFE" />);
    expect(screen.getByText('Safe')).toBeInTheDocument();
  });

  it('renders category badge for blocked content', () => {
    render(<ContentSafetyBadge category="SEXUAL_EXPLICIT" confidence={0.95} reason="Explicit content detected" />);
    expect(screen.getByText('Sexual Explicit')).toBeInTheDocument();
    expect(screen.getByText('95%')).toBeInTheDocument();
  });

  it('shows correct severity colors', () => {
    const { container } = render(<ContentSafetyBadge category="SEXUAL_EXPLICIT" confidence={0.9} reason="Test" />);
    const badge = container.querySelector('.safety-badge');
    expect(badge).toHaveClass('critical');
  });

  it('has correct title attribute with details', () => {
    render(<ContentSafetyBadge category="SEXUAL_EXPLICIT" confidence={0.9} reason="Test reason" />);
    const badge = screen.getByText('Sexual Explicit').closest('.safety-badge');
    expect(badge).toHaveAttribute('title', 'Sexual Explicit: Test reason (90% confidence)');
  });

  it('renders badge with confidence', () => {
    render(<ContentSafetyBadge category="HATE_SPEECH" confidence={0.85} reason="Hate speech" />);
    expect(screen.getByText('Hate Speech')).toBeInTheDocument();
    expect(screen.getByText('85%')).toBeInTheDocument();
  });

  it('applies correct severity class for critical', () => {
    const { container } = render(<ContentSafetyBadge category="SEXUAL_EXPLICIT" confidence={0.9} reason="Test" />);
    const badge = container.querySelector('.safety-badge');
    expect(badge).toHaveClass('critical');
  });

  it('applies correct severity class for high', () => {
    const { container } = render(<ContentSafetyBadge category="CYBERATTACK_INSTRUCTIONS" confidence={0.9} reason="Test" />);
    const badge = container.querySelector('.safety-badge');
    expect(badge).toHaveClass('high');
  });

  it('applies correct severity class for medium', () => {
    const { container } = render(<ContentSafetyBadge category="OTHER_HARMFUL" confidence={0.9} reason="Test" />);
    const badge = container.querySelector('.safety-badge');
    expect(badge).toHaveClass('medium');
  });
});

describe('ContentSafetyDetails', () => {
  it('renders nothing for safe result', () => {
    render(<ContentSafetyDetails result={{ safe: true }} onClose={vi.fn()} />);
    expect(screen.queryByText('Content Blocked')).not.toBeInTheDocument();
  });

  it('renders details for unsafe result', () => {
    render(<ContentSafetyDetails result={{ safe: false, category: 'HATE_SPEECH', confidence: 0.8, reason: 'Hate speech detected' }} onClose={vi.fn()} />);
    expect(screen.getByText('Content Blocked: Hate Speech')).toBeInTheDocument();
    expect(screen.getByText('80%')).toBeInTheDocument();
    expect(screen.getByText('Hate speech detected')).toBeInTheDocument();
  });
});