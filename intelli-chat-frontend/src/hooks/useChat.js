import { useState, useCallback, useRef, useEffect } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { chatApi } from '../api/chat';
import { conversationApi } from '../api/conversations';
import useToastStore from '../store/toastStore';

export function useChat(conversationId) {
  const [messages, setMessages] = useState([]);
  const [isStreaming, setIsStreaming] = useState(false);
  const [streamContent, setStreamContent] = useState('');
  const [streamMessageId, setStreamMessageId] = useState(null);
  const eventSourceRef = useRef(null);
  const queryClient = useQueryClient();

  // Fetch existing messages when conversationId changes
  const { data: existingMessages, isLoading: isLoadingMessages } = useQuery({
    queryKey: ['conversation-messages', conversationId],
    queryFn: () => conversationApi.getMessages(conversationId),
    select: (response) => response.data?.data || [],
    enabled: !!conversationId,
  });

  useEffect(() => {
    if (existingMessages) {
      setMessages(existingMessages);
    }
  }, [existingMessages]);

  // Cleanup on unmount
  useEffect(() => {
    return () => {
      if (eventSourceRef.current) {
        eventSourceRef.current.close();
      }
    };
  }, []);

  const addMessage = useCallback((role, content, extras = {}) => {
    const safeContent = typeof content === 'string' ? content : 
      (content?.message ? String(content.message) : JSON.stringify(content));
    const newMessage = {
      id: crypto.randomUUID(),
      role,
      content: safeContent,
      createdAt: new Date().toISOString(),
      ...extras,
    };
    setMessages((prev) => [...prev, newMessage]);
    return newMessage;
  }, []);

  // Typing effect for non-streaming responses - show full content instantly
  const typeMessage = useCallback((messageId, fullContent, onComplete) => {
    setMessages((prev) =>
      prev.map((msg) =>
        msg.id === messageId ? { ...msg, content: fullContent } : msg
      )
    );
    if (onComplete) onComplete();
  }, []);

  const sendMutation = useMutation({
    mutationFn: async ({ message, convId }) => {
      let response;
      if (!convId) {
        response = await chatApi.send(message);
      } else {
        response = await chatApi.sendWithConversation(convId, message);
      }
      const apiResponse = response.data;
      if (!apiResponse.success) {
        throw new Error(apiResponse.error?.message || 'Failed to get response');
      }
      return apiResponse.data;
    },
    onMutate: async ({ message }) => {
      await queryClient.cancelQueries({ queryKey: ['conversations'] });
      const previousMessages = [...messages];
      addMessage('USER', message);
      return { previousMessages };
    },
    onSuccess: (data) => {
      const extras = {};
      if (data.safetyResult) extras.safetyResult = data.safetyResult;
      if (data.toolCalls) extras.toolCalls = data.toolCalls;
      if (data.structuredOutput !== undefined) extras.structuredOutput = data.structuredOutput;

      const assistantMsg = addMessage('ASSISTANT', '', extras);
      typeMessage(assistantMsg.id, data.response, () => {
        queryClient.invalidateQueries({ queryKey: ['conversations'] });
      });
    },
    onError: (err, _, context) => {
      const errorMsg = typeof err.message === 'string' ? err.message :
        (err.message?.message ? String(err.message.message) : JSON.stringify(err.message || 'Failed to send message'));
      useToastStore.getState().error(errorMsg);
      if (context?.previousMessages) {
        setMessages(context.previousMessages);
      } else {
        setMessages((prev) => prev.slice(0, -1));
      }
    },
    onSettled: () => {
      queryClient.invalidateQueries({ queryKey: ['conversations'] });
    },
  });

  const sendMessage = useCallback(async (message, convId = conversationId) => {
    sendMutation.mutate({ message, convId });
  }, [conversationId, sendMutation]);

  // Streaming
  const streamMessage = useCallback((message, convId = conversationId) => {
    if (!message.trim()) return;
    
    if (eventSourceRef.current) {
      eventSourceRef.current.close();
    }
    
    addMessage('USER', message);
    
    let url;
    if (!convId) {
      url = chatApi.stream(message);
    } else {
      url = chatApi.streamWithConversation(convId, message);
    }

    setIsStreaming(true);
    const assistantMsgId = crypto.randomUUID();
    setStreamMessageId(assistantMsgId);
    setStreamContent('');
    setMessages((prev) => [...prev, { id: assistantMsgId, role: 'ASSISTANT', content: '', createdAt: new Date().toISOString() }]);

    const eventSource = new EventSource(url);
    eventSourceRef.current = eventSource;

    // Timeout to detect stalled stream (no chunks for 90s)
    const stallTimeoutRef = { current: null };
    const STALL_TIMEOUT_MS = 90000;
    
    const resetStallTimeout = () => {
      if (stallTimeoutRef.current) {
        clearTimeout(stallTimeoutRef.current);
      }
      stallTimeoutRef.current = setTimeout(() => {
        console.warn('Stream stalled - no data received for 90s');
        eventSource.close();
        eventSourceRef.current = null;
        setIsStreaming(false);
        useToastStore.getState().error('Stream timed out - no response from AI. Please try again.');
        setMessages((prev) => prev.map((msg) =>
          msg.id === assistantMsgId ? { ...msg, content: 'Stream timed out. Please try again.' } : msg
        ));
      }, STALL_TIMEOUT_MS);
    };

    let receivedAnyData = false;
    let streamCompleted = false;

    const handleChunk = (event) => {
      resetStallTimeout();
      const data = event.data;
      receivedAnyData = true;

      // Check for done signal from backend
      if (data === '[DONE]' || data === '{"done":true}' || data === 'DONE') {
        streamCompleted = true;
        eventSource.close();
        eventSourceRef.current = null;
        setIsStreaming(false);
        queryClient.invalidateQueries({ queryKey: ['conversations'] });
        return;
      }

      // Treat ALL chunks as plain text - backend sends plain text, not JSON
      setStreamContent((prevStreamContent) => {
        const newContent = prevStreamContent + data;
        setMessages((prevMessages) =>
          prevMessages.map((msg) =>
            msg.id === assistantMsgId ? { ...msg, content: newContent } : msg
          )
        );
        return newContent;
      });
    };

    // Listen for custom 'chunk' event (backend sends .event("chunk"))
    eventSource.addEventListener('chunk', handleChunk);
    
    // Also listen for default message events (fallback)
    eventSource.onmessage = handleChunk;

    // Listen for 'done' event (backend sends .event("done") with [DONE] data)
    eventSource.addEventListener('done', (event) => {
      console.log('Received done event:', event.data);
      if (stallTimeoutRef.current) clearTimeout(stallTimeoutRef.current);
      streamCompleted = true;
      eventSource.close();
      eventSourceRef.current = null;
      setIsStreaming(false);
      queryClient.invalidateQueries({ queryKey: ['conversations'] });
    });

    eventSource.onerror = (err) => {
      if (stallTimeoutRef.current) clearTimeout(stallTimeoutRef.current);

      // If stream already completed (received [DONE]), ignore subsequent error event
      if (streamCompleted) {
        console.log('Stream already completed, ignoring error event');
        return;
      }

      // Check if stream completed normally (readyState === CLOSED means server closed connection)
      if (eventSource.readyState === EventSource.CLOSED) {
        if (!receivedAnyData) {
          // No data received - genuine connection failure
          console.error('Stream connection failed - no data received');
          useToastStore.getState().error('Stream connection failed');
          setMessages((prev) => prev.slice(0, -1));
        } else {
          // Normal completion - server sent data then closed connection
          console.log('Stream completed normally');
          queryClient.invalidateQueries({ queryKey: ['conversations'] });
        }
      } else {
        // Real error (network issue, etc.)
        console.error('Stream error:', err);
        useToastStore.getState().error('Stream error: ' + err.message);
        setMessages((prev) => prev.slice(0, -1));
      }

      eventSource.close();
      eventSourceRef.current = null;
      setIsStreaming(false);
    };
  }, [conversationId, addMessage, queryClient]);

  // Stop streaming
  const stopStreaming = useCallback(async () => {
    if (eventSourceRef.current) {
      eventSourceRef.current.close();
      eventSourceRef.current = null;
    }
    
    // Notify backend to cancel LLM generation
    if (conversationId) {
      try {
        await chatApi.stopStream(conversationId);
      } catch (err) {
        console.warn('Failed to notify backend of stop:', err);
      }
    }
    
    if (streamMessageId) {
      setMessages((prev) => prev.filter((msg) => msg.id !== streamMessageId));
    }
    setIsStreaming(false);
    setStreamContent('');
    setStreamMessageId(null);
  }, [conversationId, streamMessageId]);

  const clearMessages = useCallback(() => {
    setMessages([]);
    setStreamContent('');
    setStreamMessageId(null);
    if (eventSourceRef.current) {
      eventSourceRef.current.close();
      eventSourceRef.current = null;
    }
    setIsStreaming(false);
  }, []);

  return {
    messages,
    isLoading: sendMutation.isPending || isLoadingMessages,
    isStreaming,
    error: sendMutation.error?.message || null,
    sendMessage,
    streamMessage,
    clearMessages,
    stopStreaming,
    isPending: sendMutation.isPending,
    streamContent,
  };
}
