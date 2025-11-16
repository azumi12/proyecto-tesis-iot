
import React from 'react';

const Message = ({ message }) => {
  const messageClass = message.sender === 'user' ? 'user-message' : 'other-message';

  return (
    <div className={`message-bubble ${messageClass}`}>
      {message.text}
    </div>
  );
};

export default Message;

