# 🔐 api-rest-oaut2-spring

> **Proyecto educativo** desarrollado por mi para enseñar autenticación segura en APIs REST con Java 21, Spring Boot y Spring Security.

---

## 🎯 ¿Qué vas a aprender con este proyecto?

Si ya conoces Spring Boot pero nunca trabajaste con seguridad, este proyecto es tu punto de entrada ideal. Al estudiarlo vas a entender:

- Por qué **no se deben guardar contraseñas en texto plano** y cómo Spring Security lo resuelve
- Qué es un **token JWT**, cómo se genera y cómo protege tus endpoints
- Cómo funciona **OAuth2** por debajo cuando un usuario hace "Iniciar sesión con Google/GitHub"
- Qué es el **2FA (doble factor de autenticación)** y cómo implementarlo con Google Authenticator
- Cómo separar responsabilidades de seguridad usando **filtros y configuraciones de Spring Security**

---

## 🧠 Conceptos clave explicados antes de arrancar

Antes de clonar el proyecto, asegúrate de entender estos términos. Si alguno te es desconocido, léelo con atención.

### ¿Qué es JWT?

**JWT** (JSON Web Token) es un estándar para transmitir información entre dos partes de forma segura y compacta. En una API REST, se usa así:

```
1. El usuario inicia sesión con sus credenciales
2. El servidor valida las credenciales y genera un JWT firmado
3. El cliente guarda ese JWT (generalmente en localStorage o en memoria)
4. En cada request siguiente, el cliente envía el JWT en el header:
   Authorization: Bearer <token>
5. El servidor valida la firma del JWT y permite o deniega el acceso
```

Un JWT tiene tres partes separadas por puntos:
```
eyJhbGciOiJIUzI1NiJ9        ← Header  (algoritmo usado)
.eyJzdWIiOiJ1c2VyQG1haWwuY29tIn0  ← Payload (datos del usuario)
.SflKxwRJSMeKKF2QT4fwpMeJf36POk6   ← Signature (firma del servidor)
```

> 💡 **Ventaja clave**: el servidor no necesita guardar sesiones. El token es autocontenido y se puede verificar sin consultar la base de datos en cada request.

---

### ¿Qué es OAuth2?

**OAuth2** es un protocolo de autorización que le permite a una aplicación acceder a recursos de otra en nombre del usuario, **sin que el usuario comparta su contraseña**.

Cuando haces clic en "Iniciar sesión con GitHub", esto es lo que pasa:

```
1. Tu app redirige al usuario a GitHub con un "client_id"
2. GitHub muestra una pantalla: "¿Autorizas a esta app?"
3. El usuario acepta → GitHub genera un código temporal
4. Tu app intercambia ese código por un Access Token de GitHub
5. Con ese token, tu app consulta el perfil del usuario en GitHub
6. Tu app crea (o recupera) al usuario en su propia base de datos
7. Tu app genera su propio JWT y se lo devuelve al cliente
```

> 💡 **Punto importante**: tu app nunca ve la contraseña de GitHub/Google. Solo recibe información del perfil que el usuario autorizó compartir.

---

### ¿Qué es el 2FA con Google Authenticator?

**2FA** (Two-Factor Authentication) es una capa adicional de seguridad. Además de la contraseña, el usuario debe ingresar un código de 6 dígitos que cambia cada 30 segundos.

Funciona con el estándar **TOTP** (Time-based One-Time Password):

```
1. Al activar el 2FA, el servidor genera una clave secreta única por usuario
2. Esa clave se convierte en un código QR que el usuario escanea
   con Google Authenticator
3. A partir de ese momento, la app genera códigos válidos por 30 segundos
4. En cada login, el usuario ingresa ese código además de su contraseña
5. El servidor recalcula el código esperado y lo compara → acceso o rechazo
```

---

## 🛠️ Stack tecnológico

| Tecnología | Versión | ¿Por qué se usa? |
|---|---|---|
| Java | 21 | LTS actual, Records, mejor manejo de null |
| Spring Boot | 3.x | Autoconfiguración, embedded Tomcat |
| Spring Security | 6.x | Filtros HTTP, autenticación, autorización |
| Spring Data JPA | — | Abstracción sobre Hibernate/MySQL |
| MySQL | 8.x | Base de datos relacional principal |
| Docker | — | Levantar MySQL sin instalarlo localmente |
| JWT (jjwt) | — | Generación y validación de tokens |
| OAuth2 Client | — | Integración lista con GitHub y Google |
| TOTP (GoogleAuth) | — | Generación de códigos 2FA |

---

## ✨ Funcionalidades implementadas

- ✅ Registro de usuarios con contraseña encriptada (BCrypt)
- ✅ Login con email y contraseña → responde con JWT
- ✅ Login con **GitHub** (OAuth2) → responde con JWT propio
- ✅ Login con **Google** (OAuth2) → responde con JWT propio
- ✅ Protección de endpoints con roles y permisos
- ✅ Activación, verificación y desactivación de **2FA con Google Authenticator**
- ✅ Manejo de excepciones de seguridad con mensajes claros

---

## ✅ Requisitos para ejecutar el proyecto

Asegúrate de tener instalado:

- ☑️ [Java 21](https://adoptium.net/)
- ☑️ [Maven 3.9+](https://maven.apache.org/)
- ☑️ [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- ☑️ Una **OAuth App de GitHub** → [Crear aquí](https://github.com/settings/developers)
- ☑️ Credenciales **OAuth2 de Google** → [Crear aquí](https://console.cloud.google.com/)

> ⚠️ Para GitHub y Google necesitas registrar la URL de callback. Durante desarrollo usa:
> - GitHub: `http://localhost:8080/login/oauth2/code/github`
> - Google: `http://localhost:8080/login/oauth2/code/google`

---

## ⚙️ Configuración del entorno

Crea el archivo `src/main/resources/application.properties` con las siguientes propiedades:

```properties
# ── Base de datos ──────────────────────────────────────────
spring.datasource.url=jdbc:mysql://localhost:3306/auth_db
spring.datasource.username=root
spring.datasource.password=tu_password
spring.jpa.hibernate.ddl-auto=update

# ── JWT ────────────────────────────────────────────────────
# La clave secreta debe tener al menos 256 bits (32 caracteres)
jwt.secret=clave_super_secreta_de_al_menos_32_caracteres
jwt.expiration=86400000   # 24 horas en milisegundos

# ── OAuth2 GitHub ──────────────────────────────────────────
spring.security.oauth2.client.registration.github.client-id=TU_GITHUB_CLIENT_ID
spring.security.oauth2.client.registration.github.client-secret=TU_GITHUB_CLIENT_SECRET

# ── OAuth2 Google ──────────────────────────────────────────
spring.security.oauth2.client.registration.google.client-id=TU_GOOGLE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=TU_GOOGLE_CLIENT_SECRET
```

> 🔴 **Importante**: Este archivo está en `.gitignore` para que no subas tus credenciales al repositorio. Nunca lo subas al control de versiones.

---

## 🚀 Cómo ejecutar el proyecto

**Paso 1 — Levantar MySQL con Docker:**

```bash
docker-compose up -d
```

Esto levanta un contenedor de MySQL en el puerto `3306`. El archivo `docker-compose.yml` ya tiene la configuración lista.

**Paso 2 — Ejecutar la aplicación:**

```bash
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`

**Verificar que funciona:**

```bash
curl http://localhost:8080/api/health
# Respuesta esperada: { "status": "ok" }
```

---

## 📡 Endpoints de la API

### 🔑 Autenticación tradicional

| Método | Endpoint | Body | Descripción |
|---|---|---|---|
| `POST` | `/api/auth/register` | `{ email, password, nombre }` | Registra un nuevo usuario |
| `POST` | `/api/auth/login` | `{ email, password }` | Devuelve un JWT |

**Ejemplo de registro:**
```json
POST /api/auth/register
{
  "nombre": "Ana García",
  "email": "ana@email.com",
  "password": "MiPassword123"
}
```

**Respuesta exitosa:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "email": "ana@email.com"
}
```

---

### 🐙 Autenticación con GitHub

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/auth/github` | Redirige al usuario a GitHub para autorizar |
| `GET` | `/api/auth/github/callback` | GitHub llama a este endpoint — devuelve JWT |

> 💡 El alumno no llama al callback manualmente. GitHub lo llama automáticamente después de que el usuario autoriza. Spring Security maneja todo este flujo internamente.

---

### 🌐 Autenticación con Google

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/auth/google` | Redirige al usuario a Google para autorizar |
| `GET` | `/api/auth/google/callback` | Google llama a este endpoint — devuelve JWT |

---

### 🔒 Autenticación en dos factores (2FA)

| Método | Endpoint | Auth requerida | Descripción |
|---|---|---|---|
| `POST` | `/api/auth/2fa/activar` | ✅ JWT | Genera el QR para escanear con Google Authenticator |
| `POST` | `/api/auth/2fa/verificar` | ❌ | Valida el código TOTP de 6 dígitos |
| `POST` | `/api/auth/2fa/desactivar` | ✅ JWT | Desactiva el 2FA del usuario |

**Flujo completo de activación:**

```
1. El usuario hace login normal → obtiene JWT
2. Llama a POST /api/auth/2fa/activar con su JWT
   → Recibe una imagen QR en base64
3. Escanea el QR con Google Authenticator
4. A partir de ese momento, al hacer login debe llamar también
   a POST /api/auth/2fa/verificar con el código de 6 dígitos
```

---

### 🛡️ Endpoints protegidos (requieren JWT)

Para acceder a estos endpoints, el cliente debe enviar el JWT en el header:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/usuario/perfil` | Devuelve el perfil del usuario autenticado |

---

## 🔄 Flujos de autenticación explicados paso a paso

### Flujo 1 — Login tradicional con JWT

```
Cliente                          Servidor                        Base de datos
  │                                  │                                │
  │── POST /api/auth/login ─────────>│                                │
  │   { email, password }            │── SELECT usuario WHERE email ─>│
  │                                  │<─ Usuario encontrado ──────────│
  │                                  │                                │
  │                                  │  BCrypt.verify(password, hash) │
  │                                  │  ✅ Contraseña válida          │
  │                                  │                                │
  │                                  │  JWT.generate(email, roles)    │
  │<── 200 OK { token: "eyJ..." } ───│                                │
  │                                  │                                │
  │── GET /api/usuario/perfil ──────>│                                │
  │   Authorization: Bearer eyJ...   │  JWT.verify(token) ✅          │
  │<── 200 OK { perfil del usuario } │                                │
```

---

### Flujo 2 — Login con GitHub (OAuth2)

```
Cliente          Tu API              GitHub
  │                │                   │
  │── GET /api/auth/github ───────────>│ (redirección)
  │                                    │
  │<── Pantalla de autorización de GitHub ──────────────────
  │    "¿Autorizas a esta app?"
  │── El usuario hace clic en "Autorizar" ──────────────────
  │                                    │
  │                │<── GET /callback?code=ABC123 ──────────
  │                │                   │
  │                │── POST /access_token (code=ABC123) ───>│
  │                │<── { access_token: "gho_..." } ────────│
  │                │                                        │
  │                │── GET /user (Authorization: gho_...) ──>│
  │                │<── { login, email, avatar_url, ... } ──│
  │                │
  │                │  Busca o crea usuario en BD
  │                │  Genera JWT propio
  │<── JWT propio { token: "eyJ..." } ──
```

---

## 📁 Estructura del proyecto

```
src/
└── main/
    ├── java/com/tuusuario/autenticacion/
    │   │
    │   ├── config/
    │   │   ├── SecurityConfig.java       ← Configuración central de Spring Security
    │   │   ├── JwtConfig.java            ← Parámetros del token JWT
    │   │   └── OAuth2Config.java         ← Configuración de GitHub y Google
    │   │
    │   ├── security/
    │   │   ├── JwtFilter.java            ← Intercepta cada request y valida el JWT
    │   │   ├── JwtService.java           ← Genera y valida tokens JWT
    │   │   └── OAuth2SuccessHandler.java ← Qué hacer cuando OAuth2 tiene éxito
    │   │
    │   ├── controller/
    │   │   ├── AuthController.java       ← Endpoints de login y registro
    │   │   ├── OAuth2Controller.java     ← Endpoints de GitHub y Google
    │   │   └── UsuarioController.java    ← Endpoints protegidos por JWT
    │   │
    │   ├── service/
    │   │   ├── AuthService.java          ← Lógica de login y registro
    │   │   ├── OAuth2Service.java        ← Procesa el perfil OAuth2 → usuario BD
    │   │   └── TwoFactorService.java     ← Generación y validación TOTP
    │   │
    │   ├── model/
    │   │   └── Usuario.java              ← Entidad JPA del usuario
    │   │
    │   ├── dto/
    │   │   ├── LoginRequest.java         ← Body del POST /login
    │   │   ├── RegisterRequest.java      ← Body del POST /register
    │   │   └── AuthResponse.java         ← Respuesta con el JWT
    │   │
    │   └── repository/
    │       └── UsuarioRepository.java    ← Consultas a la base de datos
    │
    └── resources/
        ├── application.properties        ← Configuración (NO subir con credenciales)
        └── docker-compose.yml            ← MySQL en Docker
```

---

## 🧪 Preguntas para reflexionar (ejercicio para alumnos)

Después de explorar el proyecto, intenta responder estas preguntas:

1. ¿Por qué el JWT se firma con una clave secreta? ¿Qué pasaría si cualquiera pudiera generarlos?
2. ¿En qué clase del proyecto se intercepta cada request para validar el JWT?
3. ¿Cuál es la diferencia entre **autenticación** y **autorización**? ¿Dónde aplica cada una en este proyecto?
4. ¿Qué información viaja dentro del payload del JWT? ¿Por qué **no** se debe guardar información sensible ahí?
5. ¿Por qué en el flujo de OAuth2 tu app genera su **propio JWT** en lugar de usar directamente el token de GitHub/Google?
6. ¿Qué ventaja tiene el 2FA por TOTP frente a recibir un código por SMS?

---

## 📚 Recursos recomendados para profundizar

- [Spring Security Reference](https://docs.spring.io/spring-security/reference/index.html) — documentación oficial
- [jwt.io](https://jwt.io) — decodifica y analiza tokens JWT en el navegador
- [OAuth 2.0 explicado visualmente](https://www.oauth.com/) — guía visual del protocolo
- [RFC 6238 — TOTP](https://datatracker.ietf.org/doc/html/rfc6238) — el estándar detrás del 2FA

---

## 📄 Licencia

Este proyecto está bajo la licencia **MIT** — puedes usarlo, modificarlo y compartirlo libremente.

---

<p align="center">
  Desarrollado con fines educativos ☕<br/>
  <strong>Java 21 · Spring Boot · Spring Security · OAuth2 · JWT · 2FA</strong>
</p>