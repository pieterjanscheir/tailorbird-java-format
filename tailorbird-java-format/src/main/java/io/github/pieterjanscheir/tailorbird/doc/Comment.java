/*
 * (c) Copyright 2019 Palantir Technologies Inc. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.pieterjanscheir.tailorbird.doc;

import com.google.common.base.CharMatcher;
import com.google.common.base.MoreObjects;
import com.google.common.collect.Iterators;
import com.google.common.collect.Range;
import com.google.errorprone.annotations.Immutable;
import io.github.pieterjanscheir.tailorbird.CommentsHelper;
import io.github.pieterjanscheir.tailorbird.Input;
import io.github.pieterjanscheir.tailorbird.Newlines;
import io.github.pieterjanscheir.tailorbird.Op;
import io.github.pieterjanscheir.tailorbird.Output;
import java.util.Iterator;

/** A leaf node in a {@link Doc} for a non-token. */
@Immutable
public final class Comment extends Doc implements Op {
    private final Input.Tok tok;

    private Comment(Input.Tok tok) {
        this.tok = tok;
    }

    /**
     * Factory method for a {@code Tok}.
     *
     * @param tok the {@link Input.Tok} to wrap
     * @return the new {@code Tok}
     */
    public static Comment make(Input.Tok tok) {
        return new Comment(tok);
    }

    @Override
    public void add(DocBuilder builder) {
        builder.add(this);
    }

    @Override
    protected float computeWidth() {
        int idx = Newlines.firstBreak(tok.getOriginalText());
        if (tok.isSlashSlashComment() && idx > 0) {
            return unwrapped(tok.getOriginalText()).length();
        }
        // only count the first line of multi-line block comments
        if (tok.isComment()) {
            if (idx > 0) {
                return idx;
            } else if (tok.isSlashSlashComment() && !tok.getOriginalText().startsWith("// ")) {
                // Account for line comments with missing spaces, see computeFlat.
                return tok.length() + 1;
            } else {
                return tok.length();
            }
        }
        return idx != -1 ? Float.POSITIVE_INFINITY : (float) tok.length();
    }

    /**
     * Tailorbird: a {@code //} comment spanning several lines, which only a wrapped trailing comment read back as one
     * tok is (see {@code JavaInput.mergeTrailingCommentContinuations}), as one line: its lines joined with a space, as
     * the comment was before it was wrapped (#53). Its width is what the code before it is laid out with, as on the run
     * that wrapped it, and when it fits on the line it is written like this, since its original line breaks and
     * indentation no longer line up with the code.
     */
    private static String unwrapped(String text) {
        Iterator<String> lines = Newlines.lineIterator(text);
        StringBuilder result = new StringBuilder(CharMatcher.whitespace().trimTrailingFrom(lines.next()));
        while (lines.hasNext()) {
            String line = CharMatcher.whitespace().trimFrom(lines.next());
            int start = 0;
            while (start < line.length() && line.charAt(start) == '/') {
                start++;
            }
            String rest = CharMatcher.whitespace().trimLeadingFrom(line.substring(start));
            if (!rest.isEmpty()) {
                result.append(' ').append(rest);
            }
        }
        return result.toString();
    }

    @Override
    protected String computeFlat() {
        if (tok.isSlashSlashComment() && Newlines.firstBreak(tok.getOriginalText()) > 0) {
            return unwrapped(tok.getOriginalText());
        }
        // TODO(cushon): commentsHelper.rewrite doesn't get called for spans that fit in a single
        // line. That's fine for multi-line comment reflowing, but problematic for adding missing
        // spaces in line comments.
        if (tok.isSlashSlashComment() && !tok.getOriginalText().startsWith("// ")) {
            return "// " + tok.getOriginalText().substring("//".length());
        }
        return tok.getOriginalText();
    }

    @Override
    protected Range<Integer> computeRange() {
        return Range.singleton(tok.getIndex()).canonical(INTEGERS);
    }

    @Override
    public State computeBreaks(
            CommentsHelper commentsHelper, int maxWidth, State state, Obs.ExplorationNode observationNode) {
        String text = commentsHelper.rewrite(tok, maxWidth, state.column());
        @SuppressWarnings("for-rollout:NullAway")
        int firstLineLength = text.length() - Iterators.getLast(Newlines.lineOffsetIterator(text));
        return state.withColumn(state.column() + firstLineLength)
                .addNewLines(Iterators.size(Newlines.lineOffsetIterator(text)))
                .withTokState(this, ImmutableTokState.of(text));
    }

    @Override
    public void write(State state, Output output) {
        output.append(state, state.getTokText(this), range());
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("tok", tok).toString();
    }
}
