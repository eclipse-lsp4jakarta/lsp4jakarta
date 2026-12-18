package io.openliberty.sample.jakarta.jsonp;

import java.util.ArrayList;
import java.util.List;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonValue;
import jakarta.json.stream.JsonCollectors;

/**
 * Sample using Jakarta JSON Processing 2.1 (EE 11):
 *  - JsonArrayBuilder populated by manual looping should use JsonCollectors.toJsonArray()
 */
public class UseJsonCollectorsForArray {

    private final List<JsonValue> values = List.of(Json.createValue("A"), Json.createValue("B"));

    // Invalid: enhanced for loop
    public JsonArray enhancedFor() {
        JsonArrayBuilder builder = Json.createArrayBuilder();
        for (JsonValue v : values) {
            builder.add(v);
        }
        return builder.build();
    }

    // Invalid: classic for loop
    public JsonArray classicFor() {
        JsonArrayBuilder builder = Json.createArrayBuilder();
        for (int i = 0; i < values.size(); i++) {
            builder.add(values.get(i));
        }
        return builder.build();
    }

    // Invalid: while loop
    public JsonArray whileLoop() {
        JsonArrayBuilder builder = Json.createArrayBuilder();
        int i = 0;
        while (i < values.size()) {
            builder.add(values.get(i));
            i++;
        }
        return builder.build();
    }

    // Invalid: forEach lambda
    public JsonArray forEachLambda() {
        JsonArrayBuilder builder = Json.createArrayBuilder();
        values.forEach(v -> builder.add(v));
        return builder.build();
    }

    // Valid: JsonCollectors
    public JsonArray withCollectors() {
        return values.stream().collect(JsonCollectors.toJsonArray());
    }

    // Valid: add is not called inside a loop
    public JsonArray noLoop() {
        JsonArrayBuilder builder = Json.createArrayBuilder();
        builder.add(values.get(0));
        return builder.build();
    }

    // Valid: add on a java.util.List inside a loop is not a JSON builder
    public List<JsonValue> listAdd() {
        List<JsonValue> copy = new ArrayList<>();
        for (JsonValue v : values) {
            copy.add(v);
        }
        return copy;
    }

    // Valid: the builder is created inside the loop, nothing accumulates across iterations
    public void builderInLoop() {
        for (JsonValue v : values) {
            JsonArrayBuilder builder = Json.createArrayBuilder();
            builder.add(v);
            builder.build();
        }
    }
}
