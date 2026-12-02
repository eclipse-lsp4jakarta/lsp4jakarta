package io.openliberty.sample.jakarta.namespace;

// VALID: records, enums and sealed types in a non-reserved package.
public record ValidRecordAndEnum(String name) {
    public enum Kind {
        A, B
    }
}
