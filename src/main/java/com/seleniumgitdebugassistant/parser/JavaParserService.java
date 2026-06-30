package com.seleniumgitdebugassistant.parser;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.stmt.Statement;
import com.seleniumgitdebugassistant.model.MethodCall;
import com.seleniumgitdebugassistant.model.ParsedMethod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class JavaParserService {

    public ParsedMethod parseMethod(String sourceCode, String className, String methodName) {
        Objects.requireNonNull(sourceCode, "sourceCode must not be null");
        Objects.requireNonNull(className, "className must not be null");
        Objects.requireNonNull(methodName, "methodName must not be null");

        CompilationUnit cu = StaticJavaParser.parse(sourceCode);

        TypeDeclaration<?> typeDeclaration = cu.findAll(TypeDeclaration.class)
                .stream()
                .filter(td -> td.getNameAsString().equals(className))
                .findFirst()
                .orElseThrow(() -> new JavaParserException("Type not found: " + className));

        MethodDeclaration methodDeclaration = typeDeclaration.getMethodsByName(methodName)
                .stream()
                .findFirst()
                .orElseThrow(() -> new JavaParserException("Method not found: " + className + "." + methodName));

        List<MethodCall> calls = extractFirstLevelCalls(methodDeclaration);

        return new ParsedMethod(className, methodName, calls);
    }

    private List<MethodCall> extractFirstLevelCalls(MethodDeclaration method) {
        Set<String> seenMethods = new HashSet<>();
        List<MethodCall> calls = new ArrayList<>();

        if (method.getBody().isEmpty()) {
            return calls;
        }

        NodeList<Statement> statements = method.getBody().get().getStatements();
        for (Statement statement : statements) {
            statement.findAll(MethodCallExpr.class).forEach(expr -> {
                String methodName = expr.getNameAsString();
                String scope = expr.getScope()
                        .map(Object::toString)
                        .orElse(null);
                String dedupKey = scope != null ? scope + "." + methodName : methodName;
                if (seenMethods.add(dedupKey)) {
                    int line = expr.getBegin().map(p -> p.line).orElse(0);
                    calls.add(new MethodCall(scope, methodName, line));
                }
            });
        }

        return calls;
    }
}
