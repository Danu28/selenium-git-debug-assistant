package com.seleniumgitdebugassistant.cli;

import com.seleniumgitdebugassistant.diff.DiffAnalyzer;
import com.seleniumgitdebugassistant.git.GitRepositoryService;
import com.seleniumgitdebugassistant.model.AnalysisRequest;
import com.seleniumgitdebugassistant.model.AnalysisResult;
import com.seleniumgitdebugassistant.parser.JavaParserService;
import com.seleniumgitdebugassistant.service.AnalysisService;
import com.seleniumgitdebugassistant.service.ReportGenerator;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.Callable;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.lib.Repository;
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
    private final AnalysisService analysisService;
    private final ReportGenerator reportGenerator;

    @Option(names = {"-r", "--repository"}, required = true, description = "Path to the target Git repository.")
    private Path repositoryPath;

    @Option(names = {"-p", "--passing"}, required = true, description = "Branch where the Selenium test passes.")
    private String passingBranch;

    @Option(names = {"-f", "--failing"}, required = true, description = "Branch where the Selenium test fails.")
    private String failingBranch;

    @Option(names = {"-m", "--method"}, required = true, description = "Fully qualified breaking test method.")
    private String breakingMethod;

    public DebugAssistantCommand() {
        this(new PrintWriter(System.out, true), new PrintWriter(System.err, true),
                new InputValidator(), defaultAnalysisService(), new ReportGenerator());
    }

    DebugAssistantCommand(PrintWriter out) {
        this(out, new PrintWriter(System.err, true), new InputValidator(), defaultAnalysisService(),
                new ReportGenerator());
    }

    DebugAssistantCommand(PrintWriter out, PrintWriter err) {
        this(out, err, new InputValidator(), defaultAnalysisService(), new ReportGenerator());
    }

    DebugAssistantCommand(PrintWriter out, PrintWriter err, InputValidator inputValidator,
                          AnalysisService analysisService, ReportGenerator reportGenerator) {
        this.out = Objects.requireNonNull(out, "out must not be null");
        this.err = Objects.requireNonNull(err, "err must not be null");
        this.inputValidator = Objects.requireNonNull(inputValidator, "inputValidator must not be null");
        this.analysisService = Objects.requireNonNull(analysisService, "analysisService must not be null");
        this.reportGenerator = Objects.requireNonNull(reportGenerator, "reportGenerator must not be null");
    }

    @Override
    public Integer call() {
        LOGGER.info("Starting Selenium Git Debug Assistant analysis");

        AnalysisRequest request = new AnalysisRequest(
                repositoryPath, passingBranch, failingBranch, breakingMethod);

        InputValidationResult validationResult = inputValidator.validate(request);
        if (!validationResult.isValid()) {
            err.println("Invalid input:");
            validationResult.errors().forEach(error -> err.println("- " + error));
            return 2;
        }

        try (Git git = Git.open(repositoryPath.toFile())) {
            Repository repo = git.getRepository();
            if (repo.resolve(passingBranch) == null) {
                err.println("Error: Passing branch not found: " + passingBranch);
                return 2;
            }
            if (repo.resolve(failingBranch) == null) {
                err.println("Error: Failing branch not found: " + failingBranch);
                return 2;
            }
        } catch (IOException e) {
            err.println("Error: Unable to verify branches: " + e.getMessage());
            return 2;
        }

        try {
            AnalysisResult result = analysisService.analyze(request);
            String report = reportGenerator.generateReport(result);
            out.println(report);
            return result.totalChangedMethods() > 0 ? 0 : 1;
        } catch (Exception exception) {
            LOGGER.error("Analysis failed", exception);
            err.println("Error: " + exception.getMessage());
            StringWriter sw = new StringWriter();
            exception.printStackTrace(new PrintWriter(sw));
            err.println(sw.toString());
            return 2;
        }
    }

    private static AnalysisService defaultAnalysisService() {
        return new AnalysisService(
                new GitRepositoryService(),
                new JavaParserService(),
                new DiffAnalyzer());
    }
}
