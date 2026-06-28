package com.seleniumgitdebugassistant.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class DebugAssistantCommandTest {

    @Test
    void displaysHelp() {
        StringWriter help = new StringWriter();
        CommandLine commandLine = new CommandLine(new DebugAssistantCommand(new PrintWriter(new StringWriter())));
        commandLine.setOut(new PrintWriter(help));

        int exitCode = commandLine.execute("--help");

        assertEquals(0, exitCode);
        assertTrue(help.toString().contains("Usage: selenium-git-debug"));
        assertTrue(help.toString().contains("--repository"));
        assertTrue(help.toString().contains("--method"));
    }

    @Test
    void printsFoundationPlaceholderWhenRequiredOptionsArePresent() {
        StringWriter output = new StringWriter();
        DebugAssistantCommand command = new DebugAssistantCommand(new PrintWriter(output));
        CommandLine commandLine = new CommandLine(command);

        int exitCode = commandLine.execute(
                "--repository", "C:\\Projects\\Banking",
                "--passing", "maintenance/25.2",
                "--failing", "main",
                "--method", "com.company.tests.LoginTest.loginWithValidUser");

        assertEquals(0, exitCode);
        assertTrue(output.toString().contains("Repository: C:\\Projects\\Banking"));
        assertTrue(output.toString().contains("Analysis workflow is not implemented yet."));
    }
}
