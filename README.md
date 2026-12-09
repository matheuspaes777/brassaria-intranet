# Intranet Brassaria Internacional

Projeto acadêmico: Spring Boot 3.3.5 (Java 17) + JPA/Hibernate + PostgreSQL 16 + front-end HTML/CSS/JS puro.

![Tela inicial](docs/home.png)

![Login](docs/login.png)

**[Explicação completa do back-end](docs/BACKEND.md)**

## Funcionalidades
- Home com os 3 últimos eventos, portfólio com filtros, pesquisa, Missão/Visão/Valores.
- **Cliente:** cria conta, compra pelo carrinho (pagamento na retirada), favorita bebidas e se inscreve em eventos.
- **Admin:** cadastra bebidas e eventos com imagem e acompanha as inscrições e os pedidos.

## Contas de demonstração
| Perfil | Login | Senha |
|---|---|---|
| Administrador | `admin` | definida por você (veja abaixo) |
| Cliente | `cliente` | `cliente123` |

A senha do admin não fica no repositório. Crie um arquivo `segredo.properties` na raiz com `app.admin-senha=sua-senha` (ou use a variável `APP_ADMIN_SENHA`). Sem isso, uma senha é gerada e aparece no console ao iniciar.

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
- Login: http://localhost:8080/login.html (contas acima)

Para outro endereço de banco, defina as variáveis `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` e `DB_PASSWORD`.

## Arquitetura
```
model/       Entidades JPA: Bebida, Evento, Usuario, Institucional, Pedido, ItemPedido (favorito e inscricao são N:N)
repository/  Spring Data JPA
dto/         Records de entrada/saída (validação com Bean Validation)
service/     Regras de negócio + FileStorageService (upload em /uploads)
controller/  Endpoints REST
config/      Segurança (interceptor, perfis, BCrypt), uploads e contas iniciais
static/      index.html, login.html, admin.html, JS, CSS e img/ (fotos do Unsplash editadas com a marca)
```

## API
| Método | Rota | Acesso |
|---|---|---|
| GET | `/api/institucional` → Missão, Visão e Valores | público |
| POST | `/api/auth/login`, `/api/auth/cadastro` → `{token, login, nome, perfil}` | público |
| POST | `/api/auth/logout` | token |
| GET | `/api/minha-conta` → favoritas e inscrições | logado |
| PUT, DELETE | `/api/minha-conta/favoritas/{id}`, `/api/minha-conta/eventos/{id}` | logado |
| POST, GET | `/api/minha-conta/pedidos` → comprar e ver os próprios pedidos | logado |
| GET | `/api/admin/resumo`, `/api/admin/pedidos` | admin |
| GET | `/api/bebidas[?nome=]`, `/api/bebidas/{id}` | público |
| POST, PUT, DELETE | `/api/bebidas`, `/api/bebidas/{id}` (JSON) | admin |
| POST | `/api/bebidas/{id}/imagem` (multipart, campo `imagem`) | admin |
| GET | `/api/eventos[?titulo=]`, `/api/eventos/ultimos`, `/api/eventos/{id}` | público |
| POST, PUT, DELETE | `/api/eventos`, `/api/eventos/{id}` (JSON) | admin |
| POST | `/api/eventos/{id}/imagem` (multipart) | admin |
| GET | `/api/pesquisa?q=` → `{bebidas, eventos}` | público |

Rotas com token exigem o header `Authorization: Bearer <token>`.

## Limitações (escopo acadêmico)
- As tabelas são recriadas e o `data.sql` é reaplicado a cada início (`create-drop`); as imagens ficam em `uploads/`.
- Senhas com hash BCrypt; o token vale 8 horas e fica em memória (perdido ao reiniciar).
- Upload aceita apenas JPG, PNG, GIF e WEBP, até 5 MB.
