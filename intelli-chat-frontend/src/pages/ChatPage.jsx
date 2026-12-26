import { useRef, useEffect, useCallback, useState } from 'react';
import { useChat } from '../hooks/useChat';
import { useConversations } from '../hooks/useConversations';
import MessageList from '../components/chat/MessageList';
import MessageInput from '../components/chat/MessageInput';
import WelcomeScreen from '../components/chat/WelcomeScreen';
import ToastContainer from '../components/ui/Toast';
import ErrorBoundary from '../components/ui/ErrorBoundary';
import { useConversationContext } from '../context/ConversationContext';
import { useKeyboardShortcuts } from '../hooks/useKeyboardShortcuts';
import './ChatPage.css';

function ChatPage() {
  const messagesEndRef = useRef(null);
  const { selectedConversationId, setSelectedConversationId, handleNewConversation, setClearMessages } = useConversationContext();
  const { createConversation } = useConversations();
  const [isCreatingConversation, setIsCreatingConversation] = useState(false);

  const {
    messages,
    isLoading,
    isStreaming,
    sendMessage,
    streamMessage,
    clearMessages,
    stopStreaming,
    error,
  } = useChat(selectedConversationId);

  // Register clearMessages with the context using ref (stable reference)
  useEffect(() => {
    setClearMessages(clearMessages);
  }, [clearMessages, setClearMessages]);

  const { refetch: refetchConversations } = useConversations();

  const scrollToBottom = useCallback(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, []);

  useEffect(() => {
    scrollToBottom();
  }, [messages, scrollToBottom]);

  // Keyboard shortcuts
  useKeyboardShortcuts({
    'ctrl+n': () => {
      handleNewConversation();
    },
    'ctrl+k': () => {
      const searchInput = document.querySelector('.search-input');
      searchInput?.focus();
    },
    'ctrl+shift+n': () => {
      handleNewConversation();
    },
    'ctrl+enter': () => {
      // Send message shortcut handled by MessageInput
    },
  });

  const handleConversationSelect = useCallback((id) => {
    setSelectedConversationId(id);
    clearMessages();
  }, [setSelectedConversationId, clearMessages]);

  const ensureConversation = useCallback(async (messageText) => {
    if (selectedConversationId) {
      return selectedConversationId;
    }
    
    setIsCreatingConversation(true);
    try {
      // Create a new conversation with the first message as title (truncated)
      const title = messageText.slice(0, 50) + (messageText.length > 50 ? '...' : '');
      const response = await createConversation(title);
      const newConversationId = response.data?.data?.id;
      
      if (newConversationId) {
        setSelectedConversationId(newConversationId);
        return newConversationId;
      }
    } catch (err) {
      console.error('Failed to create conversation:', err);
    } finally {
      setIsCreatingConversation(false);
    }
    return null;
  }, [selectedConversationId, createConversation, setSelectedConversationId]);

  const handleSendMessage = useCallback(async (message) => {
    const messageText = typeof message === 'string' ? message : message?.message;
    if (!messageText) return;
    
    const conversationId = await ensureConversation(messageText);
    if (conversationId) {
      await sendMessage(messageText, conversationId);
      refetchConversations();
    }
  }, [sendMessage, refetchConversations, ensureConversation]);

  const handleStreamMessage = useCallback(async (message) => {
    const messageText = typeof message === 'string' ? message : message?.message;
    if (!messageText) return;
    
    const conversationId = await ensureConversation(messageText);
    if (conversationId) {
      streamMessage(messageText, conversationId);
      refetchConversations();
    }
  }, [streamMessage, refetchConversations, ensureConversation]);

  const handleFirstMessage = useCallback(async (message) => {
    await handleSendMessage(message);
  }, [handleSendMessage]);

  return (
    <div className="chat-page">
      <ToastContainer />
      <div className="chat-container">
        <div className="chat-main">
          {selectedConversationId === null && messages.length === 0 ? (
            <WelcomeScreen
              onFirstMessage={handleFirstMessage}
            />
          ) : (
            <>
              <ErrorBoundary fallback={(err, retry) => (
                <div className="error-fallback">
                  <p>Failed to load messages</p>
                  <button onClick={retry}>Retry</button>
                </div>
              )}>
                <div className="message-list-wrapper">
                  <MessageList
                    messages={messages}
                    isLoading={isLoading}
                    isStreaming={isStreaming}
                    error={error}
                    endRef={messagesEndRef}
                  />
                </div>
              </ErrorBoundary>
            </>
          )}
        </div>
        <div className="chat-input-container">
          <MessageInput
            onSend={handleSendMessage}
            onStream={handleStreamMessage}
            onStop={stopStreaming}
            disabled={isLoading || isCreatingConversation}
            isStreaming={isStreaming}
            isCreatingConversation={isCreatingConversation}
            conversationId={selectedConversationId}
          />
        </div>
      </div>
    </div>
  );
}

export default ChatPage;
