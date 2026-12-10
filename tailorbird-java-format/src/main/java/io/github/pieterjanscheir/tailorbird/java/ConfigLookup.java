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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Tailorbird: finds the {@value TailorbirdConfig#FILE_NAME} for a file the command line formats without
 * {@code --config} and without one on the classpath (#46). Like {@code .editorconfig}, the nearest file wins: the
 * search goes from the file's folder upwards and stops at the root of the Git repository (the folder with
 * {@code .git}) or of the file system.
 *
 * <p>Each folder and each settings file is looked up once, so formatting a whole project reads every
 * {@value TailorbirdConfig#FILE_NAME} once. Not thread-safe: {@link Main} calls it before it starts formatting.
 */
final class ConfigLookup {

    private final TailorbirdRules fallback;
    private final Map<Path, Optional<Path>> filesByFolder = new HashMap<>();
    private final Map<Path, TailorbirdRules> rulesByFile = new HashMap<>();

    /** @param fallback the rules for a file with no {@value TailorbirdConfig#FILE_NAME} above it */
    ConfigLookup(TailorbirdRules fallback) {
        this.fallback = fallback;
    }

    /**
     * The rules for a file in {@code folder}: from the nearest {@value TailorbirdConfig#FILE_NAME}, or the fallback.
     *
     * @throws TailorbirdConfig.TailorbirdConfigException when the file found can't be read or is invalid
     */
    TailorbirdRules rulesFor(Path folder) {
        return find(folder)
                .map(file -> rulesByFile.computeIfAbsent(file, TailorbirdConfig::load))
                .orElse(fallback);
    }

    /** The nearest {@value TailorbirdConfig#FILE_NAME} from {@code folder} upwards, stopping at the Git root. */
    Optional<Path> find(Path folder) {
        Path normalized = folder.toAbsolutePath().normalize();
        Optional<Path> known = filesByFolder.get(normalized);
        if (known != null) {
            return known;
        }
        Optional<Path> result;
        Path candidate = normalized.resolve(TailorbirdConfig.FILE_NAME);
        Path parent = normalized.getParent();
        if (Files.isRegularFile(candidate)) {
            result = Optional.of(candidate);
        } else if (parent == null || Files.exists(normalized.resolve(".git"))) {
            // .git is a folder in a clone and a file in a worktree or submodule.
            result = Optional.empty();
        } else {
            result = find(parent);
        }
        filesByFolder.put(normalized, result);
        return result;
    }
}
