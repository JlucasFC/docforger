# DocForge CLI

Assistente interativo de documentação de software com Quarkus, Picocli, LangChain4j, Jackson e Qute.

## Requisitos

Java 21, Gradle Wrapper do projeto e acesso a um provedor OpenAI configurado. As versões do Quarkus e Gradle são mantidas no projeto.

## Configuração e execução

Defina OPENAI_API_KEY no ambiente (não coloque chaves no repositório).
AI_MODEL é opcional; o valor padrão é gpt-4o-mini. Escolha um modelo disponível na sua conta com suporte a respostas estruturadas.

    ./gradlew build
    java -jar build/quarkus-app/quarkus-run.jar --help
    java -jar build/quarkus-app/quarkus-run.jar init --output docs

Sem argumentos, inicia a entrevista. Opções de init: --rounds 0 a 5 (padrão 3), --output e --force.
Pressione Enter para informações opcionais indefinidas e digite /cancelar para cancelar.

A entrevista envia informações ao provedor configurado após confirmação. Não forneça credenciais ou dados confidenciais.
O planejamento é exibido para revisão antes da exportação; a arquitetura é gerada com base no planejamento aprovado.

## Saída

- docs/planejamento.md: visão, escopo, requisitos identificados, regras, MVP, roadmap, riscos e diagramas necessários.
- docs/arquiteturas.md: alternativas por dimensão, vantagens, limitações, comparação, implementação, recomendação e ADR proposto.

Arquivos existentes são protegidos por padrão. --force exige confirmação. Se a geração arquitetural falhar após aprovação do planejamento, o planejamento permanece salvo.

## Organização

- cli: entrada Picocli
- application: entrevista, validação e orquestração
- domain: modelos e portas
- infrasctrure: adaptadores de IA e Markdown (nome original do pacote)
- resources/templates: modelos Qute

## Testes

    ./gradlew test

Os testes usam respostas simuladas e não precisam fazer chamadas pagas ao modelo.

## Retomar contexto

Depois de confirmar a entrevista, um arquivo contexto-*.json é salvo no diretório de saída. Reutilize com:

    java -jar build/quarkus-app/quarkus-run.jar init --context caminho/contexto.json

Revise os dados antes de confirmar. A IA pode repetir até duas vezes uma resposta inválida.
