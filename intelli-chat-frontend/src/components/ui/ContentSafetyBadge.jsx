import { Shield, AlertTriangle, Info } from 'lucide-react';
import { getCategoryConfig, getCategoryLabel } from '../../hooks/useContentSafety';
import './ContentSafetyBadge.css';

function ContentSafetyBadge({ category, confidence, reason, compact = false, onClick }) {
  if (!category || category === 'SAFE') {
    return compact ? null : (
      <span className="safety-badge safe" onClick={onClick}>
        <Shield size={compact ? 12 : 14} />
        <span>Safe</span>
      </span>
    );
  }

  const config = getCategoryConfig(category);
  const Icon = config.icon === 'Shield' ? Shield : AlertTriangle;

  const badgeContent = (
    <span
      className={`safety-badge ${config.severity}`}
      style={{
        '--badge-color': config.color,
        '--badge-bg': config.bgColor,
      }}
      onClick={onClick}
      title={`${getCategoryLabel(category)}: ${reason} (${Math.round(confidence * 100)}% confidence)`}
    >
      <Icon size={compact ? 12 : 14} style={{ color: 'var(--badge-color)' }} />
      <span>{getCategoryLabel(category)}</span>
      {!compact && (
        <span className="confidence">{Math.round(confidence * 100)}%</span>
      )}
    </span>
  );

  return badgeContent;
}

function ContentSafetyDetails({ result, onClose }) {
  if (!result || result.safe) return null;

  const config = getCategoryConfig(result.category);
  const Icon = config.icon === 'Shield' ? Shield : AlertTriangle;

  return (
    <div className="safety-details-overlay" onClick={onClose}>
      <div
        className="safety-details"
        onClick={(e) => e.stopPropagation()}
        role="dialog"
        aria-modal="true"
        aria-labelledby="safety-details-title"
      >
        <div
          className="safety-details-header"
          style={{ borderBottomColor: config.color }}
        >
          <h3 id="safety-details-title">
            <Icon size={20} style={{ color: config.color }} />
            Content Blocked: {getCategoryLabel(result.category)}
          </h3>
          <button className="close-btn" onClick={onClose} aria-label="Close">
            <Info size={20} />
          </button>
        </div>

        <div className="safety-details-content">
          <div className="detail-row">
            <span className="detail-label">Category</span>
            <span className="detail-value" style={{ color: config.color }}>
              {getCategoryLabel(result.category)}
            </span>
          </div>

          <div className="detail-row">
            <span className="detail-label">Confidence</span>
            <div className="confidence-bar">
              <div
                className="confidence-fill"
                style={{
                  width: `${Math.round(result.confidence * 100)}%`,
                  backgroundColor: config.color,
                }}
              />
              <span className="confidence-text">{Math.round(result.confidence * 100)}%</span>
            </div>
          </div>

          <div className="detail-row">
            <span className="detail-label">Reason</span>
            <span className="detail-value">{result.reason}</span>
          </div>

          {result.detectedPatterns && result.detectedPatterns.length > 0 && (
            <div className="detail-row">
              <span className="detail-label">Detected Patterns</span>
              <ul className="patterns-list">
                {result.detectedPatterns.map((pattern, i) => (
                  <li key={i}><code>{pattern}</code></li>
                ))}
              </ul>
            </div>
          )}

          {result.fallbackResponse && (
            <div className="detail-row fallback-section">
              <span className="detail-label">Fallback Response</span>
              <div className="fallback-response">
                {result.fallbackResponse}
              </div>
            </div>
          )}
        </div>

        <div className="safety-details-footer">
          <button className="dismiss-btn" onClick={onClose}>
            Dismiss
          </button>
        </div>
      </div>
    </div>
  );
}

export { ContentSafetyBadge, ContentSafetyDetails };