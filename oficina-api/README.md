# Oficina API

API REST para gestão de oficina mecânica, desenvolvida como entrega do **Exame de Suficiência** do curso de Tecnologia em Desenvolvimento de Sistemas.

O sistema modela o fluxo real de uma oficina: cadastro de clientes e veículos, abertura de Ordens de Serviço com peças e serviços, registro de pagamentos e mudança de status, com autenticação por token JWT e perfis de acesso diferenciados.

---

## Tecnologias utilizadas

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.4 |
| Persistência | Spring Data JPA / Hibernate |
| Banco de dados | PostgreSQL 16+ |
| Versionamento de BD | Flyway |
| Segurança | Spring Security + JWT (`jjwt 0.12`) |
| Hash de senha | BCrypt |
| Validação | Bean Validation (Jakarta) |
| Build | Maven 3.9+ |
| Utilitário | Lombok |

---

## Estrutura do projeto

```
src/main/java/com/oficina/api/
├── OficinaApiApplication.java      # classe main
├── config/                          # PasswordConfig, SecurityConfig
├── controller/                      # endpoints REST (11 controllers)
├── dto/                             # 28 records de Request e Response
├── entity/                          # 12 entidades JPA
├── enums/                           # Role, StatusOS, TipoItem, FormaPagamento
├── exception/                       # GlobalExceptionHandler + 2 exceptions
├── repository/                      # 12 interfaces JpaRepository
├── security/                        # JwtService, JwtAuthenticationFilter, UserDetailsServiceImpl
└── service/                         # 10 services com regra de negócio

src/main/resources/
├── application.properties           # datasource + JPA + Flyway + JWT
└── db/migration/                    # V0, V1, V2 (Flyway)
```

**Arquitetura em camadas:** controller → service → repository → entity. Cada camada conversa apenas com a imediatamente abaixo. Services retornam DTOs; controllers são finos.

---

## Entidades (12)

| Entidade | Função no domínio |
|---|---|
| Cliente | Quem leva o veículo |
| Veículo | O que é consertado |
| Endereço | Endereço de cliente/fornecedor (tabela auxiliar) |
| Categoria | Agrupa peças e serviços (Motor, Freios, Elétrica…) |
| Peça | Item físico de estoque |
| Serviço | Mão-de-obra |
| Mecânico | Quem executa o serviço |
| Fornecedor | De onde vem a peça |
| Usuário | Quem usa o sistema (login + perfil) |
| OrdemServico | Agregado central — abre quando o veículo chega |
| ItemOS | Peça ou serviço incluído na OS |
| Pagamento | Como o cliente quitou a OS |

---

## Como rodar

### Pré-requisitos

- **Java 21** (`java -version`)
- **Maven 3.9+** (`mvn -version`)
- **PostgreSQL 16+** rodando localmente na porta `5432`

### 1. Configurar o banco

Criar um banco vazio chamado `oficina`. Exemplos:

**Via psql:**
```bash
createdb oficina
```

**Ou diretamente no PostgreSQL:**
```sql
CREATE DATABASE oficina;
```

> O Flyway cuida das tabelas — você só precisa do banco vazio.

### 2. Ajustar credenciais (se necessário)

O arquivo `src/main/resources/application.properties` está configurado com:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/oficina
spring.datasource.username=lucassilvamaues
spring.datasource.password=
```

Ajuste `username` e `password` conforme seu ambiente.

### 3. Rodar a aplicação

```bash
cd oficina-api
mvn spring-boot:run
```

Na primeira execução o Flyway aplica V0, V1 e V2 automaticamente. A API sobe em `http://localhost:8080`.

### 4. Confirmar que está no ar

```bash
curl http://localhost:8080/categorias
# Esperado: HTTP 401 {"status":401,"detail":"Token ausente ou invalido"}
```

Se recebeu 401, está tudo certo — todos os endpoints (exceto `/auth/login`) exigem token.

---

## Usuário inicial

A migration `V2__seed_inicial.sql` cria automaticamente um usuário administrador:

| Campo | Valor |
|---|---|
| Email | `admin@oficina.com` |
| Senha | `admin123` |
| Perfil | `ADMIN` |

A senha está armazenada no banco como hash BCrypt (`$2a$10$...`). **Para produção, troque essa senha antes de subir.**

---

## Autenticação e uso do token JWT

### 1. Fazer login

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@oficina.com","senha":"admin123"}'
```

**Resposta:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "email": "admin@oficina.com",
  "role": "ADMIN",
  "expiraEmMs": 86400000
}
```

### 2. Enviar o token nas próximas requisições

Adicione o header `Authorization: Bearer <token>` em todas as chamadas:

```bash
curl http://localhost:8080/clientes \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

### Validade do token

24 horas (configurável em `jwt.expiration-ms` no `application.properties`).

### Perfis de acesso

Três perfis modelados: `ADMIN`, `ATENDENTE`, `MECANICO`.

| Operação | Quem pode |
|---|---|
| `POST /auth/login` | Público (qualquer um) |
| Qualquer rota `/usuarios/**` | Apenas `ADMIN` |
| `DELETE` em qualquer recurso | Apenas `ADMIN` |
| Todo o resto (cadastros, consultas, atualizações) | Qualquer perfil autenticado |

Quando uma operação não permitida é tentada, a API responde **403 Forbidden** com mensagem clara.
Quando o token está ausente ou inválido, responde **401 Unauthorized**.

---

## Endpoints principais

A coleção completa está em `../postman/oficina-api.postman_collection.json`. Resumo:

### Autenticação
- `POST /auth/login` — login (público)

### Cadastros simples (CRUD + busca específica)
Cada entidade tem `POST`, `GET` (lista), `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, mais buscas específicas:

- `/clientes` — busca por nome, busca por CPF/CNPJ
- `/veiculos` — busca por placa, busca por cliente
- `/enderecos`
- `/categorias` — busca por nome
- `/pecas` — busca por nome, por categoria, por fornecedor
- `/servicos` — busca por nome, por categoria
- `/mecanicos` — ativos, busca por especialidade
- `/fornecedores` — busca por CNPJ, por razão social
- `/usuarios` — busca por email (apenas ADMIN)

### Ordem de Serviço (recurso central)
- `POST /ordens-servico` — abrir OS
- `GET /ordens-servico` — listar
- `GET /ordens-servico/{id}` — detalhe com itens e pagamentos
- `GET /ordens-servico/numero/{numero}` — busca pelo número (`OS-2026-00001`)
- `GET /ordens-servico/status/{status}` — busca por status
- `GET /ordens-servico/cliente/{clienteId}` — todas do cliente
- `GET /ordens-servico/veiculo/{veiculoId}` — todas do veículo
- `GET /ordens-servico/periodo?inicio=...&fim=...` — busca por data
- `PUT /ordens-servico/{id}` — atualizar
- `PUT /ordens-servico/{id}/status` — mudar status (ABERTA → CONCLUIDA, por exemplo)
- `DELETE /ordens-servico/{id}` — excluir (ADMIN)

Sub-recursos da OS:
- `POST /ordens-servico/{id}/itens` — adicionar peça ou serviço
- `GET /ordens-servico/{id}/itens` — listar itens
- `DELETE /ordens-servico/{id}/itens/{itemId}` — remover item (ADMIN)
- `POST /ordens-servico/{id}/pagamentos` — registrar pagamento
- `GET /ordens-servico/{id}/pagamentos` — listar pagamentos
- `DELETE /ordens-servico/{id}/pagamentos/{pagamentoId}` — remover pagamento (ADMIN)

---

## Formato de resposta de erro

Todas as respostas de erro seguem o padrão **RFC 7807** (`application/problem+json`):

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Cliente com id 9999 nao encontrado(a)",
  "instance": "/clientes/9999",
  "timestamp": "2026-05-23T10:15:30"
}
```

Mapeamento de erros:
- **400** — validação Bean Validation ou regra de negócio violada
- **401** — token ausente/inválido ou credenciais erradas
- **403** — perfil insuficiente para o recurso
- **404** — recurso não encontrado
- **409** — violação de integridade no banco (ex.: FK RESTRICT)

---

## Resetar o banco

Se quiser zerar para testar tudo do zero:

```bash
psql oficina -c "DROP SCHEMA public CASCADE; CREATE SCHEMA public;"
```

Na próxima inicialização, o Flyway reaplica V0, V1 e V2.

---

## Coleção Postman

A pasta `../postman/` contém:

- `oficina-api.postman_collection.json` — todos os endpoints organizados em pastas
- `oficina-local.postman_environment.json` — variáveis (`baseUrl`, `token` capturado automaticamente no login)

**Como importar:**
1. Abra o Postman.
2. Import → escolha os dois arquivos JSON.
3. Selecione o environment `oficina-local` no canto superior direito.
4. Rode primeiro o request **`00 Auth → Login admin`** — o script de Tests captura o token automaticamente.
5. Os demais requests usam `Authorization: Bearer {{token}}` automaticamente.

A pasta **`Fluxos completos`** simula um cenário real (cria endereço → cliente → veículo → OS → adiciona itens → pagamento → conclui) — é o que vale rodar primeiro em uma máquina nova para validar tudo.

A pasta **`Caminhos de erro`** mostra os cenários 400/401/403/404/409.

---

## Decisões técnicas relevantes

Resumo das principais decisões:

- **`spring.jpa.open-in-view=false`** — desligado por boa prática; mapping para DTO acontece dentro do service com a transação aberta.
- **`ProblemDetail` (RFC 7807)** — padrão oficial de respostas de erro do Spring 6.
- **`@SequenceGenerator` + `@PrePersist`** na `OrdemServico` — necessário para gerar o número `OS-YYYY-NNNNN` baseado no ID antes do INSERT.
- **CHECK constraints no banco** — validação em duas camadas (Bean Validation no Java + CHECK no PostgreSQL).
- **DTOs como `record`** — imutáveis, sem boilerplate.
- **Stateless JWT** — sem sessão no servidor; o token é auto-contido.

---

## Próximos passos (fora do escopo do exame)

- Paginação (`Page<X>` + `Pageable`) nas listagens.
- OpenAPI/Swagger UI via `springdoc-openapi`.
- Testes automatizados com JUnit + Testcontainers.
- Spring Boot Actuator (`/actuator/health`) para observabilidade.
- Profiles separados (`dev`, `prod`) com configurações distintas.
- Logs estruturados em JSON.

---

## Referências e materiais consultados

Materiais usados como apoio para o desenvolvimento e tomada de decisões técnicas:

**Material didático**
- Material da disciplina disponibilizado pelo professor.

**Documentação oficial**
- [Spring Boot Reference Documentation](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [Spring Framework Reference](https://docs.spring.io/spring-framework/reference/)
- [Spring Data JPA Reference](https://docs.spring.io/spring-data/jpa/reference/)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Flyway Documentation](https://documentation.red-gate.com/fd/)
- [PostgreSQL 16 Documentation](https://www.postgresql.org/docs/16/)
- [Jakarta Bean Validation 3.0](https://jakarta.ee/specifications/bean-validation/3.0/)
- [Hibernate ORM User Guide](https://docs.jboss.org/hibernate/orm/6.6/userguide/html_single/Hibernate_User_Guide.html)

**Bibliotecas externas**
- [JJWT (Java JWT) 0.12.x](https://github.com/jwtk/jjwt) — geração e validação de tokens.
- [Lombok](https://projectlombok.org/) — redução de boilerplate em entidades.

**Padrões e especificações**
- [RFC 7807 — Problem Details for HTTP APIs](https://datatracker.ietf.org/doc/html/rfc7807) — formato das respostas de erro (`ProblemDetail`).
- [RFC 7519 — JSON Web Token (JWT)](https://datatracker.ietf.org/doc/html/rfc7519) — formato do token de autenticação.
