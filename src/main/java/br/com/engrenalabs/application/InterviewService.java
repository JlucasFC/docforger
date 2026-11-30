package br.com.engrenalabs.application;

import br.com.engrenalabs.domain.model.*;
import br.com.engrenalabs.domain.port.AiPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.*;
import java.util.*;

@ApplicationScoped
public class InterviewService {
    private final AiPort ai;
    @Inject
    public InterviewService(AiPort ai) { this.ai = ai; }

    public ProjectContext conduct(BufferedReader in, PrintWriter out, int rounds) throws IOException {
        String name = ask(in,out,"Nome do projeto",true);
        String description = ask(in,out,"Descrição resumida",true);
        String problem = ask(in,out,"Qual problema resolve?",true);
        String audience = ask(in,out,"Público-alvo",false);
        String type = ask(in,out,"Tipo de aplicação (web, mobile, CLI, etc.)",false);
        Integer team = null;
        while (true) {
            String value = ask(in,out,"Número de desenvolvedores",false);
            if (value.equals("Ainda não definido")) break;
            try { team = Integer.parseInt(value); if (team > 0) break; } catch (NumberFormatException ignored) {}
            out.println("Informe um inteiro positivo ou deixe em branco.");
        }
        var technologies = list(ask(in,out,"Tecnologias desejadas (separadas por vírgula)",false));
        var features = list(ask(in,out,"Funcionalidades principais (separadas por vírgula)",true));
        var ctx = new ProjectContext(name,description,problem,audience,type,team,technologies,features,Map.of());
        for (String q : List.of("Regras de negócio e restrições de escopo", "Volume de usuários e desempenho esperado",
            "Segurança, privacidade e permissões", "Integrações e armazenamento", "Infraestrutura e implantação",
            "Prazo, orçamento e experiência da equipe")) ctx = ctx.withAnswer(q,ask(in,out,q,false));
        Set<String> seen = new HashSet<>();
        ctx.additionalAnswers().keySet().forEach(q -> seen.add(normalize(q)));
        for (int i=0; i<rounds; i++) {
            out.println("Analisando lacunas com IA...");
            InterviewAnalysis analysis = ai.analyze(ctx);
            if (analysis == null) throw new IllegalStateException("Entrevista retornou resposta vazia.");
            if (analysis.sufficient()) {
                if (analysis.pending()!=null && !analysis.pending().isEmpty())
                    out.println("Pendências sugeridas: " + analysis.pending());
                break;
            }
            int count=0;
            if (analysis.questions()!=null) for (Question q : analysis.questions()) {
                if (q==null || q.text()==null || q.text().isBlank() || !seen.add(normalize(q.text()))) continue;
                ctx = ctx.withAnswer(q.text(),ask(in,out,q.text(),false));
                if (++count==5) break;
            }
            if (count==0) break;
        }
        return ctx;
    }

    public static String ask(BufferedReader in, PrintWriter out, String question, boolean required) throws IOException {
        while (true) {
            out.print(question + (required?"":" [Enter = indefinido]") + ": "); out.flush();
            String line=in.readLine();
            if (line==null || line.strip().equalsIgnoreCase("/cancelar")) throw new EOFException("Entrevista cancelada.");
            if (!line.isBlank()) return line.strip();
            if (!required) return "Ainda não definido";
            out.println("Este campo é obrigatório.");
        }
    }
    private static String normalize(String s) { return s.strip().toLowerCase(Locale.ROOT).replaceAll("\\s+"," "); }
    private static List<String> list(String s) { return s.equals("Ainda não definido")?List.of():Arrays.stream(s.split(",")).map(String::strip).filter(v->!v.isEmpty()).toList(); }
}
