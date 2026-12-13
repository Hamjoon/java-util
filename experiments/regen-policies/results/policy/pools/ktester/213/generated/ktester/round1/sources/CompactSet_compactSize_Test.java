package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class CompactSet_compactSize_Test {

    /**
     * Exposes the protected {@code compactSize()} method as public so that
     * it can be asserted in tests.
     */
    private static class ExposedCompactSet<E> extends CompactSet<E> {

        public int exposedCompactSize() {
            return compactSize();
        }
    }

    /**
     * Overrides {@code compactSize()} to return a custom value.
     * Provides a public accessor that returns the *overridden* value.
     */
    private static class CustomCompactSet<E> extends CompactSet<E> {

        private final int customSize;

        CustomCompactSet(int customSize) {
            this.customSize = customSize;
        }

        @Override
        protected int compactSize() {
            return customSize;
        }

        /**
         * Exposes the overridden {@code compactSize()} for assertions.
         */
        public int exposedCompactSize() {
            // Calling the overridden method (not super) to obtain the custom value.
            return compactSize();
        }
    }

    @Test
    void defaultCompactSize_isDefinedByCompactMap() {
        // The default implementation should delegate to CompactMap.DEFAULT_COMPACT_SIZE
        ExposedCompactSet<String> set = new ExposedCompactSet<>();
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, set.exposedCompactSize(), "CompactSet should use CompactMap.DEFAULT_COMPACT_SIZE as its default compact size");
    }

    @Test
    void overriddenCompactSize_isHonouredByConstructor() {
        // Override the size with a valid value (>= 2) and verify that the
        // overridden method is actually called.
        int customSize = 10;
        CustomCompactSet<String> set = new CustomCompactSet<>(customSize);
        assertEquals(customSize, set.exposedCompactSize(), "The overridden compactSize() value should be returned by the instance");
    }

    @Test
    void constructorThrowsWhenCompactSizeIsLessThanTwo() {
        // Provide a size that violates the contract (< 2) – the constructor must
        // throw IllegalStateException.
        assertThrows(IllegalStateException.class, () -> new CustomCompactSet<String>(1), "CompactSet constructor should reject a compactSize() < 2");
    }

    @Test
    void constructorAcceptsCompactSizeEqualToTwo() {
        // Edge case: exactly 2 is allowed.
        CustomCompactSet<String> set = new CustomCompactSet<>(2);
        assertEquals(2, set.exposedCompactSize(), "compactSize() returning 2 should be accepted by the constructor");
    }

    @Test
    void overriddenCompactSizeZero_isReturnedUnchanged() {
        // Verify that a subclass returning 0 does not get altered by CompactSet.
        CustomCompactSet<String> set = new CustomCompactSet<>(0);
        assertEquals(0, set.exposedCompactSize(), "compactSize() overridden to 0 should be returned as‑is");
    }

    @Test
    void overriddenCompactSizeNegative_isReturnedUnchanged() {
        // Verify that a subclass returning a negative number is propagated unchanged.
        CustomCompactSet<String> set = new CustomCompactSet<>(-5);
        assertEquals(-5, set.exposedCompactSize(), "compactSize() overridden to a negative value should be returned as‑is");
    }

    @Test
    void overriddenCompactSizeMaxInt_isReturnedUnchanged() {
        // Verify that the method can handle the upper bound of int values.
        CustomCompactSet<String> set = new CustomCompactSet<>(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, set.exposedCompactSize(), "compactSize() overridden to Integer.MAX_VALUE should be returned as‑is");
    }

    @Test
    void defaultViaSubclassWithoutOverride_returnsDefault() {
        // A subclass that does not override compactSize() should inherit the default.
        ExposedCompactSet<Integer> set = new ExposedCompactSet<>();
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, set.exposedCompactSize(), "Subclass without override should return the default compact size");
    }

    @ParameterizedTest(name = "custom compactSize = {0}")
    @ValueSource(ints = { 0, -5, Integer.MAX_VALUE })
    void parameterizedOverriddenCompactSize_returnsExactValue(int customSize) {
        // Parameterized version covering zero, negative and max‑int cases.
        CustomCompactSet<String> set = new CustomCompactSet<>(customSize);
        assertEquals(customSize, set.exposedCompactSize(), "compactSize() overridden to " + customSize + " should be returned unchanged");
    }
}
