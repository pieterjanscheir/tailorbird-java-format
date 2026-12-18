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

import com.palantir.javaformat.java.JavaFormatterOptions;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tailorbird: formatting only some lines ({@code --lines}) with settings that change where lines break. */
class TailorbirdLineRangeTest {

    @Test
    void enum_constants_that_share_a_line_are_formatted_together() throws Exception {
        TailorbirdRules rules =
                TailorbirdRules.builder().enumConstantsOnOwnLines(false).build();
        String input = """
            class E {
                enum Direction {
                      NORTH,
                    EAST,
                          SOUTH,
                    WEST;
                int   x;
                }
                void   untouched( ) { }
            }
            """;

        // Line 4 holds one constant. The constants share a line, so all of them are formatted, and nothing else.
        assertThat(format("--lines=4", input, rules)).isEqualTo("""
            class E {
                enum Direction {
                    NORTH, EAST, SOUTH, WEST;
                int   x;
                }
                void   untouched( ) { }
            }
            """);
    }

    @Test
    void only_the_else_in_the_lines_moves_to_its_own_line() throws Exception {
        TailorbirdRules rules =
                TailorbirdRules.builder().elseCatchFinallyOnOwnLine(true).build();
        String input = """
            class A {
                void f(int x) {
                    if (x > 0) {
                        up();
                    } else {
                        down();
                    }
                    if (x < 0) {
                        up();
                    } else {
                        down();
                    }
                }
            }
            """;

        assertThat(format("--lines=5", input, rules)).isEqualTo("""
            class A {
                void f(int x) {
                    if (x > 0) {
                        up();
                    }
                    else {
                        down();
                    }
                    if (x < 0) {
                        up();
                    } else {
                        down();
                    }
                }
            }
            """);
    }

    @Test
    void blank_lines_around_the_formatted_line_are_reduced_to_the_maximum() throws Exception {
        TailorbirdRules rules = TailorbirdRules.builder()
                .keepTypedBlankLines(true)
                .maxKeptBlankLines(2)
                .build();
        String input = """
            class B {
                void f() {
                    a();



                    b();



                    c();
                }
            }
            """;

        // Like one blank line without the setting: the blank lines before and after the formatted line.
        assertThat(format("--lines=7", input, rules)).isEqualTo("""
            class B {
                void f() {
                    a();


                    b();


                    c();
                }
            }
            """);
    }

    @Test
    void only_the_braces_in_the_lines_move_to_their_own_line() throws Exception {
        TailorbirdRules rules =
                TailorbirdRules.builder().openingBraceOnOwnLine(true).build();
        String input = """
            class C {
                void f(int x) {
                    if (x > 0) {
                        up();
                    }
                    while (x < 0) {
                        down();
                    }
                }
            }
            """;

        // Line 6 is the while statement: its brace moves, the method's and the if's stay.
        assertThat(format("--lines=6", input, rules)).isEqualTo("""
            class C {
                void f(int x) {
                    if (x > 0) {
                        up();
                    }
                    while(x < 0)
                    {
                        down();
                    }
                }
            }
            """);
    }

    @Test
    void only_the_method_header_in_the_lines_gets_its_throws_on_its_own_line() throws Exception {
        TailorbirdRules rules = TailorbirdRules.builder().throwsOnOwnLine(true).build();
        String input = """
            class D {
                void f() throws Exception {
                    go();
                }
                void g() throws Exception {
                    go();
                }
            }
            """;

        // The blank line before the method is part of formatting it.
        assertThat(format("--lines=5", input, rules)).isEqualTo("""
            class D {
                void f() throws Exception {
                    go();
                }

                void g()
                    throws Exception {
                    go();
                }
            }
            """);
    }

    @Test
    void only_the_expression_in_the_lines_gets_its_operators_at_the_line_end() throws Exception {
        TailorbirdRules rules =
                TailorbirdRules.builder().binaryOperatorAtLineEnd(true).build();
        String input = """
            class F {
                boolean a = firstLongConditionName
                        && secondLongConditionName;
                boolean b = firstLongConditionName && secondLongConditionName && thirdLongConditionName && fourthLongConditionName && fifthLongConditionName;
                boolean c = firstLongConditionName
                        && secondLongConditionName;
            }
            """;

        assertThat(format("--lines=4", input, rules)).isEqualTo("""
            class F {
                boolean a = firstLongConditionName
                        && secondLongConditionName;
                boolean b = firstLongConditionName &&
                    secondLongConditionName &&
                    thirdLongConditionName &&
                    fourthLongConditionName &&
                    fifthLongConditionName;
                boolean c = firstLongConditionName
                        && secondLongConditionName;
            }
            """);
    }

    private static String format(String lines, String input, TailorbirdRules rules) throws Exception {
        return new FormatFileCallable(
                        CommandLineOptionsParser.parse(List.of(lines, "-")),
                        input,
                        JavaFormatterOptions.builder().build(),
                        rules)
                .call();
    }
}
