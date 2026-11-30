# Análise de arquiteturas: {project.name}

> Recomendações de IA para avaliação. Nenhuma decisão arquitetural é automaticamente aprovada.

## 1. Contexto técnico
{arch.context}

## 2. Critérios de avaliação
{arch.criteria}

## 3. Alternativas candidatas
{#for c in arch.candidates}
### {c.name}

- Dimensão: {c.dimension}
- Complexidade: {c.complexity}
- Custo relativo: {c.cost}
- Manutenção: {c.maintainability}
- Adequação: {c.fit}

**Conceito:** {c.concept}

**Aplicação prática:** {c.application}

**Vantagens:** {c.benefits}

**Limitações:** {c.limitations}

**Estrutura de módulos/pastas:**

{c.structure}

{/for}
## 4. Comparação e trade-offs
{arch.comparison}

## 5. Recomendação e justificativa
{arch.recommendation}

## 6. Como implementar
{arch.implementation}

## 7. Segurança
{arch.security}

## 8. Escalabilidade
{arch.scaling}

## 9. Evolução
{arch.evolution}

## 10. Diagramas necessários
{arch.diagrams}

## 11. ADR proposto
{arch.adr}

## 12. Pendências
{arch.pendingDecisions}
