import { MessageSquare, Trash2, X, Search, Pin, PinOff, Loader2 } from 'lucide-react';
import { useState, useRef, useEffect } from 'react';
import './ConversationList.css';

function ConversationList({
  conversations,
  isLoading,
  searchQuery,
  onDelete,
  onSelect,
  onSearch,
  selectedId,
  onClearSelection,
  onPin,
  onUnpin,
  isPinning,
  currentPage,
  totalPages,
  totalElements,
  hasNextPage,
  hasPrevPage,
  goToPage,
  nextPage,
  prevPage,
}) {
  const [localSearch, setLocalSearch] = useState(searchQuery || '');
  const [deletingId, setDeletingId] = useState(null);
  const [pinningId, setPinningId] = useState(null);
  const searchInputRef = useRef(null);
  const listRef = useRef(null);

  useEffect(() => {
    setLocalSearch(searchQuery || '');
  }, [searchQuery]);

  const handleSearchChange = (e) => {
    const value = e.target.value;
    setLocalSearch(value);
    onSearch(value);
  };

  const handleSearchKeyDown = (e) => {
    if (e.key === 'Escape') {
      setLocalSearch('');
      onSearch('');
      searchInputRef.current?.blur();
    }
  };

  const handleDelete = async (id, e) => {
    e.stopPropagation();
    setDeletingId(id);
    try {
      await onDelete(id);
      if (onClearSelection && id === selectedId) {
        onClearSelection();
      }
    } finally {
      setDeletingId(null);
    }
  };

  const handlePin = async (id, e) => {
    e.stopPropagation();
    setPinningId(id);
    try {
      await onPin(id);
    } finally {
      setPinningId(null);
    }
  };

  const handleUnpin = async (id, e) => {
    e.stopPropagation();
    setPinningId(id);
    try {
      await onUnpin(id);
    } finally {
      setPinningId(null);
    }
  };

  if (isLoading && conversations.length === 0) {
    return <div className="conversation-list-loading">Loading conversations...</div>;
  }

  if (!isLoading && conversations.length === 0 && !searchQuery) {
    return (
      <div className="conversation-list-empty">
        <MessageSquare size={32} />
        <p>No conversations yet</p>
        <span>Start a new chat to begin</span>
      </div>
    );
  }

  if (!isLoading && conversations.length === 0 && searchQuery) {
    return (
      <div className="conversation-list-empty">
        <Search size={32} />
        <p>No conversations found</p>
        <span>Try a different search term</span>
      </div>
    );
  }

  return (
    <div className="conversation-list-container">
      <div className="conversation-search">
        <Search size={18} className="search-icon" />
        <input
          ref={searchInputRef}
          type="text"
          placeholder="Search conversations... (Ctrl+K)"
          value={localSearch}
          onChange={handleSearchChange}
          onKeyDown={handleSearchKeyDown}
          className="search-input"
          aria-label="Search conversations"
        />
        {localSearch && (
          <button
            className="search-clear"
            onClick={() => { setLocalSearch(''); onSearch(''); }}
            aria-label="Clear search"
          >
            <X size={16} />
          </button>
        )}
      </div>

      <div className="conversation-list-wrapper" ref={listRef}>
        <ul className="conversation-list" role="listbox" aria-label="Conversations">
          {conversations.map((conv, index) => (
            <li
              key={conv.id}
              className={`conversation-item ${selectedId === conv.id ? 'selected' : ''} ${conv.pinned ? 'pinned' : ''}`}
              role="option"
              aria-selected={selectedId === conv.id}
              aria-setsize={conversations.length}
              aria-posinset={index + 1}
              tabIndex={selectedId === conv.id ? 0 : -1}
            >
              <div className="conversation-row">
                <button
                  className="conversation-btn"
                  onClick={() => onSelect(conv.id)}
                  aria-label={conv.title}
                >
                  {conv.pinned && <Pin size={16} className="pin-icon" />}
                  <MessageSquare size={18} />
                  <span className="conversation-title" title={conv.title}>{conv.title}</span>
                </button>

                <div className="conversation-actions">
                  {conv.pinned ? (
                    <button
                      className="action-btn pin-btn unpinned"
                      onClick={(e) => handleUnpin(conv.id, e)}
                      disabled={isPinning || pinningId === conv.id}
                      aria-label="Unpin conversation"
                    >
                      {pinningId === conv.id ? <Loader2 size={14} className="spin" /> : <PinOff size={14} />}
                    </button>
                  ) : (
                    <button
                      className="action-btn pin-btn"
                      onClick={(e) => handlePin(conv.id, e)}
                      disabled={isPinning || pinningId === conv.id}
                      aria-label="Pin conversation"
                    >
                      {pinningId === conv.id ? <Loader2 size={14} className="spin" /> : <Pin size={14} />}
                    </button>
                  )}
                  <button
                    className="action-btn delete-btn"
                    onClick={(e) => handleDelete(conv.id, e)}
                    disabled={deletingId === conv.id}
                    aria-label="Delete conversation"
                  >
                    {deletingId === conv.id ? <span className="spinner" /> : <Trash2 size={14} />}
                  </button>
                </div>
              </div>
            </li>
          ))}
        </ul>
      </div>

      {totalPages > 1 && (
        <div className="conversation-pagination">
          <div className="pagination-info">
            Page {currentPage + 1} of {totalPages} ({totalElements} total)
          </div>
          <div className="pagination-controls">
            <button
              className="pagination-btn"
              onClick={prevPage}
              disabled={!hasPrevPage || isLoading}
              aria-label="Previous page"
            >
              Previous
            </button>
            <button
              className="pagination-btn"
              onClick={nextPage}
              disabled={!hasNextPage || isLoading}
              aria-label="Next page"
            >
              Next
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

export default ConversationList;