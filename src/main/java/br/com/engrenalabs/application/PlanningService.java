package br.com.engrenalabs.application;

import br.com.engrenalabs.domain.model.*;
import br.com.engrenalabs.domain.port.AiPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.HashSet;
import java.util.Set;

@ApplicationScoped
public class PlanningService {
    private final AiPort ai;
    @Inject public PlanningService(AiPort ai) { this.ai=ai; }
    public Planning generate(ProjectContext context) {
        Planning p=ai.plan(context);
        validate(p);
        return p;
    }
    public static void validate(Planning p) {
        if (p==null || p.requirements()==null || p.requirements().isEmpty())
            throw new IllegalStateException("Planejamento sem requisitos.");
        requireText(p.overview(),p.objectives(),p.stakeholders(),p.scope(),p.outOfScope(),p.actorsAndUseCases(),
            p.technologyAndConstraints(),p.modules(),p.backlogAndMvp(),p.roadmap(),p.risks(),p.diagrams(),p.pendingDecisions());
        var ids=new HashSet<String>();
        for (Requirement r:p.requirements()) {
            if (r==null) throw new IllegalStateException("Requisito vazio.");
            requireText(r.id(),r.description(),r.priority(),r.status(),r.source(),r.acceptanceCriteria());
            if (!r.id().matches("(RF|RNF|RN)\\d{3,}") || !ids.add(r.id()))
                throw new IllegalStateException("Identificador de requisito inválido ou duplicado: "+r.id());
            if (!Set.of("ALTA","MEDIA","BAIXA").contains(r.priority()) ||
                !Set.of("CONFIRMADO","PROPOSTO","PENDENTE").contains(r.status()))
                throw new IllegalStateException("Prioridade ou status de requisito inválido: "+r.id());
        }
    }
    static void requireText(String... fields) {
        for (String f:fields) if (f==null || f.isBlank()) throw new IllegalStateException("IA retornou campo obrigatório vazio.");
    }
}
