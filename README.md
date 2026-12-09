# Intranet Brassaria Internacional

Projeto acadêmico: Spring Boot 3.3.5 (Java 17) + JPA/Hibernate + PostgreSQL 16 + front-end HTML/CSS/JS puro.

![Tela inicial](docs/home.png)

![Painel administrativo](docs/admin.png)

## Jeito rápido (sem Docker, para apresentar)
Com o JDK 17+ instalado, dê dois cliques em `INICIAR.bat` (usa o banco H2 em memória).

## Publicar na internet
No [Render](https://render.com): **New > Blueprint** e escolha este repositório. O `render.yaml` cria o PostgreSQL e o site.

## Pré-requisitos
- JDK 17+ (o Maven é baixado pelo wrapper `mvnw`)
- Docker Desktop (para subir o PostgreSQL)

## Como rodar

### 1. Subir o PostgreSQL
```bash
docker compose up -d
```
Cria o banco `brassaria` na porta 5432 (usuário `postgres`, senha `postgres`).

### 2. Subir a aplicação
```bash
mvnw.cmd spring-boot:run     # Windows
./mvnw spring-boot:run       # Linux/Mac
mvnw.cmd test                # testes da API (usam H2 em memória, sem precisar do Docker)
```
- Site: http://localhost:8080
- Admin: http://localhost:8080/admin.html — login **admin** / senha **admin123**

Para outro endereço de banco, defina as variáveis `DB_URL`, `DB_USER` e `DB_PASSWORD`.

## Arquitetura
```
model/       Entidades JPA: Bebida, Evento, Usuario, Institucional
repository/  Spring Data JPA
dto/         Records de entrada/saída (validação com Bean Validation)
service/     Regras de negócio + FileStorageService (upload em /uploads)
controller/  Endpoints REST
config/      WebConfig (serve /uploads/**) e AuthInterceptor (token)
static/      index.html, admin.html, style.css, script.js, admin.js
```

## API
| Método | Rota | Acesso |
|---|---|---|
| GET | `/api/institucional` → Missão, Visão e Valores | público |
| POST | `/api/auth/login` → `{token, login}` | público |
| GET | `/api/bebidas[?nome=]`, `/api/bebidas/{id}` | público |
| POST, PUT, DELETE | `/api/bebidas`, `/api/bebidas/{id}` (JSON) | token |
| POST | `/api/bebidas/{id}/imagem` (multipart, campo `imagem`) | token |
| GET | `/api/eventos[?titulo=]`, `/api/eventos/ultimos`, `/api/eventos/{id}` | público |
| POST, PUT, DELETE | `/api/eventos`, `/api/eventos/{id}` (JSON) | token |
| POST | `/api/eventos/{id}/imagem` (multipart) | token |
| GET | `/api/pesquisa?q=` → `{bebidas, eventos}` | público |

Rotas com token exigem o header `Authorization: Bearer <token>`.

## Limitações (escopo acadêmico)
- As tabelas são recriadas e o `data.sql` é reaplicado a cada início (`create-drop`); as imagens ficam em `uploads/`.
- Senha em texto puro e token sem expiração, guardado em memória (perdido ao reiniciar).
- Upload aceita apenas JPG, PNG, GIF e WEBP, até 5 MB.
