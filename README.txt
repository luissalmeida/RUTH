================================================================================
        RUTH - RESTAURANTE UNIVERSITÁRIO: TICKET HUB (UESB)
================================================================================

1. VISÃO GERAL DO PROJETO
--------------------------------------------------------------------------------
O RUTH (Restaurante Universitário: Ticket Hub) é um sistema web responsivo 
desenvolvido para modernizar o acesso, a compra de tickets digitais e a 
gestão de feedback do Restaurante Universitário da UESB.

A aplicação foi projetada com uma arquitetura unificada em Spring Boot, onde 
o back-end RESTful gerencia a persistência e as regras de negócio no banco de 
dados em nuvem (PostgreSQL), enquanto o front-end simula uma experiência 
nativa de aplicativo mobile diretamente no navegador.

2. TECNOLOGIAS UTILIZADAS
--------------------------------------------------------------------------------
- Linguagem: Java 25
- Framework Back-end: Spring Boot 4.2.0 (Spring Web, Spring Data JPA)
- Banco de Dados: PostgreSQL 18 (hospedado em nuvem via Neon.tech)
- Bibliotecas Auxiliares: Lombok, Hibernate ORM
- Front-end: HTML5, CSS3 (Mobile-First Frame), JavaScript (Vanilla ES6+)
- Gerenciador de Dependências: Apache Maven (Maven Wrapper incluído)

3. ARQUITETURA E ESTRUTURA DE DIRETÓRIOS
--------------------------------------------------------------------------------
RUTH/
├── src/main/java/ruth/demo/
│   ├── config/          -> Configurações globais (CORS)
│   ├── controller/      -> Endpoints REST (/api/v1/...)
│   ├── dto/             -> Objetos de transferência de dados (Records)
│   ├── exception/       -> Tratamento global de erros e regras de negócio
│   ├── model/           -> Entidades JPA mapeadas para as 8 tabelas do banco
│   ├── repository/      -> Interfaces de acesso a dados (Spring Data JPA)
│   └── service/         -> Camada de regras de negócio e validações
└── src/main/resources/
    ├── application.properties -> Configurações de conexão com o Neon.tech
    └── static/                -> Interface Mobile (index.html, styles.css, app.js)

4. MODELAGEM DE DADOS (8 ENTIDADES)
--------------------------------------------------------------------------------
1. Usuario: Estudantes, servidores e visitantes (CPF, matrícula e perfil).
2. Administrador: Operadores e gestores responsáveis por cardápios e catraca.
3. Pagamento: Registros financeiros de aquisição de tickets.
4. TentativaPagamento: Log de auditoria de cada tentativa/status de transação.
5. Ticket: Ingresso digital com QR Code único, refeição e validade.
6. Cardapio: Publicações de refeições (Café, Almoço e Janta).
7. Avaliacao: Notas (1 a 5 estrelas) e comentários sobre refeições consumidas.
8. Reclamacao: Protocolos de ouvidoria com data, horário, anexo e descrição.

5. REGRAS DE NEGÓCIO IMPLEMENTADAS
--------------------------------------------------------------------------------
- Cálculo Dinâmico de Tarifa (RN-002):
  * Habilitado PRAE: R$ 2,00
  * Subsídio Parcial (SUBSIDIO_50): R$ 12,00
  * Comunidade Externa / Visitante (EXTERNO): R$ 24,00
- Expiração de Pagamento (RN-001):
  * Pagamentos iniciados (PIX/Cartão) possuem prazo limite de 10 minutos para 
    confirmação antes de expirarem automaticamente.
- Emissão de Ticket Digital (RF-004):
  * Tickets com QR Code único (prefixo RUTH-UUID) só são gerados após a 
    confirmação do pagamento aprovado.
- Trava de Avaliação por Consumo (RU-005):
  * Um usuário só pode avaliar uma refeição (Café, Almoço ou Janta) caso 
    possua um ticket pago registrado para aquela modalidade.
- Modo Offline do Cardápio (RNF-003):
  * O cardápio é sincronizado e armazenado em cache local (localStorage), 
    permitindo consulta mesmo sem conexão com a internet.

6. COMO EXECUTAR O PROJETO LOCALMENTE
--------------------------------------------------------------------------------
Pré-requisitos:
- Java JDK 25 instalado.
- Acesso à internet com porta 5432 liberada (para conexão com o PostgreSQL no 
  Neon.tech).

Passo a passo:
1. Abra o terminal na pasta raiz do projeto.
2. Execute o comando correspondente ao seu sistema operacional:
   - Windows (PowerShell/CMD):  .\mvnw.cmd spring-boot:run
   - Linux / macOS:             ./mvnw spring-boot:run
3. Aguarde a mensagem "Started DemoApplication" no console.
4. Acesse no navegador: http://localhost:8080

7. ROTEIRO DE DEMONSTRAÇÃO E FUNCIONALIDADES
--------------------------------------------------------------------------------
- Login / Cadastro: Entre com CPF ou matrícula existentes ou crie uma nova 
  conta escolhendo o vínculo para testar o cálculo automático da tarifa.
- Cardápio & Modo Offline: Navegue entre Café, Almoço e Janta. Clique no 
  indicador "Wi-Fi" no topo direito da barra de status do smartphone para 
  simular queda de rede e testar a leitura via cache local.
- Compra e Carteira Digital: Escolha a refeição, selecione PIX ou Cartão, 
  conclua o pagamento no timer de 10 minutos e visualize o QR Code gerado na 
  aba "Tickets".
- CRUD Completo de Feedback (Avaliação e Ouvidoria): Na aba "Feedback", é 
  possível Criar (POST), Listar (GET), Editar (PUT) e Apagar (DELETE) tanto 
  avaliações de refeições quanto relatos na ouvidoria em tempo real.

8. PRINCIPAIS ENDPOINTS DA API REST (/api/v1)
--------------------------------------------------------------------------------
- Usuários:       POST /usuarios | GET /usuarios | GET /usuarios/login
- Pagamentos:     POST /pagamentos | POST /pagamentos/{id}/confirmar
- Tickets:        GET /tickets/usuario/{id} | POST /tickets/validar
- Cardápios:      GET /cardapios | GET /cardapios/hoje | POST /cardapios
- Avaliações:     GET /avaliacoes | POST /avaliacoes | PUT /avaliacoes/{id} | DELETE /avaliacoes/{id}
- Ouvidoria:      GET /reclamacoes | POST /reclamacoes | PUT /reclamacoes/{id} | DELETE /reclamacoes/{id}
================================================================================