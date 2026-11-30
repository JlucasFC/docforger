package br.com.engrenalabs;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import io.quarkus.test.junit.main.*;

@QuarkusMainTest
public class GreetingCommandTest {
    @Test
    @Launch({"--help"})
    void help(LaunchResult result) {
        assertEquals(0,result.exitCode());
        assertTrue(result.getOutput().contains("docforge"),result.getOutput());
        assertTrue(result.getOutput().contains("init"),result.getOutput());
    }
    @Test
    @Launch({"init","--help"})
    void initHelp(LaunchResult result) {
        assertEquals(0,result.exitCode());
        assertTrue(result.getOutput().contains("--output"),result.getOutput());
    }
}
