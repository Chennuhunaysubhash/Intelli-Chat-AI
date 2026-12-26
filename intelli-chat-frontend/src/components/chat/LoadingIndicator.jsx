import { Bot } from 'lucide-react';
import './LoadingIndicator.css';

function LoadingIndicator() {
  return (
    <div className="message-bubble assistant loading">
      <div className="message-avatar">
        <Bot size={18} />
      </div>
      <div className="message-content">
        <div className="loading-dots">
          <span></span>
          <span></span>
          <span></span>
        </div>
      </div>
    </div>
  );
}

export default LoadingIndicator;