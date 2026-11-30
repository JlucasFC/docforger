package br.com.engrenalabs.application;

import br.com.engrenalabs.domain.model.*;
import br.com.engrenalabs.domain.port.AiPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.HashMap;
import java.util.HashSet;

@ApplicationScoped
public class ArchitectureService {
    private final AiPort ai;
    @Inject public ArchitectureService(AiPort ai) { this.ai=ai; }
    public Architecture generate(ProjectContext context, Planning planning) {
        Architecture a=ai.architecture(context,planning);
        validate(a);
        return a;
    }
    public static void validate(Architecture a) {
        if (a==null || a.candidates()==null || a.candidates().size()<2)
            throw new IllegalStateException("A análise deve conter alternativas arquiteturais.");
        PlanningService.requireText(a.context(),a.criteria(),a.comparison(),a.recommendation(),a.implementation(),
            a.security(),a.scaling(),a.evolution(),a.diagrams(),a.adr(),a.pendingDecisions());
        var counts=new HashMap<String,Integer>();
        var names=new HashSet<String>();
        for (var c:a.candidates()) {
            if (c==null) throw new IllegalStateException("Alternativa vazia.");
            PlanningService.requireText(c.name(),c.dimension(),c.concept(),c.application(),c.benefits(),
                c.limitations(),c.structure(),c.complexity(),c.cost(),c.maintainability(),c.fit());
            if (!names.add(c.name().strip().toLowerCase(java.util.Locale.ROOT)))
                throw new IllegalStateException("Alternativa repetida.");
            counts.merge(c.dimension(),1,Integer::sum);
        }
        if (counts.values().stream().noneMatch(n->n>=2))
            throw new IllegalStateException("Compare ao menos duas alternativas na mesma dimensão.");
    }
}
