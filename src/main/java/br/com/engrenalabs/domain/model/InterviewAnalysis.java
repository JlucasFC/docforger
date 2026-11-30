package br.com.engrenalabs.domain.model;

import java.util.List;

public record InterviewAnalysis(boolean sufficient, List<Question> questions, List<String> pending) {}
