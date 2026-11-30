package br.com.engrenalabs;

import br.com.engrenalabs.application.*;
import br.com.engrenalabs.domain.model.*;
import br.com.engrenalabs.domain.port.AiPort;
import br.com.engrenalabs.infrasctrure.file.MarkdownExporter;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class DocumentationTest {
    @Inject MarkdownExporter exporter;
    @TempDir Path dir;
    final ProjectContext context=new ProjectContext("Estoque","Controle","Perdas","Lojas","Web",2,List.of("Java"),List.of("Cadastro"),Map.of());
    Planning planning(List<Requirement> r) {
        return new Planning("Visão","Objetivos","Público","Escopo","Exclusões",r,
            "Atores","Java","Módulos","MVP","Roadmap","Riscos","DER","Pendências");
    }
    final Requirement requirement=new Requirement("RF001","Cadastrar produto","ALTA","CONFIRMADO","Cadastro","Produto salvo");
    Architecture architecture() {
        var c1=new Architecture.Candidate("Monólito","DISTRIBUICAO","Conceito","Aplicação","Vantagens","Limitações","Pastas","Baixa","Baixo","Simples","Alta");
        var c2=new Architecture.Candidate("Microsserviços","DISTRIBUICAO","Conceito","Aplicação","Vantagens","Limitações","Pastas","Alta","Alto","Complexa","Baixa");
        return new Architecture("Contexto","Critérios",List.of(c1,c2),"Comparação","Monólito","Implementação","Segurança","Escala","Evolução","C4","ADR","Pendências");
    }
    AiPort fake(Planning p) {
        return new AiPort() {
            public InterviewAnalysis analyze(ProjectContext c) { return new InterviewAnalysis(true,List.of(),List.of()); }
            public Planning plan(ProjectContext c) { return p; }
            public Architecture architecture(ProjectContext c, Planning accepted) { assertSame(p,accepted); return DocumentationTest.this.architecture(); }
        };
    }
    @Test void createsBothDocumentsAndProtectsExistingFiles() throws IOException {
        var ai=fake(planning(List.of(requirement)));
        var service=new DocumentationService(new PlanningService(ai),new ArchitectureService(ai),exporter);
        service.check(dir,false);
        service.generate(context,dir,false,new BufferedReader(new StringReader("s\n")),new PrintWriter(new StringWriter()));
        assertTrue(Files.readString(dir.resolve("planejamento.md")).contains("RF001"));
        assertTrue(Files.readString(dir.resolve("arquiteturas.md")).contains("Microsserviços"));
        assertThrows(FileAlreadyExistsException.class,()->service.check(dir,false));
        assertThrows(FileAlreadyExistsException.class,()->exporter.write(dir,"planejamento.md","novo",false));
    }
    @Test void rejectsDuplicateRequirements() {
        var service=new PlanningService(fake(planning(List.of(requirement,requirement))));
        assertThrows(IllegalStateException.class,()->service.generate(context));
    }
    @Test void cancellationDoesNotWriteDocuments() throws IOException {
        var ai=fake(planning(List.of(requirement)));
        new DocumentationService(new PlanningService(ai),new ArchitectureService(ai),exporter)
            .generate(context,dir,false,new BufferedReader(new StringReader("n\n")),new PrintWriter(new StringWriter()));
        assertFalse(Files.exists(dir.resolve("planejamento.md")));
    }
}
