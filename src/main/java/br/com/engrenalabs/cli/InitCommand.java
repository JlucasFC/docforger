package br.com.engrenalabs.cli;

import br.com.engrenalabs.application.*;
import jakarta.inject.Inject;
import jakarta.enterprise.context.Dependent;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@Dependent
@Command(name="init",mixinStandardHelpOptions=true,description="Iniciar entrevista e gerar documentação.")
public class InitCommand implements Callable<Integer> {
    @Inject InterviewService interview;
    @Inject com.fasterxml.jackson.databind.ObjectMapper mapper;
    @Option(names="--context",description="Reutilizar contexto de entrevista salvo em JSON.")
    Path contextFile;
    @Inject DocumentationService documentation;
    @Option(names={"-o","--output"},defaultValue="docs",description="Diretório de saída (padrão: docs).")
    Path output=Path.of("docs");
    @Option(names="--force",description="Permitir substituir documentos existentes após confirmação.")
    boolean force;
    @Option(names="--rounds",defaultValue="3",description="Rodadas complementares (0 a 5).")
    int rounds=3;
    @Override public Integer call() {
        var out=new PrintWriter(System.out,true,StandardCharsets.UTF_8);
        var in=new BufferedReader(new InputStreamReader(System.in,StandardCharsets.UTF_8));
        if (rounds<0 || rounds>5) { System.err.println("--rounds deve estar entre 0 e 5."); return 2; }
        try {
            String key = org.eclipse.microprofile.config.ConfigProvider.getConfig()
                .getOptionalValue("quarkus.langchain4j.openai.api-key", String.class).orElse("");
            if (key.isBlank() || key.equals("docforge-not-configured")) {
                System.err.println("Configure OPENAI_API_KEY antes de iniciar a entrevista.");
                return 2;
            }
            documentation.check(output,force);
            out.println("DocForge CLI — documentação assistida por IA");
            out.println("Não informe senhas, tokens ou dados sensíveis. As respostas serão enviadas ao provedor de IA configurado.");
            out.println("Digite /cancelar a qualquer momento para encerrar a entrevista.");
            if (!DocumentationService.confirm(in,out,"Continuar?")) return 0;
            if (force && !DocumentationService.confirm(in,out,"Autoriza substituir documentos existentes?")) return 0;
            var context=contextFile == null ? interview.conduct(in,out,rounds) : mapper.readValue(contextFile.toFile(), br.com.engrenalabs.domain.model.ProjectContext.class);
            out.println("\nContexto coletado:\n"+context);
            if (!DocumentationService.confirm(in,out,"Confirma o contexto do projeto?")) return 0;
            java.nio.file.Files.createDirectories(output);
            Path checkpoint=java.nio.file.Files.createTempFile(output,"contexto-",".json");
            mapper.writerWithDefaultPrettyPrinter().writeValue(checkpoint.toFile(),context);
            out.println("Contexto salvo: "+checkpoint+" (reutilize com --context).");
            documentation.generate(context,output,force,in,out);
            return 0;
        } catch (EOFException e) {
            out.println("Entrevista cancelada."); return 0;
        } catch (Exception e) {
            System.err.println("Falha na documentação ("+e.getClass().getSimpleName()+"). Confira configuração de IA, conexão e arquivos de saída.");
            if (e instanceof IOException || e instanceof IllegalStateException)
                System.err.println(e.getMessage());
            return 1;
        }
    }
}
