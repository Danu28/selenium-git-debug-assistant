package com.seleniumgitdebugassistant.cli;

import com.seleniumgitdebugassistant.model.AnalysisRequest;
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
    private final PrintWriter err;
    private final InputValidator inputValidator;

    @Option(names = {"-r", "--repository"}, required = true, description = "Path to the target Git repository.")
    private Path repositoryPath;

    @Option(names = {"-p", "--passing"}, required = true, description = "Branch where the Selenium test passes.")
    private String passingBranch;

    @Option(names = {"-f", "--failing"}, required = true, description = "Branch where the Selenium test fails.")
    private String failingBranch;

    @Option(names = {"-m", "--method"}, required = true, description = "Fully qualified breaking test method.")
    private String breakingMethod;

    public DebugAssistantCommand() {
        this(new PrintWriter(System.out, true), new PrintWriter(System.err, true), new InputValidator());
    }

    DebugAssistantCommand(PrintWriter out) {
        this(out, new PrintWriter(System.err, true), new InputValidator());
    }

    DebugAssistantCommand(PrintWriter out, PrintWriter err) {
        this(out, err, new InputValidator());
    }

    private DebugAssistantCommand(PrintWriter out, PrintWriter err, InputValidator inputValidator) {
        this.out = Objects.requireNonNull(out, "out must not be null");
        this.err = Objects.requireNonNull(err, "err must not be null");
        this.inputValidator = Objects.requireNonNull(inputValidator, "inputValidator must not be null");
    }

    @Override
    public Integer call() {
        LOGGER.info("Starting Selenium Git Debug Assistant foundation workflow");
        AnalysisRequest request = new AnalysisRequest(repositoryPath, passingBranch, failingBranch, breakingMethod);
        InputValidationResult validationResult = inputValidator.validate(request);
        if (!validationResult.isValid()) {
            err.println("Invalid input:");
            validationResult.errors().forEach(error -> err.println("- " + error));
            return 2;
        }

        out.printf("Repository: %s%n", request.repositoryPath());
        out.printf("Passing branch: %s%n", request.passingBranch());
        out.printf("Failing branch: %s%n", request.failingBranch());
        out.printf("Breaking method: %s%n", request.breakingMethod());
        out.println("Analysis workflow is not implemented yet.");
        return 0;
    }
}
