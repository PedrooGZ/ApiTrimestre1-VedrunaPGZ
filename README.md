# ApiTrimestre1-VedrunaPGZ

API REST desarrollada con Spring Boot, con frontend estatico para gestionar:

Proyectos

Developers

Tecnologias

Status

Arquitectura limpia basada en DTOs + Converter y frontend HTML/CSS/JS.

🧱 Arquitectura general
🔧 Backend (Spring Boot)

Spring Boot (Web + JPA)

Hibernate / JPA

MySQL

DTOs (Basic + Full)

Converter centralizado (Entity ⇄ DTO)

Controladores REST versionados (/api/v1/...)

🌐 Frontend (static)

HTML + CSS + JavaScript (sin frameworks)

Servido desde: src/main/resources/static

CRUDs completos para:

projects

developers

technologies

status

📡 Endpoints principales (v1)
📁 Projects

GET /api/v1/projects → lista (Full DTO)

GET /api/v1/projects/id/{id} → detalle

GET /api/v1/projects/search/{word} → busqueda

POST /api/v1/projects → crear

PUT /api/v1/projects/{id} → actualizar

DELETE /api/v1/projects/{id} → borrar

👨‍💻 Developers

GET /api/v1/developers → lista (Basic DTO)

GET /api/v1/developers/{id} → detalle (Full DTO)

GET /api/v1/developers/search/{name} → busqueda

POST /api/v1/developers → crear

PUT /api/v1/developers/{id} → actualizar

DELETE /api/v1/developers/{id} → borrar

🛠 Technologies

GET /api/v1/technologies → lista (Basic DTO)

GET /api/v1/technologies/search/{name} → busqueda

POST /api/v1/technologies → crear

DELETE /api/v1/technologies/{id} → borrar

🏷 Status

GET /api/v1/status → lista

GET /api/v1/status/{id} → detalle

GET /api/v1/status/search/{name} → busqueda

POST /api/v1/status → crear

PUT /api/v1/status/{id} → actualizar

DELETE /api/v1/status/{id} → borrar

🎨 Frontend (static)

Estructura del frontend:

static/
├ index.html → pagina principal
├ style.css → estilos globales
├ projects/ → lista / busqueda / crear / editar / borrar
├ developers/ → lista / busqueda / crear / editar / borrar
├ technologies/ → lista / busqueda / crear / borrar
└ status/ → lista / busqueda / crear / editar / borrar

Frontend basado en fetch() para consumir la API.
Sin acentos para evitar problemas de encoding.

📦 DTOs y Converter
🎯 Basic DTOs

Solo campos clave: id, nombre, imagen, etc.

🎯 Full DTOs

Incluyen listas de Basic DTOs:

developersWorking

technologiesUsed

status

🔄 Converter

Funciones clave:

Mapea Entidad → DTO

Mapea DTO → Entidad

Null-safe

Evita ciclos JPA

No carga relaciones pesadas

Ejemplo conceptual:

ProjectBasicDto: id, name, picture

ProjectFullDto: datos completos + developers (Basic) + technologies (Basic) + status

🔗 Relaciones y sincronizacion

En operaciones de proyecto:

Se reciben IDs de developers, technologies y status

Se reconstruyen las entidades

Se sincroniza el lado inverso:

Project.developersWorking

Project.technologiesUsed

Developer.projects

Technology.projects

La logica principal esta en ProjectServiceImpl.

🧭 Diagrama ER

 ┌───────────────────────────┐
 │          STATUS           │
 ├───────────────────────────┤
 │ status_id (PK)            │
 │ status_name               │
 └───────────────┬───────────┘
                 │ 1:N
                 │
                 ▼
 ┌──────────────────────────────────────────────────┐
 │                    PROJECTS                      │
 ├──────────────────────────────────────────────────┤
 │ project_id (PK)                                  │
 │ project_name                                     │
 │ description                                      │
 │ start_date                                       │
 │ end_date                                         │
 │ repository_url                                   │
 │ demo_url                                         │
 │ picture                                          │
 │ status_status_id (FK → STATUS.status_id)         │
 └───────────────┬─────────────────────┬────────────┘
                 │                     │
              N:M                   N:M
                 │                     │
                 ▼                     ▼
     ┌──────────────────────┐   ┌───────────────────────┐
     │ DEVELOPERS_WORKED_   │   │ TECHNOLOGIES_USED_IN_ │
     │     ON_PROJECTS      │   │       PROJECTS        │
     ├──────────────────────┤   ├───────────────────────┤
     │ developers_dev_id (FK)│  │ technologies_tech_id(FK)│
     │ projects_project_id(FK)│ │ projects_project_id(FK) │
     └───────────┬──────────┘   └──────────┬────────────┘
                 │                         │
                 │                         │
                 │                         │
        N:M      │                         │     N:M
                 │                         │
                 ▼                         ▼

     ┌───────────────────────────┐      ┌────────────────────────┐
     │        DEVELOPERS         │      │      TECHNOLOGIES      │
     ├───────────────────────────┤      ├────────────────────────┤
     │ dev_id (PK)               │      │ tech_id (PK)           │
     │ dev_name                  │      │ tech_name              │
     │ dev_surname               │      └────────────────────────┘
     │ email                     │
     │ linkedin_url              │
     │ github_url                │
     │ demo_url                  │
     └───────────────────────────┘


⚙ Configuracion y ejecucion

Configurar la base de datos en:
src/main/resources/application.yml

Ejecutar el backend:
mvn spring-boot:run

Abrir el frontend:
http://localhost:8080/

📝 Notas

Relaciones y listas tratadas con null-safety

Los DTOs protegen las entidades JPA

El frontend evita acentos para evitar encoding

Proyecto creado con enfoque didactico: claro, simple y ampliable
