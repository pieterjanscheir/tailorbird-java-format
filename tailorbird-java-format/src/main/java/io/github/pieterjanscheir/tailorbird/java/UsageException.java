/*
 * Copyright 2015 Google Inc.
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

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.base.Joiner;
import javax.annotation.Nullable;

/** Checked exception class for formatter command-line usage errors. */
final class UsageException extends Exception {

    private static final Joiner NEWLINE_JOINER = Joiner.on(System.lineSeparator());

    private static final String[] DOCS_LINK = {
        "https://github.com/palantir/palantir-java-format",
    };

    private static final String[] USAGE = {
        "",
        "Usage: palantir-java-format [options] file(s)",
        "",
        "Options:",
        "  -i, -r, -replace, --replace",
        "    Send formatted output back to files, not stdout.",
        "  -",
        "    Format stdin -> stdout",
        "  --assume-filename, -assume-filename",
        "    File name to use for diagnostics when formatting standard input (default is <stdin>).",
        "  --aosp, -aosp, -a",
        "    Use AOSP style instead of Google Style (4-space indentation).",
        "  --tailorbird, -tailorbird",
        "    Use the Tailorbird style instead of Google Style, with the settings in tailorbird.yml on the classpath,",
        "    or else in the nearest tailorbird.yml from each file's folder up to the Git root.",
        "  --config <file>, -config <file>",
        "    Use the Tailorbird style with the settings in <file>, a tailorbird.yml. Implies --tailorbird.",
        "    For plain Palantir output, use a file with preset: palantir.",
        "  --palantir, -palantir",
        "    Used by the upstream plugins; same as --tailorbird.",
        "  --fix-imports-only",
        "    Fix import order and remove any unused imports, but do no other formatting.",
        "  --skip-sorting-imports",
        "    Do not fix the import order. Unused imports will still be removed.",
        "  --skip-removing-unused-imports",
        "    Do not remove unused imports. Imports will still be sorted.",
        " . --skip-reflowing-long-strings",
        "    Do not reflow string literals that exceed the column limit.",
        "  --dry-run, -n",
        "    Prints the paths of the files whose contents would change if the formatter were run" + " normally.",
        "  --diff, -diff",
        "    Prints a unified diff of the changes the formatter would make, without changing any files.",
        "  --set-exit-if-changed",
        "    Return exit code 1 if there are any formatting changes.",
        "  --lines, -lines, --line, -line",
        "    Line range(s) to format, like 5:10 (1-based; default is all).",
        "  --character-ranges, -character-ranges, --character-range, -character-range",
        "    character range(s) to format, like 5:10 (0-based; default is all).",
        "  --offset, -offset",
        "    Character offset to format (0-based; default is all).",
        "  --length, -length",
        "    Character length to format.",
        "  --help, -help, -h",
        "    Print this usage statement.",
        "  --version, -version, -v",
        "    Print the version.",
        "  --output-replacements, -output-replacements",
        "    Outputs formatting replacements instead of the full formatted file.",
        "  @<filename>",
        "    Read options and filenames from file.",
        "",
    };

    private static final String[] ADDITIONAL_USAGE = {
        "If -i is given with -, the result is sent to stdout.",
        "A folder is searched for .java files, skipping hidden folders and folders named build or target.",
        "The --lines, --offset, and --length flags may be given more than once.",
        "The --offset and --length flags must be given an equal number of times.",
        "If --lines, --offset, or --length are given, only one file (or -) may be given."
    };

    /**
     * Tailorbird: {@code false} for {@code --help}, which also prints the usage through this exception but isn't a
     * mistake, so the CLI exits with 0 for it and with 2 for everything else (#52).
     */
    private final boolean error;

    /** The usage statement on its own, for {@code --help}. */
    UsageException() {
        super(buildMessage(null));
        this.error = false;
    }

    /** A usage error: {@code message}, followed by the usage statement. */
    UsageException(String message) {
        super(buildMessage(checkNotNull(message)));
        this.error = true;
    }

    /** Whether this is a usage error rather than a request for the usage statement. */
    boolean isError() {
        return error;
    }

    private static String buildMessage(@Nullable String message) {
        StringBuilder builder = new StringBuilder();
        if (message != null) {
            builder.append(message).append('\n');
        }
        appendLines(builder, USAGE);
        appendLines(builder, ADDITIONAL_USAGE);
        appendLines(builder, new String[] {""});
        appendLine(builder, Main.versionString());
        appendLines(builder, DOCS_LINK);
        return builder.toString();
    }

    private static void appendLine(StringBuilder builder, String line) {
        builder.append(line).append(System.lineSeparator());
    }

    private static void appendLines(StringBuilder builder, String[] lines) {
        NEWLINE_JOINER.appendTo(builder, lines).append(System.lineSeparator());
    }
}
