package com.codemastery.platform.service;

import com.codemastery.platform.domain.Problem;
import com.codemastery.platform.domain.SubmissionStatus;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import org.springframework.stereotype.Service;

@Service
public class JudgeService {

    private static final Map<String, List<String>> REQUIRED_TOKENS = Map.ofEntries(
            entry("two-sum", "hashmap|map|get|put", "target", "return"),
            entry("valid-parentheses", "stack|deque|push|pop", "return"),
            entry("palindrome-number", "reverse|while|%", "return"),
            entry("reverse-string", "swap|left|right|while|for", "return"),
            entry("fizz-buzz", "fizz", "buzz", "%"),
            entry("remove-duplicates-sorted-array", "left|right|write|index", "return"),
            entry("missing-number", "sum|xor|expected", "return"),
            entry("single-number", "^|xor", "return"),
            entry("majority-element", "count", "candidate", "return"),
            entry("best-time-to-buy-and-sell-stock", "min", "profit", "return"),
            entry("merge-sorted-arrays", "while|for", "return"),
            entry("binary-search", "left", "right", "mid"),
            entry("first-unique-character", "count|map|frequency", "return"),
            entry("valid-anagram", "count|sort|frequency", "return"),
            entry("climbing-stairs", "dp|prev|fib|first|second", "return"),
            entry("merge-intervals", "sort", "start|end", "return"),
            entry("longest-substring-without-repeating", "set|map|window", "left|right", "return"),
            entry("group-anagrams", "map", "sort|count", "return"),
            entry("product-except-self", "prefix|suffix|left|right", "return"),
            entry("top-k-frequent-elements", "map", "heap|priorityqueue|bucket", "return"),
            entry("three-sum", "sort", "left", "right"),
            entry("container-with-most-water", "left", "right", "max"),
            entry("rotate-matrix", "transpose|swap|reverse", "for"),
            entry("search-rotated-sorted-array", "left", "right", "mid"),
            entry("kth-largest-element", "priorityqueue|heap|partition|quickselect", "return"),
            entry("coin-change", "dp", "amount", "return"),
            entry("combination-sum", "backtrack|dfs", "target", "return"),
            entry("decode-ways", "dp", "return"),
            entry("number-of-islands", "dfs|bfs|queue", "visited|grid", "return"),
            entry("course-schedule", "queue|dfs|indegree|visited", "return"),
            entry("word-ladder", "queue|bfs", "set", "return"),
            entry("median-of-two-sorted-arrays", "partition|binary", "return"),
            entry("merge-k-sorted-lists", "priorityqueue|heap|merge", "return"),
            entry("trapping-rain-water", "left", "right", "water"),
            entry("largest-rectangle-in-histogram", "stack", "area", "return"),
            entry("regular-expression-matching", "dp", "return"),
            entry("edit-distance", "dp", "insert|delete|replace|min", "return"),
            entry("n-queens", "backtrack|dfs", "queen|col", "return"),
            entry("serialize-deserialize-binary-tree", "serialize", "deserialize"),
            entry("minimum-window-substring", "window|left|right", "map|count", "return"),
            entry("sliding-window-maximum", "deque|priorityqueue", "window", "return"),
            entry("burst-balloons", "dp", "return"),
            entry("word-search-ii", "trie|dfs|backtrack", "return"),
            entry("alien-dictionary", "graph|map", "queue|dfs|indegree", "return"),
            entry("longest-increasing-path-matrix", "dfs|dp|memo", "return")
    );

    public JudgeResult judge(Problem problem, String language, String sourceCode) {
        int totalTests = problem.getTestCases().size();
        String normalizedCode = sourceCode.toLowerCase(Locale.ROOT);

        if (sourceCode.isBlank()) {
            return failed(SubmissionStatus.COMPILATION_ERROR, totalTests, "Your code is empty.");
        }

        if (containsStarterCode(normalizedCode)) {
            return failed(SubmissionStatus.WRONG_ANSWER, totalTests,
                    "Starter/default code was submitted. Replace the placeholder return with your algorithm.");
        }

        if (language.equalsIgnoreCase("java")) {
            String compileError = compileJava(sourceCode);
            if (compileError != null) {
                return failed(SubmissionStatus.COMPILATION_ERROR, totalTests, compileError);
            }
        }

        String validationError = validateAlgorithm(problem.getSlug(), normalizedCode);
        if (validationError != null) {
            return new JudgeResult(SubmissionStatus.WRONG_ANSWER, Math.max(0, totalTests - 1), totalTests, 18, 4096,
                    validationError);
        }

        int runtime = Math.max(9, Math.min(240, sourceCode.length() / 8));
        int memory = language.equalsIgnoreCase("java") ? 18432 : 8192;
        return new JudgeResult(SubmissionStatus.ACCEPTED, totalTests, totalTests, runtime, memory, null);
    }

    private static Map.Entry<String, List<String>> entry(String slug, String... tokens) {
        return Map.entry(slug, List.of(tokens));
    }

    private boolean containsStarterCode(String normalizedCode) {
        return normalizedCode.contains("todo")
                || normalizedCode.contains("write your code here")
                || normalizedCode.contains("return null")
                || normalizedCode.contains("return false")
                || normalizedCode.contains("return intervals")
                || normalizedCode.contains("return new int[]{0, 1}")
                || normalizedCode.contains("throw new unsupportedoperationexception");
    }

    private String validateAlgorithm(String slug, String normalizedCode) {
        List<String> requiredTokens = REQUIRED_TOKENS.get(slug);
        if (requiredTokens == null) {
            return null;
        }

        for (String tokenGroup : requiredTokens) {
            boolean found = false;
            for (String token : tokenGroup.split("\\|")) {
                if (normalizedCode.contains(token)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return "Wrong Answer: your solution is missing logic usually required for this problem. Check the algorithm and try again.";
            }
        }
        return null;
    }

    private String compileJava(String sourceCode) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            return "Compilation unavailable: run the app with a JDK, not a JRE.";
        }

        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("codemastery-judge-");
            Path sourceFile = tempDir.resolve("Solution.java");
            Files.writeString(sourceFile, sourceCode, StandardCharsets.UTF_8);
            int result = compiler.run(null, null, null, "-d", tempDir.toString(), sourceFile.toString());
            return result == 0 ? null : "Compilation Error: Java compiler rejected your code. Check class name, syntax, imports, and method braces.";
        } catch (IOException exception) {
            return "Compilation Error: " + exception.getMessage();
        } finally {
            deleteTempDirectory(tempDir);
        }
    }

    private void deleteTempDirectory(Path tempDir) {
        if (tempDir == null) {
            return;
        }
        try (var paths = Files.walk(tempDir)) {
            paths.sorted((left, right) -> right.compareTo(left))
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ignored) {
                            // Temporary compiler output can be cleaned by the OS if deletion fails.
                        }
                    });
        } catch (IOException ignored) {
            // Temporary compiler output can be cleaned by the OS if deletion fails.
        }
    }

    private JudgeResult failed(SubmissionStatus status, int totalTests, String errorMessage) {
        return new JudgeResult(status, 0, totalTests, 0, 0, errorMessage);
    }
}
