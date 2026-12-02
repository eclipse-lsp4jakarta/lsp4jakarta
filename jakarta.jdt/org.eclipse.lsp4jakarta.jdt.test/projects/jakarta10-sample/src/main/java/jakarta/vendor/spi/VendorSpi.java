package jakarta.vendor.spi;

// INVALID: vendor-specific SPI under the jakarta.* namespace.
public interface VendorSpi {
    void register();
}
