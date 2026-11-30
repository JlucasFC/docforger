package br.com.engrenalabs.domain.model;

import java.util.List;

public record Architecture(String context, String criteria, List<Candidate> candidates,
    String comparison, String recommendation, String implementation, String security,
    String scaling, String evolution, String diagrams, String adr, String pendingDecisions) {

    public record Candidate(String name, String dimension, String concept, String application,
        String benefits, String limitations, String structure, String complexity, String cost,
        String maintainability, String fit) {}
}
