package br.com.engrenalabs.domain.model;

import java.util.List;

public record Planning(String overview, String objectives, String stakeholders, String scope,
    String outOfScope, List<Requirement> requirements, String actorsAndUseCases,
    String technologyAndConstraints, String modules, String backlogAndMvp, String roadmap,
    String risks, String diagrams, String pendingDecisions) {}
