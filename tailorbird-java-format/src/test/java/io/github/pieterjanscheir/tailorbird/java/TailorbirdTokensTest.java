/*
 * Copyright 2026 Pieter-Jan Scheir
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package io.github.pieterjanscheir.tailorbird.java;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.collect.ImmutableSet;
import com.palantir.javaformat.java.FormatterException;
import com.sun.tools.javac.file.JavacFileManager;
import com.sun.tools.javac.parser.Tokens.TokenKind;
import com.sun.tools.javac.util.Context;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Formatting changes the layout of the code and nothing else: the expected output of every file-based test case has
 * the tokens of its input. A setting that takes a space away, such as {@code spaceAfterCast: false}, must not join
 * two tokens into another one, and no setting may drop or add one.
 *
 * <p>Three things the formatter does change are left out of the comparison: the imports, which are sorted and
 * removed when unused; the order of the modifiers; and the places where a string is split into literals, which the
 * wrapping of long strings moves. Comments are not tokens, so they are not compared.
 */
class TailorbirdTokensTest {

    private static final Set<String> MODIFIERS = Set.of(
            "public",
            "protected",
            "private",
            "abstract",
            "static",
            "final",
            "transient",
            "volatile",
            "synchronized",
            "native",
            "strictfp",
            "default",
            "sealed");

    @Test
    void the_tailorbird_test_cases_keep_their_tokens() throws IOException, FormatterException {
        assertThat(casesThatChangeTokens(new FileBasedTests(TailorbirdIntegrationTest.class, "tailorbird-testdata")))
                .isEmpty();
    }

    @Test
    void the_upstream_test_cases_keep_their_tokens() throws IOException, FormatterException {
        assertThat(casesThatChangeTokens(new FileBasedTests(FormatterIntegrationTest.class, "testdata")))
                .isEmpty();
    }

    @Test
    void two_tokens_joined_into_one_are_noticed() throws FormatterException {
        assertThat(tokens("class A { int x = a - -b; }")).isNotEqualTo(tokens("class A { int x = a--b; }"));
        assertThat(tokens("class A { int x = a - -b; }")).isEqualTo(tokens("class A {\n  int x = a\n    - -b;\n}\n"));
    }

    @Test
    void a_dropped_token_is_noticed() throws FormatterException {
        assertThat(tokens("class A { void m() { ; } }")).isNotEqualTo(tokens("class A { void m() {} }"));
        assertThat(tokens("class A { int[] x = {1, 2,}; }")).isNotEqualTo(tokens("class A { int[] x = {1, 2}; }"));
    }

    @Test
    void imports_modifier_order_and_string_splits_are_not_compared() throws FormatterException {
        assertThat(tokens("import b.B;\nimport a.A;\nclass C { static public final String S = \"one two\"; }"))
                .isEqualTo(tokens("import a.A;\nclass C { public static final String S = \"one \" + \"two\"; }"));
        assertThat(tokens("class C { String s = \"\"\"\n    text\n      more\n    \"\"\"; }"))
                .isEqualTo(tokens(
                        "class C { String s = \"\"\"\n            text\n              more\n            \"\"\"; }"));
        assertThat(tokens("class C { String s = \"one two\"; }"))
                .isNotEqualTo(tokens("class C { String s = \"one  two\"; }"));
    }

    private static List<String> casesThatChangeTokens(FileBasedTests tests) throws IOException, FormatterException {
        List<String> changed = new ArrayList<>();
        List<Object[]> cases = tests.paramsAsNameInputOutput();
        assertThat(cases).isNotEmpty();
        for (Object[] testCase : cases) {
            List<String> input = tokens((String) testCase[1]);
            List<String> output = tokens((String) testCase[2]);
            if (!input.equals(output)) {
                int at = 0;
                while (at < input.size() && at < output.size() && input.get(at).equals(output.get(at))) {
                    at++;
                }
                changed.add(testCase[0] + ": " + window(input, at) + " became " + window(output, at));
            }
        }
        return changed;
    }

    private static List<String> window(List<String> tokens, int at) {
        return tokens.subList(Math.max(0, at - 3), Math.min(tokens.size(), at + 4));
    }

    private static List<String> tokens(String source) throws FormatterException {
        Context context = new Context();
        new JavacFileManager(context, true, StandardCharsets.UTF_8);
        List<String> raw = new ArrayList<>();
        for (JavacTokens.RawTok token : JavacTokens.getTokens(source, context, ImmutableSet.of())) {
            if (token.kind() == TokenKind.STRINGLITERAL) {
                // The value of the string, in quotes: a text block's value doesn't depend on its indentation.
                raw.add(token.stringVal());
            } else if (token.kind() != null && token.kind() != TokenKind.EOF) {
                raw.add(source.substring(token.pos(), token.endPos()));
            }
        }
        List<String> tokens = new ArrayList<>();
        for (int i = 0; i < raw.size(); i++) {
            String text = raw.get(i);
            if (text.equals("import")) {
                while (i < raw.size() && !raw.get(i).equals(";")) {
                    i++;
                }
            } else if (text.startsWith("\"")) {
                String content = text.substring(1, text.length() - 1);
                int last = tokens.size() - 1;
                if (last >= 1
                        && tokens.get(last).equals("+")
                        && tokens.get(last - 1).startsWith("\"")) {
                    tokens.remove(last);
                    tokens.set(last - 1, tokens.get(last - 1) + content);
                } else {
                    tokens.add("\"" + content);
                }
            } else {
                tokens.add(text);
            }
        }
        for (int i = 0; i < tokens.size(); i++) {
            int end = i;
            while (end < tokens.size() && MODIFIERS.contains(tokens.get(end))) {
                end++;
            }
            if (end - i > 1) {
                Collections.sort(tokens.subList(i, end));
                i = end;
            }
        }
        return tokens;
    }
}
