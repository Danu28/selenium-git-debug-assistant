package com.seleniumgitdebugassistant.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.seleniumgitdebugassistant.model.MethodCall;
import com.seleniumgitdebugassistant.model.ParsedMethod;
import org.junit.jupiter.api.Test;

class JavaParserServiceTest {

    private final JavaParserService service = new JavaParserService();

    @Test
    void findsMethodAndExtractsCalls() {
        String source = """
                package com.example;
                public class LoginTest {
                    public void testLogin() {
                        login("user", "pass");
                        validateSession();
                    }
                    public void login(String u, String p) {}
                    private void validateSession() {}
                }
                """;

        ParsedMethod result = service.parseMethod(source, "LoginTest", "testLogin");

        assertEquals("LoginTest", result.className());
        assertEquals("testLogin", result.methodName());
        assertEquals(2, result.calls().size());
        assertEquals("login", result.calls().get(0).methodName());
        assertEquals("validateSession", result.calls().get(1).methodName());
    }

    @Test
    void extractsCallsWithScope() {
        String source = """
                package com.example;
                public class LoginTest {
                    public void testLogin() {
                        driver.findElement();
                        this.cleanup();
                    }
                    private void cleanup() {}
                }
                """;

        ParsedMethod result = service.parseMethod(source, "LoginTest", "testLogin");

        assertEquals(2, result.calls().size());
        assertEquals("driver", result.calls().get(0).scope());
        assertEquals("findElement", result.calls().get(0).methodName());
        assertEquals("this", result.calls().get(1).scope());
        assertEquals("cleanup", result.calls().get(1).methodName());
    }

    @Test
    void returnsEmptyWhenMethodHasNoCalls() {
        String source = """
                package com.example;
                public class LoginTest {
                    public void testLogin() {
                        int x = 1;
                    }
                }
                """;

        ParsedMethod result = service.parseMethod(source, "LoginTest", "testLogin");

        assertTrue(result.calls().isEmpty());
    }

    @Test
    void throwsWhenTypeNotFound() {
        String source = """
                package com.example;
                public class LoginTest {}
                """;

        JavaParserException exception = assertThrows(
                JavaParserException.class,
                () -> service.parseMethod(source, "MissingType", "testLogin"));

        assertTrue(exception.getMessage().contains("Type not found: MissingType"));
    }

    @Test
    void throwsWhenMethodNotFound() {
        String source = """
                package com.example;
                public class LoginTest {
                    public void testLogin() {}
                }
                """;

        JavaParserException exception = assertThrows(
                JavaParserException.class,
                () -> service.parseMethod(source, "LoginTest", "missingMethod"));

        assertTrue(exception.getMessage().contains("Method not found: LoginTest.missingMethod"));
    }

    @Test
    void tracksLineNumbers() {
        String source = """
                package com.example;
                public class LoginTest {
                    public void testLogin() {
                        stepOne();
                        stepTwo();
                    }
                    private void stepOne() {}
                    private void stepTwo() {}
                }
                """;

        ParsedMethod result = service.parseMethod(source, "LoginTest", "testLogin");

        assertEquals(2, result.calls().size());
        assertEquals(4, result.calls().get(0).lineNumber());
        assertEquals(5, result.calls().get(1).lineNumber());
    }
}
