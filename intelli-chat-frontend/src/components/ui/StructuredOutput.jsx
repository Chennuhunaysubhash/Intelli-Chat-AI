import { Copy, Check, Braces, FileCode, ChevronDown, ChevronUp } from 'lucide-react';
import { useState, useCallback } from 'react';
import './StructuredOutput.css';

function StructuredOutput({ content, language = 'json', title, collapsible = true, defaultExpanded = false }) {
  const [expanded, setExpanded] = useState(defaultExpanded);
  const [copied, setCopied] = useState(false);

  const handleCopy = useCallback(async () => {
    await navigator.clipboard.writeText(content);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  }, [content]);

  const handleToggle = useCallback(() => {
    setExpanded(!expanded);
  }, [expanded]);

  const isJson = language === 'json';
  const Icon = isJson ? Braces : FileCode;

  const formattedContent = isJson ? formatJson(content) : content;

  return (
    <div className={`structured-output ${isJson ? 'json-output' : 'code-output'}`}>
      <div className="structured-header">
        <div className="structured-title">
          <Icon size={16} />
          <span>{title || (isJson ? 'JSON Output' : 'Code Output')}</span>
        </div>
        <div className="structured-actions">
          {collapsible && (
            <button
              className="collapse-btn"
              onClick={handleToggle}
              aria-label={expanded ? 'Collapse' : 'Expand'}
            >
              {expanded ? <ChevronUp size={14} /> : <ChevronDown size={14} />}
            </button>
          )}
          <button
            className="copy-btn"
            onClick={handleCopy}
            aria-label={copied ? 'Copied' : 'Copy to clipboard'}
          >
            {copied ? <Check size={14} /> : <Copy size={14} />}
          </button>
        </div>
      </div>

      {expanded || !collapsible ? (
        <div className="structured-content">
          <pre className="structured-pre"><code className={`language-${language}`}>{formattedContent}</code></pre>
        </div>
      ) : (
        <div className="structured-preview">
          <pre className="structured-pre"><code className={`language-${language}`}>{getPreview(formattedContent)}</code></pre>
          <span className="preview-more">Click to expand...</span>
        </div>
      )}
    </div>
  );
}

function formatJson(content) {
  try {
    const parsed = typeof content === 'string' ? JSON.parse(content) : content;
    return JSON.stringify(parsed, null, 2);
  } catch {
    return content;
  }
}

function getPreview(content) {
  const lines = content.split('\n');
  if (lines.length <= 5) return content;
  return lines.slice(0, 5).join('\n') + '\n...';
}

function ToolOutputRenderer({ toolCalls = [] }) {
  if (!toolCalls || toolCalls.length === 0) return null;

  return (
    <div className="tool-output-renderer" role="region" aria-label="Tool outputs">
      {toolCalls.map((call, index) => (
        call.result !== undefined && (
          <StructuredOutput
            key={`${call.id || index}`}
            content={call.result}
            language="json"
            title={`${call.name} result`}
            collapsible={true}
            defaultExpanded={index === 0}
          />
        )
      ))}
    </div>
  );
}

export { StructuredOutput, ToolOutputRenderer };