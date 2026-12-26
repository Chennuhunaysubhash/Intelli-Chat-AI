import { Send, Zap, Square } from 'lucide-react';
import { useState, useRef, useEffect, useId } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import './MessageInput.css';

const schema = z.object({
  message: z.string().min(1, 'Message cannot be empty').max(10000, 'Message too long'),
});

function MessageInput({ onSend, onStream, onStop, disabled, isStreaming, conversationId, isCreatingConversation }) {
  const [height, setHeight] = useState(48);
  const textareaRef = useRef(null);
  const errorId = useId();
  const helperId = useId();

  const {
    register,
    handleSubmit,
    watch,
    reset,
    formState: { errors },
  } = useForm({
    resolver: zodResolver(schema),
    defaultValues: { message: '' },
  });

  const message = watch('message');
  const charCount = message.length;
  const maxChars = 10000;

  useEffect(() => {
    if (textareaRef.current) {
      textareaRef.current.style.height = 'auto';
      const newHeight = Math.min(textareaRef.current.scrollHeight, 200);
      setHeight(newHeight);
      textareaRef.current.style.height = `${newHeight}px`;
    }
  }, [message]);

  const handleKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSubmit(onSubmit)();
    }
  };

  const onSubmit = (data) => {
    if (data.message.trim()) {
      onSend(data.message.trim());
      reset();
    }
  };

  const onStreamSubmit = (data) => {
    if (data.message.trim() && onStream) {
      onStream(data.message.trim());
      reset();
    }
  };

  return (
    <div className="message-input-form">
      <form onSubmit={handleSubmit(onSubmit)} className="input-form" noValidate>
        <div className="input-wrapper">
          <textarea
            ref={textareaRef}
            {...register('message')}
            id={`message-input-${conversationId || 'new'}`}
            placeholder={conversationId ? 'Continue conversation...' : 'Start a new conversation...'}
            rows={1}
            disabled={disabled}
            onKeyDown={handleKeyDown}
            style={{ height: `${height}px` }}
            className={errors.message ? 'error' : ''}
            aria-label="Message input"
            aria-describedby={`${errors.message ? errorId : ''} ${helperId}`.trim()}
            aria-invalid={!!errors.message}
            aria-multiline="true"
          />
          {errors.message && (
            <span id={errorId} className="input-error" role="alert">
              {errors.message.message}
            </span>
          )}
          <span id={helperId} className="sr-only">
            Press Enter to send, Shift+Enter for new line. Character limit: {maxChars}
            </span>
          <div className="button-group">
            {onStream && (
              <button
                type="button"
                className={`stream-btn ${isStreaming ? 'streaming' : ''}`}
                onClick={() => handleSubmit(onStreamSubmit)()}
                disabled={disabled || !message.trim() || isStreaming || isCreatingConversation}
                aria-label={isStreaming ? 'Streaming...' : 'Stream response - real-time token-by-token'}
                title={isStreaming ? 'Streaming in progress...' : 'Stream response - faster, real-time token-by-token'}
                aria-disabled={disabled || !message.trim() || isStreaming || isCreatingConversation}
              >
                <Zap size={18} />
              </button>
            )}
            {onStream && (
              <button
                type="button"
                className={`stop-btn ${isStreaming ? '' : 'hidden'}`}
                onClick={onStop}
                disabled={disabled || !isStreaming}
                aria-label="Stop streaming"
                title="Stop the current streaming response"
              >
                <Square size={18} />
              </button>
            )}
            <button
              type="submit"
              className="send-btn"
              disabled={disabled || !message.trim() || isStreaming || isCreatingConversation}
              aria-label="Send message"
              title="Send message - standard response"
              aria-disabled={disabled || !message.trim() || isStreaming || isCreatingConversation}
            >
              <Send size={18} />
            </button>
          </div>
        </div>
      </form>
      <div className="input-footer">
        <span className="char-count" data-warning={charCount > maxChars * 0.9} aria-live="polite">
          {charCount}/{maxChars}
        </span>
      </div>
    </div>
  );
}

export default MessageInput;