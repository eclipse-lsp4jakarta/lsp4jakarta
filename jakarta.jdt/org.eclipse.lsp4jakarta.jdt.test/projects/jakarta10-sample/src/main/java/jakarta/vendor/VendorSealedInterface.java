package jakarta.vendor;

// INVALID: new sealed interface defined in the jakarta.* namespace.
public sealed interface VendorSealedInterface permits VendorSealedInterface.Impl {
    final class Impl implements VendorSealedInterface {
    }
}
