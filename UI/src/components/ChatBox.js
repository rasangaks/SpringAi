import React from 'react';
import './ChatBox.css';

const ChatBox = ({ messages, isLoading, messagesEndRef }) => {
  return (
    <div className="chat-box">
      <div className="messages-container">
        {messages.length === 0 && !isLoading && (
          <div className="welcome-message">
            <h2>Welcome to Rasanga Chat! 🤖</h2>
            <p>Start a conversation with his loardhip Rasanga</p>
            <div className="welcome-tips">
              <h3>Getting Started:</h3>
              <ul>
                {/* <li>Ensure Ollama is installed and running locally</li>
                <li>Pull a model using: <code>ollama pull llama2</code></li>
                <li>Select your preferred model from the dropdown above</li> */}
                <li>Start chatting!, ask anything from his loardhip Rasanga</li>
              </ul>
            </div>
          </div>
        )}
        
        {messages.map((message) => (
          <div
            key={message.id}
            className={`message ${message.sender} ${message.isError ? 'error' : ''}`}
          >
            <div className="message-content">
              <div className="message-text">
                {message.text}
              </div>
              <div className="message-timestamp">
                {message.timestamp}
              </div>
            </div>
          </div>
        ))}
        
        {isLoading && (
          <div className="message bot">
            <div className="message-content">
              <div className="message-text">
                <div className="typing-indicator">
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
              </div>
            </div>
          </div>
        )}
        
        <div ref={messagesEndRef} />
      </div>
    </div>
  );
};

export default ChatBox; 