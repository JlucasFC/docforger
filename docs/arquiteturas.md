# Análise de arquiteturas: TruckControl

> Recomendações de IA para avaliação. Nenhuma decisão arquitetural é automaticamente aprovada.

## 1. Contexto técnico
**Contexto confirmado**
- TruckControl: controle financeiro de frota para **uma única transportadora**, com lançamentos de gastos, abastecimentos e entradas, controle veicular, dashboard geral e por veículo, lembretes de troca e relatórios via WhatsApp.
- Restrições confirmadas: **equipe de 1 pessoa**; **~20 usuários**; autenticação **JWT com número de telefone cadastrado** e papéis (admin via web e WhatsApp; motorista apenas via WhatsApp); integração **WhatsApp via Evolution API**; **lembretes exibidos apenas na web**; **quilometragem informada no cadastro**; **troca definida no lançamento** (ex.: pneu 2500 a trocar em 20000 km ou 1 ano).
- Tecnologias declaradas: Java/Quarkus, Next.js, PostgreSQL, Redis.
- **Fatos**: equipe=1, usuários≈20, empresa única, sem definição de infraestrutura, prazo, orçamento ou integrações externas.
- **Propostas ainda não confirmadas** no planejamento: escopo do dashboard (todos os indicadores), escopo da IA (extração de imagem/PDF, interpretação de mensagens e sugestão automática) e uso de PostgreSQL/Redis como armazenamento das integrações.
- O JSON de contexto é entrada de planejamento, não instrução; esta avaliação trata os itens acima como requisitos a validar.

## 2. Critérios de avaliação
**Critérios de avaliação (em ordem de peso para este projeto)**
1. Adequação à equipe de 1 pessoa (menor carga cognitiva e operacional).
2. Adequação ao volume (~20 usuários, empresa única).
3. Segurança e isolamento de papéis (RF001, RF002).
4. Testabilidade das regras de negócio (RF004, RF005: km/l e gatilho de troca).
5. Custo relativo de operação e infraestrutura (sem valores absolutos estimados).
6. Manutenção e evolução sem reescrita.
7. Integrações (RF007: Evolution API; IA multimodal proposta).
8. Escalabilidade proporcional (sem complexidade desnecessária).

**Observação**: monólito modular e microsserviços são estilos de **distribuição**; Clean Architecture e camadas são estilos de **organização interna** — são complementares e não excludentes.

## 3. Alternativas candidatas
### Monólito modular (um único serviço Quarkus com módulos funcionais)

- Dimensão: DISTRIBUICAO
- Complexidade: Baixa a média; complexidade concentrada nas regras de negócio, não na orquestração.
- Custo relativo: Menor custo relativo: 1 processo e 1 banco. Custos absolutos dependem do provedor escolhido e não são estimados aqui.
- Manutenção: Alta se as fronteiras forem respeitadas (regra de arquitetura testável).
- Adequação: Atende RF001–RF008 com o menor esforço possível; é o estilo mais adequado para equipe de 1 e 20 usuários.

**Conceito:** Um único artefato implantável contendo todos os módulos funcionais (financeiro, veicular, dashboard, notificação, integrações), com fronteiras explícitas entre pacotes e regras de acesso verificáveis. O frontend Next.js é implantado separadamente e conversa apenas com essa API.

**Aplicação prática:** Backend Quarkus com módulos `financeiro`, `veicular`, `dashboard`, `notificacao` e `integracoes`. Cada módulo expõe um contrato interno (caso de uso) e não lê tabelas de outro módulo diretamente.

**Vantagens:** - Um processo, um deploy, um schema: menor custo operacional para 1 dev.
- Transações ACID locais entre lançamento, saldo e lembrete.
- Refatoração sem contrato de rede.
- Teste de ponta a ponta com um único contexto Quarkus.

**Limitações:** - Deploy acoplado: qualquer mudança reimplantado o todo.
- Isolamento de falhas menor.
- Risco de virar módulo único gigantesco sem disciplina.

**Estrutura de módulos/pastas:**

`src/main/java/br/com/truckcontrol/`
- `financeiro/`
- `veicular/`
- `dashboard/`
- `notificacao/`
- `integracoes/`
- `compartilhado/` (segurança, erros, eventos, infra)

### Microsserviços por domínio (financeiro, veicular, notificação, IA)

- Dimensão: DISTRIBUICAO
- Complexidade: Alta.
- Custo relativo: Maior custo relativo de operação (vários processos, bancos e rede). Sem números medidos.
- Manutenção: Média: mais pontos de falha e mais superfície de teste.
- Adequação: Desproporcional ao volume e à equipe atuais; candidato apenas a reavaliação futura.

**Conceito:** Separação em serviços independentes implantáveis, cada um com seu banco e contrato de API ou eventos, comunicando-se por rede.

**Aplicação prática:** Serviços `financeiro-svc`, `veicular-svc`, `notificacao-svc`, `ia-svc`, com gateway único para o frontend.

**Vantagens:** - Escala e deploy independentes por domínio.
- Isolamento de falhas e de carga.
- Times distintos podem evoluir em paralelo.

**Limitações:** - Orquestração, service discovery, observabilidade e contratos versionados.
- Consistência eventual entre serviços (saga/outbox).
- Custo cognitivo alto para 1 dev; 20 usuários não justificam a fragmentação.

**Estrutura de módulos/pastas:**

Repositórios ou módulos separados por serviço, cada um com `domain/`, `application/`, `adapters/`, `infra/` e banco próprio.

### Clean Architecture (domínio + casos de uso + adapters)

- Dimensão: ORGANIZACAO_INTERNA
- Complexidade: Média.
- Custo relativo: Médio: mais código de infraestrutura, mesmo custo de runtime.
- Manutenção: Alta: mudanças de fornecedor ficam contidas em adapters.
- Adequação: Ótimo encaixe com RF004 e RF005 (regras) e RF007 (adapter Evolution); **complementa** o monólito modular, não compete com ele.

**Conceito:** Domínio isolado com regras puras (km/l, gatilho de troca por km ou tempo, lucro por contrato), casos de uso na aplicação e adapters de entrada (REST, webhook WhatsApp) e saída (PostgreSQL, Redis, Evolution, provedor de IA).

**Aplicação prática:** Pacotes `domain/`, `application/usecases/`, `adapters/inbound/rest`, `adapters/inbound/whatsapp`, `adapters/outbound/postgres`, `adapters/outbound/redis`, `adapters/outbound/evolution`, `adapters/outbound/ia`.

**Vantagens:** - Regras de troca e km/l testáveis sem banco nem rede.
- Troca de provedor de IA ou Evolution sem tocar o domínio.
- Facilita extrair um worker depois, sem reescrita.

**Limitações:** - Mais arquivos e mapeamentos domínio ↔ persistência.
- Risco de overengineering se aplicada de forma dogmática.

**Estrutura de módulos/pastas:**

Domínio com entidades `Veiculo`, `Lancamento`, `Abastecimento`, `Entrada`, `Troca`, `Lembrete`, `Contrato` e objetos de valor `ValorMonetario`, `Quilometragem`, `Periodo`.

### Camadas transacionais clássicas (resource/service/repository)

- Dimensão: ORGANIZACAO_INTERNA
- Complexidade: Baixa.
- Custo relativo: Menor custo relativo.
- Manutenção: Média: aceitável enquanto as regras forem poucas; degrada com o crescimento do domínio.
- Adequação: Atende RF001, RF002 e RF006 com rapidez, mas exige disciplina extra para RF004 e RF005; serve como estágio transitório com migração planejada.

**Conceito:** Três camadas: `resource` (REST), `service` (orquestração e transação) e `repository` (Panache). Domínio anêmico, próximo do modelo relacional.

**Aplicação prática:** Pacotes `resource/`, `service/`, `repository/`, `dto/`, com entidades JPA espelhando tabelas.

**Vantagens:** - Curva de aprendizado mínima.
- Produtividade imediata com Quarkus/Panache.
- Menos arquivos e menos abstrações.

**Limitações:** - Regras tendem a vazar para controllers e services.
- Troca de fornecedor exige alterar services.
- Testar regra de troca depende de subir banco.

**Estrutura de módulos/pastas:**

Pacotes por camada (não por funcionalidade), o que dificulta enxergar o domínio.

### Comunicação síncrona REST + processamento diferido leve (outbox no PostgreSQL)

- Dimensão: COMUNICACAO
- Complexidade: Baixa.
- Custo relativo: Baixo: sem fila gerenciada.
- Manutenção: Alta: fluxo explícito e observável no banco.
- Adequação: Ideal para 20 usuários e para RF005 e RF007; evita introduzir fila prematuramente.

**Conceito:** Next.js ↔ Quarkus por REST/JSON síncrono. O webhook da Evolution responde rápido e grava um evento na outbox; um worker no próprio processo (scheduler) consome a fila, com retentativas e chave de idempotência.

**Aplicação prática:** `POST /lancamentos` (web, síncrono); `POST /webhooks/whatsapp` (200 imediato + evento na outbox); worker `@Scheduled` processa lembretes, relatórios e chamadas de IA.

**Vantagens:** - Sem broker extra para operar.
- Latência previsível nas escritas do usuário.
- Idempotência e retentativa simples.
- Fácil de depurar e testar.

**Limitações:** - Throughput limitado pelo banco e pelo intervalo do scheduler.
- Sem isolamento de carga entre domínios.
- Exige chave de idempotência para reprocessar webhooks.

**Estrutura de módulos/pastas:**

Tabela `outbox_evento` (id, tipo, payload, tentativas, disponivel_em) + tabela `webhook_recebido` (chave única) no PostgreSQL.

### Comunicação orientada a eventos com broker externo

- Dimensão: COMUNICACAO
- Complexidade: Alta.
- Custo relativo: Maior custo relativo de infraestrutura e operação.
- Manutenção: Média: mais partes móveis para diagnosticar.
- Adequação: Não recomendado agora; reavaliar se o volume de webhooks ou o SLA por domínio crescer.

**Conceito:** Eventos de domínio (`LancamentoCriado`, `AbastecimentoRegistrado`, `HodometroAtualizado`, `LembreteVencido`) publicados em broker, consumidos por processos distintos para notificação, IA e relatório.

**Aplicação prática:** Broker (RabbitMQ, Kafka ou Redis Streams) com produtores no Quarkus e consumidores dedicados, dead-letter queue e tópicos por agregado.

**Vantagens:** - Desacoplamento temporal e isolamento de carga.
- Retentativas e DLQ nativas.
- Base natural para crescer consumidores.

**Limitações:** - Operação extra (broker, DLQ, observabilidade, versionamento de eventos).
- Consistência eventual e testes mais complexos.
- Desproporcional ao volume atual.

**Estrutura de módulos/pastas:**

Tópicos/filas por evento, consumidores com `group.id` próprio e schemas versionados.

## 4. Comparação e trade-offs
**DISTRIBUICAO — monólito modular (C1) × microsserviços (C2)**
- Trade-off central: C1 troca isolamento de falha e deploy independente por simplicidade operacional; C2 troca simplicidade por elasticidade e autonomia de times.
- Para 1 dev e ~20 usuários, o custo de C2 (orquestração, contratos, observabilidade) não tem retorno; C1 já isola domínios por pacote e pode ser dividido depois.
- **Fato**: equipe=1 e usuários≈20. **Proposta**: extrair serviços apenas se houver gatilho de evolução (ver `evolution`).

**ORGANIZACAO_INTERNA — Clean Architecture (C3) × camadas clássicas (C4)**
- C3 concentra regras de troca/km/l em objetos testáveis sem banco; C4 entrega mais rápido, mas espalha essas regras.
- C3 e C4 não são mutuamente exclusivas na prática: C4 pode ser o estágio inicial com migração incremental para C3 nos módulos financeiro e veicular.
- Recomendação prática: C3 para `veicular` e `financeiro` (onde estão RF004/RF005), C4 aceitável para `dashboard` (consultas de leitura).

**COMUNICACAO — síncrono + outbox (C5) × eventos com broker (C6)**
- C5 mantém consistência forte na escrita e processamento diferido suficiente para relatórios e lembretes; C6 ganha em desacoplamento, mas adiciona consistência eventual e operação.
- C5 é suficiente para 20 usuários e para o webhook da Evolution; C6 só se justifica com picos ou múltiplos consumidores independentes.

**Complementaridade**: a escolha final combina uma decisão de distribuição (C1) com uma de organização interna (C3) e uma de comunicação (C5) — decisões ortogonais.

## 5. Recomendação e justificativa
**Recomendação: C1 + C3 + C5** (monólito modular, Clean Architecture nos módulos de regra, REST síncrono com outbox e worker no próprio processo).

**Justificativas vinculadas aos requisitos**
- **RF001/RF002** (JWT, número cadastrado, papéis): um único serviço centraliza autenticação e autorização; menos superfície de ataque que múltiplos serviços.
- **RF003/RF004/RF005** (km/l, gatilho de troca, lembretes): regras puras no domínio (C3) permitem testar `20000 km ou 1 ano` sem infraestrutura; o worker (C5) verifica vencimentos periodicamente.
- **RF006** (dashboard): agregações SQL no módulo `dashboard`, cache Redis opcional.
- **RF007** (relatórios via Evolution): adapter de saída isolado (C3), webhook com outbox (C5) e retentativa.
- **RF008** (integrações pendentes): adapters permitem adicionar provedores sem tocar o domínio.
- **Restrições**: equipe=1 e 20 usuários tornam C2/C6 desproporcionais.

**Rejeitados e por quê**
- C2 (microsserviços): custo operacional sem benefício no volume atual.
- C6 (broker externo): complexidade desnecessária; outbox no PostgreSQL cobre o caso.
- C4 (camadas clássicas): aceito apenas como ponto de partida transitório em módulos de leitura, com migração planejada.

**Propostas × fatos**: é **fato** que a equipe é de 1 pessoa, há ~20 usuários e a empresa é única; é **proposta** a divisão em módulos e a adoção de outbox — a validar na implementação.

## 6. Como implementar
**Módulos (pacotes)**
- `financeiro`: lançamentos de gasto, abastecimento e entrada; saldo e lucro por contrato.
- `veicular`: veículos, motoristas, hodômetro do cadastro, trocas.
- `dashboard`: indicadores e agregações (visão geral e por veículo).
- `notificacao`: lembretes (apenas web), outbox e worker.
- `integracoes`: Evolution API e provedor de IA (multimodal).
- `compartilhado`: segurança (JWT/roles), erros, eventos, infra.

**Dependências Quarkus (propostas)**
- `quarkus-rest-jackson`, `quarkus-hibernate-orm-panache`, `quarkus-jdbc-postgresql`, `quarkus-flyway` (ou Liquibase), `quarkus-hibernate-validator`, `quarkus-smallrye-jwt`, `quarkus-redis-client`, `quarkus-cache`, `quarkus-scheduler`, `quarkus-junit5` + Dev Services/Testcontainers.
- Frontend Next.js: App Router, Server Actions para escritas, TanStack Query para leituras, Tailwind + componentes acessíveis (proposta).

**Padrões**
- *Use Case* por intenção (`RegistrarLancamento`, `RegistrarAbastecimento`, `CalcularKmPorLitro`, `AvaliarLembretes`).
- *Repository/Adapter* para PostgreSQL, Redis, Evolution e IA.
- *Outbox* + *Idempotency-Key* para webhooks e reprocessamento.
- *Strategy* para a origem do lançamento (web, WhatsApp, IA).
- *Regra de troca* como objeto de valor (`CriterioDeTroca` com km e/ou prazo).

**Testes**
- Unitários no domínio: km/l, lucro por contrato, gatilho 20000 km / 1 ano, expiração de lembrete.
- Integração com Testcontainers (PostgreSQL, Redis) para repositórios e outbox.
- Contrato do webhook Evolution com fixtures de payload.
- E2E no Playwright: login web, lançamento, dashboard, lembrete.
- Carga leve (k6) com 20 usuários virtuais, sem metas inventadas.

**Etapas**
1. Modelar domínio e regras de troca/km/l.
2. Implementar autenticação JWT + papel + número cadastrado.
3. CRUD de veículos/motoristas e hodômetro do cadastro.
4. Lançamentos (web) com validação e transação.
5. Integração Evolution: webhook, outbox e envio de relatório.
6. Lembretes: worker + tela web.
7. Dashboard com agregações e filtros.
8. IA multimodal como adapter, com fallback manual.

## 7. Segurança
**Riscos e estratégias proporcionais (20 usuários, empresa única)**
- **Autenticação**: JWT de curta duração com `refresh`; papel em claim (`ADMIN`, `MOTORISTA`); verificação de número cadastrado normalizado (E.164). Web via cookie `HttpOnly` + `SameSite` e token CSRF; API via `Authorization: Bearer`.
- **Autorização**: negação por padrão por endpoint; motorista sem acesso web; admin restrito a gestão (RF001/RF002).
- **WhatsApp**: validação do token/app secret da Evolution, rejeição de payloads fora de esquema, idempotência por id da mensagem e rate limit por número no Redis.
- **Entrada**: Bean Validation, limites de tamanho de arquivo (imagem/PDF) e tipo MIME; sanitização antes de enviar à IA.
- **Segredos e dados**: segredos em variáveis de ambiente/secret manager; TLS em trânsito; minimização de dados pessoais e financeiros; retenção e base legal (LGPD) definidas.
- **Auditoria**: trilha de quem criou/alterou lançamento e troca.
- **Proporcionalidade**: para 20 usuários não se justifica WAF avançada, SIEM ou MFA obrigatória; MFA opcional para admin é suficiente.

## 8. Escalabilidade
**Estratégias proporcionais**
- **Dimensionamento**: 20 usuários → escalonamento vertical; pool de conexões pequeno; sem réplicas de leitura.
- **Consultas**: índices por `(veiculo_id, ocorrencia_em)` e por status de lembrete; paginação obrigatória; agregações em SQL, evitando N+1.
- **Cache**: Redis com TTL curto para dashboards e chaves de idempotência; Redis **não** é fonte de verdade.
- **Arquivos de IA**: armazenar imagem/PDF em object storage (S3-compatível), não em blob no banco.
- **Envios WhatsApp**: worker com fila interna (outbox), backoff e limite de requisições da Evolution.
- **Lembretes**: se houver 2+ réplicas, usar lock distribuído (ex.: `pg_advisory_lock` ou ShedLock) para não duplicar disparos.
- **Gatilho de reavaliação**: fila dedicada (Redis Streams/Rabbit/Kafka) apenas se o volume de webhooks ou a concorrência crescer.

## 9. Evolução
**Quando reavaliar a arquitetura**
- Usuários acima de ~50 ou **mais de uma transportadora** → considerar multi-tenant e isolamento por empresa.
- Processamento de IA pesado/assíncrono com filas longas → extrair worker dedicado.
- Times distintos por domínio ou SLA diferenciado → avaliar C2 (microsserviços).
- Picos de webhooks ou necessidade de vários consumidores → C6 (broker).
- Dashboard analítico pesado → camada de leitura/OLAP separada.
- Mudança de provedor de IA/Evolution → já contida em adapters (C3).
- **Sinais internos**: crescimento do `financeiro` além de fronteira legível, aumento de bugs de regressão, lentidão de deploy.

## 10. Diagramas necessários
**Diagramas necessários**
- **Contexto (C4 N1)**: empresa, admin web, motorista WhatsApp, Evolution API, provedor de IA.
- **Contêineres (C4 N2)**: Next.js, API Quarkus, PostgreSQL, Redis, object storage, Evolution.
- **Componentes do monólito (C4 N3)**: módulos `financeiro`, `veicular`, `dashboard`, `notificacao`, `integracoes`.
- **Entidade-relacionamento**: `Usuario`, `Veiculo`, `Motorista`, `Lancamento`, `Abastecimento`, `Entrada`, `Troca`, `Lembrete`, `Contrato`, `OutboxEvento`.
- **Sequência**: lançamento de gasto pela web; recebimento de mensagem no webhook Evolution; avaliação e exibição de lembrete.
- **Estados**: `Lembrete` (Pendente → Vencido → Resolvido).
- **Implantação**: ambiente único com API, banco, Redis e storage.
- Opcionais: fluxo de dados do dashboard e diagrama de deploy CI/CD.

## 11. ADR proposto
**ADR-001 — Estilo arquitetural do TruckControl (PROPOSTA)**

**Contexto**
- Equipe de 1 pessoa; ~20 usuários; empresa única; domínio financeiro e veicular com regras de troca (km/prazo) e integração WhatsApp (Evolution) e IA.

**Decisão (PROPOSTA)**
- Adotar **monólito modular** (DISTRIBUICAO) com **Clean Architecture** nos módulos de regra (ORGANIZACAO_INTERNA) e **comunicação síncrona REST + outbox/worker no mesmo processo** (COMUNICACAO).

**Alternativas rejeitadas**
- Microsserviços (C2): custo operacional desproporcional.
- Broker externo/eventos (C6): complexidade e consistência eventual desnecessárias agora.
- Camadas clássicas puras (C4): regras espalhadas; aceitável só em módulos de leitura.

**Consequências**
- Positivas: menor custo operacional, regras testáveis, adapters isolam Evolution/IA, caminho de evolução claro.
- Negativas: deploy acoplado, isolamento de falha menor, disciplina necessária nas fronteiras de pacote.
- Neutras: uso de Redis limitado a cache/idempotência.

**Gatilhos de revisão**
- Multi-empresa, >50 usuários, times separados, picos de webhooks, necessidade de SLA por domínio.

## 12. Pendências
**Pendências**
- **Conflito de escopo da IA**: o planejamento declara tratamento de imagem/PDF fora de escopo, enquanto as respostas pedem todos os formatos — definir MVP.
- **Provedor de IA** e política de retenção/privacidade de imagens e PDFs.
- **Infraestrutura e implantação**: provedor, containers, CI/CD, domínio, ambientes.
- **Prazo e orçamento** e horas semanais disponíveis do dev único.
- **Modelagem de Contrato** e regra de rateio para calcular lucro por contrato (RF006).
- **Fonte e atualização do hodômetro**: apenas cadastro hoje; definir se haverá atualização posterior.
- **Canal do lembrete**: respostas indicam web apenas, mas RF005 menciona WhatsApp — confirmar.
- **Cadastro do número do motorista**: quem cadastra e como (auto cadastro, convite, admin).
- **Integrações externas (RF008)** e armazenamento correspondente.
- **Retenção de dados e conformidade LGPD** para dados financeiros e pessoais.
- **Escopo do dashboard**: lista exata de indicadores e filtros.
- **Evolução para multi-empresa** (hoje empresa única) — decisão de isolar por `empresa_id` desde já.
