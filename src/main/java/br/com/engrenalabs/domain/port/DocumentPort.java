package br.com.engrenalabs.domain.port;

import java.io.IOException;
import java.nio.file.Path;
import br.com.engrenalabs.domain.model.*;

public interface DocumentPort {
    void check(Path directory, boolean force) throws IOException;
    String renderPlanning(ProjectContext context, Planning planning);
    String renderArchitecture(ProjectContext context, Architecture architecture);
    Path write(Path directory, String filename, String content, boolean force) throws IOException;
}
