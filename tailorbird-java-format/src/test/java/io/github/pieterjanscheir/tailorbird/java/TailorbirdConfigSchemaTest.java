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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.pieterjanscheir.tailorbird.java.TailorbirdConfig.TailorbirdConfigException;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Keeps {@code docs/tailorbird.schema.json}, the JSON schema editors use to complete and check a {@code tailorbird.yml},
 * in step with what {@link TailorbirdConfig} reads.
 */
class TailorbirdConfigSchemaTest {

    /** The tests run in the module's folder; the docs are next to it. */
    private static final Path SCHEMA = Paths.get("..", "docs", "tailorbird.schema.json");

    private static final List<String> OTHER_VALUES = List.of("true", "7", "\"text\"", "[\"a\"]", "[7]");

    @Test
    void lists_every_setting() throws IOException {
        List<String> expected = new ArrayList<>(TailorbirdConfig.settingNames());
        expected.add("preset");
        assertThat(settings().keySet()).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    void describes_every_setting_and_section() throws IOException {
        JsonNode root = schema();
        assertThat(root.path("additionalProperties").isBoolean()).isTrue();
        assertThat(root.path("additionalProperties").booleanValue()).isFalse();
        for (Map.Entry<String, JsonNode> property : root.path("properties").properties()) {
            JsonNode node = property.getValue();
            assertThat(node.path("description").asText()).as(property.getKey()).isNotEmpty();
            if (node.has("properties")) {
                // A section: an unknown setting in it is a mistake, as it is when the formatter reads the file.
                assertThat(node.path("type").asText()).as(property.getKey()).isEqualTo("object");
                assertThat(node.path("additionalProperties").isBoolean())
                        .as(property.getKey())
                        .isTrue();
                assertThat(node.path("additionalProperties").booleanValue())
                        .as(property.getKey())
                        .isFalse();
            }
        }
        settings()
                .forEach((name, node) ->
                        assertThat(node.path("description").asText()).as(name).isNotEmpty());
    }

    @Test
    void every_default_is_the_default_of_the_tailorbird_preset() throws IOException {
        settings().forEach((name, node) -> {
            assertThat(node.has("default")).as(name).isTrue();
            assertThat(TailorbirdConfig.parse(yaml(name, node.get("default").toString()), "test"))
                    .as(name)
                    .isEqualTo(TailorbirdRules.defaults());
        });
    }

    @Test
    void every_setting_takes_the_values_the_schema_allows_and_no_others() throws IOException {
        settings().forEach((name, node) -> {
            List<String> allowed = new ArrayList<>();
            List<String> refused = new ArrayList<>(OTHER_VALUES);
            if (node.has("enum")) {
                node.get("enum").forEach(value -> allowed.add(value.toString()));
            } else {
                String type = node.path("type").asText();
                allowed.add(node.get("default").toString());
                switch (type) {
                    case "boolean" -> {
                        allowed.add("true");
                        allowed.add("false");
                    }
                    case "integer" -> {
                        assertThat(node.has("minimum")).as(name).isTrue();
                        allowed.add(node.get("minimum").toString());
                        refused.add(String.valueOf(node.get("minimum").intValue() - 1));
                        refused.remove("7");
                    }
                    case "string" -> {
                        assertThat(node.path("minLength").asInt()).as(name).isEqualTo(1);
                        refused.add("\"\"");
                        refused.remove("\"text\"");
                    }
                    case "array" -> {
                        assertThat(node.path("items").path("type").asText())
                                .as(name)
                                .isEqualTo("string");
                        assertThat(node.path("minItems").asInt()).as(name).isEqualTo(1);
                        refused.add("[]");
                        refused.remove("[\"a\"]");
                    }
                    default -> throw new AssertionError(name + " has type " + type);
                }
            }
            refused.removeAll(allowed);
            for (String value : allowed) {
                assertThat(TailorbirdConfig.parse(yaml(name, value), "test"))
                        .as(name + ": " + value)
                        .isNotNull();
            }
            for (String value : refused) {
                assertThatThrownBy(() -> TailorbirdConfig.parse(yaml(name, value), "test"))
                        .as(name + ": " + value)
                        .isInstanceOf(TailorbirdConfigException.class);
            }
        });
    }

    /** A settings file that sets one setting, in its section if it has one. JSON values are YAML values too. */
    private static String yaml(String name, String value) {
        int dot = name.indexOf('.');
        return dot < 0
                ? name + ": " + value + "\n"
                : name.substring(0, dot) + ":\n  " + name.substring(dot + 1) + ": " + value + "\n";
    }

    private static JsonNode schema() throws IOException {
        return new ObjectMapper().readTree(SCHEMA.toFile());
    }

    /** The schema of each setting by its name, with a section's settings as {@code section.setting}. */
    private static Map<String, JsonNode> settings() throws IOException {
        Map<String, JsonNode> settings = new LinkedHashMap<>();
        for (Map.Entry<String, JsonNode> property : schema().path("properties").properties()) {
            JsonNode node = property.getValue();
            if (node.has("properties")) {
                for (Map.Entry<String, JsonNode> setting :
                        node.get("properties").properties()) {
                    settings.put(property.getKey() + "." + setting.getKey(), setting.getValue());
                }
            } else {
                settings.put(property.getKey(), node);
            }
        }
        return settings;
    }
}
