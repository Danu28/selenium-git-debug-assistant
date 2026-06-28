package com.seleniumgitdebugassistant;

import com.seleniumgitdebugassistant.cli.DebugAssistantCommand;
import picocli.CommandLine;

public final class Application {

    private Application() {
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new DebugAssistantCommand()).execute(args);
        System.exit(exitCode);
    }
}
