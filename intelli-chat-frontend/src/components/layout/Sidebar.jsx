import { X, Plus, ChevronLeft, ChevronRight } from 'lucide-react';
import { useState } from 'react';
import { useConversations } from '../../hooks/useConversations';
import { useConversationContext } from '../../context/ConversationContext';
import ConversationList from '../conversations/ConversationList';
import NewConversationModal from '../conversations/NewConversationModal';
import './Sidebar.css';

function Sidebar({ isOpen, onClose, mobileOpen, onMobileClose, selectedConversationId, onConversationSelect }) {
  console.log('Sidebar render: mobileOpen=', mobileOpen);
  const [showNewChatModal, setShowNewChatModal] = useState(false);
  const {
    conversations,
    isLoading,
    searchQuery,
    createConversation,
    deleteConversation,
    pinConversation,
    unpinConversation,
    search,
    isPinning,
    currentPage,
    totalPages,
    totalElements,
    hasNextPage,
    hasPrevPage,
    goToPage,
    nextPage,
    prevPage,
  } = useConversations();
  const { setSelectedConversationId, clearMessages } = useConversationContext();

  const handleCreateConversation = async (title) => {
    const response = await createConversation(title);
    const newId = response.data?.data?.id;
    if (newId) {
      setSelectedConversationId(newId);
      clearMessages();
    }
    setShowNewChatModal(false);
    if (mobileOpen) {
      onMobileClose();
    }
  };

  const conversationListProps = {
    conversations,
    isLoading,
    searchQuery,
    onDelete: deleteConversation,
    onSelect: onConversationSelect,
    onSearch: search,
    onPin: pinConversation,
    onUnpin: unpinConversation,
    onClearSelection: () => {
      setSelectedConversationId(null);
      clearMessages();
    },
    selectedId: selectedConversationId,
    isPinning,
    currentPage,
    totalPages,
    totalElements,
    hasNextPage,
    hasPrevPage,
    goToPage,
    nextPage,
    prevPage,
  };

  if (mobileOpen) {
    console.log('Sidebar: rendering mobile view');
    return (
      <>
        <div className="sidebar-overlay" onClick={onMobileClose} />
        <aside className="sidebar sidebar-mobile-open" role="complementary" aria-label="Conversations">
          <div className="sidebar-header">
            <h2>Conversations</h2>
            <button className="sidebar-close-btn" onClick={(e) => { e.stopPropagation(); onMobileClose(); }} aria-label="Close sidebar">
              <X size={24} />
            </button>
          </div>
          <div className="sidebar-content">
            <ConversationList {...conversationListProps} />
          </div>
          <div className="sidebar-footer">
            <button className="new-chat-btn" onClick={() => setShowNewChatModal(true)}>
              <Plus size={16} /> New Chat
            </button>
          </div>
        </aside>
        {showNewChatModal && (
          <NewConversationModal
            onClose={() => setShowNewChatModal(false)}
            onCreate={handleCreateConversation}
          />
        )}
      </>
    );
  }

  return (
    <aside className={`sidebar ${isOpen ? 'sidebar-open' : 'sidebar-collapsed'}`} role="complementary" aria-label="Conversations">
      <div className="sidebar-header">
        {isOpen && <h2>Conversations</h2>}
        <button
          className="sidebar-toggle-btn"
          onClick={onClose}
          aria-label={isOpen ? 'Collapse sidebar' : 'Expand sidebar'}
          aria-expanded={isOpen}
        >
          {isOpen ? <ChevronLeft size={20} /> : <ChevronRight size={20} />}
        </button>
      </div>
      {isOpen && (
        <div className="sidebar-content">
          <ConversationList {...conversationListProps} />
        </div>
      )}
      <div className="sidebar-footer">
        <button
          className={`new-chat-btn ${isOpen ? '' : 'icon-only'}`}
          onClick={() => setShowNewChatModal(true)}
          aria-label="New conversation"
          title={isOpen ? undefined : 'New conversation'}
        >
          <Plus size={16} />
          {isOpen && <span>New Chat</span>}
        </button>
      </div>
      {showNewChatModal && (
        <NewConversationModal
          onClose={() => setShowNewChatModal(false)}
          onCreate={handleCreateConversation}
        />
      )}
    </aside>
  );
}

export default Sidebar;