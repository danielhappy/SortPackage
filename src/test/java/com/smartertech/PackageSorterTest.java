package com.smartertech;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.smartertech.PackageSorter.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PackageSorter")
class PackageSorterTest {

    @Nested
    @DisplayName("STANDARD stack")
    class StandardStack {

        @Test
        @DisplayName("small package under all thresholds")
        void smallPackage() {
            assertEquals(STANDARD, PackageSorter.sort(10, 10, 10, 5));
        }

        @Test
        @DisplayName("volume just below 1,000,000 cm³")
        void volumeJustBelowThreshold() {
            // 100 * 100 * 99 = 990_000
            assertEquals(STANDARD, PackageSorter.sort(100, 100, 99, 10));
        }

        @Test
        @DisplayName("mass just below 20 kg")
        void massJustBelowThreshold() {
            assertEquals(STANDARD, PackageSorter.sort(50, 50, 50, 19.99));
        }

        @Test
        @DisplayName("one dimension just below 150 cm, volume under threshold")
        void dimensionsJustBelowThreshold() {
            // 149 * 10 * 10 = 14_900 < 1_000_000, no dimension >= 150
            assertEquals(STANDARD, PackageSorter.sort(149, 10, 10, 10));
        }

        @Test
        @DisplayName("zero dimensions and zero mass")
        void zeroDimensionsAndMass() {
            assertEquals(STANDARD, PackageSorter.sort(0, 0, 0, 0));
        }

        @Test
        @DisplayName("decimal dimensions under all thresholds")
        void decimalDimensionsStandard() {
            // 100.5 * 100.5 * 99.5 ≈ 1_004_995.125 -> actually over 1M! Use smaller: 50.5^3 ≈ 128787.6
            assertEquals(STANDARD, PackageSorter.sort(50.5, 50.5, 50.5, 10));
        }

        @Test
        @DisplayName("decimal volume just below 1,000,000 cm³")
        void decimalVolumeJustBelowThreshold() {
            // 100 * 100 * 99.99 = 999_900
            assertEquals(STANDARD, PackageSorter.sort(100, 100, 99.99, 10));
        }
    }

    @Nested
    @DisplayName("SPECIAL stack - bulky only")
    class SpecialBulkyOnly {

        @Test
        @DisplayName("volume exactly 1,000,000 cm³")
        void volumeExactlyThreshold() {
            assertEquals(SPECIAL, PackageSorter.sort(100, 100, 100, 10));
        }

        @Test
        @DisplayName("volume above 1,000,000 cm³")
        void volumeAboveThreshold() {
            assertEquals(SPECIAL, PackageSorter.sort(101, 101, 101, 5));
        }

        @Test
        @DisplayName("one dimension exactly 150 cm")
        void oneDimensionExactly150() {
            assertEquals(SPECIAL, PackageSorter.sort(150, 10, 10, 5));
        }

        @Test
        @DisplayName("one dimension above 150 cm")
        void oneDimensionAbove150() {
            assertEquals(SPECIAL, PackageSorter.sort(200, 1, 1, 1));
        }

        @Test
        @DisplayName("all dimensions at 150 cm")
        void allDimensions150() {
            assertEquals(SPECIAL, PackageSorter.sort(150, 150, 150, 10));
        }

        @Test
        @DisplayName("decimal dimension just over 150 cm")
        void decimalDimensionOver150() {
            assertEquals(SPECIAL, PackageSorter.sort(150.01, 10, 10, 5));
        }

        @Test
        @DisplayName("decimal volume just over 1,000,000 cm³")
        void decimalVolumeOverThreshold() {
            // 100 * 100 * 100.01 = 1_000_100
            assertEquals(SPECIAL, PackageSorter.sort(100, 100, 100.01, 5));
        }
    }

    @Nested
    @DisplayName("SPECIAL stack - heavy only")
    class SpecialHeavyOnly {

        @Test
        @DisplayName("mass exactly 20 kg")
        void massExactly20() {
            assertEquals(SPECIAL, PackageSorter.sort(10, 10, 10, 20));
        }

        @Test
        @DisplayName("mass above 20 kg")
        void massAbove20() {
            assertEquals(SPECIAL, PackageSorter.sort(1, 1, 1, 100));
        }

        @Test
        @DisplayName("heavy small package")
        void heavySmallPackage() {
            assertEquals(SPECIAL, PackageSorter.sort(50, 50, 50, 25));
        }
    }

    @Nested
    @DisplayName("REJECTED stack")
    class RejectedStack {

        @Test
        @DisplayName("bulky by volume and heavy")
        void bulkyByVolumeAndHeavy() {
            assertEquals(REJECTED, PackageSorter.sort(100, 100, 100, 20));
        }

        @Test
        @DisplayName("bulky by dimension and heavy")
        void bulkyByDimensionAndHeavy() {
            assertEquals(REJECTED, PackageSorter.sort(150, 10, 10, 20));
        }

        @Test
        @DisplayName("all dimensions 150 and mass 20")
        void maxBoundaryBoth() {
            assertEquals(REJECTED, PackageSorter.sort(150, 150, 150, 20));
        }

        @Test
        @DisplayName("large volume and large mass")
        void largeVolumeAndMass() {
            assertEquals(REJECTED, PackageSorter.sort(200, 200, 200, 50));
        }
    }

    @Nested
    @DisplayName("Edge cases and input validation")
    class EdgeCases {

        @ParameterizedTest(name = "sort({0}, {1}, {2}, {3}) -> {4}")
        @CsvSource({
            "100, 100, 100, 19.9, SPECIAL",   // bulky only
            "100, 100, 99, 20, SPECIAL",     // heavy only
            "100, 100, 100, 20, REJECTED",    // both
            "99, 99, 99, 19, STANDARD",      // neither (99³ = 970299 < 1M)
        })
        void parameterizedSort(int w, int h, int l, double m, String expected) {
            assertEquals(expected, PackageSorter.sort(w, h, l, m));
        }

        @Test
        @DisplayName("negative width throws")
        void negativeWidthThrows() {
            assertThrows(IllegalArgumentException.class, () -> PackageSorter.sort(-1, 10, 10, 5));
        }

        @Test
        @DisplayName("negative height throws")
        void negativeHeightThrows() {
            assertThrows(IllegalArgumentException.class, () -> PackageSorter.sort(10, -1, 10, 5));
        }

        @Test
        @DisplayName("negative length throws")
        void negativeLengthThrows() {
            assertThrows(IllegalArgumentException.class, () -> PackageSorter.sort(10, 10, -1, 5));
        }

        @Test
        @DisplayName("negative mass throws")
        void negativeMassThrows() {
            assertThrows(IllegalArgumentException.class, () -> PackageSorter.sort(10, 10, 10, -1));
        }

        @Test
        @DisplayName("volume overflow avoided with long")
        void largeDimensionsNoOverflow() {
            // 1000*1000*1000 would overflow int; ensure we use long and get SPECIAL (bulky)
            assertEquals(SPECIAL, PackageSorter.sort(1000, 1000, 1000, 5));
        }

        @Test
        @DisplayName("NaN width throws")
        void nanWidthThrows() {
            assertThrows(IllegalArgumentException.class, () -> PackageSorter.sort(Double.NaN, 10, 10, 5));
        }

        @Test
        @DisplayName("infinite dimension throws")
        void infiniteDimensionThrows() {
            assertThrows(IllegalArgumentException.class, () -> PackageSorter.sort(Double.POSITIVE_INFINITY, 10, 10, 5));
        }

        @Test
        @DisplayName("NaN mass throws")
        void nanMassThrows() {
            assertThrows(IllegalArgumentException.class, () -> PackageSorter.sort(10, 10, 10, Double.NaN));
        }
    }

    @Nested
    @DisplayName("Null parameter values")
    class NullValues {

        @Test
        @DisplayName("null width throws")
        void nullWidthThrows() {
            Double width = null;
            assertThrows(NullPointerException.class, () -> PackageSorter.sort(width, 10, 10, 5));
        }

        @Test
        @DisplayName("null height throws")
        void nullHeightThrows() {
            Double height = null;
            assertThrows(NullPointerException.class, () -> PackageSorter.sort(10, height, 10, 5));
        }

        @Test
        @DisplayName("null length throws")
        void nullLengthThrows() {
            Double length = null;
            assertThrows(NullPointerException.class, () -> PackageSorter.sort(10, 10, length, 5));
        }

        @Test
        @DisplayName("null mass throws")
        void nullMassThrows() {
            Double mass = null;
            assertThrows(NullPointerException.class, () -> PackageSorter.sort(10, 10, 10, mass));
        }
    }
}
