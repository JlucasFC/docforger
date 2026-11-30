package br.com.engrenalabs.domain.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record ProjectContext(String name, String description, String problem, String targetAudience,
    String applicationType, Integer teamSize, List<String> technologies, List<String> features,
    Map<String, String> additionalAnswers) {

    public ProjectContext {
        technologies = List.copyOf(technologies);
        features = List.copyOf(features);
        additionalAnswers = Collections.unmodifiableMap(new LinkedHashMap<>(additionalAnswers));
    }

    public ProjectContext withAnswer(String question, String answer) {
        var answers = new LinkedHashMap<>(additionalAnswers);
        answers.put(question, answer);
        return new ProjectContext(name, description, problem, targetAudience, applicationType,
            teamSize, technologies, features, answers);
    }
}
