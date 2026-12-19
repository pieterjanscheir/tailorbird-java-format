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

import com.google.common.base.CharMatcher;
import com.google.common.collect.ImmutableList;
import com.google.errorprone.annotations.Immutable;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Tailorbird: the formatting rules a project can configure in {@code tailorbird.yml}. Every rule is independent, and
 * {@link #defaults()} is Tailorbird's own style. See {@link TailorbirdConfig} for the file format.
 *
 * <p>The rules are separate from {@link JavaFormatterOptions} on purpose: that class lives in the SPI jar, which the
 * upstream Gradle and IntelliJ plugins load themselves, so Tailorbird can't add anything to it.
 */
@Immutable
public final class TailorbirdRules {

    /** Import group that holds every static import. */
    public static final String STATIC_IMPORTS = "static";

    /** Import group that holds every import no other group matches. */
    public static final String OTHER_IMPORTS = "*";

    private static final TailorbirdRules DEFAULTS = builder().build();

    private final int lineLength;
    private final int methodChainColumnLimit;
    private final boolean trailingCommentContinuation;
    private final boolean caseGuardOnCaseLine;
    private final boolean extendsImplementsOnOwnLines;
    private final boolean throwsOnOwnLine;
    private final boolean binaryOperatorAtLineEnd;
    private final boolean ternaryOperatorAtLineEnd;
    private final boolean wrapLineComments;
    private final boolean keepStringConcatLineBreaks;
    private final boolean methodChainIgnoresTypedSpacing;
    private final int indent;
    private final int continuationIndent;
    private final boolean indentWithTabs;
    private final boolean spaceAfterControlKeyword;
    private final boolean spaceAfterCast;
    private final boolean spaceBeforeArrayInitializerBrace;
    private final boolean spaceAfterCommaInTypeArguments;
    private final boolean spaceAroundAmpersandInTypeBounds;
    private final boolean arrayInitializerBraceSpaces;
    private final boolean closingParenOnOwnLine;
    private final boolean tryResourcesOnOwnLines;
    private final boolean bodyWithoutBracesOnOwnLine;
    private final boolean elseCatchFinallyOnOwnLine;
    private final boolean whileOnOwnLine;
    private final boolean openingBraceOnOwnLine;
    private final boolean indentSwitchCases;
    private final boolean enumConstantsOnOwnLines;
    private final boolean keepTypedBlankLines;
    private final int maxKeptBlankLines;
    private final boolean blankLinesAroundClassBody;
    private final boolean blankLinesBetweenFields;
    private final boolean blankLinesAroundFieldsWithJavadoc;
    private final boolean blankLinesAroundInterfaceMethods;
    private final ImmutableList<String> importGroups;
    private final boolean blankLineBetweenImportGroups;
    private final boolean javadocLayout;
    private final boolean javadocRemoveBlankLinesInDescription;
    private final boolean javadocBlankLineAfterDescription;
    private final boolean javadocBlankLineAfterParams;
    private final boolean javadocBlankLineAfterReturn;
    private final boolean javadocSingleSpaceAfterTagName;
    private final boolean javadocWrap;
    private final AnnotationPlacement fieldAnnotations;
    private final AnnotationPlacement parameterAnnotations;
    private final boolean formatterTags;
    private final String formatterOffTag;
    private final String formatterOnTag;

    private TailorbirdRules(Builder b) {
        this.lineLength = b.lineLength;
        this.methodChainColumnLimit = b.methodChainColumnLimit;
        this.trailingCommentContinuation = b.trailingCommentContinuation;
        this.caseGuardOnCaseLine = b.caseGuardOnCaseLine;
        this.extendsImplementsOnOwnLines = b.extendsImplementsOnOwnLines;
        this.throwsOnOwnLine = b.throwsOnOwnLine;
        this.binaryOperatorAtLineEnd = b.binaryOperatorAtLineEnd;
        this.ternaryOperatorAtLineEnd = b.ternaryOperatorAtLineEnd;
        this.wrapLineComments = b.wrapLineComments;
        this.keepStringConcatLineBreaks = b.keepStringConcatLineBreaks;
        this.methodChainIgnoresTypedSpacing = b.methodChainIgnoresTypedSpacing;
        this.indent = b.indent;
        this.continuationIndent = b.continuationIndent;
        this.indentWithTabs = b.indentWithTabs;
        this.spaceAfterControlKeyword = b.spaceAfterControlKeyword;
        this.spaceAfterCast = b.spaceAfterCast;
        this.spaceBeforeArrayInitializerBrace = b.spaceBeforeArrayInitializerBrace;
        this.spaceAfterCommaInTypeArguments = b.spaceAfterCommaInTypeArguments;
        this.spaceAroundAmpersandInTypeBounds = b.spaceAroundAmpersandInTypeBounds;
        this.arrayInitializerBraceSpaces = b.arrayInitializerBraceSpaces;
        this.closingParenOnOwnLine = b.closingParenOnOwnLine;
        this.tryResourcesOnOwnLines = b.tryResourcesOnOwnLines;
        this.bodyWithoutBracesOnOwnLine = b.bodyWithoutBracesOnOwnLine;
        this.elseCatchFinallyOnOwnLine = b.elseCatchFinallyOnOwnLine;
        this.whileOnOwnLine = b.whileOnOwnLine;
        this.openingBraceOnOwnLine = b.openingBraceOnOwnLine;
        this.indentSwitchCases = b.indentSwitchCases;
        this.enumConstantsOnOwnLines = b.enumConstantsOnOwnLines;
        this.keepTypedBlankLines = b.keepTypedBlankLines;
        this.maxKeptBlankLines = b.maxKeptBlankLines;
        this.blankLinesAroundClassBody = b.blankLinesAroundClassBody;
        this.blankLinesBetweenFields = b.blankLinesBetweenFields;
        this.blankLinesAroundFieldsWithJavadoc = b.blankLinesAroundFieldsWithJavadoc;
        this.blankLinesAroundInterfaceMethods = b.blankLinesAroundInterfaceMethods;
        this.importGroups = b.importGroups;
        this.blankLineBetweenImportGroups = b.blankLineBetweenImportGroups;
        this.javadocLayout = b.javadocLayout;
        this.javadocRemoveBlankLinesInDescription = b.javadocRemoveBlankLinesInDescription;
        this.javadocBlankLineAfterDescription = b.javadocBlankLineAfterDescription;
        this.javadocBlankLineAfterParams = b.javadocBlankLineAfterParams;
        this.javadocBlankLineAfterReturn = b.javadocBlankLineAfterReturn;
        this.javadocSingleSpaceAfterTagName = b.javadocSingleSpaceAfterTagName;
        this.javadocWrap = b.javadocWrap;
        this.fieldAnnotations = b.fieldAnnotations;
        this.parameterAnnotations = b.parameterAnnotations;
        this.formatterTags = b.formatterTags;
        this.formatterOffTag = b.formatterOffTag;
        this.formatterOnTag = b.formatterOnTag;
    }

    /** Tailorbird's own style: what you get without a {@code tailorbird.yml}. */
    public static TailorbirdRules defaults() {
        return DEFAULTS;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** A builder that starts from {@code preset} instead of {@link #defaults()}. */
    public static Builder builder(Preset preset) {
        Builder builder = new Builder();
        switch (preset) {
            case TAILORBIRD:
                return builder;
            case PALANTIR:
                return palantir(builder);
            case GOOGLE:
                return palantir(builder).lineLength(100).indent(2).continuationIndent(4);
        }
        throw new IllegalArgumentException("Unknown preset: " + preset);
    }

    /** The upstream palantir-java-format style: every rule set to what upstream does. */
    private static Builder palantir(Builder builder) {
        return builder.lineLength(120)
                .keepStringConcatLineBreaks(false)
                .methodChainIgnoresTypedSpacing(false)
                .trailingCommentContinuation(false)
                .caseGuardOnCaseLine(false)
                .extendsImplementsOnOwnLines(false)
                .throwsOnOwnLine(false)
                .binaryOperatorAtLineEnd(false)
                .ternaryOperatorAtLineEnd(false)
                .wrapLineComments(true)
                .indent(4)
                .continuationIndent(8)
                .indentWithTabs(false)
                .spaceAfterControlKeyword(true)
                .spaceAfterCast(true)
                .spaceBeforeArrayInitializerBrace(true)
                .spaceAfterCommaInTypeArguments(true)
                .spaceAroundAmpersandInTypeBounds(true)
                .arrayInitializerBraceSpaces(false)
                .closingParenOnOwnLine(false)
                .tryResourcesOnOwnLines(false)
                .bodyWithoutBracesOnOwnLine(false)
                .elseCatchFinallyOnOwnLine(false)
                .whileOnOwnLine(false)
                .openingBraceOnOwnLine(false)
                .indentSwitchCases(true)
                .enumConstantsOnOwnLines(true)
                .keepTypedBlankLines(true)
                .maxKeptBlankLines(1)
                .blankLinesAroundClassBody(false)
                .blankLinesBetweenFields(false)
                .blankLinesAroundFieldsWithJavadoc(true)
                .blankLinesAroundInterfaceMethods(true)
                .importGroups(ImmutableList.of(STATIC_IMPORTS, OTHER_IMPORTS))
                .blankLineBetweenImportGroups(true)
                .javadocLayout(false)
                .fieldAnnotations(AnnotationPlacement.VERTICAL)
                .parameterAnnotations(AnnotationPlacement.INLINE);
    }

    /** Where a declaration's annotations go, relative to the rest of the declaration. */
    public enum AnnotationPlacement {
        /** Each annotation on its own line. */
        VERTICAL,
        /** On the declaration's line while it fits within the line length; one per line otherwise. */
        INLINE,
        /** Vertical if the input has a line break between the annotations and the declaration, inline otherwise. */
        KEEP;

        static AnnotationPlacement parse(String name, String value) {
            for (AnnotationPlacement placement : values()) {
                if (placement.name().toLowerCase(Locale.ROOT).equals(value)) {
                    return placement;
                }
            }
            throw new IllegalArgumentException(name + " must be vertical, inline or keep, got " + value);
        }
    }

    /** A starting point for the rules, picked with {@code preset:} in {@code tailorbird.yml}. */
    public enum Preset {
        /** Tailorbird's own style, the default. */
        TAILORBIRD,
        /** Upstream palantir-java-format: 120 characters, 4-space indent, 8-space continuation indent. */
        PALANTIR,
        /** Upstream's Google style: like {@code palantir}, with 100 characters and 2-space indent. */
        GOOGLE
    }

    /** Maximum line length. */
    public int lineLength() {
        return lineLength;
    }

    /**
     * A method chain stays on one line only if its last {@code .} comes before this column; otherwise it is split one
     * call per line. 80 by default and in both presets, whatever {@link #lineLength()} is. A value at or above
     * {@link #lineLength()} splits a chain only when it doesn't fit.
     */
    public int methodChainColumnLimit() {
        return methodChainColumnLimit;
    }

    /**
     * Whether a {@code //} comment on the line below a trailing {@code //} comment, starting at the same column,
     * continues it. That is how a trailing comment that doesn't fit is wrapped, so with this the next run leaves the
     * wrapped comment where it is; upstream moves its second line to the code's indentation (#53). {@code true} by
     * default, {@code false} in the {@code palantir} and {@code google} presets.
     */
    public boolean trailingCommentContinuation() {
        return trailingCommentContinuation;
    }

    /**
     * A case's {@code when} guard stays on the case's line while it fits. When false, as upstream, it moves to the next
     * line whenever the case's body takes several lines.
     */
    public boolean caseGuardOnCaseLine() {
        return caseGuardOnCaseLine;
    }

    /**
     * Whether the {@code extends}, {@code implements} and {@code permits} clauses of a class, interface, record or enum
     * each start their own line. When false, a clause moves to the next line only when the header doesn't fit.
     */
    public boolean extendsImplementsOnOwnLines() {
        return extendsImplementsOnOwnLines;
    }

    /**
     * Whether a method's or constructor's {@code throws} clause starts its own line. When false, it moves to the next
     * line only when it doesn't fit after the parameters.
     */
    public boolean throwsOnOwnLine() {
        return throwsOnOwnLine;
    }

    /**
     * Whether a binary expression that wraps breaks after its operators, leaving them at the end of the line. When
     * false, it breaks before them, so each continuation line starts with its operator.
     */
    public boolean binaryOperatorAtLineEnd() {
        return binaryOperatorAtLineEnd;
    }

    /**
     * Whether a conditional expression that wraps breaks after its {@code ?} and {@code :}, leaving them at the end
     * of the line. When false, it breaks before them, so each continuation line starts with one.
     */
    public boolean ternaryOperatorAtLineEnd() {
        return ternaryOperatorAtLineEnd;
    }

    /**
     * Whether a {@code //} comment that is longer than the line length is wrapped onto the next lines. When false,
     * it is left on one line.
     */
    public boolean wrapLineComments() {
        return wrapLineComments;
    }

    /**
     * Whether a string concatenation keeps the input's line breaks at its {@code +} whenever it has one, a break
     * right before or right after a {@code +} being kept at that {@code +}. Upstream keeps them only when the
     * concatenation spans more than two lines, and takes a break after a {@code +} for one at the next {@code +}, so
     * a three-line concatenation that the formatter puts on two lines is laid out again differently on the next run
     * (#54). With it, a long string that is wrapped again also keeps the boundaries between its literals as places to
     * break, so a space at the end of a literal doesn't move to the next literal on the next run. {@code true} by
     * default, {@code false} in the {@code palantir} and {@code google} presets.
     */
    public boolean keepStringConcatLineBreaks() {
        return keepStringConcatLineBreaks;
    }

    /**
     * Whether the spaces and line breaks typed inside a method chain are left out when the formatter decides if the
     * start of the chain is short enough to stay on one line. Upstream counts them, so a chain typed with each call on
     * its own line can break at other places than the same chain typed on one line, and a second run can change the
     * first run's output.
     */
    public boolean methodChainIgnoresTypedSpacing() {
        return methodChainIgnoresTypedSpacing;
    }

    /** Spaces per block indent. */
    public int indent() {
        return indent;
    }

    /** Spaces a wrapped line is indented by, relative to the line it continues. */
    public int continuationIndent() {
        return continuationIndent;
    }

    /**
     * Indent with tabs instead of spaces: one tab per {@link #indent()} columns, the remainder as spaces. A tab counts
     * as {@link #indent()} columns for {@link #lineLength()}, so lines wrap exactly as with spaces. Off by default and
     * in both presets.
     */
    public boolean indentWithTabs() {
        return indentWithTabs;
    }

    /** {@code if (x)} when true, {@code if(x)} when false. Also for, while, switch, try, catch and synchronized. */
    public boolean spaceAfterControlKeyword() {
        return spaceAfterControlKeyword;
    }

    /** A space between a cast's closing parenthesis and the expression: {@code (int) x}. */
    public boolean spaceAfterCast() {
        return spaceAfterCast;
    }

    /**
     * Whether a space separates {@code new int[]} from the opening brace of its initializer: {@code new int[] {1, 2}}
     * or {@code new int[]{1, 2}}.
     */
    public boolean spaceBeforeArrayInitializerBrace() {
        return spaceBeforeArrayInitializerBrace;
    }

    /**
     * Whether a space follows each comma between type arguments and type parameters: {@code Map<K, V>} or
     * {@code Map<K,V>}.
     */
    public boolean spaceAfterCommaInTypeArguments() {
        return spaceAfterCommaInTypeArguments;
    }

    /**
     * Whether spaces surround the {@code &} between the bounds of a type parameter or the types of an intersection
     * cast: {@code <T extends A & B>} or {@code <T extends A&B>}.
     */
    public boolean spaceAroundAmpersandInTypeBounds() {
        return spaceAroundAmpersandInTypeBounds;
    }

    /** {@code { 1, 2 }} when true, {@code {1, 2}} when false. */
    public boolean arrayInitializerBraceSpaces() {
        return arrayInitializerBraceSpaces;
    }

    /** {@code )} on its own line when parameters or arguments wrap one per line. */
    public boolean closingParenOnOwnLine() {
        return closingParenOnOwnLine;
    }

    /** A try with several resources puts each on its own line, between {@code (} and {@code )} on their own lines. */
    public boolean tryResourcesOnOwnLines() {
        return tryResourcesOnOwnLines;
    }

    /** The body of an if, for or while without braces always goes on its own line. */
    public boolean bodyWithoutBracesOnOwnLine() {
        return bodyWithoutBracesOnOwnLine;
    }

    /** An else, catch or finally after a block's closing brace starts its own line, instead of following the brace. */
    public boolean elseCatchFinallyOnOwnLine() {
        return elseCatchFinallyOnOwnLine;
    }

    /**
     * Whether the {@code while} of a do-while loop starts its own line after the loop's closing brace, instead of
     * following the brace: {@code } while (x);}.
     */
    public boolean whileOnOwnLine() {
        return whileOnOwnLine;
    }

    /**
     * Whether the opening brace of a type, method or statement block starts its own line, under the start of the
     * declaration or statement. Braces inside expressions (lambdas, anonymous classes, switch expressions, array
     * initializers) and empty bodies written as {@code {}} stay at the end of the line.
     */
    public boolean openingBraceOnOwnLine() {
        return openingBraceOnOwnLine;
    }

    /** The case labels of a switch are indented from the switch; when false they line up with it. */
    public boolean indentSwitchCases() {
        return indentSwitchCases;
    }

    /**
     * Each enum constant goes on its own line. When false, constants share a line while they fit; an enum with a
     * constant that has a body or an annotation, or with a comment among its constants, still puts each on its own
     * line.
     */
    public boolean enumConstantsOnOwnLines() {
        return enumConstantsOnOwnLines;
    }

    /** Keep blank lines typed in code and between members; when false they are removed. */
    public boolean keepTypedBlankLines() {
        return keepTypedBlankLines;
    }

    /**
     * With {@link #keepTypedBlankLines()}, how many blank lines in a row are kept where blank lines were typed; more
     * are reduced to this number.
     */
    public int maxKeptBlankLines() {
        return maxKeptBlankLines;
    }

    /** One blank line after a class header and before the class's closing brace. */
    public boolean blankLinesAroundClassBody() {
        return blankLinesAroundClassBody;
    }

    /** A blank line around each field, like around methods. When false, fields are listed without blank lines. */
    public boolean blankLinesBetweenFields() {
        return blankLinesBetweenFields;
    }

    /** A blank line around each field that has JavaDoc, even when {@link #blankLinesBetweenFields()} is off. */
    public boolean blankLinesAroundFieldsWithJavadoc() {
        return blankLinesAroundFieldsWithJavadoc;
    }

    /**
     * A blank line around each method of an interface or annotation type. A method with a body (default, static or
     * private) always gets one, like a method in a class.
     */
    public boolean blankLinesAroundInterfaceMethods() {
        return blankLinesAroundInterfaceMethods;
    }

    /**
     * Import groups, in order. Each entry is a package prefix ({@code java}, {@code com.example}),
     * {@value #STATIC_IMPORTS} for static imports, or {@value #OTHER_IMPORTS} for everything else. An import goes in
     * the group with the longest matching prefix.
     */
    public ImmutableList<String> importGroups() {
        return importGroups;
    }

    /** A blank line between import groups. */
    public boolean blankLineBetweenImportGroups() {
        return blankLineBetweenImportGroups;
    }

    /**
     * Leave the code between a comment containing {@link #formatterOffTag()} and one containing
     * {@link #formatterOnTag()} as written (IntelliJ's formatter markers). Off by default.
     */
    public boolean formatterTags() {
        return formatterTags;
    }

    /** The text that marks the start of a region the formatter leaves alone, {@code @formatter:off} by default. */
    public String formatterOffTag() {
        return formatterOffTag;
    }

    /** The text that marks the end of such a region, {@code @formatter:on} by default. */
    public String formatterOnTag() {
        return formatterOnTag;
    }

    /** Apply the {@code javadoc} layout rules below; when false, their blank lines and spacing are left as written. */
    public boolean javadocLayout() {
        return javadocLayout;
    }

    public boolean javadocRemoveBlankLinesInDescription() {
        return javadocRemoveBlankLinesInDescription;
    }

    public boolean javadocBlankLineAfterDescription() {
        return javadocBlankLineAfterDescription;
    }

    public boolean javadocBlankLineAfterParams() {
        return javadocBlankLineAfterParams;
    }

    public boolean javadocBlankLineAfterReturn() {
        return javadocBlankLineAfterReturn;
    }

    public boolean javadocSingleSpaceAfterTagName() {
        return javadocSingleSpaceAfterTagName;
    }

    /**
     * Re-wrap JavaDoc text at {@link #lineLength()} with upstream's JavaDoc formatter, before the layout rules above.
     * {@code <pre>} blocks are never wrapped. Off by default, also when {@link #javadocLayout()} is off.
     */
    public boolean javadocWrap() {
        return javadocWrap;
    }

    /** Where field annotations go. {@link AnnotationPlacement#VERTICAL} by default and in both presets. */
    public AnnotationPlacement fieldAnnotations() {
        return fieldAnnotations;
    }

    /**
     * Where the annotations of method and constructor parameters go. {@link AnnotationPlacement#INLINE} by default and
     * in both presets. Record components keep upstream's layout.
     */
    public AnnotationPlacement parameterAnnotations() {
        return parameterAnnotations;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TailorbirdRules)) {
            return false;
        }
        TailorbirdRules o = (TailorbirdRules) other;
        return lineLength == o.lineLength
                && methodChainColumnLimit == o.methodChainColumnLimit
                && trailingCommentContinuation == o.trailingCommentContinuation
                && caseGuardOnCaseLine == o.caseGuardOnCaseLine
                && extendsImplementsOnOwnLines == o.extendsImplementsOnOwnLines
                && throwsOnOwnLine == o.throwsOnOwnLine
                && binaryOperatorAtLineEnd == o.binaryOperatorAtLineEnd
                && ternaryOperatorAtLineEnd == o.ternaryOperatorAtLineEnd
                && wrapLineComments == o.wrapLineComments
                && keepStringConcatLineBreaks == o.keepStringConcatLineBreaks
                && methodChainIgnoresTypedSpacing == o.methodChainIgnoresTypedSpacing
                && indent == o.indent
                && continuationIndent == o.continuationIndent
                && indentWithTabs == o.indentWithTabs
                && spaceAfterControlKeyword == o.spaceAfterControlKeyword
                && spaceAfterCast == o.spaceAfterCast
                && spaceBeforeArrayInitializerBrace == o.spaceBeforeArrayInitializerBrace
                && spaceAfterCommaInTypeArguments == o.spaceAfterCommaInTypeArguments
                && spaceAroundAmpersandInTypeBounds == o.spaceAroundAmpersandInTypeBounds
                && arrayInitializerBraceSpaces == o.arrayInitializerBraceSpaces
                && closingParenOnOwnLine == o.closingParenOnOwnLine
                && tryResourcesOnOwnLines == o.tryResourcesOnOwnLines
                && bodyWithoutBracesOnOwnLine == o.bodyWithoutBracesOnOwnLine
                && elseCatchFinallyOnOwnLine == o.elseCatchFinallyOnOwnLine
                && whileOnOwnLine == o.whileOnOwnLine
                && openingBraceOnOwnLine == o.openingBraceOnOwnLine
                && indentSwitchCases == o.indentSwitchCases
                && enumConstantsOnOwnLines == o.enumConstantsOnOwnLines
                && keepTypedBlankLines == o.keepTypedBlankLines
                && maxKeptBlankLines == o.maxKeptBlankLines
                && blankLinesAroundClassBody == o.blankLinesAroundClassBody
                && blankLinesBetweenFields == o.blankLinesBetweenFields
                && blankLinesAroundFieldsWithJavadoc == o.blankLinesAroundFieldsWithJavadoc
                && blankLinesAroundInterfaceMethods == o.blankLinesAroundInterfaceMethods
                && importGroups.equals(o.importGroups)
                && blankLineBetweenImportGroups == o.blankLineBetweenImportGroups
                && javadocLayout == o.javadocLayout
                && javadocRemoveBlankLinesInDescription == o.javadocRemoveBlankLinesInDescription
                && javadocBlankLineAfterDescription == o.javadocBlankLineAfterDescription
                && javadocBlankLineAfterParams == o.javadocBlankLineAfterParams
                && javadocBlankLineAfterReturn == o.javadocBlankLineAfterReturn
                && javadocSingleSpaceAfterTagName == o.javadocSingleSpaceAfterTagName
                && javadocWrap == o.javadocWrap
                && fieldAnnotations == o.fieldAnnotations
                && parameterAnnotations == o.parameterAnnotations
                && formatterTags == o.formatterTags
                && formatterOffTag.equals(o.formatterOffTag)
                && formatterOnTag.equals(o.formatterOnTag);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                lineLength,
                methodChainColumnLimit,
                trailingCommentContinuation,
                caseGuardOnCaseLine,
                extendsImplementsOnOwnLines,
                throwsOnOwnLine,
                binaryOperatorAtLineEnd,
                ternaryOperatorAtLineEnd,
                wrapLineComments,
                keepStringConcatLineBreaks,
                methodChainIgnoresTypedSpacing,
                indent,
                continuationIndent,
                indentWithTabs,
                spaceAfterControlKeyword,
                spaceAfterCast,
                spaceBeforeArrayInitializerBrace,
                spaceAfterCommaInTypeArguments,
                spaceAroundAmpersandInTypeBounds,
                arrayInitializerBraceSpaces,
                closingParenOnOwnLine,
                tryResourcesOnOwnLines,
                bodyWithoutBracesOnOwnLine,
                elseCatchFinallyOnOwnLine,
                whileOnOwnLine,
                openingBraceOnOwnLine,
                indentSwitchCases,
                enumConstantsOnOwnLines,
                keepTypedBlankLines,
                maxKeptBlankLines,
                blankLinesAroundClassBody,
                blankLinesBetweenFields,
                blankLinesAroundFieldsWithJavadoc,
                blankLinesAroundInterfaceMethods,
                importGroups,
                blankLineBetweenImportGroups,
                javadocLayout,
                javadocRemoveBlankLinesInDescription,
                javadocBlankLineAfterDescription,
                javadocBlankLineAfterParams,
                javadocBlankLineAfterReturn,
                javadocSingleSpaceAfterTagName,
                javadocWrap,
                fieldAnnotations,
                parameterAnnotations,
                formatterTags,
                formatterOffTag,
                formatterOnTag);
    }

    @Override
    public String toString() {
        return "TailorbirdRules{lineLength=" + lineLength + ", indent=" + indent + ", continuationIndent="
                + continuationIndent + ", importGroups=" + importGroups + ", ...}";
    }

    /** Builder for {@link TailorbirdRules}; starts from {@link #defaults()}. */
    public static final class Builder {
        private int lineLength = 120;
        private int methodChainColumnLimit = 80;
        private boolean trailingCommentContinuation = true;
        private boolean caseGuardOnCaseLine = true;
        private boolean extendsImplementsOnOwnLines = false;
        private boolean throwsOnOwnLine = false;
        private boolean binaryOperatorAtLineEnd = false;
        private boolean ternaryOperatorAtLineEnd = false;
        private boolean wrapLineComments = true;
        private boolean keepStringConcatLineBreaks = true;
        private boolean methodChainIgnoresTypedSpacing = true;
        private int indent = 4;
        private int continuationIndent = 4;
        private boolean indentWithTabs = false;
        private boolean spaceAfterControlKeyword = false;
        private boolean spaceAfterCast = true;
        private boolean spaceBeforeArrayInitializerBrace = true;
        private boolean spaceAfterCommaInTypeArguments = true;
        private boolean spaceAroundAmpersandInTypeBounds = true;
        private boolean arrayInitializerBraceSpaces = true;
        private boolean closingParenOnOwnLine = true;
        private boolean tryResourcesOnOwnLines = true;
        private boolean bodyWithoutBracesOnOwnLine = true;
        private boolean elseCatchFinallyOnOwnLine = false;
        private boolean whileOnOwnLine = false;
        private boolean openingBraceOnOwnLine = false;
        private boolean indentSwitchCases = true;
        private boolean enumConstantsOnOwnLines = true;
        private boolean keepTypedBlankLines = false;
        private int maxKeptBlankLines = 1;
        private boolean blankLinesAroundClassBody = true;
        private boolean blankLinesBetweenFields = false;
        private boolean blankLinesAroundFieldsWithJavadoc = false;
        private boolean blankLinesAroundInterfaceMethods = false;
        private ImmutableList<String> importGroups =
                ImmutableList.of(STATIC_IMPORTS, "java", "javax", "org", "com", OTHER_IMPORTS);
        private boolean blankLineBetweenImportGroups = true;
        private boolean javadocLayout = true;
        private boolean javadocRemoveBlankLinesInDescription = true;
        private boolean javadocBlankLineAfterDescription = true;
        private boolean javadocBlankLineAfterParams = true;
        private boolean javadocBlankLineAfterReturn = true;
        private boolean javadocSingleSpaceAfterTagName = true;
        private boolean javadocWrap = false;
        private AnnotationPlacement fieldAnnotations = AnnotationPlacement.VERTICAL;
        private AnnotationPlacement parameterAnnotations = AnnotationPlacement.INLINE;
        private boolean formatterTags = false;
        private String formatterOffTag = "@formatter:off";
        private String formatterOnTag = "@formatter:on";

        private Builder() {}

        public Builder formatterTags(boolean value) {
            this.formatterTags = value;
            return this;
        }

        public Builder formatterOffTag(String value) {
            this.formatterOffTag = requireTag("formatterTags.off", value);
            return this;
        }

        public Builder formatterOnTag(String value) {
            this.formatterOnTag = requireTag("formatterTags.on", value);
            return this;
        }

        private static String requireTag(String name, String value) {
            String tag = value.trim();
            if (tag.isEmpty()) {
                throw new IllegalArgumentException(name + " must not be empty");
            }
            // Formatting adds a space after `//` and reflows JavaDoc at whitespace, so a tag with comment syntax or
            // whitespace could appear or break apart only after formatting.
            // Guava's whitespace, the definition the comment wrapping uses, which includes a non-breaking space.
            if (CharMatcher.whitespace().or(CharMatcher.anyOf("/*")).matchesAnyOf(tag)) {
                throw new IllegalArgumentException(
                        name + " must not contain spaces, / or *, like @formatter:off; got \"" + tag + "\"");
            }
            return tag;
        }

        public Builder lineLength(int value) {
            this.lineLength = requireAtLeast("lineLength", value, 40);
            return this;
        }

        public Builder indent(int value) {
            this.indent = requireAtLeast("indent", value, 1);
            return this;
        }

        public Builder indentWithTabs(boolean value) {
            this.indentWithTabs = value;
            return this;
        }

        public Builder continuationIndent(int value) {
            this.continuationIndent = requireAtLeast("continuationIndent", value, 1);
            return this;
        }

        public Builder spaceAfterControlKeyword(boolean value) {
            this.spaceAfterControlKeyword = value;
            return this;
        }

        public Builder spaceAfterCast(boolean value) {
            this.spaceAfterCast = value;
            return this;
        }

        public Builder spaceBeforeArrayInitializerBrace(boolean value) {
            this.spaceBeforeArrayInitializerBrace = value;
            return this;
        }

        public Builder spaceAfterCommaInTypeArguments(boolean value) {
            this.spaceAfterCommaInTypeArguments = value;
            return this;
        }

        public Builder spaceAroundAmpersandInTypeBounds(boolean value) {
            this.spaceAroundAmpersandInTypeBounds = value;
            return this;
        }

        public Builder arrayInitializerBraceSpaces(boolean value) {
            this.arrayInitializerBraceSpaces = value;
            return this;
        }

        public Builder closingParenOnOwnLine(boolean value) {
            this.closingParenOnOwnLine = value;
            return this;
        }

        public Builder tryResourcesOnOwnLines(boolean value) {
            this.tryResourcesOnOwnLines = value;
            return this;
        }

        public Builder bodyWithoutBracesOnOwnLine(boolean value) {
            this.bodyWithoutBracesOnOwnLine = value;
            return this;
        }

        public Builder elseCatchFinallyOnOwnLine(boolean value) {
            this.elseCatchFinallyOnOwnLine = value;
            return this;
        }

        public Builder whileOnOwnLine(boolean value) {
            this.whileOnOwnLine = value;
            return this;
        }

        public Builder openingBraceOnOwnLine(boolean value) {
            this.openingBraceOnOwnLine = value;
            return this;
        }

        public Builder indentSwitchCases(boolean value) {
            this.indentSwitchCases = value;
            return this;
        }

        public Builder enumConstantsOnOwnLines(boolean value) {
            this.enumConstantsOnOwnLines = value;
            return this;
        }

        public Builder keepTypedBlankLines(boolean value) {
            this.keepTypedBlankLines = value;
            return this;
        }

        public Builder maxKeptBlankLines(int value) {
            this.maxKeptBlankLines = requireAtLeast("blankLines.maxKept", value, 1);
            return this;
        }

        public Builder blankLinesAroundClassBody(boolean value) {
            this.blankLinesAroundClassBody = value;
            return this;
        }

        public Builder blankLinesBetweenFields(boolean value) {
            this.blankLinesBetweenFields = value;
            return this;
        }

        public Builder blankLinesAroundFieldsWithJavadoc(boolean value) {
            this.blankLinesAroundFieldsWithJavadoc = value;
            return this;
        }

        public Builder blankLinesAroundInterfaceMethods(boolean value) {
            this.blankLinesAroundInterfaceMethods = value;
            return this;
        }

        public Builder importGroups(List<String> value) {
            if (value.isEmpty()) {
                throw new IllegalArgumentException("imports.groups needs at least one group");
            }
            for (String group : value) {
                if (group == null || group.isBlank() || !group.equals(group.strip())) {
                    throw new IllegalArgumentException("imports.groups has an empty or padded entry: '" + group + "'");
                }
            }
            if (value.stream().distinct().count() != value.size()) {
                throw new IllegalArgumentException("imports.groups lists a group twice: " + value);
            }
            this.importGroups = ImmutableList.copyOf(value);
            return this;
        }

        public Builder blankLineBetweenImportGroups(boolean value) {
            this.blankLineBetweenImportGroups = value;
            return this;
        }

        public Builder javadocLayout(boolean value) {
            this.javadocLayout = value;
            return this;
        }

        public Builder javadocRemoveBlankLinesInDescription(boolean value) {
            this.javadocRemoveBlankLinesInDescription = value;
            return this;
        }

        public Builder javadocBlankLineAfterDescription(boolean value) {
            this.javadocBlankLineAfterDescription = value;
            return this;
        }

        public Builder javadocBlankLineAfterParams(boolean value) {
            this.javadocBlankLineAfterParams = value;
            return this;
        }

        public Builder javadocBlankLineAfterReturn(boolean value) {
            this.javadocBlankLineAfterReturn = value;
            return this;
        }

        public Builder javadocSingleSpaceAfterTagName(boolean value) {
            this.javadocSingleSpaceAfterTagName = value;
            return this;
        }

        public Builder javadocWrap(boolean value) {
            this.javadocWrap = value;
            return this;
        }

        public Builder fieldAnnotations(AnnotationPlacement value) {
            this.fieldAnnotations = Objects.requireNonNull(value, "fieldAnnotations");
            return this;
        }

        public Builder parameterAnnotations(AnnotationPlacement value) {
            this.parameterAnnotations = Objects.requireNonNull(value, "parameterAnnotations");
            return this;
        }

        public Builder keepStringConcatLineBreaks(boolean value) {
            this.keepStringConcatLineBreaks = value;
            return this;
        }

        public Builder methodChainIgnoresTypedSpacing(boolean value) {
            this.methodChainIgnoresTypedSpacing = value;
            return this;
        }

        public Builder trailingCommentContinuation(boolean value) {
            this.trailingCommentContinuation = value;
            return this;
        }

        public Builder caseGuardOnCaseLine(boolean value) {
            this.caseGuardOnCaseLine = value;
            return this;
        }

        public Builder extendsImplementsOnOwnLines(boolean value) {
            this.extendsImplementsOnOwnLines = value;
            return this;
        }

        public Builder throwsOnOwnLine(boolean value) {
            this.throwsOnOwnLine = value;
            return this;
        }

        public Builder binaryOperatorAtLineEnd(boolean value) {
            this.binaryOperatorAtLineEnd = value;
            return this;
        }

        public Builder ternaryOperatorAtLineEnd(boolean value) {
            this.ternaryOperatorAtLineEnd = value;
            return this;
        }

        public Builder wrapLineComments(boolean value) {
            this.wrapLineComments = value;
            return this;
        }

        public Builder methodChainColumnLimit(int value) {
            this.methodChainColumnLimit = requireAtLeast("wrapping.methodChainColumnLimit", value, 1);
            return this;
        }

        public TailorbirdRules build() {
            return new TailorbirdRules(this);
        }

        private static int requireAtLeast(String name, int value, int minimum) {
            if (value < minimum) {
                throw new IllegalArgumentException(name + " must be at least " + minimum + ", got " + value);
            }
            return value;
        }
    }
}
