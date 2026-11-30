package br.com.engrenalabs.domain.model;

public record Requirement(String id, String description, String priority, String status,
    String source, String acceptanceCriteria) {}
