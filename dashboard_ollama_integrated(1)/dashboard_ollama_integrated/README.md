# Dashboard IoT con Chat IA Integrado

Este proyecto integra un dashboard de monitoreo IoT con sensores ESP32 y un chat flotante con inteligencia artificial usando Ollama.

## Características

- **Dashboard IoT**: Monitoreo en tiempo real de sensores de temperatura, humedad y calidad del aire
- **Autenticación**: Sistema de login con Supabase
- **Chat Flotante con IA**: Asistente conversacional integrado usando Ollama
- **Visualizaciones**: Gráficos interactivos con Recharts
- **Responsive**: Diseño adaptable a diferentes dispositivos

## Requisitos Previos

- Node.js 18+ o superior
- pnpm (gestor de paquetes)
- Servidor Ollama corriendo en `http://127.0.0.1:11434` (para el chat IA)
- Backend Node.js para el chat corriendo en `http://127.0.0.1:3001` (incluido en el proyecto ollama-chat-fullstack)
- Cuenta de Supabase configurada

## Instalación

1. Instalar las dependencias:

```bash
pnpm install
```

2. Configurar las variables de entorno de Supabase:

Editar el archivo `src/lib/supabase.js` con tus credenciales de Supabase:

```javascript
const supabaseUrl = 'TU_SUPABASE_URL';
const supabaseAnonKey = 'TU_SUPABASE_ANON_KEY';
```

3. Asegurarse de que el servidor backend de Ollama esté corriendo:

El chat flotante se comunica con un backend Node.js que debe estar corriendo en el puerto 3001. Este backend se encuentra en el proyecto `ollama-chat-fullstack`.

## Ejecución

### Modo Desarrollo

```bash
pnpm dev
```

El dashboard estará disponible en `http://localhost:5173`

### Modo Producción

```bash
pnpm build
pnpm preview
```

## Estructura del Proyecto

```
dashboard-iot-ollama/
├── src/
│   ├── components/
│   │   ├── ollama/              # Componentes del chat de Ollama
│   │   │   ├── ChatWindow.jsx
│   │   │   ├── Message.jsx
│   │   │   └── ui/
│   │   ├── FloatingChat.jsx     # Componente principal del chat flotante
│   │   ├── FloatingChat.css     # Estilos del chat
│   │   ├── AuthWrapper.jsx      # Wrapper de autenticación
│   │   ├── Dashboard.jsx
│   │   ├── SensorDashboard.jsx
│   │   └── ...
│   ├── lib/
│   │   ├── supabase.js          # Configuración de Supabase
│   │   └── utils.js             # Utilidades
│   ├── hooks/
│   │   └── use-mobile.js
│   ├── App.jsx
│   └── main.jsx
├── index.html
├── package.json
├── vite.config.js
└── tailwind.config.js
```

## Uso del Chat Flotante

El chat flotante aparece como un botón circular en la esquina inferior derecha del dashboard una vez que el usuario ha iniciado sesión. Al hacer clic en el botón, se abre una ventana de chat donde puedes interactuar con el asistente de IA.

**Nota importante**: Para que el chat funcione correctamente, debes tener:

1. El servidor Ollama corriendo localmente
2. El backend Node.js del chat corriendo en el puerto 3001

## Configuración del Backend del Chat

El backend del chat se encuentra en el proyecto `ollama-chat-fullstack`. Para iniciarlo:

```bash
cd ollama-chat-fullstack/backend
node server.js
```

El servidor escuchará en `http://127.0.0.1:3001/api/chat`

## Tecnologías Utilizadas

- **React 18**: Framework de interfaz de usuario
- **Vite**: Herramienta de construcción
- **Tailwind CSS**: Framework de estilos
- **Supabase**: Backend as a Service (autenticación y base de datos)
- **Recharts**: Librería de gráficos
- **Ollama**: Motor de IA local para el chat

## Funcionalidades del Dashboard

- Visualización en tiempo real de datos de sensores
- Historial de lecturas
- Sistema de alertas
- Generación de reportes
- Gestión de configuración
- Chat con IA integrado

## Solución de Problemas

### El chat no responde

- Verifica que el servidor Ollama esté corriendo
- Verifica que el backend del chat esté corriendo en el puerto 3001
- Revisa la consola del navegador para ver errores de conexión

### Errores de autenticación

- Verifica que las credenciales de Supabase estén correctamente configuradas
- Asegúrate de que la base de datos de Supabase esté configurada con las tablas necesarias

## Licencia

Este proyecto es de uso privado.

