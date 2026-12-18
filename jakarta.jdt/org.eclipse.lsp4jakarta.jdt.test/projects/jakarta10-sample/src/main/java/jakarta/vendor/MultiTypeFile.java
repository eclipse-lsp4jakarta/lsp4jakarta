package jakarta.vendor;

// INVALID: several types in one file still produce a single diagnostic on the package declaration.
public class MultiTypeFile {
    public static class Nested {
    }
}

class SecondTopLevelType {
}
