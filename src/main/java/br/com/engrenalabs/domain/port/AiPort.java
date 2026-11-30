package br.com.engrenalabs.domain.port;

import br.com.engrenalabs.domain.model.*;

public interface AiPort {
    InterviewAnalysis analyze(ProjectContext context);
    Planning plan(ProjectContext context);
    Architecture architecture(ProjectContext context, Planning planning);
}
