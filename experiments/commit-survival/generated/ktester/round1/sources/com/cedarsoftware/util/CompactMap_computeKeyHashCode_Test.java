package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_computeKeyHashCode_Test {

    /**
     * Helper subclass to control case‑insensitivity flag **
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {

        private final boolean caseInsensitive;

        TestCompactMap(boolean caseInsensitive) {
            this.caseInsensitive = caseInsensitive;
        }

        @Override
        protected boolean isCaseInsensitive() {
            return caseInsensitive;
        }
    }

    /**
     * Provides a stream of arguments for non‑String key tests.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the key object</li>
     *   <li>the expected hash code (computed at runtime when needed)</li>
     *   <li>a description for the assertion message</li>
     * </ul>
     */
    private static Stream<Arguments> nonStringKeyProvider() {
        // Integer key – hashCode() returns the int value
        Integer intKey = Integer.valueOf(12_345);
        // Boolean key – hashCode() is defined as 1231 for true, 1237 for false
        Boolean boolKey = Boolean.TRUE;
        // Custom object with overridden hashCode()
        Object negativeHashKey = new Object() {

            @Override
            public int hashCode() {
                return -99;
            }
        };
        // Different CompactMap instance (not the map under test)
        CompactMap<Object, Object> otherMapKey = new CompactMap<>();
        // StringBuilder (a CharSequence but not a String)
        StringBuilder sbKey = new StringBuilder("Test");
        return Stream.of(Arguments.of(intKey, intKey.hashCode(), "Integer key should return its own hashCode()"), Arguments.of(boolKey, boolKey.hashCode(), "Boolean.TRUE key should return its own hashCode() (1231)"), Arguments.of(negativeHashKey, -99, "Custom object should return the overridden hashCode() value (-99)"), Arguments.of(otherMapKey, otherMapKey.hashCode(), "A different CompactMap instance should return its own hashCode()"), Arguments.of(sbKey, sbKey.hashCode(), "StringBuilder (non‑String) should return its default Object.hashCode()"));
    }

    @Test
    void computeKeyHashCode_stringKey_caseSensitive() {
        CompactMap<Object, Object> map = new CompactMap<>();
        String key = "HelloWorld";
        // default case‑sensitive path
        int expected = key.hashCode();
        int actual = map.computeKeyHashCode(key);
        assertEquals(expected, actual, "When case‑insensitive is false, a String key should use its own hashCode()");
    }

    @Test
    void computeKeyHashCode_stringKey_caseInsensitive() {
        // Create a map that reports case‑insensitivity.
        TestCompactMap map = new TestCompactMap(true);
        String key = "MixedCASE";
        // Mock the static utility that performs case‑insensitive hashing.
        try (MockedStatic<StringUtilities> mocked = mockStatic(StringUtilities.class)) {
            int mockedHash = 1234567;
            mocked.when(() -> StringUtilities.hashCodeIgnoreCase(key)).thenReturn(mockedHash);
            int actual = map.computeKeyHashCode(key);
            assertEquals(mockedHash, actual, "When case‑insensitive is true, the hash should come from StringUtilities");
            // Verify the static method was indeed called.
            mocked.verify(() -> StringUtilities.hashCodeIgnoreCase(key), times(1));
        }
    }

    @Test
    void computeKeyHashCode_nullKey_returnsZero() {
        CompactMap<Object, Object> map = new CompactMap<>();
        int actual = map.computeKeyHashCode(null);
        assertEquals(0, actual, "Null keys must yield hash code 0");
    }

    @Test
    void computeKeyHashCode_keyIsMapItself_returns37() {
        CompactMap<Object, Object> map = new CompactMap<>();
        int actual = map.computeKeyHashCode(map);
        assertEquals(37, actual, "When the key is the map itself, hash code must be 37");
    }

    @Test
    void computeKeyHashCode_nonStringKey_usesKeyHashCode() {
        CompactMap<Object, Object> map = new CompactMap<>();
        // not a String, not null, not the map itself
        Integer key = 42;
        int expected = key.hashCode();
        int actual = map.computeKeyHashCode(key);
        assertEquals(expected, actual, "Non‑String, non‑self keys should return their own hashCode()");
    }

    @Test
    void computeKeyHashCode_emptyString_caseInsensitive() {
        TestCompactMap map = new TestCompactMap(true);
        String key = "";
        try (MockedStatic<StringUtilities> mocked = mockStatic(StringUtilities.class)) {
            mocked.when(() -> StringUtilities.hashCodeIgnoreCase(key)).thenReturn(0);
            int actual = map.computeKeyHashCode(key);
            assertEquals(0, actual, "Empty string with case‑insensitive map should yield 0 from StringUtilities");
        }
    }

    @Test
    void computeKeyHashCode_emptyString_caseSensitive() {
        CompactMap<Object, Object> map = new CompactMap<>();
        String key = "";
        // also 0
        int expected = key.hashCode();
        int actual = map.computeKeyHashCode(key);
        assertEquals(expected, actual, "Empty string with case‑sensitive map should use normal String.hashCode() (0)");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nonStringKeyProvider")
    void computeKeyHashCode_nonStringKey(Object key, int expected, String description) {
        CompactMap<Object, Object> map = new CompactMap<>();
        int actual = map.computeKeyHashCode(key);
        assertEquals(expected, actual, description);
    }
}
