# Back-end explicado

Java 17, Spring Boot 3.3.5, Spring Data JPA (Hibernate), PostgreSQL 16, Maven.

## 1. Arquitetura em camadas

```
Navegador (fetch) → AuthInterceptor → Controller → Service → Repository → Hibernate → Banco
                                          ↑            ↓
                                         DTO  ←──→  Model (Entity)
```

| Camada | Pacote | Responsabilidade | Não faz |
|---|---|---|---|
| Controller | `controller` | Recebe o HTTP, valida a entrada, devolve status e JSON | regra de negócio |
| Service | `service` | Regras de negócio e transações | saber de HTTP/telas |
| Repository | `repository` | Acesso ao banco (interfaces do Spring Data) | regra de negócio |
| Model | `model` | Entidades JPA, ou seja, as tabelas | ser exposta na API |
| DTO | `dto` | Formato de entrada e saída da API | persistir |
| Config | `config` | Segurança, uploads, contas iniciais | |

## 2. Banco de dados

```
usuario (id, nome, login ÚNICO, senha[hash], perfil)
bebida  (id, nome, tipo, teor_alcoolico, descricao, imagem_url, preco)
evento  (id, titulo, descricao, data_evento, imagem_url, data_cadastro)
institucional (id, chave ÚNICA, titulo, texto)
pedido      (id, usuario_id → usuario, criado_em)                         N:1
item_pedido (id, pedido_id → pedido, bebida_id → bebida, quantidade, preco_unitario)   1:N

favorito  (bebida_id → bebida, usuario_id → usuario)   N:N
inscricao (evento_id → evento, usuario_id → usuario)   N:N
```

- **ORM:** o Hibernate converte `@Entity` em tabela e objeto em linha.
- `@Id` + `@GeneratedValue(IDENTITY)`: o banco gera o id.
- `@ManyToMany` + `@JoinTable`: cria a tabela de junção. `Bebida` e `Evento` são os donos do relacionamento, por isso excluir um deles apaga também as linhas de junção.
- `@Enumerated(STRING)`: grava `ADMIN`/`CLIENTE` como texto.
- `@PrePersist`: preenche `dataCadastro` antes do INSERT.
- `ddl-auto=create-drop`: as tabelas são criadas a cada início e o `data.sql` popula os exemplos (ambiente de demonstração).

## 3. Spring: conceitos usados

- **Inversão de controle / injeção de dependência:** o Spring cria os objetos (`@Service`, `@RestController`, `@Component`) e entrega pelo construtor. `@RequiredArgsConstructor` (Lombok) gera esse construtor.
- **Spring Data JPA:** o nome do método vira SQL. `findTop3ByOrderByDataCadastroDesc` = os 3 últimos cadastrados. `existsByLogin`, `countByPerfil`, `findByParticipantesId` seguem a mesma regra.
- **`@EntityGraph`:** busca eventos e participantes numa consulta só, evitando o problema N+1.
- **`@Transactional`:** tudo ou nada. Em `MinhaContaService`, basta alterar a coleção: o Hibernate detecta a mudança e grava no commit (*dirty checking*).
- **`open-in-view=false`:** o banco só é acessado dentro da camada de serviço/repositório.
- **Bean Validation:** `@Valid` no controller aplica `@NotBlank`, `@Size`, `@Pattern` dos DTOs.

## 4. Autenticação e autorização

1. `POST /api/auth/login` procura o usuário e compara a senha com `BCrypt.matches`. A senha nunca é guardada em texto: só o hash, com *salt*.
2. Se confere, gera um token aleatório (UUID) guardado em memória com usuário, perfil e validade de 8 horas.
3. O navegador envia `Authorization: Bearer <token>`.
4. O `AuthInterceptor` roda antes do controller:
   - GET é público;
   - POST/PUT/DELETE exigem **ADMIN**;
   - `@AreaLogada` libera para qualquer usuário logado;
   - `@SomenteAdmin` protege até o GET.
5. Sem token: **401** (não sei quem é você). Cliente tentando administrar: **403** (sei quem é, mas não pode).

O cadastro público sempre cria `CLIENTE`. Em `/api/minha-conta`, o id vem da sessão e não da URL, então um cliente não altera os dados de outro.

## 5. Exemplo completo: cliente se inscreve em um evento

1. Front: `fetch PUT /api/minha-conta/eventos/4` com o token.
2. `AuthInterceptor`: valida o token e coloca `usuarioId` na requisição.
3. `MinhaContaController.inscrever`: repassa ao service.
4. `MinhaContaService.inscrever` (`@Transactional`): busca o evento (404 se não existir) e adiciona o usuário em `participantes`, sem duplicar.
5. No commit, o Hibernate faz `INSERT INTO inscricao`.
6. Resposta **204 No Content**.

## Compra (carrinho e pedidos)

O carrinho fica só no navegador. Ao finalizar, o front envia `POST /api/minha-conta/pedidos` com **o id e a quantidade** de cada bebida.

1. `AuthInterceptor`: exige login.
2. `@Valid` confere o `PedidoRequest`: carrinho não vazio, quantidade de 1 a 99 e confirmação de maioridade.
3. `PedidoService` (`@Transactional`): busca cada bebida no banco e usa **o preço do servidor**, nunca o da tela, para o cliente não conseguir alterar valores.
4. `cascade = ALL` grava o pedido e os itens juntos: ou salva tudo, ou nada.
5. Resposta **201** com o total. O admin vê os pedidos em `GET /api/admin/pedidos`.

**Por que `preco_unitario` no item?** Para o pedido antigo não mudar quando o preço mudar.
**Por que `BigDecimal`?** `double` erra centavos.
**Excluir bebida já vendida?** O sistema recusa com **409**, para não quebrar o histórico.
Não há pagamento: o pedido é registrado para retirada.

## 6. Erros e status HTTP

`TratadorDeErros` (`@RestControllerAdvice`) padroniza `{ "status": 404, "mensagem": "Evento não encontrado" }`.

200 OK · 201 criado · 204 sem conteúdo · 400 validação · 401 sem login · 403 sem permissão · 404 não existe · 409 login em uso ou bebida já vendida · 413 imagem grande.

## 7. Upload de imagem

`MultipartFile`; só JPG, PNG, GIF e WEBP até 5 MB; a extensão vem do tipo permitido (nunca do nome enviado) e o arquivo recebe um nome UUID. Isso evita envio de HTML/script e *path traversal*.

## 8. Testes

`ApiTest` usa `@SpringBootTest` + `MockMvc`, com H2 em memória: login, permissões, 3 últimos eventos, pesquisa, CRUD com upload, cadastro de cliente e relacionamentos. Rodar: `mvnw.cmd test`.

## Cada arquivo, um por um

Todos em `src/main/java/com/brassaria/intranet/`.

### Início
| Arquivo | O que faz |
|---|---|
| `IntranetApplication` | Método `main`. `@SpringBootApplication` liga a configuração automática e procura os componentes do pacote. |

### model (as tabelas)
| Arquivo | O que faz |
|---|---|
| `Usuario` | Conta: nome, login único, hash da senha e perfil. |
| `Perfil` | Enum com os dois papéis: `ADMIN` e `CLIENTE`. |
| `Bebida` | Item do portfólio; guarda quem favoritou (N:N, tabela `favorito`). |
| `Evento` | Evento da empresa; guarda os inscritos (N:N, tabela `inscricao`) e a data de cadastro. |
| `Institucional` | Textos de destaque, Missão, Visão e Valores. |
| `Pedido`, `ItemPedido` | A compra e suas linhas (bebida, quantidade e preço pago). |

### repository (acesso ao banco)
Interfaces que estendem `JpaRepository`: já vêm com `save`, `findById`, `findAll` e `delete`. O Spring cria a implementação.

| Arquivo | Consultas próprias |
|---|---|
| `UsuarioRepository` | buscar por login, saber se o login existe, contar por perfil |
| `BebidaRepository` | buscar por parte do nome, favoritas de um usuário |
| `EventoRepository` | 3 últimos cadastrados, por título, inscritos de um usuário, eventos com participantes |
| `InstitucionalRepository` | textos na ordem do id |
| `PedidoRepository` | pedidos de um cliente, todos os pedidos, saber se a bebida já foi vendida |

### dto (o que trafega na API)
| Arquivo | O que faz |
|---|---|
| `BebidaDTO`, `EventoDTO` | Entrada e saída; `from()` converte entidade em DTO e `aplicar()` copia os campos para a entidade. |
| `InstitucionalDTO` | Saída dos textos institucionais. |
| `LoginRequest`, `LoginResponse` | Pedido de login e resposta com token, nome e perfil. |
| `CadastroRequest` | Cadastro de cliente com as regras de validação. |
| `MinhaContaResponse` | Ids das favoritas e dos eventos do usuário. |
| `ResumoResponse` | Números do painel do administrador. |
| `PesquisaResponse` | Resultado da busca: bebidas e eventos. |
| `PedidoRequest`, `PedidoResponse` | Itens do carrinho na entrada; pedido com total na saída. |
| `ErroResponse` | Formato padrão de erro. |

### service (regras de negócio)
| Arquivo | O que faz |
|---|---|
| `AuthService` | Login, cadastro, sessão e logout; confere o hash da senha e controla a validade do token. |
| `BebidaService`, `EventoService` | Listar, pesquisar, criar, alterar, excluir e trocar imagem; lançam 404 se não existir. |
| `MinhaContaService` | Favoritar e se inscrever, sem duplicar. |
| `AdminService` | Monta o resumo do painel. |
| `PedidoService` | Registra a compra com o preço do banco e lista os pedidos. |
| `InstitucionalService` | Lista os textos. |
| `FileStorageService` | Valida, salva e apaga arquivos de imagem. |

### controller (endpoints)
| Arquivo | Rotas |
|---|---|
| `AuthController` | `/api/auth` (login, cadastro, logout) |
| `BebidaController` | `/api/bebidas` |
| `EventoController` | `/api/eventos` |
| `InstitucionalController` | `/api/institucional` |
| `PesquisaController` | `/api/pesquisa` |
| `MinhaContaController` | `/api/minha-conta` (usuário logado) |
| `AdminController` | `/api/admin` (só administrador) |
| `TratadorDeErros` | Transforma exceções em respostas JSON com o status certo. |

### config
| Arquivo | O que faz |
|---|---|
| `AuthInterceptor` | Roda antes dos controllers e decide: libera, 401 ou 403. |
| `AreaLogada`, `SomenteAdmin` | Anotações que marcam o nível de acesso de um controller. |
| `WebConfig` | Registra o interceptor e publica a pasta `/uploads`. |
| `SenhaConfig` | Fornece o `PasswordEncoder` (BCrypt). |
| `UsuariosIniciais` | Cria as contas de demonstração na primeira execução. |

### resources
| Arquivo | O que faz |
|---|---|
| `application.properties` | Porta, conexão PostgreSQL, JPA e limite de upload. |
| `application-h2.properties` | Perfil sem instalação, com banco em memória. |
| `data.sql` | Dados de exemplo. |
| `static/` | Front-end, que só conversa com o back-end pela API. |

## 9. Perguntas prováveis

**PUT x POST?** POST cria; PUT altera/define um recurso e pode ser repetido sem duplicar (idempotente).

**Por que DTO?** Não expõe a senha nem as coleções da entidade e impede o cliente de alterar campos como `imagemUrl` ou `perfil`.

**Por que `record`?** Classe imutável de dados, sem código repetitivo.

**É REST?** Sim: recursos em URLs, verbos HTTP, status corretos e JSON.

**Por que H2 e PostgreSQL?** PostgreSQL é o banco do projeto. O perfil `h2` permite demonstrar sem instalar servidor; o código é o mesmo, porque quem fala com o banco é o JPA.

**O que melhoraria?** Spring Security com JWT, migrações com Flyway, paginação e sessões fora da memória.
