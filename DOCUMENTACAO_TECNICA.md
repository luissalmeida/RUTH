# Documentação Técnica — Arquitetura e Classes (RUTH)

Este documento fornece uma visão aprofundada da arquitetura, do fluxo de dados e da responsabilidade de cada classe que compõe o sistema **RUTH (Restaurante Universitário: Ticket Hub)**.

---

## 1. Visão Geral da Arquitetura

O projeto adota uma **Arquitetura em Camadas (Layered Architecture)** sobre o ecossistema **Spring Boot 4.2.0 (Java 25)**, seguindo o padrão RESTful no back-end e servindo uma interface web estática (*Single Page Application* simulada em moldura mobile) diretamente pelo servidor embutido (Apache Tomcat).

### Fluxo de Execução de uma Requisição
1. **Front-end (`static/`):** Dispara chamadas assíncronas (`fetch`) em formato JSON para `/api/v1/...`.
2. **Camada Controller (`controller/`):** Recebe a requisição HTTP, desserializa o JSON usando `DTOs` e delega a execução para a camada de serviço.
3. **Camada Service (`service/`):** Aplica todas as regras de negócio (cálculo de tarifa, expiração de pagamento, bloqueio de avaliação sem ticket, etc.) e gerencia transações (`@Transactional`).
4. **Camada Repository (`repository/`):** Traduz chamadas Java em consultas SQL otimizadas via Spring Data JPA / Hibernate.
5. **Camada Model (`model/`):** Representa as 8 tabelas relacionais no banco **PostgreSQL (Neon.tech)**.
6. **Camada Exception (`exception/`):** Intercepta falhas de validação ou registros inexistentes, convertendo-os em respostas HTTP padronizadas (`400 Bad Request` ou `404 Not Found`).

---

## 2. Detalhamento por Pacote e Classe

### 2.1. Pacote Raiz (`ruth.demo`)

* **`DemoApplication.java`**
  * **Responsabilidade:** Ponto de entrada (*entry point*) da aplicação Spring Boot (`@SpringBootApplication`). Inicializa o contexto de injeção de dependências, configura automaticamente o JPA/Hibernate e sobe o servidor Tomcat na porta `8080`.

---

### 2.2. Camada de Configuração (`ruth.demo.config`)

* **`CorsConfig.java`**
  * **Responsabilidade:** Configura a política de *Cross-Origin Resource Sharing* (`WebMvcConfigurer`) para todos os endpoints `/api/**`, liberando métodos HTTP (`GET`, `POST`, `PUT`, `DELETE`, `PATCH`, `OPTIONS`) e cabeçalhos para evitar bloqueios de segurança no navegador durante integrações externas.

---

### 2.3. Camada de Tratamento de Exceções (`ruth.demo.exception`)

* **`RegraNegocioException.java`**
  * **Responsabilidade:** Exceção não checada (`RuntimeException`) lançada sempre que uma ação viola uma regra do domínio (ex.: CPF duplicado, pagamento expirado após 10 minutos, tentativa de avaliar refeição sem ticket pago).
* **`RecursoNaoEncontradoException.java`**
  * **Responsabilidade:** Exceção lançada quando uma consulta por ID, CPF, matrícula, e-mail ou QR Code não retorna resultados no banco de dados.
* **`GlobalExceptionHandler.java`**
  * **Responsabilidade:** Interceptador global anotado com `@RestControllerAdvice`. Captura `RegraNegocioException` (retornando status `400`) e `RecursoNaoEncontradoException` (retornando status `404`), estruturando o JSON de erro com `timestamp`, `status`, `erro` e `mensagem` legível para o front-end.

---

### 2.4. Camada de Modelo / Entidades JPA (`ruth.demo.model`)

Todas as entidades utilizam **Lombok** (`@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`) para geração automática de getters, setters e construtores, além de anotações JPA (`@Entity`, `@Table`, `@Id`, `@GeneratedValue`).

* **`Usuario.java` (Tabela: `usuario`)**
  * **Responsabilidade:** Representa o consumidor do RU (estudante, servidor ou visitante).
  * **Atributos principais:** `id`, `nome`, `cpf` (único), `matricula` (única) e `beneficio` (`PRAE`, `SUBSIDIO_50` ou `EXTERNO`).
* **`Administrador.java` (Tabela: `administrador`)**
  * **Responsabilidade:** Representa funcionários e gestores do RU.
  * **Atributos principais:** `id`, `nome`, `email` (único), `nivelAcesso` (`ADMIN` ou `OPERADOR`) e `status` (ativo/inativo).
* **`Pagamento.java` (Tabela: `pagamento`)**
  * **Responsabilidade:** Registra a transação financeira vinculada a um `Usuario` (`@ManyToOne`).
  * **Atributos principais:** `id`, `usuario`, `valor` (`BigDecimal`), `metodo` (`PIX`, `CREDITO`, `DEBITO`), `status` (`PENDENTE`, `APROVADO`, `RECUSADO`, `EXPIRADO`) e `data`.
* **`TentativaPagamento.java` (Tabela: `tentativa_pagamento`)**
  * **Responsabilidade:** Trilha de auditoria que registra cada evento ocorrido durante o ciclo de vida de um `Pagamento` (`INICIADA`, `APROVADA`, `RECUSADA`, `EXPIRADA`).
* **`Ticket.java` (Tabela: `ticket`)**
  * **Responsabilidade:** Representa o ingresso digital emitido após pagamento aprovado.
  * **Atributos principais:** `id`, `usuario` (`@ManyToOne`), `pagamento` (`@OneToOne`), `administrador` (`@ManyToOne`, preenchido na validação), `refeicao` (`CAFE`, `ALMOCO`, `JANTAR`), `qrCode` (string única), `status` (`ATIVO`, `VALIDADO`, `EXPIRADO`), `validade` e `dataValidacao`.
* **`Cardapio.java` (Tabela: `cardapio`)**
  * **Responsabilidade:** Armazena os cardápios publicados pelos administradores.
  * **Atributos principais:** `id`, `data` (`LocalDate`), `horario` (`LocalTime`), `imagem` (URL ou referência) e `administrador`.
* **`Avaliacao.java` (Tabela: `avaliacao`)**
  * **Responsabilidade:** Armazena o feedback quantitativo e qualitativo dos usuários sobre refeições consumidas.
  * **Atributos principais:** `id`, `usuario`, `refeicao`, `nota` (inteiro de 1 a 5) e `comentario`.
* **`Reclamacao.java` (Tabela: `reclamacao`)**
  * **Responsabilidade:** Registra protocolos de ouvidoria enviados pelos usuários.
  * **Atributos principais:** `id`, `usuario`, `data`, `horario`, `midia` (anexo opcional) e `descricao`.

---

### 2.5. Camada de Acesso a Dados (`ruth.demo.repository`)

Interfaces que estendem `JpaRepository<Entidade, Integer>`, herdando operações padrão (`save`, `findById`, `findAll`, `delete`) e definindo consultas derivadas (*Query Methods*):

* **`UsuarioRepository.java`:** Adiciona `findByCpf(String)` e `findByMatricula(String)` para login e validação de unicidade.
* **`AdministradorRepository.java`:** Adiciona `findByEmail(String)` para autenticação institucional.
* **`PagamentoRepository.java`:** Adiciona `findByUsuarioId(Integer)` para histórico financeiro do usuário.
* **`TentativaPagamentoRepository.java`:** Adiciona `findByPagamentoId(Integer)` para auditoria das transações.
* **`TicketRepository.java`:** Adiciona `findByUsuarioId(Integer)`, `findByPagamentoId(Integer)` (impede duplicidade de ticket por pagamento) e `findByQrCode(String)` (leitura na catraca).
* **`CardapioRepository.java`:** Adiciona `findByDataOrderByHorarioAsc(LocalDate)` para listar refeições do dia ordenadas por turno.
* **`AvaliacaoRepository.java`:** Adiciona `findByUsuarioId(Integer)` e `findByRefeicaoIgnoreCase(String)`.
* **`ReclamacaoRepository.java`:** Adiciona `findByUsuarioId(Integer)`.

---

### 2.6. Camada de Transferência de Dados (`ruth.demo.dto`)

Implementados como **Java Records** imutáveis para desacoplar o contrato JSON da API das entidades do banco:

* **`UsuarioRequest.java`:** Dados de cadastro (`nome`, `cpf`, `matricula`, `beneficio`).
* **`AdministradorRequest.java`:** Dados de cadastro de operador (`nome`, `email`, `nivelAcesso`).
* **`IniciarPagamentoRequest.java`:** Parâmetros para abertura de cobrança (`usuarioId`, `metodo`, `refeicao`).
* **`ConfirmarPagamentoRequest.java`:** Parâmetros de confirmação ou simulação de falha (`refeicao`, `aprovado`).
* **`ValidarTicketRequest.java`:** Dados enviados pela catraca (`qrCode`, `administradorId`).
* **`CardapioRequest.java`:** Dados de publicação de cardápio (`data`, `horario`, `imagem`, `administradorId`).
* **`AvaliacaoRequest.java`:** Dados para criação e edição de avaliação (`usuarioId`, `refeicao`, `nota`, `comentario`).
* **`ReclamacaoRequest.java`:** Dados para criação e edição de relato (`usuarioId`, `data`, `horario`, `midia`, `descricao`).

---

### 2.7. Camada de Regras de Negócio (`ruth.demo.service`)

* **`UsuarioService.java`**
  * Valida obrigatoriedade de campos, limpa máscaras de CPF (exigindo 11 dígitos) e impede duplicidade de CPF ou matrícula.
  * Contém o método `calcularValorTicket(String beneficio)`, que aplica a tabela tarifária da UESB: `PRAE` (`R$ 2,00`), `SUBSIDIO_50` (`R$ 12,00`) e `EXTERNO` (`R$ 24,00`).
* **`PagamentoService.java`**
  * Inicia a cobrança com base na tarifa do usuário, grava o status `PENDENTE` e registra o evento inicial em `TentativaPagamento`.
  * Na confirmação (`confirmarPagamento`), verifica se o prazo de **10 minutos** foi excedido (`LocalDateTime.now().isAfter(pagamento.getData().plusMinutes(10))`). Se expirou, marca como `EXPIRADO` sem sofrer rollback (`noRollbackFor = RegraNegocioException.class`) e lança exceção. Se aprovado, aciona o `TicketService`.
* **`TicketService.java`**
  * Emite o `Ticket` com código único (`"RUTH-" + UUID.randomUUID()`) e validade de 12 horas exclusivamente para pagamentos `APROVADO`.
  * Executa a validação de entrada (`validarTicket`), bloqueando administradores inativos, tickets já `VALIDADO` (prevenindo reutilização) ou tickets expirados.
* **`AdministradorService.java`**
  * Gerencia o cadastro (normalizando e-mail e nível de acesso) e a consulta de operadores/gestores.
* **`CardapioService.java`**
  * Valida se o administrador responsável existe e está ativo antes de persistir novos cardápios por data e horário.
* **`AvaliacaoService.java`**
  * Implementa o **CRUD completo** (`registrar`, `listarTodas`, `listarPorUsuario`, `atualizar`, `excluir`).
  * Garante a regra de integridade **RU-005** tanto na criação quanto na edição: verifica via `TicketRepository` se o usuário possui ao menos um ticket com pagamento `APROVADO` para a refeição avaliada (`CAFE`, `ALMOCO` ou `JANTAR`).
* **`ReclamacaoService.java`**
  * Implementa o **CRUD completo** (`registrar`, `listarTodas`, `listarPorUsuario`, `atualizar`, `excluir`) para os protocolos de ouvidoria, preenchendo data e hora atuais como padrão caso omitidas.

---

### 2.8. Camada de Exposição REST (`ruth.demo.controller`)

Todos os controllers utilizam `@RestController` e mapeiam rotas sob o prefixo `/api/v1`:

* **`UsuarioController.java` (`/api/v1/usuarios`):** `POST` (cadastrar), `GET` (listar todos), `GET /{id}` (buscar por ID) e `GET /login?identificador=...` (autenticar e retornar usuário + tarifa calculada).
* **`PagamentoController.java` (`/api/v1/pagamentos`):** `POST` (iniciar cobrança), `POST /{id}/confirmar` (aprovar/recusar), `GET /usuario/{usuarioId}` e `GET /{id}/tentativas`.
* **`TicketController.java` (`/api/v1/tickets`):** `GET /usuario/{usuarioId}`, `GET /qr/{qrCode}` e `POST /validar`.
* **`AdministradorController.java` (`/api/v1/administradores`):** `POST`, `GET` e `GET /login?email=...`.
* **`CardapioController.java` (`/api/v1/cardapios`):** `POST`, `GET` (com filtro opcional `?data=YYYY-MM-DD`) e `GET /hoje`.
* **`AvaliacaoController.java` (`/api/v1/avaliacoes`):** `POST`, `GET`, `GET /usuario/{usuarioId}`, `PUT /{id}` e `DELETE /{id}`.
* **`ReclamacaoController.java` (`/api/v1/reclamacoes`):** `POST`, `GET`, `GET /usuario/{usuarioId}`, `PUT /{id}` e `DELETE /{id}`.

---

## 3. Camada de Apresentação (`src/main/resources/static/`)

* **`index.html`:** Estrutura semântica das 9 telas do aplicativo dentro de um chassi mobile centralizado (Splash, Login, Cadastro, Home, Cardápio, Pagamento, Carteira de Tickets, Feedback com CRUD e Perfil) e barra de navegação inferior fixa.
* **`styles.css`:** Estilização baseada na identidade visual do protótipo Figma (paleta laranja `#FF7B00`, laranja queimado `#C85A17`, cinza ardósia `#4E5D5E` e verde-água `#8CB3B3`), com rolagem interna isolada e responsividade.
* **`app.js`:** Controlador front-end em JavaScript puro. Gerencia navegação entre telas, persistência de sessão (`localStorage`), cache offline do cardápio (alternável pelo indicador `Wi-Fi` da barra de status), cronômetro regressivo de pagamento e operações assíncronas de CRUD (`POST`, `GET`, `PUT`, `DELETE`).