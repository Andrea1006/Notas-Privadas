# Notas Privadas Seguras

API REST segura construida con Spring Boot 3.x para gestión de notas privadas.

## Características

- **Autenticación Dual**: Soporte para sesiones basadas en cookies y JWT
- **Seguridad Robusta**: 
  - Hash de contraseñas con BCrypt (strength 12)
  - Protección contra fuerza bruta (lockout tras 5 intentos)
  - Cookies HttpOnly, SameSite, Secure
  - Cabeceras de seguridad HTTP (CSP, HSTS, X-Content-Type-Options, etc.)
- **Control de Acceso**: Basado en roles (USER, ADMIN) y propiedad de recursos
- **Validación de Entrada**: Jakarta Bean Validation en todos los endpoints
- **Base de Datos**: SQLite para facilidad de desarrollo y despliegue

## Requisitos

- Java 17 o superior
- Maven 3.6+

## Configuración

### Variables de Entorno (Producción)

```bash
export JWT_SECRET=your-secure-secret-key-here
```

### Ejecución

```bash
# Compilar el proyecto
mvn clean install

# Ejecutar la aplicación
mvn spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`

## Estructura del Proyecto

```
src/main/java/com/notasprivadas/
├── config/          # Configuración de Spring (Security, Password, etc.)
├── controller/      # Controladores REST
├── service/         # Lógica de negocio
├── repository/      # Repositorios JPA
├── model/           # Entidades JPA
├── dto/             # DTOs de request/response
├── exception/       # Excepciones personalizadas y manejo global
└── security/        # Componentes de seguridad (JWT, filtros)
```

## Endpoints Principales

### Autenticación
- `POST /auth/register` - Registro de usuarios
- `POST /auth/login` - Login con JWT
- `POST /auth/refresh` - Renovar access token
- `GET /auth/me` - Obtener perfil del usuario autenticado
- `POST /login` - Login con sesión (form-based)

### Notas
- `POST /notes` - Crear nota
- `GET /notes` - Listar notas del usuario
- `GET /notes/{id}` - Obtener nota específica
- `PUT /notes/{id}` - Actualizar nota
- `DELETE /notes/{id}` - Eliminar nota

### Administración
- `GET /admin/users` - Listar todos los usuarios (requiere rol ADMIN)

## Seguridad

### Contraseñas
- Mínimo 10 caracteres
- Al menos 1 mayúscula, 1 minúscula, 1 dígito
- Hash con BCrypt (cost factor 12)

### Lockout
- 5 intentos fallidos = bloqueo de 15 minutos
- Reset automático tras login exitoso

### JWT
- Access token: 1 hora de validez
- Refresh token: 7 días de validez
- Firma con HS256

## Desarrollo

Este proyecto sigue las mejores prácticas de seguridad y está documentado con JavaDoc.
Consulta los archivos en `.kiro/specs/notas-privadas-seguras/` para más detalles sobre
requisitos, diseño e implementación.

## Licencia

Proyecto educativo - Todos los derechos reservados
