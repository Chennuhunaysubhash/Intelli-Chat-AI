import { Routes, Route } from 'react-router-dom';
import { Suspense, lazy } from 'react';
import ErrorBoundary from './components/ui/ErrorBoundary';
import './App.css';

const Layout = lazy(() => import('./components/layout/Layout'));
const ChatPage = lazy(() => import('./pages/ChatPage'));

function LoadingFallback() {
  return (
    <div className="app-loading" role="status" aria-label="Loading application">
      <div className="loading-spinner" />
      <span>Loading IntelliChat...</span>
    </div>
  );
}

function App() {
  return (
    <ErrorBoundary fallback={(error, retry) => (
      <div className="app-error" role="alert">
        <h2>Something went wrong</h2>
        <p>Failed to load the application.</p>
        <button onClick={retry}>Try Again</button>
      </div>
    )}>
      <Suspense fallback={<LoadingFallback />}>
        <Routes>
          <Route path="/" element={<Layout />}>
            <Route index element={<ChatPage />} />
          </Route>
        </Routes>
      </Suspense>
    </ErrorBoundary>
  );
}

export default App;