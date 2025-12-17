# Sece Santa Bot

Bot de Telegram desarrollado con Spring Boot para la gestión de expedientes y documentos del sistema Sece Santa.

## Descripción del Proyecto

**Sece Santa Bot** es un bot de Telegram diseñado para facilitar el acceso y consulta de información del sistema de expedientes del Poder Judicial de Santa. El bot permite a los usuarios consultar expedientes, descargar documentos y generar reportes de manera rápida y sencilla a través de Telegram.

### Funcionalidades Principales

- **Consulta de Expedientes**: Búsqueda de expedientes por número de expediente o DNI del imputado, con filtros por materia (Penal, Familia, Laboral, Civil, Extinción).

- **Descarga de Documentos**:
  - **Actas de Audiencia**: Descarga de actas nuevas y antiguas
  - **Resoluciones**: Acceso a resoluciones judiciales
  - **Documentos Digitalizados**: Descarga de documentos escaneados
  - **Reportes de Depósitos**: Generación de reportes en PDF con JasperReports

- **Principio de Oportunidad (POP)**: Consulta y descarga de documentos relacionados con el principio de oportunidad mediante DNI del imputado.

- **Gestión de Usuarios**: 
  - Registro mediante contacto de Telegram
  - Control de acceso basado en roles
  - Seguimiento de sesiones con timeout de inactividad

- **Mensajería Masiva**: Funcionalidad exclusiva para administradores para enviar mensajes masivos a todos los usuarios registrados.

- **Estadísticas**: Registro y seguimiento de consultas realizadas por los usuarios.

- **Especialista Legal**: Consulta del especialista legal asignado a un expediente.

El bot utiliza una arquitectura basada en estados para gestionar las conversaciones, permitiendo una experiencia de usuario fluida y estructurada. Los documentos se descargan desde servidores FTP, se procesan y se envían directamente al chat de Telegram del usuario.

## Requisitos Previos

- **Java 11** o superior
- **Maven 3.6+**
- **PostgreSQL** (base de datos)
- **Proyectos dependientes compilados e instalados en el repositorio Maven local**

## Dependencias Locales

Este proyecto depende de librerías locales que deben ser compiladas e instaladas en el repositorio Maven local (`~/.m2/repository`) antes de compilar este proyecto:

### 1. Proyecto Telegram

Para utilizar las funcionalidades de Telegram, es necesario compilar e instalar el proyecto `telegram-chat-bot-library`:

```bash
# Navegar al directorio del proyecto Telegram
cd /ruta/al/proyecto/telegram-chat-bot-library

# Compilar e instalar en el repositorio Maven local
mvn clean install
```

Esto instalará la librería `telegram-chat-bot-library-1.0-SNAPSHOT.jar` en el repositorio Maven local.

### 2. Proyecto Depósitos

De la misma manera, para utilizar las funcionalidades de depósitos, es necesario compilar e instalar el proyecto `DepositoLib`:

```bash
# Navegar al directorio del proyecto Depósitos
cd /ruta/al/proyecto/DepositoLib

# Compilar e instalar en el repositorio Maven local
mvn clean install
```

Esto instalará la librería `DepositoLib-1.0.jar` en el repositorio Maven local.

**Nota:** Si estos proyectos no están compilados e instalados previamente, la compilación de Sece Santa fallará con errores de dependencias no encontradas.

## Configuración

### Base de Datos

Configurar la conexión a PostgreSQL en `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/PJ_Bot
    username: PJBOT_ADM
    password: PJBOT_ADM125689$$#
```

### Bot de Telegram

Configurar las credenciales del bot en `src/main/resources/application.yml`:

```yaml
sece_santa:
  name: SECE_SantaBot
  apikey: TU_API_KEY_AQUI
  function: Sece Santa
```

## Compilación

Una vez que las dependencias locales estén instaladas, compilar el proyecto:

```bash
# Compilar el proyecto
mvn clean compile

# Empaquetar como WAR
mvn clean package
```

El archivo WAR se generará en `target/sece_santa.war`.

## Ejecución

### Como aplicación Spring Boot standalone:

```bash
mvn spring-boot:run
```

### Como WAR en un servidor de aplicaciones:

Desplegar el archivo `target/sece_santa.war` en un servidor de aplicaciones compatible (Tomcat, etc.).

La aplicación estará disponible en: `http://localhost:8082/sece_santa`

## Estructura del Proyecto

```
Sece_Santa-subir/
├── src/
│   ├── lib/                          # Librerías JAR locales
│   │   ├── DepositoLib-1.0.jar
│   │   ├── jconn4.jar
│   │   └── telegram-chat-bot-library-1.0-SNAPSHOT.jar
│   ├── main/
│   │   ├── java/
│   │   │   └── com/pj/
│   │   │       ├── bot/              # Clases del bot de Telegram
│   │   │       ├── persistence/      # Entidades, repositorios y servicios
│   │   │       ├── sijdb/            # Acceso a base de datos
│   │   │       └── util/             # Utilidades
│   │   └── resources/
│   │       └── application.yml       # Configuración
│   └── test/
├── pom.xml                           # Configuración Maven
└── README.md
```

## Tecnologías Utilizadas

- **Spring Boot 2.3.1**
- **Spring Data JPA**
- **PostgreSQL**
- **Telegram Bot API**
- **Maven**

## Notas Importantes

- Asegúrate de compilar e instalar los proyectos **Telegram** y **Depósitos** antes de compilar este proyecto.
- Las librerías JAR en `src/lib/` son referencias locales; las dependencias reales deben estar en el repositorio Maven local.
- El proyecto se empaqueta como WAR para despliegue en servidores de aplicaciones.


# sece-santa
# sece-santa
