import { X, CheckCircle, AlertCircle, Info, AlertTriangle } from 'lucide-react';
import useToastStore from '../../store/toastStore';
import './Toast.css';

function Toast({ toast, onClose }) {
  const icons = {
    success: <CheckCircle size={20} />,
    error: <AlertCircle size={20} />,
    warning: <AlertTriangle size={20} />,
    info: <Info size={20} />,
  };

  const colors = {
    success: 'var(--success)',
    error: 'var(--error)',
    warning: 'var(--warning)',
    info: 'var(--accent)',
  };

  return (
    <div className={`toast ${toast.type}`} style={{ '--toast-color': colors[toast.type] }}>
      <div className="toast-icon">{icons[toast.type]}</div>
      <div className="toast-message">{toast.message}</div>
      <button className="toast-close" onClick={() => onClose(toast.id)} aria-label="Dismiss">
        <X size={16} />
      </button>
    </div>
  );
}

function ToastContainer() {
  const { toasts, removeToast } = useToastStore();

  if (toasts.length === 0) return null;

  return (
    <div className="toast-container" role="region" aria-label="Notifications">
      {toasts.map((toast) => (
        <Toast key={toast.id} toast={toast} onClose={removeToast} />
      ))}
    </div>
  );
}

export default ToastContainer;