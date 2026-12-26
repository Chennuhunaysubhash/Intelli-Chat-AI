import { Outlet } from 'react-router-dom';
import Sidebar from './Sidebar';
import Header from './Header';
import { useState, useEffect } from 'react';
import { ConversationProvider, useConversationContext } from '../../context/ConversationContext';
import './Layout.css';

function LayoutContent() {
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const [mobileSidebarOpen, setMobileSidebarOpen] = useState(false);
  const { selectedConversationId, setSelectedConversationId, handleNewConversation } = useConversationContext();

  useEffect(() => {
    const handleResize = () => {
      if (window.innerWidth > 768 && mobileSidebarOpen) {
        setMobileSidebarOpen(false);
      }
    };
    window.addEventListener('resize', handleResize);
    return () => window.removeEventListener('resize', handleResize);
  }, [mobileSidebarOpen]);

  return (
    <div className="layout">
      <a href="#main-content" className="skip-link">
        Skip to main content
      </a>
      <Header onMenuClick={() => { console.log('Menu clicked, opening sidebar'); setMobileSidebarOpen(true); }} onHomeClick={handleNewConversation} />
      <div className="layout-body">
        <Sidebar
          isOpen={sidebarOpen}
          onClose={() => setSidebarOpen(prev => !prev)}
          mobileOpen={mobileSidebarOpen}
          onMobileClose={() => setMobileSidebarOpen(false)}
          selectedConversationId={selectedConversationId}
          onConversationSelect={setSelectedConversationId}
        />
        <main id="main-content" className={`layout-main ${sidebarOpen ? '' : 'sidebar-collapsed'}`} role="main">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

function Layout() {
  return (
    <ConversationProvider>
      <LayoutContent />
    </ConversationProvider>
  );
}

export default Layout;