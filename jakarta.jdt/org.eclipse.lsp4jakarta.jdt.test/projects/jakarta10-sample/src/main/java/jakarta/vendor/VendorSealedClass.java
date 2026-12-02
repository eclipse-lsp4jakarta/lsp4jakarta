package jakarta.vendor;

// INVALID: new sealed class defined in the jakarta.* namespace.
public sealed class VendorSealedClass permits VendorSealedClass.Child {
    public static final class Child extends VendorSealedClass {
    }
}
