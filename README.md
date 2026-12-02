# Intranet Brassaria Internacional

Projeto acadêmico: Spring Boot 3 (Java 17) + JPA/H2 + front-end HTML/CSS/JS puro.

## Como rodar

### Opção 1: sem instalar nada (Windows, para apresentação)
Baixe **Brassaria-Apresentacao.zip** em [Releases](https://github.com/matheuspaes777/brassaria-intranet/releases/latest), extraia e dê dois cliques em `INICIAR.bat`. O Java já vem embutido; o navegador abre sozinho.

### Opção 2: pelo código (precisa só do JDK 17+, o Maven baixa sozinho)
```bash
mvnw.cmd spring-boot:run     # Windows
./mvnw spring-boot:run       # Linux/Mac
mvnw.cmd test                # testes da API
```
- Site: http://localhost:8080
- Admin: http://localhost:8080/admin.html — login **admin** / senha **admin123**
- Banco H2: http://localhost:8080/h2-console — JDBC URL `jdbc:h2:mem:brassaria`, usuário `sa`, sem senha

## Arquitetura
```
model/       Entidades JPA: Bebida, Evento, Usuario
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
- Banco em memória: os dados voltam ao `data.sql` a cada reinício; as imagens ficam em `uploads/`.
- Senha em texto puro e token sem expiração, guardado em memória (perdido ao reiniciar).
- Upload aceita apenas JPG, PNG, GIF e WEBP, até 5 MB.
