import React from 'react';
import './Header.css';

const Header = ({ selectedModel, availableModels, onModelChange, onClearChat }) => {
  return (
    <header className="header">
      <div className="header-content">
        <div className="header-left">
          <h1>🤖 Rasanga Chat</h1>
          <div className="model-selector">
            <label htmlFor="model-select">Model:</label>
            <select
              id="model-select"
              value={selectedModel}
              onChange={(e) => onModelChange(e.target.value)}
              className="model-select"
            >
              {availableModels.length > 0 ? (
                availableModels.map(model => (
                  <option key={model} value={model}>
                    {model}
                  </option>
                ))
              ) : (
                <option value="llama2">llama2</option>
              )}
            </select>
          </div>
        </div>
        <div className="header-right">
          <button 
            onClick={onClearChat}
            className="clear-chat-btn"
            title="Clear chat history"
          >
            🗑️ Clear Chat
          </button>
        </div>
      </div>
    </header>
  );
};

export default Header; 