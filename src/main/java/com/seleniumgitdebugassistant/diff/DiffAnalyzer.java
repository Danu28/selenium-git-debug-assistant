package com.seleniumgitdebugassistant.diff;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.stmt.BlockStmt;

import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class DiffAnalyzer {

    public boolean methodChanged(String sourceA, String sourceB, String className, String methodName) {
        Objects.requireNonNull(sourceA, "sourceA must not be null");
        Objects.requireNonNull(sourceB, "sourceB must not be null");
        Objects.requireNonNull(className, "className must not be null");
        Objects.requireNonNull(methodName, "methodName must not be null");

        Optional<String> bodyA = tryExtractMethodBody(sourceA, className, methodName);
        Optional<String> bodyB = tryExtractMethodBody(sourceB, className, methodName);

        if (bodyA.isEmpty() && bodyB.isEmpty()) {
            return false;
        }
        if (bodyA.isEmpty() || bodyB.isEmpty()) {
            return true;
        }
        return !bodyA.get().equals(bodyB.get());
    }

    public boolean methodChangedInAnyClass(String sourceA, String sourceB, String methodName) {
        Set<String> classNames = new HashSet<>();
        extractAllClassNames(sourceA, classNames);
        extractAllClassNames(sourceB, classNames);
        for (String cn : classNames) {
            if (methodChanged(sourceA, sourceB, cn, methodName)) {
                return true;
            }
        }
        return false;
    }

    private void extractAllClassNames(String source, Set<String> classNames) {
        try {
            CompilationUnit cu = StaticJavaParser.parse(source);
            for (TypeDeclaration<?> type : cu.getTypes()) {
                classNames.add(type.getNameAsString());
                for (var nested : type.findAll(TypeDeclaration.class)) {
                    classNames.add(nested.getNameAsString());
                }
            }
        } catch (Exception ignored) {
        }
    }

    public Optional<String> tryExtractMethodBody(String source, String className, String methodName) {
        try {
            CompilationUnit cu = StaticJavaParser.parse(source);
            for (TypeDeclaration<?> type : cu.getTypes()) {
                if (type.getNameAsString().equals(className)) {
                    for (MethodDeclaration method : type.getMethodsByName(methodName)) {
                        Optional<BlockStmt> body = method.getBody();
                        if (body.isPresent()) {
                            return body.map(Object::toString);
                        }
                    }
                    return Optional.empty();
                }
            }
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
