import React, { useState } from 'react';
import Message from './Message';

const ChatWindow = () => {
  const [messages, setMessages] = useState([]);

  const [input, setInput] = useState('');

  const handleSendMessage = () => {
    if (input.trim()) {
      // Agregar mensaje del usuario
      setMessages([...messages, { id: messages.length + 1, text: input, sender: 'user' }]);
      sendToOllama(input);
      setInput('');
    }
  };

const sendToOllama = async (mensajeTexto) => {
  try {
    // Comunicación con el backend Node.js
    const response = await fetch('http://127.0.0.1:3001/api/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ message: mensajeTexto }),
    });

    if (!response.ok) {
      throw new Error(`Error del servidor backend: ${response.statusText}`);
    }

    const data = await response.json();
    const respuestaOllama = data.response;

    // Agregar respuesta del modelo al chat
    setMessages(prevMessages => [
      ...prevMessages,
      { id: prevMessages.length + 1, text: respuestaOllama, sender: 'other' },
    ]);
  } catch (error) {
    console.error('Error al comunicar con el backend:', error);
    setMessages(prevMessages => [
      ...prevMessages,
      {
        id: prevMessages.length + 1,
        text: '⚠️ Error: No se pudo conectar con el servidor backend.',
        sender: 'other',
      },
    ]);
  }
};


  return (
    <div className="chat-window">
      {/* Encabezado del chat */}
      <div className="chat-header">
        <span className="chat-title">Asistente IA</span>
        <div className="chat-actions">
          <span className="icon">📹</span>
          <span className="icon">📞</span>
          <span className="icon">⚙️</span>
          <span className="icon">❌</span>
        </div>
      </div>

      {/* Área de mensajes */}
      <div className="chat-messages">
        <div className="timestamp">Chat activo</div>
        {messages.map(msg => (
          <Message key={msg.id} message={msg} />
        ))}
      </div>

      {/* Área de entrada de texto */}
      <div className="chat-input-area">
        <div className="input-icons">
          <span className="icon">🖼️</span>
          <span className="icon">GIF</span>
          <span className="icon">😊</span>
          <span className="icon">💲</span>
          <span className="icon">🔗</span>
          <span className="icon">📷</span>
        </div>
        <input
          type="text"
          placeholder="Escribe un mensaje..."
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyPress={(e) => e.key === 'Enter' && handleSendMessage()}
        />
        <button onClick={handleSendMessage} className="send-button">Enviar</button>
      </div>
    </div>
  );
};

export default ChatWindow;
