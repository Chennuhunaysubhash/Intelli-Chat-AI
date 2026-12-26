import { createContext, useContext, useState, useCallback, useRef, useEffect } from 'react';

const ConversationContext = createContext(null);
const STORAGE_KEY = 'intellichat-selected-conversation';

export function ConversationProvider({ children }) {
  const [selectedConversationId, setSelectedConversationId] = useState(() => {
    try {
      const stored = localStorage.getItem(STORAGE_KEY);
      return stored ? stored : null;
    } catch {
      return null;
    }
  });

  const clearMessagesRef = useRef(() => {});

  useEffect(() => {
    try {
      if (selectedConversationId) {
        localStorage.setItem(STORAGE_KEY, selectedConversationId);
      } else {
        localStorage.removeItem(STORAGE_KEY);
      }
    } catch {
      // Ignore storage errors
    }
  }, [selectedConversationId]);

  const handleConversationSelect = useCallback((id) => {
    setSelectedConversationId(id);
  }, []);

  const handleNewConversation = useCallback(() => {
    setSelectedConversationId(null);
    clearMessagesRef.current();
  }, []);

  const setClearMessages = useCallback((fn) => {
    clearMessagesRef.current = fn;
  }, []);

  return (
    <ConversationContext.Provider value={{
      selectedConversationId,
      setSelectedConversationId: handleConversationSelect,
      handleNewConversation,
      setClearMessages,
      clearMessages: clearMessagesRef.current,
    }}>
      {children}
    </ConversationContext.Provider>
  );
}

export function useConversationContext() {
  const context = useContext(ConversationContext);
  if (!context) {
    throw new Error('useConversationContext must be used within a ConversationProvider');
  }
  return context;
}