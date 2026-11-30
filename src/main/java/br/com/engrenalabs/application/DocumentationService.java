package br.com.engrenalabs.application;

import br.com.engrenalabs.domain.model.*;
import br.com.engrenalabs.domain.port.DocumentPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.*;
import java.nio.file.Path;

@ApplicationScoped
public class DocumentationService {
    private final PlanningService planning;
    private final ArchitectureService architecture;
    private final DocumentPort documents;
    @Inject public DocumentationService(PlanningService planning, ArchitectureService architecture, DocumentPort documents) {
        this.planning=planning; this.architecture=architecture; this.documents=documents;
    }
    public void check(Path output,boolean force) throws IOException { documents.check(output,force); }
    public void generate(ProjectContext context, Path output, boolean force, BufferedReader in, PrintWriter out) throws IOException {
        out.println("Gerando planejamento...");
        Planning p=planning.generate(context);
        String draft=documents.renderPlanning(context,p);
        out.println(draft);
        if (!confirm(in,out,"Aprovar planejamento e exportar?")) { out.println("Cancelado. Nenhum documento gerado."); return; }
        out.println("Salvo: "+documents.write(output,"planejamento.md",draft,force));
        out.println("Analisando alternativas arquiteturais...");
        Architecture a=architecture.generate(context,p);
        out.println("Salvo: "+documents.write(output,"arquiteturas.md",documents.renderArchitecture(context,a),force));
        out.println("Documentação gerada. Revise as propostas antes de implementar.");
    }
    public static boolean confirm(BufferedReader in, PrintWriter out,String message) throws IOException {
        out.print(message+" [s/N]: "); out.flush();
        String s=in.readLine();
        return s!=null && (s.strip().equalsIgnoreCase("s") || s.strip().equalsIgnoreCase("sim"));
    }
}
