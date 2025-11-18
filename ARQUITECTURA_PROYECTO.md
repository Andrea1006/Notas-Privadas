# 📚 Arquitectura del Proyecto - Notas Privadas Seguras

## 📖 Índice
1. [Estructura General](#estructura-general)
2. [Configuración](#configuración)
3. [Modelos](#modelos)
4. [Seguridad](#seguridad)
5. [Controladores](#controladores)
6. [Servicios](#servicios)
7. [Repositorios](#repositorios)
8. [DTOs](#dtos)
9. [Excepciones](#excepciones)
10. [Frontend](#frontend)

---

## 🏗️ Estructura General

```
notas-privadas-seguras/
├── src/main/java/com/notasprivadas/
│   ├── config/              # Configuraciones de Spring
│   ├── controller/          # Endpoints REST
│   ├── dto/                 # Data Transfer Objects
│   ├── exception/           # Manejo de excepciones
│   ├── model/               # Entidades JPA
│   ├── repository/          # Acceso a datos
│   ├── security/            # Seguridad y JWT
│   └── service/             # Lógica de negocio
├── src/main/resources/
│   ├── static/              # Frontend (HTML, CSS, JS)
│   └── application.yml      # Configuración de la app
└── pom.xml                  # Dependencias Maven
```

---


## ⚙️ Configuración

### `application.yml`
**Ubicación:** `src/main/resources/application.yml`

**Propósito:** Configuración principal de la aplicación Spring Boot.

**Contenido:**
- **Puerto del servidor:** 8080
- **Base de datos:** SQLite (archivo `notas.db`)
- **JPA/Hibernate:** Configuración de persistencia
- **JWT:** Clave secreta y tiempo de expiración (24 horas)
- **Logging:** Nivel de logs para debugging

**Configuraciones clave:**
```yaml
jwt:
  secret: tu-clave-secreta-super-segura-de-al-menos-256-bits
  expiration: 86400000  # 24 horas en milisegundos
```

---

### `SecurityConfig.java`
**Ubicación:** `src/main/java/com/notasprivadas/config/SecurityConfig.java`

**Propósito:** Configuración de seguridad de Spring Security.

**Funcionalidades:**
- Desactiva CSRF (usamos JWT stateless)
- Configura CORS para permitir requests del frontend
- Define rutas públicas vs protegidas
- Integra el filtro JWT
- Configura autenticación stateless (sin sesiones)

**Rutas públicas:**
- `/api/auth/**` - Login y registro
- `/api/test/**` - Endpoints de prueba
- `/*.html`, `/*.css`, `/*.js` - Archivos estáticos



### `PasswordConfig.java`
**Ubicación:** `src/main/java/com/notasprivadas/config/PasswordConfig.java`

**Propósito:** Configuración del encoder de contraseñas.

**Funcionalidades:**
- Crea un bean de `BCryptPasswordEncoder`
- BCrypt es un algoritmo de hashing seguro
- Genera un salt único para cada contraseña
- Hace que las contraseñas sean irreversibles

---

## 🗄️ Modelos (Entidades JPA)

### `User.java`
**Ubicación:** `src/main/java/com/notasprivadas/model/User.java`

**Propósito:** Representa un usuario en la base de datos.

**Campos:**
- `id` - Identificador único (auto-generado)
- `email` - Email único del usuario
- `password` - Contraseña hasheada con BCrypt
- `roles` - Lista de roles (USER, ADMIN)
- `accountLocked` - Indica si la cuenta está bloqueada
- `failedLoginAttempts` - Contador de intentos fallidos
- `lockTime` - Timestamp del bloqueo
- `createdAt` - Fecha de creación

**Validaciones:**
- Email válido y único
- Password mínimo 10 caracteres, con mayúscula, minúscula y número



### `Note.java`
**Ubicación:** `src/main/java/com/notasprivadas/model/Note.java`

**Propósito:** Representa una nota privada de un usuario.

**Campos:**
- `id` - Identificador único
- `title` - Título de la nota (máx 200 caracteres)
- `content` - Contenido de la nota (máx 10,000 caracteres)
- `userId` - ID del usuario propietario
- `createdAt` - Fecha de creación
- `updatedAt` - Fecha de última actualización

**Características:**
- Cada nota pertenece a un solo usuario
- Solo el propietario puede ver/editar sus notas
- Los ADMIN pueden ver/eliminar todas las notas

### `LoginAttempt.java`
**Ubicación:** `src/main/java/com/notasprivadas/model/LoginAttempt.java`

**Propósito:** Registra intentos de login para seguridad.

**Campos:**
- `id` - Identificador único
- `email` - Email del intento
- `successful` - Si fue exitoso o no
- `ipAddress` - IP desde donde se intentó
- `attemptTime` - Timestamp del intento

**Uso:**
- Detectar ataques de fuerza bruta
- Auditoría de seguridad
- Bloqueo automático después de 5 intentos fallidos

---


## 🔐 Seguridad

### `JwtTokenProvider.java`
**Ubicación:** `src/main/java/com/notasprivadas/security/JwtTokenProvider.java`

**Propósito:** Genera y valida tokens JWT.

**Funcionalidades:**
- **Generar token:** Crea un JWT con email y roles del usuario
- **Validar token:** Verifica firma y expiración
- **Extraer información:** Obtiene email y roles del token
- **Expiración:** 24 horas por defecto

**Estructura del JWT:**
```
Header.Payload.Signature
```

**Payload contiene:**
- `sub` - Email del usuario
- `roles` - Lista de roles
- `iat` - Fecha de emisión
- `exp` - Fecha de expiración

### `JwtAuthenticationFilter.java`
**Ubicación:** `src/main/java/com/notasprivadas/security/JwtAuthenticationFilter.java`

**Propósito:** Filtro que intercepta requests para validar JWT.

**Flujo:**
1. Extrae el token del header `Authorization: Bearer <token>`
2. Valida el token con `JwtTokenProvider`
3. Si es válido, autentica al usuario en Spring Security
4. Si no es válido, rechaza el request (401 Unauthorized)



### `CustomUserDetailsService.java`
**Ubicación:** `src/main/java/com/notasprivadas/security/CustomUserDetailsService.java`

**Propósito:** Carga información del usuario para Spring Security.

**Funcionalidades:**
- Busca usuario por email
- Convierte roles a `GrantedAuthority`
- Verifica si la cuenta está bloqueada
- Integra con Spring Security

### `SecurityHeadersFilter.java`
**Ubicación:** `src/main/java/com/notasprivadas/security/SecurityHeadersFilter.java`

**Propósito:** Añade cabeceras de seguridad HTTP a todas las respuestas.

**Cabeceras implementadas:**
- **Content-Security-Policy (CSP):** Previene XSS
- **Strict-Transport-Security (HSTS):** Fuerza HTTPS
- **X-Content-Type-Options:** Previene MIME sniffing
- **Referrer-Policy:** Protege privacidad
- **X-Frame-Options:** Previene clickjacking

**Configuración actual:**
```
Content-Security-Policy: default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'
```

---


## 🎮 Controladores (REST API)

### `AuthController.java`
**Ubicación:** `src/main/java/com/notasprivadas/controller/AuthController.java`

**Endpoints:**

#### `POST /api/auth/register`
- Registra un nuevo usuario
- Body: `{ "email": "user@example.com", "password": "Pass123456", "admin": false }`
- Valida formato de email y fortaleza de contraseña
- Hashea la contraseña con BCrypt
- Retorna: Usuario creado (sin password)

#### `POST /api/auth/login`
- Autentica un usuario
- Body: `{ "email": "user@example.com", "password": "Pass123456" }`
- Verifica credenciales
- Genera token JWT
- Registra intento de login
- Retorna: `{ "accessToken": "eyJhbGc...", "tokenType": "Bearer" }`

**Seguridad:**
- Bloquea cuenta después de 5 intentos fallidos
- Bloqueo dura 15 minutos
- Registra todos los intentos de login



### `NotesController.java`
**Ubicación:** `src/main/java/com/notasprivadas/controller/NotesController.java`

**Endpoints:**

#### `GET /api/notes`
- Lista todas las notas del usuario autenticado
- Requiere: Token JWT válido
- Retorna: Array de notas

#### `GET /api/notes/{id}`
- Obtiene una nota específica
- Verifica ownership (solo el propietario puede ver)
- Retorna: Nota completa

#### `POST /api/notes`
- Crea una nueva nota
- Body: `{ "title": "Mi nota", "content": "Contenido..." }`
- Asocia automáticamente al usuario autenticado
- Retorna: Nota creada

#### `PUT /api/notes/{id}`
- Actualiza una nota existente
- Verifica ownership
- Body: `{ "title": "Nuevo título", "content": "Nuevo contenido" }`
- Retorna: Nota actualizada

#### `DELETE /api/notes/{id}`
- Elimina una nota
- Solo ADMIN puede eliminar
- Verifica que la nota existe
- Retorna: 204 No Content



### `AdminController.java`
**Ubicación:** `src/main/java/com/notasprivadas/controller/AdminController.java`

**Endpoints:**

#### `GET /api/admin/users`
- Lista todos los usuarios del sistema
- Solo accesible por ADMIN
- No incluye contraseñas
- Retorna: Array de usuarios con roles

#### `GET /api/admin/users/{userId}/notes`
- Obtiene todas las notas de un usuario específico
- Solo accesible por ADMIN
- Usado para supervisión y gestión
- Retorna: Array de notas del usuario

**Seguridad:**
- Todos los endpoints requieren rol ADMIN
- Verificado con `@PreAuthorize("hasRole('ADMIN')")`
- Retorna 403 Forbidden si no es ADMIN

---


## 🔧 Servicios (Lógica de Negocio)

### `AuthService.java`
**Ubicación:** `src/main/java/com/notasprivadas/service/AuthService.java`

**Responsabilidades:**
- Registro de nuevos usuarios
- Autenticación de usuarios
- Validación de credenciales
- Generación de tokens JWT
- Gestión de bloqueos de cuenta

**Métodos principales:**
- `register()` - Crea un nuevo usuario
- `login()` - Autentica y genera token
- `validatePassword()` - Verifica fortaleza de contraseña

### `NotesService.java`
**Ubicación:** `src/main/java/com/notasprivadas/service/NotesService.java`

**Responsabilidades:**
- CRUD completo de notas
- Verificación de ownership
- Validación de datos
- Gestión de timestamps

**Métodos principales:**
- `getAllNotes()` - Lista notas del usuario
- `getNoteById()` - Obtiene una nota específica
- `createNote()` - Crea nueva nota
- `updateNote()` - Actualiza nota existente
- `deleteNote()` - Elimina nota (solo ADMIN)



### `AdminService.java`
**Ubicación:** `src/main/java/com/notasprivadas/service/AdminService.java`

**Responsabilidades:**
- Gestión de usuarios
- Supervisión de notas
- Operaciones administrativas

**Métodos principales:**
- `getAllUsers()` - Lista todos los usuarios
- `getUserNotes()` - Obtiene notas de un usuario específico

### `LoginAttemptService.java`
**Ubicación:** `src/main/java/com/notasprivadas/service/LoginAttemptService.java`

**Responsabilidades:**
- Registrar intentos de login
- Detectar ataques de fuerza bruta
- Gestionar bloqueos automáticos

**Funcionalidades:**
- Registra cada intento (exitoso o fallido)
- Cuenta intentos fallidos en ventana de tiempo
- Bloquea cuenta después de 5 intentos fallidos
- Desbloquea automáticamente después de 15 minutos

---


## 🗃️ Repositorios (Acceso a Datos)

### `UserRepository.java`
**Ubicación:** `src/main/java/com/notasprivadas/repository/UserRepository.java`

**Métodos:**
- `findByEmail()` - Busca usuario por email
- `existsByEmail()` - Verifica si email existe
- Hereda métodos CRUD de `JpaRepository`

### `NoteRepository.java`
**Ubicación:** `src/main/java/com/notasprivadas/repository/NoteRepository.java`

**Métodos:**
- `findByUserId()` - Busca todas las notas de un usuario
- `findByIdAndUserId()` - Busca nota verificando ownership
- Hereda métodos CRUD de `JpaRepository`

### `LoginAttemptRepository.java`
**Ubicación:** `src/main/java/com/notasprivadas/repository/LoginAttemptRepository.java`

**Métodos:**
- `findByEmailAndAttemptTimeAfter()` - Busca intentos recientes
- `countByEmailAndSuccessfulAndAttemptTimeAfter()` - Cuenta intentos fallidos
- Hereda métodos CRUD de `JpaRepository`

---


## 📦 DTOs (Data Transfer Objects)

### Request DTOs

#### `RegisterRequest.java`
```java
{
  "email": "user@example.com",
  "password": "SecurePass123",
  "admin": false
}
```
- Usado para registro de usuarios
- `admin` indica si será ADMIN o USER

#### `CreateNoteRequest.java`
```java
{
  "title": "Mi nota",
  "content": "Contenido de la nota"
}
```
- Usado para crear notas

#### `UpdateNoteRequest.java`
```java
{
  "title": "Título actualizado",
  "content": "Contenido actualizado"
}
```
- Usado para actualizar notas

### Response DTOs

#### `JwtResponse.java`
```java
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer"
}
```
- Retornado después de login exitoso



#### `UserResponse.java`
```java
{
  "id": 1,
  "email": "user@example.com",
  "roles": ["ROLE_USER"],
  "createdAt": "2025-11-11T10:30:00"
}
```
- Retorna información del usuario (sin password)

#### `NoteResponse.java`
```java
{
  "id": 1,
  "title": "Mi nota",
  "content": "Contenido...",
  "userId": 1,
  "createdAt": "2025-11-11T10:30:00",
  "updatedAt": "2025-11-11T11:00:00"
}
```
- Retorna información completa de una nota

#### `ErrorResponse.java`
```java
{
  "timestamp": "2025-11-11T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Email ya está registrado",
  "path": "/api/auth/register"
}
```
- Formato estándar para errores

---


## ⚠️ Excepciones

### `GlobalExceptionHandler.java`
**Ubicación:** `src/main/java/com/notasprivadas/exception/GlobalExceptionHandler.java`

**Propósito:** Maneja todas las excepciones de forma centralizada.

**Excepciones manejadas:**
- `ResourceNotFoundException` → 404 Not Found
- `DuplicateResourceException` → 409 Conflict
- `AccessDeniedException` → 403 Forbidden
- `AccountLockedException` → 423 Locked
- `ValidationException` → 400 Bad Request
- `Exception` (genérica) → 500 Internal Server Error

### Excepciones Personalizadas

#### `ResourceNotFoundException`
- Cuando no se encuentra un recurso (usuario, nota)
- Ejemplo: "Nota no encontrada"

#### `DuplicateResourceException`
- Cuando se intenta crear un recurso duplicado
- Ejemplo: "Email ya está registrado"

#### `AccessDeniedException`
- Cuando un usuario intenta acceder a recurso no autorizado
- Ejemplo: "No tienes permiso para ver esta nota"

#### `AccountLockedException`
- Cuando una cuenta está bloqueada por intentos fallidos
- Ejemplo: "Cuenta bloqueada por 15 minutos"

---


## 🎨 Frontend

### `index.html`
**Ubicación:** `src/main/resources/static/index.html`

**Estructura:**
- **Auth Screen:** Pantalla de login/registro
- **Notes Screen:** Pantalla principal con notas
- **Modals:** 
  - Modal para crear/editar notas
  - Modal para ver usuarios (admin)
  - Modal para ver notas de usuarios (admin)

**Componentes:**
- Tabs para cambiar entre login y registro
- Formularios con validación
- Lista de notas
- Panel de administración (solo ADMIN)

### `styles.css`
**Ubicación:** `src/main/resources/static/styles.css`

**Características:**
- Diseño verde (tema de notas)
- Responsive design
- Variables CSS para colores
- Animaciones suaves
- Estilos para modals
- Diseño de tarjetas para notas y usuarios

**Paleta de colores:**
- Verde primario: `#4CAF50`
- Verde oscuro: `#2d5016`
- Verde claro: `#81c784`
- Fondo: `#e8f5e9`



### `app.js`
**Ubicación:** `src/main/resources/static/app.js`

**Estructura:**

#### Configuración
```javascript
const API_URL = 'http://localhost:8080/api';
let currentUser = null;
let currentNote = null;
let notes = [];
```

#### Funciones principales

**Autenticación:**
- `checkAuth()` - Verifica si hay sesión activa
- `handleLogin()` - Procesa login
- `handleRegister()` - Procesa registro
- `logout()` - Cierra sesión

**Gestión de Notas:**
- `loadNotes()` - Carga notas del usuario
- `selectNote()` - Muestra una nota
- `createNote()` - Crea nueva nota
- `updateNote()` - Actualiza nota
- `deleteNote()` - Elimina nota

**Administración:**
- `showUsersModal()` - Muestra lista de usuarios
- `viewUserNotes()` - Muestra notas de un usuario
- `deleteUserNote()` - Elimina nota de usuario

**Utilidades:**
- `showLoading()` / `hideLoading()` - Spinner de carga
- `showError()` / `hideError()` - Mensajes de error
- `formatDate()` - Formatea fechas
- `escapeHtml()` - Previene XSS



#### Almacenamiento Local
El frontend usa `localStorage` para mantener la sesión:

```javascript
localStorage.setItem('token', data.accessToken);
localStorage.setItem('userEmail', email);
localStorage.setItem('userRoles', JSON.stringify(roles));
```

**Datos guardados:**
- `token` - JWT para autenticación
- `userEmail` - Email del usuario
- `userRoles` - Array de roles

---

## 🔄 Flujo de Autenticación

### 1. Registro
```
Usuario → Frontend → POST /api/auth/register
                  ↓
            AuthController
                  ↓
            AuthService
                  ↓
         Valida datos
                  ↓
      Hashea password (BCrypt)
                  ↓
         Guarda en DB
                  ↓
      Retorna UserResponse
```

### 2. Login
```
Usuario → Frontend → POST /api/auth/login
                  ↓
            AuthController
                  ↓
            AuthService
                  ↓
      Verifica credenciales
                  ↓
       Genera JWT token
                  ↓
    Registra intento exitoso
                  ↓
      Retorna JwtResponse
                  ↓
    Frontend guarda token
```



### 3. Request Autenticado
```
Usuario → Frontend → GET /api/notes
                     Header: Authorization: Bearer <token>
                  ↓
      JwtAuthenticationFilter
                  ↓
         Valida JWT token
                  ↓
    Extrae email y roles
                  ↓
   Autentica en Spring Security
                  ↓
         NotesController
                  ↓
          NotesService
                  ↓
      Obtiene notas del usuario
                  ↓
      Retorna NoteResponse[]
```

---

## 🔒 Medidas de Seguridad Implementadas

### 1. Autenticación y Autorización
- ✅ JWT stateless (sin sesiones en servidor)
- ✅ Tokens con expiración (24 horas)
- ✅ Roles (USER, ADMIN)
- ✅ Verificación de ownership en notas
- ✅ Endpoints protegidos con `@PreAuthorize`

### 2. Protección de Contraseñas
- ✅ BCrypt hashing (irreversible)
- ✅ Salt único por contraseña
- ✅ Validación de fortaleza (10+ caracteres, mayúscula, minúscula, número)
- ✅ Nunca se retornan contraseñas en responses



### 3. Protección contra Ataques
- ✅ **XSS:** Content Security Policy + escapeHtml()
- ✅ **CSRF:** Deshabilitado (JWT stateless)
- ✅ **Clickjacking:** X-Frame-Options: DENY
- ✅ **MIME Sniffing:** X-Content-Type-Options: nosniff
- ✅ **Fuerza Bruta:** Bloqueo después de 5 intentos fallidos
- ✅ **SQL Injection:** JPA con prepared statements
- ✅ **Man-in-the-Middle:** HSTS (fuerza HTTPS)

### 4. Validación de Datos
- ✅ Validación en backend con Bean Validation
- ✅ Validación en frontend con HTML5
- ✅ Sanitización de inputs
- ✅ Límites de tamaño (título 200 chars, contenido 10k chars)

### 5. Auditoría
- ✅ Registro de todos los intentos de login
- ✅ Timestamps en todas las entidades
- ✅ IP address en intentos de login
- ✅ Logs de errores y excepciones

---

## 📊 Base de Datos (SQLite)

### Tablas

#### `users`
```sql
CREATE TABLE users (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  email VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  roles TEXT NOT NULL,
  account_locked BOOLEAN DEFAULT FALSE,
  failed_login_attempts INTEGER DEFAULT 0,
  lock_time TIMESTAMP,
  created_at TIMESTAMP NOT NULL
);
```



#### `notes`
```sql
CREATE TABLE notes (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  title VARCHAR(200) NOT NULL,
  content TEXT,
  user_id INTEGER NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

#### `login_attempts`
```sql
CREATE TABLE login_attempts (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  email VARCHAR(255) NOT NULL,
  successful BOOLEAN NOT NULL,
  ip_address VARCHAR(45),
  attempt_time TIMESTAMP NOT NULL
);
```

---

## 🚀 Cómo Ejecutar el Proyecto

### Requisitos
- Java 17 o superior
- Maven 3.6+
- Puerto 8080 disponible

### Comandos

#### Compilar
```bash
mvn clean compile
```

#### Ejecutar
```bash
mvn spring-boot:run
```

O usar el script:
```bash
run.bat
```

#### Ejecutar Tests
```bash
mvn test
```



### Acceder a la Aplicación
1. Abrir navegador en: `http://localhost:8080`
2. Registrar un usuario
3. Iniciar sesión
4. Crear notas

---

## 🧪 Testing

### Tests Implementados

#### `AuthServiceTest.java`
- Test de registro de usuarios
- Test de login exitoso
- Test de login fallido
- Test de bloqueo de cuenta

#### `JwtTokenProviderTest.java`
- Test de generación de tokens
- Test de validación de tokens
- Test de extracción de información
- Test de tokens expirados

#### `DatabaseSchemaTest.java`
- Verifica estructura de tablas
- Verifica constraints
- Verifica índices

---

## 📝 Variables de Entorno

### Configurables en `application.yml`

```yaml
# Puerto del servidor
server:
  port: 8080

# JWT
jwt:
  secret: ${JWT_SECRET:tu-clave-secreta}
  expiration: ${JWT_EXPIRATION:86400000}

# Base de datos
spring:
  datasource:
    url: jdbc:sqlite:${DB_PATH:notas.db}
```



### Para Producción
Crear archivo `.env` o configurar variables de entorno:

```bash
export JWT_SECRET="clave-super-secreta-de-256-bits-minimo"
export JWT_EXPIRATION=86400000
export DB_PATH=/ruta/a/base/datos/notas.db
```

---

## 🔧 Dependencias Principales (pom.xml)

### Spring Boot
- `spring-boot-starter-web` - REST API
- `spring-boot-starter-data-jpa` - Persistencia
- `spring-boot-starter-security` - Seguridad
- `spring-boot-starter-validation` - Validación

### Seguridad
- `jjwt-api` - JWT tokens
- `jjwt-impl` - Implementación JWT
- `jjwt-jackson` - Serialización JWT

### Base de Datos
- `sqlite-jdbc` - Driver SQLite
- `hibernate-community-dialects` - Dialecto SQLite

### Testing
- `spring-boot-starter-test` - Testing framework
- `spring-security-test` - Testing de seguridad

---


## 📚 Patrones de Diseño Utilizados

### 1. MVC (Model-View-Controller)
- **Model:** Entidades JPA (User, Note, LoginAttempt)
- **View:** Frontend (HTML, CSS, JS)
- **Controller:** REST Controllers

### 2. Repository Pattern
- Abstracción del acceso a datos
- Interfaces que extienden JpaRepository
- Queries personalizadas con naming conventions

### 3. Service Layer Pattern
- Lógica de negocio separada de controllers
- Transacciones manejadas en servicios
- Reutilización de código

### 4. DTO Pattern
- Separación entre entidades y datos transferidos
- No exponer estructura interna de la DB
- Validación en DTOs

### 5. Filter Chain Pattern
- JwtAuthenticationFilter
- SecurityHeadersFilter
- Procesamiento secuencial de requests

### 6. Dependency Injection
- Constructor injection en todos los componentes
- Inversión de control con Spring
- Facilita testing con mocks

---


## 🎯 Mejoras Futuras Sugeridas

### Seguridad
- [ ] Implementar refresh tokens
- [ ] Agregar 2FA (autenticación de dos factores)
- [ ] Rate limiting por IP
- [ ] Encriptación de notas en DB
- [ ] Hacer CSP más estricto (remover 'unsafe-inline')

### Funcionalidad
- [ ] Búsqueda de notas por título/contenido
- [ ] Categorías o etiquetas para notas
- [ ] Compartir notas entre usuarios
- [ ] Exportar notas (PDF, TXT)
- [ ] Editor de texto enriquecido (Markdown)
- [ ] Adjuntar archivos a notas
- [ ] Papelera de reciclaje (soft delete)

### UI/UX
- [ ] Modo oscuro
- [ ] Temas personalizables
- [ ] Drag & drop para ordenar notas
- [ ] Atajos de teclado
- [ ] Notificaciones push
- [ ] PWA (Progressive Web App)

### Performance
- [ ] Paginación de notas
- [ ] Caché con Redis
- [ ] Lazy loading de contenido
- [ ] Compresión de responses
- [ ] CDN para assets estáticos

### DevOps
- [ ] Docker containerization
- [ ] CI/CD pipeline
- [ ] Monitoring con Prometheus
- [ ] Logs centralizados
- [ ] Backups automáticos

---


## 📖 Glosario de Términos

### JWT (JSON Web Token)
Token de autenticación que contiene información del usuario codificada y firmada. No requiere almacenamiento en servidor (stateless).

### BCrypt
Algoritmo de hashing de contraseñas que incluye salt automático y es resistente a ataques de fuerza bruta.

### CORS (Cross-Origin Resource Sharing)
Mecanismo que permite que recursos de un dominio sean solicitados desde otro dominio.

### CSP (Content Security Policy)
Cabecera de seguridad que previene ataques XSS al controlar qué recursos puede cargar la página.

### HSTS (HTTP Strict Transport Security)
Cabecera que fuerza al navegador a usar solo HTTPS para comunicarse con el servidor.

### XSS (Cross-Site Scripting)
Ataque que inyecta código malicioso en páginas web vistas por otros usuarios.

### CSRF (Cross-Site Request Forgery)
Ataque que fuerza a un usuario autenticado a ejecutar acciones no deseadas.

### DTO (Data Transfer Object)
Objeto que transporta datos entre procesos, sin lógica de negocio.

### JPA (Java Persistence API)
API estándar de Java para mapeo objeto-relacional (ORM).

### ORM (Object-Relational Mapping)
Técnica que convierte datos entre sistemas incompatibles (objetos ↔ tablas).

---


## 🆘 Troubleshooting

### Error: "Port 8080 already in use"
**Solución:** Cambiar puerto en `application.yml` o matar proceso:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -ti:8080 | xargs kill -9
```

### Error: "JWT signature does not match"
**Causa:** La clave secreta cambió o el token es inválido.
**Solución:** Hacer logout y login nuevamente.

### Error: "Account locked"
**Causa:** 5 intentos de login fallidos.
**Solución:** Esperar 15 minutos o desbloquear manualmente en DB.

### Error: "CORS policy blocked"
**Causa:** Frontend en dominio diferente.
**Solución:** Configurar CORS en `SecurityConfig.java`.

### Base de datos corrupta
**Solución:** Eliminar `notas.db` y reiniciar (se creará nueva).

### Frontend no carga
**Causa:** Archivos estáticos no copiados.
**Solución:** `mvn clean compile` y reiniciar.

---


## 📞 Contacto y Soporte

### Documentación Adicional
- `GUIA_USO.md` - Guía de uso para usuarios finales
- `PRUEBAS_ADMIN_USER.md` - Guía de pruebas
- `INTERFAZ_WEB.md` - Documentación de la interfaz
- `OPTIMIZACIONES.md` - Optimizaciones implementadas

### Recursos Útiles
- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [Spring Security Docs](https://spring.io/projects/spring-security)
- [JWT.io](https://jwt.io/) - Decodificador de JWT
- [OWASP Top 10](https://owasp.org/www-project-top-ten/) - Vulnerabilidades web

---

## 📄 Licencia

Este proyecto es de código abierto y está disponible bajo la licencia MIT.

---

## ✅ Checklist de Implementación

- [x] Autenticación con JWT
- [x] Registro de usuarios
- [x] CRUD de notas
- [x] Control de acceso basado en roles
- [x] Panel de administración
- [x] Protección contra ataques comunes
- [x] Validación de datos
- [x] Manejo de errores
- [x] Interfaz web funcional
- [x] Documentación completa

---

**Última actualización:** 11 de Noviembre, 2025

**Versión:** 1.0.0

**Estado:** ✅ Producción Ready
