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
 * {@code wrapping.methodChainIgnoresTypedSpacing}: a method chain breaks at the same places however it was typed. The
 * file-based test cases cover the setting when it is on; with the setting off the first run's output is not what a
 * second run gives, which those cases can't hold, so that is tested here.
 */
class TailorbirdMethodChainTest {

    private static final String LONG_NAME = "h" + "z".repeat(83);

    private static final String ONE_CALL_PER_LINE = String.join(
            "\n",
            "class Example {",
            "    void run() {",
            "        x",
            "            .f()",
            "            .g()",
            "            ." + LONG_NAME + "();",
            "    }",
            "}",
            "");

    private static final String ON_ONE_LINE = String.join(
            "\n", "class Example {", "    void run() {", "        x.f().g()." + LONG_NAME + "();", "    }", "}", "");

    @Test
    void a_chain_typed_one_call_per_line_breaks_like_the_same_chain_typed_on_one_line() throws FormatterException {
        TailorbirdRules rules = TailorbirdConfig.parse("lineLength: 80\n", "test");

        String formatted = format(ONE_CALL_PER_LINE, rules);

        assertThat(formatted).contains("        x.f().g()\n            ." + LONG_NAME + "();\n");
        assertThat(formatted).isEqualTo(format(ON_ONE_LINE, rules));
        assertThat(format(formatted, rules)).isEqualTo(formatted);
    }

    @Test
    void without_the_setting_the_typed_line_breaks_count_as_upstream_does() throws FormatterException {
        TailorbirdRules rules =
                TailorbirdConfig.parse("lineLength: 80\nwrapping:\n  methodChainIgnoresTypedSpacing: false\n", "test");

        String formatted = format(ONE_CALL_PER_LINE, rules);

        assertThat(formatted).contains("        x.f()\n            .g()\n            ." + LONG_NAME + "();\n");
        // The second run finds x.f() on one line, measures it as short and joins .g() to it.
        assertThat(format(formatted, rules)).isEqualTo(format(ON_ONE_LINE, rules));
    }

    @Test
    void the_palantir_and_google_presets_keep_upstreams_layout() throws FormatterException {
        TailorbirdRules palantir = TailorbirdConfig.parse("preset: palantir\nlineLength: 80\n", "test");
        TailorbirdRules google = TailorbirdConfig.parse("preset: google\nlineLength: 80\n", "test");

        assertThat(palantir.methodChainIgnoresTypedSpacing()).isFalse();
        assertThat(google.methodChainIgnoresTypedSpacing()).isFalse();
        assertThat(format(ONE_CALL_PER_LINE, palantir))
                .contains("        x.f()\n                .g()\n                ." + LONG_NAME + "();\n");
        assertThat(format(ON_ONE_LINE, palantir))
                .contains("        x.f().g()\n                ." + LONG_NAME + "();\n");
    }

    private static String format(String source, TailorbirdRules rules) throws FormatterException {
        Formatter formatter = new Formatter(
                JavaFormatterOptions.builder().style(Style.PALANTIR).build(), false, rules);
        return formatter.formatSource(source);
    }
}
