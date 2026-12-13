package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CompactMap_computeKeyHashCode_Test {

    private TestCompactMap mapCaseSensitive;

    private TestCompactMap mapCaseInsensitive;

    /**
     * Simple concrete subclass that makes {@code computeKeyHashCode} public for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {

        // nullable to allow exception test
        private final Boolean caseInsensitive;

        TestCompactMap(Boolean caseInsensitive) {
            this.caseInsensitive = caseInsensitive;
        }

        /**
         * Expose the protected method.
         */
        public int computeKeyHashCodePublic(Object key) {
            return computeKeyHashCode(key);
        }

        @Override
        protected boolean isCaseInsensitive() {
            // When {@code caseInsensitive} is null we deliberately throw NPE to test propagation.
            if (caseInsensitive == null) {
                throw new NullPointerException("isCaseInsensitive forced NPE");
            }
            return caseInsensitive;
        }

        /**
         * Minimal overrides required for the base class.
         */
        @Override
        protected int compactSize() {
            // any value >= 2 is fine
            return 10;
        }

        @Override
        protected Map<Object, Object> getNewMap() {
            return new HashMap<>();
        }
    }

    /**
     * Custom key with a deterministic hashCode.
     */
    private static class CustomKey {

        private final int value;

        CustomKey(int value) {
            this.value = value;
        }

        @Override
        public int hashCode() {
            return value;
        }
    }

    /**
     * Key whose hashCode throws an exception – used to verify propagation.
     */
    private static class BadHashKey {

        @Override
        public int hashCode() {
            throw new IllegalStateException("Bad hash code");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        mapCaseSensitive = new TestCompactMap(false);
        mapCaseInsensitive = new TestCompactMap(true);
    }

    private static Stream<Arguments> provideStandardCases() {
        // Prepare reusable maps
        // case‑sensitive
        TestCompactMap csMap = new TestCompactMap(false);
        // case‑insensitive
        TestCompactMap ciMap = new TestCompactMap(true);
        // Empty string, case‑insensitive
        String empty = "";
        int emptyCi = StringUtilities.hashCodeIgnoreCase(empty);
        // Non‑ASCII string, case‑sensitive
        String nonAscii = "ÄßΩ";
        int nonAsciiCs = nonAscii.hashCode();
        // StringBuilder (not a String)
        StringBuilder sb = new StringBuilder("TeSt");
        int sbHash = sb.hashCode();
        // CustomKey with overridden hashCode returning 42
        CustomKey custom = new CustomKey(42);
        int customHash = 42;
        // Another CompactMap instance (different object)
        TestCompactMap otherMap = new TestCompactMap(false);
        int otherMapHash = otherMap.hashCode();
        // Array key – identity hash
        int[] intArray = new int[] { 1, 2, 3 };
        int arrayHash = System.identityHashCode(intArray);
        // Boolean.TRUE
        int boolHash = Boolean.TRUE.hashCode();
        // Double.NaN
        int nanHash = Double.valueOf(Double.NaN).hashCode();
        return Stream.of(arguments("Empty string, case‑insensitive", ciMap, empty, emptyCi), arguments("Non‑ASCII string, case‑sensitive", csMap, nonAscii, nonAsciiCs), arguments("StringBuilder key (case‑sensitive map)", csMap, sb, sbHash), arguments("CustomKey with hashCode() == 42", csMap, custom, customHash), arguments("Other CompactMap instance (different object)", csMap, otherMap, otherMapHash), arguments("Array key (identity hash)", csMap, intArray, arrayHash), arguments("Boolean.TRUE key", csMap, Boolean.TRUE, boolHash), arguments("Double.NaN key", csMap, Double.NaN, nanHash));
    }

    @Test
    void computeKeyHashCode_stringCaseSensitive() {
        String key = "AbCdeF";
        // case‑sensitive uses normal hashCode
        int expected = key.hashCode();
        int actual = mapCaseSensitive.computeKeyHashCodePublic(key);
        assertEquals(expected, actual, "Case‑sensitive string should use its own hashCode");
    }

    @Test
    void computeKeyHashCode_stringCaseInsensitive() {
        String key = "AbCdeF";
        // The library provides a utility for case‑insensitive hash codes.
        int expected = StringUtilities.hashCodeIgnoreCase(key);
        int actual = mapCaseInsensitive.computeKeyHashCodePublic(key);
        assertEquals(expected, actual, "Case‑insensitive string should use hashCodeIgnoreCase");
    }

    @Test
    void computeKeyHashCode_nullKey() {
        int actual = mapCaseSensitive.computeKeyHashCodePublic(null);
        assertEquals(0, actual, "Null key must produce hash code 0");
    }

    @Test
    void computeKeyHashCode_nonStringObject() {
        Integer key = 42;
        int expected = key.hashCode();
        int actual = mapCaseSensitive.computeKeyHashCodePublic(key);
        assertEquals(expected, actual, "Non‑String key should use its own hashCode");
    }

    @Test
    void computeKeyHashCode_keyIsMapItself() {
        // When the key is the map instance itself, a special constant (37) is returned.
        int actual = mapCaseSensitive.computeKeyHashCodePublic(mapCaseSensitive);
        assertEquals(37, actual, "Key equal to the map itself must return 37");
    }

    @Test
    void computeKeyHashCode_keyEqualsMapButNotSameInstance() {
        // A different map with the same content should behave like a normal object.
        Map<Object, Object> otherMap = new HashMap<>();
        int expected = otherMap.hashCode();
        int actual = mapCaseSensitive.computeKeyHashCodePublic(otherMap);
        assertEquals(expected, actual, "A different map instance should use its own hashCode");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideStandardCases")
    void computeKeyHashCode_standardCases(String description, TestCompactMap map, Object key, int expected) {
        int actual = map.computeKeyHashCodePublic(key);
        assertEquals(expected, actual, description);
    }

    @Test
    void computeKeyHashCode_hashCodeThrowsException() {
        BadHashKey badKey = new BadHashKey();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> mapCaseSensitive.computeKeyHashCodePublic(badKey), "Exception from key.hashCode() must be propagated");
        assertEquals("Bad hash code", thrown.getMessage());
    }

    @Test
    void computeKeyHashCode_isCaseInsensitiveThrowsException() {
        // Map configured to throw NPE when isCaseInsensitive() is called
        TestCompactMap faultyMap = new TestCompactMap(null);
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> faultyMap.computeKeyHashCodePublic("sample"), "Exception from isCaseInsensitive() must be propagated");
        assertEquals("isCaseInsensitive forced NPE", thrown.getMessage());
    }
}
