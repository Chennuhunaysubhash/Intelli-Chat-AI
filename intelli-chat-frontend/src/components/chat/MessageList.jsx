import { useRef, useEffect, useState } from 'react';
import { ChevronDown } from 'lucide-react';
import MessageBubble from './MessageBubble';
import LoadingIndicator from './LoadingIndicator';
import './MessageList.css';

function MessageList({ messages, isLoading, isStreaming, error, endRef }) {
  const [showScrollButton, setShowScrollButton] = useState(false);
  const [isAtBottom, setIsAtBottom] = useState(true);
  const listRef = useRef(null);

  const scrollToBottom = () => {
    listRef.current?.scrollTo({ top: listRef.current.scrollHeight, behavior: 'smooth' });
    setIsAtBottom(true);
    setShowScrollButton(false);
  };

  const handleScroll = () => {
    const el = listRef.current;
    if (!el) return;
    const { scrollTop, scrollHeight, clientHeight } = el;
    const atBottom = scrollHeight - scrollTop - clientHeight < 50;
    setIsAtBottom(atBottom);
    setShowScrollButton(!atBottom && messages.length > 0);
  };

  useEffect(() => {
    const el = listRef.current;
    if (el) {
      handleScroll();
    }
  }, [messages, isLoading]);

  if (messages.length === 0 && !isLoading) {
    return null;
  }

  const errorMessage = typeof error === 'string' ? error : error?.message || 'An error occurred';

  return (
    <div className="message-list" ref={listRef} onScroll={handleScroll}>
      {messages.map((message) => (
        <MessageBubble key={message.id} message={message} />
      ))}
      {isLoading && <LoadingIndicator />}
      {isStreaming && (
        <div className="streaming-indicator" aria-live="polite">
          <span className="streaming-dots">
            <span>●</span><span>●</span><span>●</span>
          </span>
          <span className="streaming-text">AI is responding...</span>
        </div>
      )}
      {error && <div className="error-message">{errorMessage}</div>}
      <div ref={endRef} />
      {!isAtBottom && showScrollButton && (
        <button
          className="scroll-to-bottom-btn"
          onClick={scrollToBottom}
          aria-label="Scroll to bottom"
        >
          <ChevronDown size={20} />
        </button>
      )}
    </div>
  );
}

export default MessageList;