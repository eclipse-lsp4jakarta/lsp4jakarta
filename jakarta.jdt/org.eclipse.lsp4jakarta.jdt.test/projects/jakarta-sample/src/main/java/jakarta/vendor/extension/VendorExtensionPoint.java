package jakarta.vendor.extension;

// INVALID: vendor-specific extension point under the jakarta.* namespace.
public interface VendorExtensionPoint {
    void extend();
}
