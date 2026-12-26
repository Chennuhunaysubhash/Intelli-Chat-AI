import { useCallback, useRef, useEffect, useState } from 'react';
import useToastStore from '../store/toastStore';

export function useEventSource(url, options = {}) {
  const {
    onMessage,
    onError,
    onOpen,
    retryInterval = 1000,
    maxRetries = 5,
    enabled = true,
  } = options;

  const eventSourceRef = useRef(null);
  const retryCountRef = useRef(0);
  const retryTimeoutRef = useRef(null);
  const [isConnected, setIsConnected] = useState(false);
  const [connectionError, setConnectionError] = useState(null);
  const mountedRef = useRef(true);

  const clearRetryTimeout = useCallback(() => {
    if (retryTimeoutRef.current) {
      clearTimeout(retryTimeoutRef.current);
      retryTimeoutRef.current = null;
    }
  }, []);

  const close = useCallback(() => {
    clearRetryTimeout();
    if (eventSourceRef.current) {
      eventSourceRef.current.close();
      eventSourceRef.current = null;
    }
    setIsConnected(false);
    retryCountRef.current = 0;
  }, [clearRetryTimeout]);

  const reconnect = useCallback(() => {
    if (!mountedRef.current || !enabled) return;
    
    if (retryCountRef.current >= maxRetries) {
      setConnectionError(new Error('Max retries reached'));
      useToastStore.getState().error('Stream connection lost. Please try again.');
      close();
      return;
    }

    const delay = retryInterval * Math.pow(2, retryCountRef.current);
    retryCountRef.current += 1;

    retryTimeoutRef.current = setTimeout(() => {
      if (mountedRef.current && enabled) {
        connect();
      }
    }, delay);
  }, [enabled, maxRetries, retryInterval, close]);

  const connect = useCallback(() => {
    if (!enabled || eventSourceRef.current) return;

    try {
      const es = new EventSource(url);
      eventSourceRef.current = es;

      es.onopen = () => {
        setIsConnected(true);
        setConnectionError(null);
        retryCountRef.current = 0;
        onOpen?.();
      };

      es.onmessage = (event) => {
        onMessage?.(event.data, event);
      };

      es.onerror = (err) => {
        setIsConnected(false);
        es.close();
        eventSourceRef.current = null;
        
        const error = new Error('EventSource connection failed');
        setConnectionError(error);
        onError?.(error);
        reconnect();
      };
    } catch (err) {
      setConnectionError(err);
      onError?.(err);
      reconnect();
    }
  }, [url, enabled, onOpen, onMessage, onError, reconnect]);

  useEffect(() => {
    mountedRef.current = true;
    if (enabled) {
      connect();
    }
    return () => {
      mountedRef.current = false;
      close();
    };
  }, [url, enabled, connect, close]);

  return {
    isConnected,
    connectionError,
    close,
    reconnect: connect,
  };
}

export function useStreamingMessage(conversationId, message, options = {}) {
  const {
    onChunk,
    onComplete,
    onError,
    enabled = true,
  } = options;

  const [fullContent, setFullContent] = useState('');
  const [isStreaming, setIsStreaming] = useState(false);
  const messageIdRef = useRef(null);
  const abortRef = useRef(null);

  const chatApi = require('../api/chat').chatApi;

  const url = conversationId
    ? `${chatApi.getClient().defaults.baseURL}/chat/conversation/${conversationId}/stream?message=${encodeURIComponent(message)}`
    : `${chatApi.getClient().defaults.baseURL}/chat/stream?message=${encodeURIComponent(message)}`;

  const handleMessage = useCallback((data) => {
    setFullContent((prev) => prev + data);
    onChunk?.(data);
  }, [onChunk]);

  const handleOpen = useCallback(() => {
    setIsStreaming(true);
    setFullContent('');
    messageIdRef.current = crypto.randomUUID();
  }, []);

  const handleError = useCallback((err) => {
    setIsStreaming(false);
    onError?.(err);
  }, [onError]);

  const { isConnected, close } = useEventSource(url, {
    onMessage: handleMessage,
    onOpen: handleOpen,
    onError: handleError,
    enabled: enabled && !!message.trim(),
  });

  const stop = useCallback(() => {
    close();
    setIsStreaming(false);
    if (fullContent) {
      onComplete?.(fullContent);
    }
  }, [close, fullContent, onComplete]);

  useEffect(() => {
    if (isConnected && !isStreaming) {
      setIsStreaming(true);
    }
  }, [isConnected, isStreaming]);

  return {
    content: fullContent,
    isStreaming,
    messageId: messageIdRef.current,
    stop,
    error: null,
  };
}