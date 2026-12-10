package io.openliberty.sample.jakarta.jsonp;

import java.util.Map;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;
import jakarta.json.stream.JsonCollectors;

/**
 * Sample using Jakarta JSON Processing 2.1 (EE 11):
 *  - JsonObjectBuilder populated by manual looping should use JsonCollectors.toJsonObject()
 */
public class UseJsonCollectorsForObject {

    private final Map<String, JsonValue> members = Map.of("a", Json.createValue("A"));

    // Invalid: enhanced for loop
    public JsonObject enhancedFor() {
        JsonObjectBuilder builder = Json.createObjectBuilder();
        for (Map.Entry<String, JsonValue> e : members.entrySet()) {
            builder.add(e.getKey(), e.getValue());
        }
        return builder.build();
    }

    // Invalid: forEach lambda
    public JsonObject forEachLambda() {
        JsonObjectBuilder builder = Json.createObjectBuilder();
        members.forEach((k, v) -> builder.add(k, v));
        return builder.build();
    }

    // Valid: JsonCollectors
    public JsonObject withCollectors() {
        return members.entrySet().stream().collect(JsonCollectors.toJsonObject(Map.Entry::getKey, Map.Entry::getValue));
    }

    // Valid: add is not called inside a loop
    public JsonObject noLoop() {
        JsonObjectBuilder builder = Json.createObjectBuilder();
        builder.add("key", Json.createValue("value"));
        return builder.build();
    }
}
