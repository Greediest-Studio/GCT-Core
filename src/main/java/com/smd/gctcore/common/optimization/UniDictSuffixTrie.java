package com.smd.gctcore.common.optimization;

import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reversed-character suffix trie matching pure literal alternation patterns {@code (A|B|...)$}
 * in O(Ores * Len) time, returning {@link Matcher} instances semantically identical to
 * {@link Pattern#matcher(CharSequence)} + {@link Matcher#find()} (including capturing group 1
 * and Java regex trailing line-terminator semantics).
 */
public final class UniDictSuffixTrie {

    private UniDictSuffixTrie() {
    }

    public static List<Matcher> matchSuffixAlternation(Pattern pattern, Map<String, Integer> nameToId) {
        if (pattern == null || pattern.flags() != 0 || nameToId == null) {
            return null;
        }
        String regex = pattern.pattern();
        int len = regex.length();
        if (len < 5 || regex.charAt(0) != '(' || regex.charAt(len - 2) != ')' || regex.charAt(len - 1) != '$') {
            return null;
        }
        int innerEnd = len - 2;
        boolean hasPipe = false;
        for (int i = 1; i < innerEnd; i++) {
            char c = regex.charAt(i);
            if (c == '|') {
                hasPipe = true;
            } else if (isRegexMeta(c)) {
                return null;
            }
        }
        if (!hasPipe) {
            return null;
        }

        TrieNode root = new TrieNode();
        int start = 1;
        for (int i = 1; i <= innerEnd; i++) {
            if (i == innerEnd || regex.charAt(i) == '|') {
                String alt = regex.substring(start, i);
                TrieNode cur = root;
                for (int j = alt.length() - 1; j >= 0; j--) {
                    char c = alt.charAt(j);
                    if (cur.children == null) {
                        cur.children = new Char2ObjectOpenHashMap<>(4);
                    }
                    TrieNode next = cur.children.get(c);
                    if (next == null) {
                        next = new TrieNode();
                        cur.children.put(c, next);
                    }
                    cur = next;
                }
                if (cur.terminal == null) {
                    cur.terminal = alt;
                }
                start = i + 1;
            }
        }

        List<Matcher> result = new ArrayList<>();
        Map<String, Pattern> singlePatterns = new HashMap<>();
        for (String oreName : nameToId.keySet()) {
            if (oreName == null) {
                continue;
            }
            // Java regex '$' can match before a trailing line terminator (\n, \r, \r\n, \u0085, \u2028, \u2029)
            if (endsWithLineTerminator(oreName)) {
                Matcher fallback = pattern.matcher(oreName);
                if (fallback.find()) {
                    result.add(fallback);
                }
                continue;
            }
            TrieNode cur = root;
            String longestMatch = cur.terminal;
            for (int j = oreName.length() - 1; j >= 0; j--) {
                if (cur.children == null) {
                    break;
                }
                cur = cur.children.get(oreName.charAt(j));
                if (cur == null) {
                    break;
                }
                if (cur.terminal != null) {
                    longestMatch = cur.terminal;
                }
            }
            if (longestMatch != null) {
                Pattern single = singlePatterns.get(longestMatch);
                if (single == null) {
                    // Preserve capturing group 1 to match original (A|B|...)$ Matcher contract
                    single = Pattern.compile("(" + Pattern.quote(longestMatch) + ")$");
                    singlePatterns.put(longestMatch, single);
                }
                Matcher m = single.matcher(oreName);
                if (m.find()) {
                    result.add(m);
                }
            }
        }
        return result;
    }

    private static boolean endsWithLineTerminator(String s) {
        int len = s.length();
        if (len == 0) {
            return false;
        }
        char last = s.charAt(len - 1);
        return last == '\n' || last == '\r' || last == '\u0085' || last == '\u2028' || last == '\u2029';
    }

    private static boolean isRegexMeta(char c) {
        switch (c) {
            case '.':
            case '*':
            case '+':
            case '?':
            case '[':
            case ']':
            case '\\':
            case '^':
            case '$':
            case '(':
            case ')':
            case '{':
            case '}':
                return true;
            default:
                return false;
        }
    }

    private static final class TrieNode {
        Char2ObjectOpenHashMap<TrieNode> children;
        String terminal;
    }
}
