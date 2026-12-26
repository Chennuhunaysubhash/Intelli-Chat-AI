import { Menu, Bot, Sun, Moon, Home } from 'lucide-react';
import { useState, useEffect } from 'react';
import './Header.css';

function Header({ onMenuClick, onHomeClick }) {
  const [darkMode, setDarkMode] = useState(() => {
    const saved = localStorage.getItem('darkMode');
    return saved ? JSON.parse(saved) : window.matchMedia('(prefers-color-scheme: dark)').matches;
  });

  useEffect(() => {
    localStorage.setItem('darkMode', JSON.stringify(darkMode));
    document.documentElement.classList.toggle('dark', darkMode);
  }, [darkMode]);

  return (
    <header className="header" role="banner">
      <button className="header-menu-btn" onClick={onMenuClick} aria-label="Toggle sidebar" aria-expanded="false">
        <Menu size={20} />
      </button>
      <div className="header-brand">
        <div className="header-logo" aria-hidden="true">
          <Bot size={24} />
        </div>
        <h1 className="header-title">IntelliChat</h1>
      </div>
      <div className="header-actions">
        <button
          className="header-icon-btn header-home-btn"
          onClick={onHomeClick}
          aria-label="New conversation"
          title="New conversation"
        >
          <Home size={20} />
        </button>
        <button
          className="header-icon-btn"
          onClick={() => setDarkMode(!darkMode)}
          aria-label={darkMode ? 'Switch to light mode' : 'Switch to dark mode'}
          aria-pressed={darkMode}
        >
          {darkMode ? <Sun size={20} /> : <Moon size={20} />}
        </button>
      </div>
    </header>
  );
}

export default Header;