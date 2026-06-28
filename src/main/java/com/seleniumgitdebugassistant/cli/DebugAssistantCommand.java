package com.seleniumgitdebugassistant.cli;

import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.Callable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "selenium-git-debug",
        mixinStandardHelpOptions = true,
        version = "Selenium Git Debug Assistant 0.1.0",
        description = "Identifies Git commits likely related to a Selenium test failure.")
public final class DebugAssistantCommand implements Callable<Integer> {

    private static final Logger LOGGER = LoggerFactory.getLogger(DebugAssistantCommand.class);

    private final PrintWriter out;

    @Option(names = {"-r", "--repository"}, required = true, description = "Path to the target Git repository.")
    private Path repositoryPath;

    @Option(names = {"-p", "--passing"}, required = true, description = "Branch where the Selenium test passes.")
    private String passingBranch;

    @Option(names = {"-f", "--failing"}, required = true, description = "Branch where the Selenium test fails.")
    private String failingBranch;

    @Option(names = {"-m", "--method"}, required = true, description = "Fully qualified breaking test method.")
    private String breakingMethod;

    public DebugAssistantCommand() {
        this(new PrintWriter(System.out, true));
    }

    DebugAssistantCommand(PrintWriter out) {
        this.out = Objects.requireNonNull(out, "out must not be null");
    }

    @Override
    public Integer call() {
        LOGGER.info("Starting Selenium Git Debug Assistant foundation workflow");
        out.printf("Repository: %s%n", repositoryPath);
        out.printf("Passing branch: %s%n", passingBranch);
        out.printf("Failing branch: %s%n", failingBranch);
        out.printf("Breaking method: %s%n", breakingMethod);
        out.println("Analysis workflow is not implemented yet.");
        return 0;
    }
}
