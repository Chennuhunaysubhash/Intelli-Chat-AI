import { Loader2, Check, X, ChevronDown, ChevronUp, Terminal, Braces, Database, Globe, Zap } from 'lucide-react';
import { useState } from 'react';
import './ToolCallingIndicator.css';

const TOOL_ICONS = {
  get_current_time: Globe,
  convert_timezone: Globe,
  get_timezone_offset: Globe,
  calculate: Braces,
  calculate_percentage: Braces,
  calculate_compound_interest: Braces,
  default: Zap,
};

function ToolCallingIndicator({ toolCalls = [], onToggle }) {
  if (!toolCalls || toolCalls.length === 0) return null;

  return (
    <div className="tool-calling-indicator" role="region" aria-label="Tool executions">
      {toolCalls.map((call, index) => (
        <ToolCallItem key={`${call.id || index}`} call={call} index={index} />
      ))}
    </div>
  );
}

function ToolCallItem({ call, index }) {
  const [expanded, setExpanded] = useState(false);
  const Icon = TOOL_ICONS[call.name] || TOOL_ICONS.default;

  const statusColors = {
    pending: 'var(--warning)',
    running: 'var(--accent)',
    completed: 'var(--success)',
    failed: 'var(--error)',
  };

  const statusBgColors = {
    pending: 'var(--warning-bg)',
    running: 'var(--accent-bg)',
    completed: 'var(--success-bg)',
    failed: 'var(--error-bg)',
  };

  const status = call.status || (call.result ? 'completed' : 'running');
  const color = statusColors[status];
  const bgColor = statusBgColors[status];

  return (
    <div className="tool-call-item">
      <div className="tool-call-header" onClick={() => setExpanded(!expanded)}>
        <div className="tool-call-icon" style={{ backgroundColor: bgColor, color: color }}>
          <Icon size={16} />
        </div>
        <div className="tool-call-info">
          <span className="tool-call-name">{call.name}</span>
          <span
            className={`tool-call-status ${status}`}
            style={{ color, backgroundColor: bgColor }}
          >
            {status === 'running' && <Loader2 size={10} className="spin" />}
            {status === 'completed' && <Check size={10} />}
            {status === 'failed' && <X size={10} />}
            {status === 'pending' && <Loader2 size={10} className="spin" />}
            {status.charAt(0).toUpperCase() + status.slice(1)}
          </span>
        </div>
        <button
          className="tool-call-toggle"
          onClick={(e) => { e.stopPropagation(); setExpanded(!expanded); }}
          aria-label={expanded ? 'Collapse' : 'Expand'}
        >
          {expanded ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
        </button>
      </div>

      {expanded && (
        <div className="tool-call-details">
          {call.arguments && (
            <div className="tool-call-section">
              <span className="tool-call-label">Arguments</span>
              <pre className="tool-call-json">{JSON.stringify(call.arguments, null, 2)}</pre>
            </div>
          )}
          {call.result !== undefined && (
            <div className="tool-call-section">
              <span className="tool-call-label">Result</span>
              <pre className="tool-call-json">{formatResult(call.result)}</pre>
            </div>
          )}
          {call.error && (
            <div className="tool-call-section error">
              <span className="tool-call-label">Error</span>
              <pre className="tool-call-error">{call.error}</pre>
            </div>
          )}
          {call.duration !== undefined && (
            <div className="tool-call-meta">
              <span>Duration: {call.duration}ms</span>
            </div>
          )}
        </div>
      )}
    </div>
  );
}

function formatResult(result) {
  if (result === null || result === undefined) return 'null';
  if (typeof result === 'string') return result;
  try {
    return JSON.stringify(result, null, 2);
  } catch {
    return String(result);
  }
}

function ToolResultDisplay({ result, toolName }) {
  if (!result) return null;

  const Icon = TOOL_ICONS[toolName] || TOOL_ICONS.default;

  return (
    <div className="tool-result-display">
      <div className="tool-result-header">
        <div className="tool-result-icon">
          <Icon size={16} />
        </div>
        <span className="tool-result-name">{toolName}</span>
        <span className="tool-result-badge">Result</span>
      </div>
      <div className="tool-result-content">
        <pre>{formatResult(result)}</pre>
      </div>
    </div>
  );
}

export { ToolCallingIndicator, ToolResultDisplay };