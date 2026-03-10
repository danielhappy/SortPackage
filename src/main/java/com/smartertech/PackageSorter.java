package com.smartertech;

/**
 * Dispatches packages to the correct stack based on volume and mass.
 * Used by robotic arms in Smarter Technology's automation factory.
 */
public final class PackageSorter {

    private static final double BULKY_VOLUME_THRESHOLD_CM3 = 1_000_000.0;
    private static final double BULKY_DIMENSION_THRESHOLD_CM = 150.0;
    private static final double HEAVY_MASS_THRESHOLD_KG = 20.0;

    /** Stack for standard packages (not bulky, not heavy). */
    public static final String STANDARD = "STANDARD";
    /** Stack for packages that are heavy or bulky (but not both). */
    public static final String SPECIAL = "SPECIAL";
    /** Stack for packages that are both heavy and bulky (rejected). */
    public static final String REJECTED = "REJECTED";

    private PackageSorter() {
        // utility class
    }

    /**
     * Determines which stack a package should be dispatched to.
     *
     * @param width  width in centimeters (must be non-negative, finite)
     * @param height height in centimeters (must be non-negative, finite)
     * @param length length in centimeters (must be non-negative, finite)
     * @param mass   mass in kilograms (must be non-negative, finite)
     * @return the stack name: STANDARD, SPECIAL, or REJECTED
     * @throws IllegalArgumentException if any dimension or mass is negative, NaN, or infinite
     */
    public static String sort(double width, double height, double length, double mass) {
        validateDimensions(width, height, length);
        validateMass(mass);

        boolean bulky = isBulky(width, height, length);
        boolean heavy = isHeavy(mass);

        if (bulky && heavy) {
            return REJECTED;
        }
        if (bulky || heavy) {
            return SPECIAL;
        }
        return STANDARD;
    }

    private static void validateDimensions(double width, double height, double length) {
        if (!Double.isFinite(width) || !Double.isFinite(height) || !Double.isFinite(length)) {
            throw new IllegalArgumentException(
                "Dimensions must be finite: width=" + width + ", height=" + height + ", length=" + length);
        }
        if (width <= 0 || height < 0 || length < 0) {
            throw new IllegalArgumentException(
                "Dimensions must be larger than 0: width=" + width + ", height=" + height + ", length=" + length);
        }
    }

    private static void validateMass(Double mass) {
        if (mass == null) {
            throw new IllegalArgumentException("Missing required parameter: mass");
        }
        if (!Double.isFinite(mass)) {
            throw new IllegalArgumentException("Mass must be finite: mass=" + mass);
        }
        if (mass < 0) {
            throw new IllegalArgumentException("Mass must be non-negative: mass=" + mass);
        }
    }

    private static boolean isBulky(double width, double height, double length) {
        if (width >= BULKY_DIMENSION_THRESHOLD_CM
            || height >= BULKY_DIMENSION_THRESHOLD_CM
            || length >= BULKY_DIMENSION_THRESHOLD_CM) {
            return true;
        }
        double volume = width * height * length;
        return volume >= BULKY_VOLUME_THRESHOLD_CM3;
    }

    private static boolean isHeavy(double mass) {
        return mass >= HEAVY_MASS_THRESHOLD_KG;
    }
}
