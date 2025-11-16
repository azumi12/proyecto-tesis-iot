# Configuración de Supabase para Android Dashboard

## Credenciales Configuradas

La aplicación ya está configurada con las siguientes credenciales de Supabase:

- **URL del proyecto**: `https://imnbzmjzneppdhtahjvi.supabase.co`
- **Clave anónima**: Configurada en `SupabaseConfig.java`

## Estructura de la Base de Datos

La aplicación espera que tu proyecto de Supabase tenga la siguiente estructura:

### Tabla: `user_profiles`

```sql
CREATE TABLE user_profiles (
    id UUID REFERENCES auth.users(id) PRIMARY KEY,
    full_name TEXT NOT NULL,
    username TEXT UNIQUE NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('user', 'technician', 'administrator')),
    email TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);
```

### Políticas de Seguridad (RLS)

Asegúrate de habilitar Row Level Security (RLS) en la tabla `user_profiles`:

```sql
-- Habilitar RLS
ALTER TABLE user_profiles ENABLE ROW LEVEL SECURITY;

-- Política para que los usuarios puedan ver su propio perfil
CREATE POLICY "Users can view own profile" ON user_profiles
    FOR SELECT USING (auth.uid() = id);

-- Política para que los usuarios puedan insertar su propio perfil
CREATE POLICY "Users can insert own profile" ON user_profiles
    FOR INSERT WITH CHECK (auth.uid() = id);

-- Política para que los usuarios puedan actualizar su propio perfil
CREATE POLICY "Users can update own profile" ON user_profiles
    FOR UPDATE USING (auth.uid() = id);
```

## Funcionalidades Implementadas

### 1. Autenticación
- **Registro de usuarios**: Con email, contraseña, nombre completo, username y rol
- **Inicio de sesión**: Con email y contraseña
- **Gestión de sesión**: Persistencia automática de la sesión del usuario
- **Cierre de sesión**: Limpieza completa de la sesión

### 2. Gestión de Perfiles
- Creación automática de perfil de usuario después del registro
- Almacenamiento de información adicional (nombre completo, username, rol)

### 3. Arquitectura Mejorada
- **SupabaseConfig**: Configuración centralizada de credenciales y endpoints
- **SessionManager**: Gestión persistente de sesiones de usuario
- **SupabaseClient**: Cliente HTTP optimizado para interactuar con Supabase

## Configuración en Supabase Dashboard

1. **Autenticación**:
   - Ve a Authentication > Settings
   - Asegúrate de que "Enable email confirmations" esté configurado según tus necesidades
   - Configura las URLs de redirección si es necesario

2. **Base de Datos**:
   - Ejecuta el script SQL para crear la tabla `user_profiles`
   - Configura las políticas de seguridad (RLS)

3. **API**:
   - Las credenciales ya están configuradas en la aplicación
   - No necesitas cambiar nada en la configuración de la API

## Flujo de la Aplicación

1. **Primera vez**: El usuario se registra con email, contraseña y datos adicionales
2. **Registro exitoso**: Se crea el usuario en Supabase Auth y un perfil en `user_profiles`
3. **Login**: El usuario inicia sesión con email y contraseña
4. **Sesión persistente**: La sesión se guarda localmente y se restaura automáticamente
5. **Dashboard**: El usuario accede al dashboard con su información personalizada
6. **Logout**: Cierre de sesión completo con limpieza de datos locales

## Archivos Modificados

- `SupabaseConfig.java`: Nueva clase con configuración centralizada
- `SessionManager.java`: Nueva clase para gestión de sesiones
- `SupabaseClient.java`: Actualizado para usar configuración centralizada
- `LoginActivity.java`: Mejorado con gestión de sesiones y navegación
- `DashboardActivity.java`: Actualizado con verificación de sesión y logout
- `RegisterActivity.java`: Sin cambios (ya funcionaba correctamente)

## Notas Importantes

- La aplicación maneja automáticamente la persistencia de sesiones
- Los tokens de acceso se renuevan automáticamente cuando es necesario
- Todas las comunicaciones con Supabase están encriptadas (HTTPS)
- La aplicación sigue las mejores prácticas de seguridad para aplicaciones móviles

## Solución de Problemas

Si encuentras problemas:

1. **Error de conexión**: Verifica que las credenciales en `SupabaseConfig.java` sean correctas
2. **Error de autenticación**: Asegúrate de que la configuración de Auth en Supabase esté habilitada
3. **Error de base de datos**: Verifica que la tabla `user_profiles` exista y tenga las políticas RLS configuradas
4. **Problemas de sesión**: Limpia los datos de la aplicación y vuelve a intentar

Para más ayuda, consulta la documentación oficial de Supabase: https://supabase.com/docs
