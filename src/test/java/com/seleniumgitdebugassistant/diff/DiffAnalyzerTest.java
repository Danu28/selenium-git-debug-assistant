package com.seleniumgitdebugassistant.diff;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DiffAnalyzerTest {

    private final DiffAnalyzer analyzer = new DiffAnalyzer();

    @Test
    void detectsIdenticalBodiesAsNotChanged() {
        String source = """
                public class LoginTest {
                    public void login() {
                        System.out.println("hello");
                    }
                }
                """;

        boolean changed = analyzer.methodChanged(source, source, "LoginTest", "login");

        assertFalse(changed);
    }

    @Test
    void detectsDifferentBodiesAsChanged() {
        String sourceA = """
                public class LoginTest {
                    public void login() {
                        stepOne();
                    }
                }
                """;
        String sourceB = """
                public class LoginTest {
                    public void login() {
                        stepOne();
                        stepTwo();
                    }
                }
                """;

        boolean changed = analyzer.methodChanged(sourceA, sourceB, "LoginTest", "login");

        assertTrue(changed);
    }

    @Test
    void detectsMethodAddedInOneVersion() {
        String sourceA = """
                public class LoginTest {
                    public void testLogin() {}
                }
                """;
        String sourceB = """
                public class LoginTest {
                    public void testLogin() {}
                    public void login() {}
                }
                """;

        boolean changed = analyzer.methodChanged(sourceA, sourceB, "LoginTest", "login");

        assertTrue(changed);
    }

    @Test
    void detectsMethodRemovedInOneVersion() {
        String sourceA = """
                public class LoginTest {
                    public void testLogin() {}
                    public void login() {}
                }
                """;
        String sourceB = """
                public class LoginTest {
                    public void testLogin() {}
                }
                """;

        boolean changed = analyzer.methodChanged(sourceA, sourceB, "LoginTest", "login");

        assertTrue(changed);
    }

    @Test
    void returnsFalseWhenMethodMissingFromBoth() {
        String source = """
                public class LoginTest {
                    public void testLogin() {}
                }
                """;

        boolean changed = analyzer.methodChanged(source, source, "LoginTest", "missingMethod");

        assertFalse(changed);
    }
}
