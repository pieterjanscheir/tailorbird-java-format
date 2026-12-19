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

import com.palantir.javaformat.java.FormatterException;
import com.palantir.javaformat.java.JavaFormatterOptions;
import com.palantir.javaformat.java.JavaFormatterOptions.Style;
import org.junit.jupiter.api.Test;

/**
 * Whitespace typed after a {@code //} comment is not part of the comment: the code before the comment is laid out as
 * if the whitespace wasn't there, which is how the output has it. The same goes for whitespace after a parameter
 * comment at the end of a line. Under {@code wrapping.trailingCommentContinuation}.
 */
class TailorbirdLineCommentTest {

    private static final String CLEAN = """
        class Example<T, U>
                extends Base<T, U> // after extends
                implements Runnable {
            int pick(int a, int b) {
                return a > b ? a : b; // result
            }
        }
        """;

    private static final String WITH_TRAILING_SPACES =
            CLEAN.replace("// after extends", "// after extends   ").replace("// result", "// result \t  ");

    @Test
    void spaces_after_a_line_comment_do_not_change_the_layout() throws FormatterException {
        TailorbirdRules rules = TailorbirdConfig.parse("lineLength: 40\n", "test");

        String formatted = format(WITH_TRAILING_SPACES, rules);

        assertThat(formatted).contains("    extends Base<T, U> // after extends\n");
        assertThat(formatted).isEqualTo(format(CLEAN, rules));
        assertThat(format(formatted, rules)).isEqualTo(formatted);
    }

    @Test
    void without_the_rule_the_spaces_count_as_upstream_has_them() throws FormatterException {
        TailorbirdRules rules =
                TailorbirdConfig.parse("lineLength: 40\nwrapping:\n  trailingCommentContinuation: false\n", "test");

        assertThat(format(WITH_TRAILING_SPACES, rules)).isNotEqualTo(format(CLEAN, rules));
    }

    @Test
    void spaces_after_the_lines_of_a_wrapped_trailing_comment_do_not_end_it() throws FormatterException {
        String code = "        int total = compute(first, second); ";
        String first = "// a comment that the formatter wrapped on an earlier run, so it";
        String second = "// continues on the next line at the same column";
        String clean = String.join(
                "\n",
                "class Example {",
                "    void run() {",
                code + first,
                " ".repeat(code.length()) + second,
                "    }",
                "}",
                "");
        String withTrailingSpaces = clean.replace(first, first + "   ").replace(second, second + "  ");
        TailorbirdRules rules = TailorbirdRules.defaults();

        String formatted = format(withTrailingSpaces, rules);

        assertThat(formatted).isEqualTo(format(clean, rules));
        assertThat(format(formatted, rules)).isEqualTo(formatted);
    }

    @Test
    void spaces_after_a_parameter_comment_at_the_end_of_a_line_do_not_keep_it_on_its_own_line()
            throws FormatterException {
        String clean = """
            class Example {
                void run() {
                    call(first, /*keepGoing=*/
                            false, second);
                }
            }
            """;
        String withTrailingSpaces = clean.replace("/*keepGoing=*/", "/*keepGoing=*/   ");
        TailorbirdRules rules = TailorbirdRules.defaults();

        String formatted = format(withTrailingSpaces, rules);

        assertThat(formatted).contains("call(first, /*keepGoing=*/ false, second);");
        assertThat(formatted).isEqualTo(format(clean, rules));
        assertThat(format(formatted, rules)).isEqualTo(formatted);
    }

    private static String format(String source, TailorbirdRules rules) throws FormatterException {
        Formatter formatter = new Formatter(
                JavaFormatterOptions.builder().style(Style.PALANTIR).build(), false, rules);
        return formatter.formatSource(source);
    }
}
