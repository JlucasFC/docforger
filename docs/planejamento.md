# Planejamento do projeto: TruckControl

> Documento gerado com IA. Propostas devem ser revisadas; itens pendentes não representam requisitos aprovados.

## 1. Visão geral
Aplicação web de controle financeiro para transportadoras, com lançamentos de gastos e abastecimentos via IA, dashboards para visão geral e por veículo, lembretes de troca e integração com WhatsApp.

## 2. Objetivos
Controlar os gastos, acompanhar a lucratividade de contratos e gerar relatórios via WhatsApp, além de monitorar o uso de cada veículo.

## 3. Stakeholders e público
Motorista (motosita) que opera o veículo via WhatsApp; Admin (web interface) who manages finance, vehicle data and user roles; System (backend services) which processes transactions and sends WhatsApp messages. Main use cases: launch expense, launch fuel, record money entry, register vehicle mileage, generate dashboard reports, send reports via WhatsApp, trigger maintenance reminders based on defined criteria. No external auditors or third‑party services are scoped for the MVP.

## 4. Escopo
Desenvolvimento de uma aplicação web que permite autenticação de usuários com número de telefone cadastrado, lançamento de gastos e abastecimentos, registro de entradas de dinheiro, controle e acompanhamento de quilometragem de veículos, visualização de dashboards (visão geral e por veículo), geração de relatórios enviar por WhatsApp e lembretes de troca baseados em gatilhos definidos no lançamento.

## 5. Fora do escopo
Funções avançadas de IA (tratamento de imagens), integrações externas ainda não definidas, suporte a múltiplas empresas, escalabilidade para mais de 20 usuários simultâneos, análise preditiva avançada, componentes de exportação em lote.

## 6. Requisitos e regras de negócio
### RF001 — Somente usuários autenticados com número de telefone cadastrado podem acessar o sistema.

- Prioridade: ALTA
- Status: CONFIRMADO
- Origem: Apenas pessoas com autenticação e numeros cadastrados
- Critério de aceitação: O sistema aceita apenas tokens JWT válidos e verifica se o número cadastrado está ativo; tentativas de acesso sem telefone ou token inválido resultam em erro de acesso.

### RF002 — O sistema deve suportar três perfis de usuário: motosita (via WhatsApp), admin (via web) e administrador (via WhatsApp).

- Prioridade: ALTA
- Status: CONFIRMADO
- Origem: Quais perfis de usuário e permissões específicas devem be suportados para motorista, gestor de frota e administrador?
- Critério de aceitação: A aplicação diferencia acesso por canal (WhatsApp vs web) e por papel; cada ação verifica a permissão do perfil correspondente, e o motorista não tem acesso via web, enquanto o admin tem acesso restrito a funções de gestão.

### RF003 — Os dados essenciais para controle veicular incluem saída financeira, lista de motoristas, média de km/l, entradas financeiras e lembrete de troca quando lançados.

- Prioridade: MEDIA
- Status: PROPOSTO
- Origem: Quais dados essenciais são necessários para o controle veicular e o dashboard por veículo?
- Critério de aceitação: Cada veículo possui registro contendo os campos listados; o dashboard exibe a média de km/l e usa os dados para acionar lembretes de troca.

### RF004 — Os lançamentos de gastos, abastecimentos, entradas e trocas devem permitir definir gatilho de troca (ex.: pneu 2500 a ser trocado a 20000 km ou após 1 ano).

- Prioridade: ALTA
- Status: PROPOSTO
- Origem: Qual o formato, a periodicidade e os critérios de gatilho para lançamentos de gastos, abastecimentos, entradas e trocas?
- Critério de aceitação: Ao criar ou editar um lançamento, o usuário define o valor do item e o critério de troca (km ou tempo); o sistema salva esse critério e o utiliza para gerar lembretes.

### RF005 — O sistema deve gerar lembretes de troca automaticamente quando o veículo atinge o km ou prazo definido no lançamento.

- Prioridade: MEDIA
- Status: PROPOSTO
- Origem: Lembrete de troca quando lançada
- Critério de aceitação: Os lembretes são exibidos ao usuário (via web ou mensagem WhatsApp) ao atingir o tempo/quilometragem registrado; o sistema tem um processo que verifica critérios periodicamente.

### RF006 — O dashboard deve exibir indicadores de gastos, receitas, lucro por contrato, média de km/l por veículo, filtros de período e relatórios personalizáveis.

- Prioridade: ALTA
- Status: PROPOSTO
- Origem: Quais indicadores, filtros de período e relatórios (visão geral e por veículo) o dashboard inicial deve exibir, incluindo previsão de custos?
- Critério de aceitação: O usuário pode filtrar por período, veículo ou contrato; são exibidos gráficos e valores totais para cada categoria, incluindo previsão de custos baseada nos lançamentos.

### RF007 — Os relatórios devem ser enviados via WhatsApp utilizando a API Evolution, com mensagens configuradas para relatórios de gastos e abastecimentos.

- Prioridade: MEDIA
- Status: PROPOSTO
- Origem: Qual provedor de API do WhatsApp será usado (ex: Meta Business API, Twilio) e quais mensagens devem ser enviadas ou recebidas (relatórios, comandos do motorista, lembretes)?
- Critério de aceitação: O backend gera relatórios em formato texto/HTML e envia via API Evolution; o conteúdo inclui resumo de gastos, recebimentos e alertas de troca.

### RF008 — As integrações externas (bancos, provedores de combustível, telemetria) ainda não foram definidas, mas os dados devem ser armazenados em PostgreSQL ou Redis.

- Prioridade: BAIXA
- Status: PENDENTE
- Origem: Quais são as integrações externas necessárias (bancos de pagamentos, provedores de combustível, telemetria de quilometragem) e onde os dados dessas fontes serão armazenados (ex: PostgreSQL, Redis, APIs de pagamento)?
- Critério de aceitação: Quando definidas, as integrações implementarão endpoints seguros e persistirão os dados necessários nos bancos especificados, garantindo consistência e desempenho.

## 7. Atores e casos de uso
There are three users: Motosita (mileage via WhatsApp) who can launch expenses and receive reminders; Admin (web interface) who manages finance, vehicle data and user roles; System (backend services) which processes transactions and sends WhatsApp messages. Main use cases: launch expense, launch fuel, record money entry, register vehicle mileage, generate dashboard reports, send reports via WhatsApp, trigger maintenance reminders based on defined criteria. No external auditors or third‑party services are scoped for the MVP.

## 8. Tecnologias e restrições
A aplicação web construida com Next.js, backend em Quarkus (Java), banco de dados PostgreSQL, cache Redis, autenticação via JWT, controle de papéis por número de telefone, limitando até 20 usuários simultâneos, tudo sob ambiente cloud ainda não definido.

## 9. Módulos
The project can be divided into modules: AuthModule, VehicleModule, FinanceModule, DashboardModule, NotificationModule, IntegrationModule.

## 10. Backlog e MVP
MVP includes authentication, vehicle registration, expense/abastecimento/entrada de dinheiro launch, basic mileage tracking, simple dashboard view. Backlog adds AI‑based launch suggestion, advanced dashboards, maintenance reminders, external integrations and performance tuning. The roadmap is planned in four phases: 1) Core functionality, 2) UI and reporting, 3) Automation and reminders, 4) Scaling and integrations.

## 11. Roadmap
Phase 1 – Implement auth, vehicle catalog and basic financial transactions; Phase 2 – Build dashboards (overall and per vehicle), enable filters, generate WhatsApp reports, configure maintenance reminders; Phase 3 – Integrate WhatsApp Evolution API, define triggers, add notifications, start external integrations; Phase 4 – Optimize infrastructure for 20 concurrent users, conduct testing and documentation.

## 12. Riscos e mitigação
Risco 1 – Falta de definição clara de integrações externas, o que pode gerar atrasos; mitigação: definir requisitos de integração nas primeiras sprints e usar mockups. Risco 2 – Equipe de 1 pessoa pode sobrecarregar-se, comprometendo qualidade; mitigação: manter backlog enxuto, priorizar MVP e reservar tempo para revisão de código. Risco 3 – Incerteza sobre captura de quilometragem (fonte dos dados); mitigação: definir fluxo manual no WhatsApp e validar periodicamente.

## 13. Diagramas necessários
Diagramas essenciais: classe (entidades User, Vehicle, Expense, Income, Mileage), sequência (fluxo de lançar gasto e disparar lembrete), componente (frontend Next.js, backend Quarkus, API WhatsApp, PostgreSQL, Redis). Diagramas opcionais: diagrama de implantação e fluxo de dados, porém não críticos para o MVP.

## 14. Pendências e decisões em aberto
Definir o provedor de integração com bancos de pagamentos e combustíveis; decidir a estratégia de nuvem (container, serverless), definir cronograma de entregas e alocação de horas semanais da equipe, esclarecer detalhes de captura de quilometragem (manual vs dispositivo), validar requisitos de KPI de sucesso e métricas de performance.
