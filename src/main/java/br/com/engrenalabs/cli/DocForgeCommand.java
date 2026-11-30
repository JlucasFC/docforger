package br.com.engrenalabs.cli;

import io.quarkus.picocli.runtime.annotations.TopCommand;
import jakarta.inject.Inject;
import picocli.CommandLine.Command;
import picocli.CommandLine.Spec;
import picocli.CommandLine.Model.CommandSpec;
import java.util.concurrent.Callable;

@TopCommand
@Command(name="docforge",version="0.1.0",mixinStandardHelpOptions=true,
    description="Assistente de documentação de software com IA.",subcommands=InitCommand.class)
public class DocForgeCommand implements Callable<Integer> {
    @Inject InitCommand init;
    @Spec CommandSpec spec;
    @Override public Integer call() throws Exception { return init.call(); }
}
