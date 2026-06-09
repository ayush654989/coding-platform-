package com.codemastery.platform.config;

import com.codemastery.platform.domain.Difficulty;
import com.codemastery.platform.domain.Problem;
import com.codemastery.platform.repository.ProblemRepository;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProblemRepository problemRepository;

    public DataSeeder(ProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Override
    public void run(String... args) {
        if (problemRepository.count() > 0) {
            return;
        }

        List<Problem> problems = problemSeeds().stream()
                .map(this::toProblem)
                .toList();

        problemRepository.saveAll(problems);
    }

    private Problem toProblem(ProblemSeed seed) {
        Problem problem = new Problem(
                seed.slug(),
                seed.title(),
                seed.difficulty(),
                seed.statement(),
                seed.inputFormat(),
                seed.outputFormat(),
                seed.constraintsText(),
                starterCode(seed.title()),
                tags(seed.tags())
        );
        problem.addTestCase(seed.sampleInput(), seed.sampleOutput(), true);
        problem.addTestCase(seed.hiddenInput(), seed.hiddenOutput(), false);
        return problem;
    }

    private List<ProblemSeed> problemSeeds() {
        return List.of(
                seed("two-sum", "Two Sum", Difficulty.EASY,
                        "Given an array of integers and a target, return indices of two numbers whose sum equals the target.",
                        "4 9\n2 7 11 15", "0 1", "3 6\n3 2 4", "1 2", "Array", "Hash Table"),
                seed("valid-parentheses", "Valid Parentheses", Difficulty.EASY,
                        "Given a bracket string, determine whether every opening bracket is closed in the correct order.",
                        "()[]{}", "true", "([)]", "false", "Stack", "String"),
                seed("palindrome-number", "Palindrome Number", Difficulty.EASY,
                        "Determine whether an integer reads the same forward and backward without converting it unnecessarily.",
                        "121", "true", "-121", "false", "Math"),
                seed("reverse-string", "Reverse String", Difficulty.EASY,
                        "Reverse a character array in place using constant extra memory.",
                        "hello", "olleh", "coding", "gnidoc", "Two Pointers", "String"),
                seed("fizz-buzz", "Fizz Buzz", Difficulty.EASY,
                        "Print numbers from 1 to n, replacing multiples of 3 with Fizz, 5 with Buzz, and both with FizzBuzz.",
                        "5", "1 2 Fizz 4 Buzz", "15", "1 2 Fizz 4 Buzz Fizz 7 8 Fizz Buzz 11 Fizz 13 14 FizzBuzz", "Simulation"),
                seed("remove-duplicates-sorted-array", "Remove Duplicates from Sorted Array", Difficulty.EASY,
                        "Remove duplicates from a sorted array in place and return the count of unique values.",
                        "5\n1 1 2 2 3", "3", "7\n0 0 1 1 1 2 3", "4", "Array", "Two Pointers"),
                seed("missing-number", "Missing Number", Difficulty.EASY,
                        "Find the missing number from an array containing distinct numbers in the range 0 to n.",
                        "3\n3 0 1", "2", "2\n0 1", "2", "Array", "Math"),
                seed("single-number", "Single Number", Difficulty.EASY,
                        "Every number appears twice except one. Find the number that appears once.",
                        "5\n2 2 1 4 4", "1", "3\n7 9 7", "9", "Bit Manipulation"),
                seed("majority-element", "Majority Element", Difficulty.EASY,
                        "Find the element that appears more than n / 2 times in the array.",
                        "7\n2 2 1 1 1 2 2", "2", "5\n3 3 4 3 5", "3", "Array", "Voting"),
                seed("best-time-to-buy-and-sell-stock", "Best Time to Buy and Sell Stock", Difficulty.EASY,
                        "Given daily stock prices, find the maximum profit from one buy and one sell.",
                        "6\n7 1 5 3 6 4", "5", "5\n7 6 4 3 1", "0", "Array", "Greedy"),
                seed("merge-sorted-arrays", "Merge Sorted Arrays", Difficulty.EASY,
                        "Merge two sorted arrays and return the combined sorted result.",
                        "3\n1 3 5\n3\n2 4 6", "1 2 3 4 5 6", "2\n1 2\n2\n3 4", "1 2 3 4", "Array", "Two Pointers"),
                seed("binary-search", "Binary Search", Difficulty.EASY,
                        "Return the index of target in a sorted array, or -1 if it does not exist.",
                        "6 9\n1 3 5 7 9 11", "4", "4 6\n1 2 3 4", "-1", "Binary Search"),
                seed("first-unique-character", "First Unique Character", Difficulty.EASY,
                        "Return the first character that appears exactly once in a lowercase string.",
                        "leetcode", "l", "aabb", "-1", "String", "Hash Table"),
                seed("valid-anagram", "Valid Anagram", Difficulty.EASY,
                        "Check whether two strings contain the same characters with the same frequencies.",
                        "anagram nagaram", "true", "rat car", "false", "String", "Counting"),
                seed("climbing-stairs", "Climbing Stairs", Difficulty.EASY,
                        "Count how many distinct ways you can climb n stairs when each move is 1 or 2 steps.",
                        "4", "5", "5", "8", "Dynamic Programming"),

                seed("merge-intervals", "Merge Intervals", Difficulty.MEDIUM,
                        "Given intervals, merge all overlapping intervals and return the non-overlapping result.",
                        "4\n1 3\n2 6\n8 10\n15 18", "1 6\n8 10\n15 18", "2\n1 4\n4 5", "1 5", "Array", "Sorting", "Intervals"),
                seed("longest-substring-without-repeating", "Longest Substring Without Repeating", Difficulty.MEDIUM,
                        "Find the length of the longest substring without repeating characters.",
                        "abcabcbb", "3", "bbbbb", "1", "String", "Sliding Window"),
                seed("group-anagrams", "Group Anagrams", Difficulty.MEDIUM,
                        "Group words that are anagrams of each other.",
                        "6\neat tea tan ate nat bat", "[eat tea ate] [tan nat] [bat]", "3\nabc bca cab", "[abc bca cab]", "Hash Table", "String"),
                seed("product-except-self", "Product Except Self", Difficulty.MEDIUM,
                        "Return an array where each value is the product of all other values without using division.",
                        "4\n1 2 3 4", "24 12 8 6", "5\n-1 1 0 -3 3", "0 0 9 0 0", "Array", "Prefix"),
                seed("top-k-frequent-elements", "Top K Frequent Elements", Difficulty.MEDIUM,
                        "Return the k most frequent values in an integer array.",
                        "6 2\n1 1 1 2 2 3", "1 2", "4 1\n4 4 4 6", "4", "Heap", "Hash Table"),
                seed("three-sum", "Three Sum", Difficulty.MEDIUM,
                        "Find all unique triplets whose sum is zero.",
                        "6\n-1 0 1 2 -1 -4", "-1 -1 2\n-1 0 1", "3\n0 0 0", "0 0 0", "Array", "Two Pointers"),
                seed("container-with-most-water", "Container With Most Water", Difficulty.MEDIUM,
                        "Choose two vertical lines that hold the maximum amount of water.",
                        "9\n1 8 6 2 5 4 8 3 7", "49", "2\n1 1", "1", "Two Pointers", "Greedy"),
                seed("rotate-matrix", "Rotate Matrix", Difficulty.MEDIUM,
                        "Rotate an n by n matrix by 90 degrees clockwise in place.",
                        "2\n1 2\n3 4", "3 1\n4 2", "3\n1 2 3\n4 5 6\n7 8 9", "7 4 1\n8 5 2\n9 6 3", "Matrix"),
                seed("search-rotated-sorted-array", "Search Rotated Sorted Array", Difficulty.MEDIUM,
                        "Search for a target in a rotated sorted array in O(log n) time.",
                        "7 0\n4 5 6 7 0 1 2", "4", "7 3\n4 5 6 7 0 1 2", "-1", "Binary Search"),
                seed("kth-largest-element", "Kth Largest Element", Difficulty.MEDIUM,
                        "Find the kth largest element in an unsorted array.",
                        "6 2\n3 2 1 5 6 4", "5", "9 4\n3 2 3 1 2 4 5 5 6", "4", "Heap", "Quickselect"),
                seed("coin-change", "Coin Change", Difficulty.MEDIUM,
                        "Find the fewest coins needed to make a target amount, or -1 if impossible.",
                        "3 11\n1 2 5", "3", "1 3\n2", "-1", "Dynamic Programming"),
                seed("combination-sum", "Combination Sum", Difficulty.MEDIUM,
                        "Find unique combinations where candidate numbers sum to a target.",
                        "4 7\n2 3 6 7", "2 2 3\n7", "3 8\n2 3 5", "2 2 2 2\n2 3 3\n3 5", "Backtracking"),
                seed("decode-ways", "Decode Ways", Difficulty.MEDIUM,
                        "Count how many ways a digit string can be decoded into letters.",
                        "226", "3", "06", "0", "Dynamic Programming", "String"),
                seed("number-of-islands", "Number of Islands", Difficulty.MEDIUM,
                        "Count connected groups of land cells in a binary grid.",
                        "4 5\n11110\n11010\n11000\n00000", "1", "4 5\n11000\n11000\n00100\n00011", "3", "DFS", "BFS", "Matrix"),
                seed("course-schedule", "Course Schedule", Difficulty.MEDIUM,
                        "Determine whether all courses can be finished given prerequisite pairs.",
                        "2 1\n1 0", "true", "2 2\n1 0\n0 1", "false", "Graph", "Topological Sort"),

                seed("word-ladder", "Word Ladder", Difficulty.HARD,
                        "Find the shortest transformation sequence length from beginWord to endWord by changing one character at a time.",
                        "hit cog\n6\nhot dot dog lot log cog", "5", "hit cog\n5\nhot dot dog lot log", "0", "BFS", "Graph"),
                seed("median-of-two-sorted-arrays", "Median of Two Sorted Arrays", Difficulty.HARD,
                        "Find the median of two sorted arrays in logarithmic time.",
                        "2\n1 3\n1\n2", "2.0", "2\n1 2\n2\n3 4", "2.5", "Binary Search"),
                seed("merge-k-sorted-lists", "Merge K Sorted Lists", Difficulty.HARD,
                        "Merge k sorted linked lists into one sorted list.",
                        "3\n1 4 5\n1 3 4\n2 6", "1 1 2 3 4 4 5 6", "2\n1\n0", "0 1", "Heap", "Linked List"),
                seed("trapping-rain-water", "Trapping Rain Water", Difficulty.HARD,
                        "Given bar heights, compute how much rain water can be trapped.",
                        "12\n0 1 0 2 1 0 1 3 2 1 2 1", "6", "6\n4 2 0 3 2 5", "9", "Two Pointers", "Stack"),
                seed("largest-rectangle-in-histogram", "Largest Rectangle in Histogram", Difficulty.HARD,
                        "Find the largest rectangle area that can be formed in a histogram.",
                        "6\n2 1 5 6 2 3", "10", "2\n2 4", "4", "Stack"),
                seed("regular-expression-matching", "Regular Expression Matching", Difficulty.HARD,
                        "Implement matching for '.' and '*' against an entire input string.",
                        "aa a", "false", "aa a*", "true", "Dynamic Programming", "String"),
                seed("edit-distance", "Edit Distance", Difficulty.HARD,
                        "Compute the minimum number of insert, delete, and replace operations to convert one word into another.",
                        "horse ros", "3", "intention execution", "5", "Dynamic Programming"),
                seed("n-queens", "N Queens", Difficulty.HARD,
                        "Place n queens on an n by n chessboard so that no two queens attack each other.",
                        "4", "2", "1", "1", "Backtracking"),
                seed("serialize-deserialize-binary-tree", "Serialize and Deserialize Binary Tree", Difficulty.HARD,
                        "Design a method to serialize a binary tree and deserialize it back to the same structure.",
                        "1 2 3 null null 4 5", "1 2 3 null null 4 5", "1 null 2", "1 null 2", "Tree", "Design"),
                seed("minimum-window-substring", "Minimum Window Substring", Difficulty.HARD,
                        "Find the smallest substring of s containing every character of t.",
                        "ADOBECODEBANC ABC", "BANC", "a aa", "", "Sliding Window", "Hash Table"),
                seed("sliding-window-maximum", "Sliding Window Maximum", Difficulty.HARD,
                        "Return the maximum value in every contiguous window of size k.",
                        "8 3\n1 3 -1 -3 5 3 6 7", "3 3 5 5 6 7", "2 1\n1 -1", "1 -1", "Deque", "Sliding Window"),
                seed("burst-balloons", "Burst Balloons", Difficulty.HARD,
                        "Find the maximum coins obtainable by bursting balloons in an optimal order.",
                        "4\n3 1 5 8", "167", "2\n1 5", "10", "Dynamic Programming"),
                seed("word-search-ii", "Word Search II", Difficulty.HARD,
                        "Find all dictionary words that can be formed in a character board.",
                        "4 4\noaan\netae\nihkr\niflv\n4\noath pea eat rain", "oath eat", "2 2\nab\ncd\n1\nabcd", "", "Trie", "Backtracking"),
                seed("alien-dictionary", "Alien Dictionary", Difficulty.HARD,
                        "Infer a valid character order from a sorted list of words in an alien language.",
                        "5\nwrt wrf er ett rftt", "wertf", "3\nz x z", "", "Graph", "Topological Sort"),
                seed("longest-increasing-path-matrix", "Longest Increasing Path in Matrix", Difficulty.HARD,
                        "Find the length of the longest strictly increasing path in a matrix.",
                        "3 3\n9 9 4\n6 6 8\n2 1 1", "4", "3 3\n3 4 5\n3 2 6\n2 2 1", "4", "DFS", "Dynamic Programming", "Matrix")
        );
    }

    private ProblemSeed seed(String slug, String title, Difficulty difficulty, String statement,
            String sampleInput, String sampleOutput, String hiddenInput, String hiddenOutput, String... tags) {
        return new ProblemSeed(
                slug,
                title,
                difficulty,
                statement,
                "Read the values exactly as described in the problem statement from standard input.",
                "Print the required answer to standard output.",
                "Use efficient algorithms suitable for large inputs. Multiple hidden tests will be used.",
                sampleInput,
                sampleOutput,
                hiddenInput,
                hiddenOutput,
                tags
        );
    }

    private String starterCode(String title) {
        return """
                class Solution {
                    public Object solve(Object input) {
                        // Solve: %s
                        return null;
                    }
                }
                """.formatted(title);
    }

    private LinkedHashSet<String> tags(String... tags) {
        return new LinkedHashSet<>(Arrays.asList(tags));
    }

    private record ProblemSeed(
            String slug,
            String title,
            Difficulty difficulty,
            String statement,
            String inputFormat,
            String outputFormat,
            String constraintsText,
            String sampleInput,
            String sampleOutput,
            String hiddenInput,
            String hiddenOutput,
            String[] tags
    ) {
    }
}
