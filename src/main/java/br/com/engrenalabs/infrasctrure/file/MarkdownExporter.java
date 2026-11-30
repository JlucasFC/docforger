package br.com.engrenalabs.infrasctrure.file;

import br.com.engrenalabs.domain.model.*;
import br.com.engrenalabs.domain.port.DocumentPort;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

@ApplicationScoped
public class MarkdownExporter implements DocumentPort {
    @Inject @Location("planejamento.md") Template planningTemplate;
    @Inject @Location("arquiteturas.md") Template architectureTemplate;
    @Override public void check(Path dir,boolean force) throws IOException {
        if (Files.exists(dir) && !Files.isDirectory(dir)) throw new IOException("A saída não é um diretório.");
        for (String name:new String[]{"planejamento.md","arquiteturas.md"}) {
            Path path=dir.resolve(name);
            if (Files.isSymbolicLink(path) || Files.isDirectory(path)) throw new IOException("Destino inválido: "+path);
            if (!force && Files.exists(path)) throw new FileAlreadyExistsException(path.toString());
        }
    }
    @Override public String renderPlanning(ProjectContext c,Planning p) {
        return planningTemplate.data("project",c).data("plan",p).render();
    }
    @Override public String renderArchitecture(ProjectContext c,Architecture a) {
        return architectureTemplate.data("project",c).data("arch",a).render();
    }
    @Override public Path write(Path dir,String name,String content,boolean force) throws IOException {
        if (!name.equals("planejamento.md") && !name.equals("arquiteturas.md")) throw new IOException("Nome de documento inválido.");
        if (content==null || content.isBlank()) throw new IOException("Documento vazio.");
        Files.createDirectories(dir);
        Path path=dir.resolve(name);
        if (Files.isSymbolicLink(path)) throw new IOException("Destino é um link simbólico.");
        if (!force) Files.writeString(path,content,StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);
        else {
            Path temp=Files.createTempFile(dir,".docforge-",".tmp");
            try {
                Files.writeString(temp,content,StandardCharsets.UTF_8);
                Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);
            } finally { Files.deleteIfExists(temp); }
        }
        return path.toAbsolutePath().normalize();
    }
}
