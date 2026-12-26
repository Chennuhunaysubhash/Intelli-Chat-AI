import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { renderHook, act } from '@testing-library/react';
import { useKeyboardShortcuts } from '../useKeyboardShortcuts';

describe('useKeyboardShortcuts', () => {
  const originalAddEventListener = window.addEventListener;
  const originalRemoveEventListener = window.removeEventListener;

  beforeEach(() => {
    vi.spyOn(window, 'addEventListener');
    vi.spyOn(window, 'removeEventListener');
  });

  afterEach(() => {
    window.addEventListener = originalAddEventListener;
    window.removeEventListener = originalRemoveEventListener;
    vi.clearAllMocks();
  });

  it('registers keydown listener on mount', () => {
    const callbacks = { 'ctrl+n': vi.fn() };
    renderHook(() => useKeyboardShortcuts(callbacks));

    expect(window.addEventListener).toHaveBeenCalledWith('keydown', expect.any(Function));
  });

  it('removes listener on unmount', () => {
    const callbacks = { 'ctrl+n': vi.fn() };
    const { unmount } = renderHook(() => useKeyboardShortcuts(callbacks));

    unmount();

    expect(window.removeEventListener).toHaveBeenCalledWith('keydown', expect.any(Function));
  });

  it('calls callback when shortcut is pressed', () => {
    const callback = vi.fn();
    const callbacks = { 'ctrl+n': callback };
    renderHook(() => useKeyboardShortcuts(callbacks));

    const keydownHandler = window.addEventListener.mock.calls[0][1];
    const event = new KeyboardEvent('keydown', { key: 'n', ctrlKey: true });

    act(() => {
      keydownHandler(event);
    });

    expect(callback).toHaveBeenCalled();
  });

  it('does not call callback for wrong key', () => {
    const callback = vi.fn();
    const callbacks = { 'ctrl+n': callback };
    renderHook(() => useKeyboardShortcuts(callbacks));

    const keydownHandler = window.addEventListener.mock.calls[0][1];
    const event = new KeyboardEvent('keydown', { key: 'm', ctrlKey: true });

    act(() => {
      keydownHandler(event);
    });

    expect(callback).not.toHaveBeenCalled();
  });

  it('does not call callback when ctrl is not pressed', () => {
    const callback = vi.fn();
    const callbacks = { 'ctrl+n': callback };
    renderHook(() => useKeyboardShortcuts(callbacks));

    const keydownHandler = window.addEventListener.mock.calls[0][1];
    const event = new KeyboardEvent('keydown', { key: 'n' });

    act(() => {
      keydownHandler(event);
    });

    expect(callback).not.toHaveBeenCalled();
  });

  it('handles meta key (Mac) as ctrl equivalent', () => {
    const callback = vi.fn();
    const callbacks = { 'ctrl+n': callback };
    renderHook(() => useKeyboardShortcuts(callbacks));

    const keydownHandler = window.addEventListener.mock.calls[0][1];
    const event = new KeyboardEvent('keydown', { key: 'n', metaKey: true });

    act(() => {
      keydownHandler(event);
    });

    expect(callback).toHaveBeenCalled();
  });

  it('handles shift modifier', () => {
    const callback = vi.fn();
    const callbacks = { 'ctrl+shift+n': callback };
    renderHook(() => useKeyboardShortcuts(callbacks));

    const keydownHandler = window.addEventListener.mock.calls[0][1];
    const event = new KeyboardEvent('keydown', { key: 'n', ctrlKey: true, shiftKey: true });

    act(() => {
      keydownHandler(event);
    });

    expect(callback).toHaveBeenCalled();
  });

  it('does not trigger when shift is not pressed but required', () => {
    const callback = vi.fn();
    const callbacks = { 'ctrl+shift+n': callback };
    renderHook(() => useKeyboardShortcuts(callbacks));

    const keydownHandler = window.addEventListener.mock.calls[0][1];
    const event = new KeyboardEvent('keydown', { key: 'n', ctrlKey: true });

    act(() => {
      keydownHandler(event);
    });

    expect(callback).not.toHaveBeenCalled();
  });

  it('handles alt modifier', () => {
    const callback = vi.fn();
    const callbacks = { 'ctrl+alt+k': callback };
    renderHook(() => useKeyboardShortcuts(callbacks));

    const keydownHandler = window.addEventListener.mock.calls[0][1];
    const event = new KeyboardEvent('keydown', { key: 'k', ctrlKey: true, altKey: true });

    act(() => {
      keydownHandler(event);
    });

    expect(callback).toHaveBeenCalled();
  });

  it('prevents default behavior', () => {
    const callbacks = { 'ctrl+n': vi.fn() };
    renderHook(() => useKeyboardShortcuts(callbacks));

    const keydownHandler = window.addEventListener.mock.calls[0][1];
    const event = new KeyboardEvent('keydown', { key: 'n', ctrlKey: true, cancelable: true });

    act(() => {
      keydownHandler(event);
    });

    expect(event.defaultPrevented).toBe(true);
  });

  it('updates shortcuts when they change', () => {
    const callback1 = vi.fn();
    const callback2 = vi.fn();
    const { rerender } = renderHook(
      ({ shortcuts }) => useKeyboardShortcuts(shortcuts),
      { initialProps: { shortcuts: { 'ctrl+n': callback1 } } }
    );

    const keydownHandler = window.addEventListener.mock.calls[0][1];
    let event = new KeyboardEvent('keydown', { key: 'n', ctrlKey: true });

    act(() => {
      keydownHandler(event);
    });
    expect(callback1).toHaveBeenCalledTimes(1);

    // Update shortcuts
    rerender({ shortcuts: { 'ctrl+k': callback2 } });

    // The new handler should be the last one added
    const newKeydownHandler = window.addEventListener.mock.calls[window.addEventListener.mock.calls.length - 1][1];

    event = new KeyboardEvent('keydown', { key: 'k', ctrlKey: true });
    act(() => {
      newKeydownHandler(event);
    });
    expect(callback2).toHaveBeenCalled();
  });
});