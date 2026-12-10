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

import static com.google.common.truth.Truth.assertThat;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tailorbird: the command line finds the nearest tailorbird.yml when it isn't given one (#46). */
class MainConfigLookupTest {

    private static final String INPUT = "class A {\nvoid f() {}\n}\n";
    // Tailorbird's default style puts a blank line around class members; Google's style doesn't.
    private static final String TWO_SPACES = "class A {\n\n  void f() {}\n\n}\n";
    private static final String FOUR_SPACES = "class A {\n\n    void f() {}\n\n}\n";
    private static final String GOOGLE = "class A {\n  void f() {}\n}\n";

    @TempDir
    Path root;

    @Test
    void uses_the_tailorbird_yml_at_the_project_root() throws Exception {
        Files.createDirectory(root.resolve(".git"));
        Files.writeString(root.resolve("tailorbird.yml"), "indent: 2\n");
        Path file = javaFile("src/main/java/A.java");

        assertThat(run("--tailorbird", "--replace", file.toString())).isEqualTo(0);
        assertThat(Files.readString(file)).isEqualTo(TWO_SPACES);
    }

    @Test
    void the_nearest_file_wins() throws Exception {
        Files.createDirectory(root.resolve(".git"));
        Files.writeString(root.resolve("tailorbird.yml"), "indent: 2\n");
        Files.createDirectories(root.resolve("module"));
        Files.writeString(root.resolve("module/tailorbird.yml"), "indent: 4\n");
        Path inModule = javaFile("module/src/A.java");
        Path outside = javaFile("other/src/A.java");

        assertThat(run("--tailorbird", "--replace", inModule.toString(), outside.toString()))
                .isEqualTo(0);
        assertThat(Files.readString(inModule)).isEqualTo(FOUR_SPACES);
        assertThat(Files.readString(outside)).isEqualTo(TWO_SPACES);
    }

    @Test
    void stops_at_the_git_root() throws Exception {
        Files.writeString(root.resolve("tailorbird.yml"), "indent: 2\n");
        Path project = Files.createDirectories(root.resolve("project"));
        // A worktree or submodule has a .git file instead of a folder.
        Files.writeString(project.resolve(".git"), "gitdir: elsewhere\n");
        Path file = javaFile("project/A.java");

        assertThat(run("--tailorbird", "--replace", file.toString())).isEqualTo(0);
        assertThat(Files.readString(file)).isEqualTo(FOUR_SPACES);
    }

    @Test
    void config_wins_over_the_file_found() throws Exception {
        Files.createDirectory(root.resolve(".git"));
        Files.writeString(root.resolve("tailorbird.yml"), "indent: 2\n");
        Path explicit = Files.writeString(root.resolve("explicit.yml"), "indent: 4\n");
        Path file = javaFile("A.java");

        assertThat(run("--config", explicit.toString(), "--replace", file.toString()))
                .isEqualTo(0);
        assertThat(Files.readString(file)).isEqualTo(FOUR_SPACES);
    }

    @Test
    void google_style_ignores_the_file() throws Exception {
        Files.createDirectory(root.resolve(".git"));
        Files.writeString(root.resolve("tailorbird.yml"), "indent: 4\n");
        Path file = javaFile("A.java");

        assertThat(run("--replace", file.toString())).isEqualTo(0);
        assertThat(Files.readString(file)).isEqualTo(GOOGLE);
    }

    @Test
    void standard_input_starts_from_assume_filename() throws Exception {
        Files.createDirectory(root.resolve(".git"));
        Files.writeString(root.resolve("tailorbird.yml"), "indent: 2\n");
        StringWriter out = new StringWriter();
        Main main = new Main(
                new PrintWriter(out, true),
                new PrintWriter(new StringWriter(), true),
                new ByteArrayInputStream(INPUT.getBytes(UTF_8)));

        assertThat(main.format(
                        "--tailorbird",
                        "--assume-filename",
                        root.resolve("src/A.java").toString(),
                        "-"))
                .isEqualTo(0);
        assertThat(out.toString()).isEqualTo(TWO_SPACES);
    }

    @Test
    void an_invalid_file_found_is_an_error() throws Exception {
        Files.createDirectory(root.resolve(".git"));
        Files.writeString(root.resolve("tailorbird.yml"), "noSuchSetting: 1\n");
        Path file = javaFile("A.java");

        TailorbirdConfig.TailorbirdConfigException e = assertThrows(
                TailorbirdConfig.TailorbirdConfigException.class,
                () -> run("--tailorbird", "--replace", file.toString()));
        assertThat(e.getMessage()).contains("noSuchSetting");
        assertThat(Files.readString(file)).isEqualTo(INPUT);
    }

    @Test
    void lookup_finds_each_folder_once() throws Exception {
        Files.createDirectory(root.resolve(".git"));
        Path settings = Files.writeString(root.resolve("tailorbird.yml"), "indent: 2\n");
        Path deep = Files.createDirectories(root.resolve("a/b/c"));
        ConfigLookup lookup = new ConfigLookup(TailorbirdRules.defaults());

        assertThat(lookup.find(deep)).hasValue(settings.toAbsolutePath().normalize());
        Files.delete(settings);
        // Cached: a run looks at the file system once per folder.
        assertThat(lookup.find(deep.resolve("..").resolve("c")))
                .hasValue(settings.toAbsolutePath().normalize());
        assertThat(new ConfigLookup(TailorbirdRules.defaults()).find(deep)).isEmpty();
    }

    private Path javaFile(String relative) throws IOException {
        Path file = root.resolve(relative);
        Files.createDirectories(file.getParent());
        return Files.writeString(file, INPUT);
    }

    private int run(String... args) throws UsageException {
        return new Main(
                        new PrintWriter(new StringWriter(), true),
                        new PrintWriter(new StringWriter(), true),
                        new ByteArrayInputStream(new byte[0]))
                .format(args);
    }
}
