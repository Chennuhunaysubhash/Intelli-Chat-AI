import { Bot, User, Copy, Check } from 'lucide-react';
import { useState } from 'react';
import { formatDistanceToNow } from 'date-fns';
import ReactMarkdown from 'react-markdown';
import rehypeHighlight from 'rehype-highlight';
import remarkGfm from 'remark-gfm';
import { ContentSafetyBadge, ContentSafetyDetails } from '../ui/ContentSafetyBadge';
import { ToolCallingIndicator } from '../ui/ToolCallingIndicator';
import { StructuredOutput } from '../ui/StructuredOutput';
import './MessageBubble.css';

function MessageBubble({ message }) {
  const [copied, setCopied] = useState(false);
  const [showSafetyDetails, setShowSafetyDetails] = useState(false);
  const isUser = message.role === 'USER';
  const isAssistant = message.role === 'ASSISTANT';

  const handleCopy = async () => {
    await navigator.clipboard.writeText(message.content);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  const hasSafetyIssue = message.safetyResult && !message.safetyResult.safe;
  const hasToolCalls = message.toolCalls && message.toolCalls.length > 0;
  const hasStructuredOutput = message.structuredOutput != null;

  const renderMarkdown = isAssistant ? (
    <ReactMarkdown
      rehypePlugins={[rehypeHighlight]}
      remarkPlugins={[remarkGfm]}
      components={{
        p: ({ children, ...props }) => (
          <div {...props} className="markdown-paragraph">{children}</div>
        ),
        code: ({ node, children, ...props }) => {
          const className = node.properties?.className?.[0] || '';
          const language = className.replace('language-', '');
          return (
            <pre {...props}>
              <code className={className}>{children}</code>
            </pre>
          );
        },
      }}
    >
      {message.content}
    </ReactMarkdown>
  ) : (
    <span className="message-text-plain">{message.content}</span>
  );

  return (
    <div className={`message-bubble ${isUser ? 'user' : 'assistant'} ${hasSafetyIssue ? 'blocked' : ''}`}>
      <div className="message-avatar">
        {isUser ? <User size={18} /> : <Bot size={18} />}
      </div>
      <div className="message-content">
        <div className="message-header">
          <div className="message-header-left">
            <span className="message-role">{isUser ? 'You' : 'Assistant'}</span>
            {hasSafetyIssue && (
              <ContentSafetyBadge
                category={message.safetyResult.category}
                confidence={message.safetyResult.confidence}
                reason={message.safetyResult.reason}
                onClick={() => setShowSafetyDetails(true)}
              />
            )}
          </div>
          <span className="message-time">
            {formatDistanceToNow(new Date(message.createdAt), { addSuffix: true })}
          </span>
        </div>

        <div className="message-text">
          {renderMarkdown}
        </div>

        {hasToolCalls && (
          <div className="message-tool-calls">
            <ToolCallingIndicator toolCalls={message.toolCalls} />
          </div>
        )}

        {hasStructuredOutput && (
          <div className="message-structured-output">
            <StructuredOutput
              content={message.structuredOutput}
              language="json"
              title="Structured Output"
            />
          </div>
        )}

        {isAssistant && (
          <div className="message-actions">
            <button className="action-btn" onClick={handleCopy} aria-label={copied ? 'Copied' : 'Copy'}>
              {copied ? <Check size={14} /> : <Copy size={14} />}
            </button>
          </div>
        )}

        {showSafetyDetails && hasSafetyIssue && (
          <ContentSafetyDetails
            result={message.safetyResult}
            onClose={() => setShowSafetyDetails(false)}
          />
        )}
      </div>
    </div>
  );
}

export default MessageBubble;