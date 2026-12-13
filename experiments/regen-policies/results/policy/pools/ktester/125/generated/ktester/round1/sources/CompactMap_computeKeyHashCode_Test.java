package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_computeKeyHashCode_Test {

    /**
     * Simple concrete subclass exposing the protected method for testing.
     */
    private static class TestMap extends CompactMap<Object, Object> {

        private final boolean caseInsensitive;

        TestMap(boolean caseInsensitive) {
            this.caseInsensitive = caseInsensitive;
        }

        /**
         * Expose the protected method.
         */
        int computeKeyHashCodePublic(Object key) {
            return computeKeyHashCode(key);
        }

        @Override
        protected boolean isCaseInsensitive() {
            return caseInsensitive;
        }

        /**
         * Required to satisfy the base‑class constructor checks.
         */
        @Override
        protected int compactSize() {
            // any value >= 2 is fine
            return 3;
        }

        @Override
        protected java.util.Map<Object, Object> getNewMap() {
            return new java.util.LinkedHashMap<>();
        }
    }

    /**
     * Subclass that throws an exception from {@code isCaseInsensitive()}
     */
    private static class ThrowingCaseMap extends TestMap {

        ThrowingCaseMap() {
            super(true);
        }

        @Override
        protected boolean isCaseInsensitive() {
            throw new IllegalStateException("forced");
        }
    }

    /**
     * Custom object whose {@code hashCode()} returns a constant value.
     */
    private static class DummyInstance {

        @Override
        public int hashCode() {
            return 777;
        }
    }

    /**
     * Custom object whose {@code hashCode()} returns {@code Integer.MIN_VALUE}.
     */
    private static class NegHashInstance {

        @Override
        public int hashCode() {
            return Integer.MIN_VALUE;
        }
    }

    /**
     * Custom object whose {@code hashCode()} throws a {@code RuntimeException}.
     */
    private static class RuntimeExceptionHash {

        @Override
        public int hashCode() {
            throw new RuntimeException("runtime from hashCode");
        }
    }

    /**
     * Custom object whose {@code hashCode()} throws a {@code NullPointerException}.
     */
    private static class NullPointerExceptionHash {

        @Override
        public int hashCode() {
            throw new NullPointerException("NPE from hashCode");
        }
    }

    /* -------------------------------------------------------------
     *  Parameterized normal‑behaviour tests
     * ------------------------------------------------------------- */
    private static Stream<org.junit.jupiter.params.provider.Arguments> normalCases() {
        // case‑sensitive, used for self‑key test
        TestMap mapForSelfKey = new TestMap(false);
        return Stream.of(// String, case‑insensitive
        org.junit.jupiter.params.provider.Arguments.of(true, "AbC", 96354), // String, case‑sensitive
        org.junit.jupiter.params.provider.Arguments.of(false, "AbC", 65570), // Null key
        org.junit.jupiter.params.provider.Arguments.of(false, null, 0), // Self‑referential key (the map instance itself)
        org.junit.jupiter.params.provider.Arguments.of(false, mapForSelfKey, 37), // Integer key
        org.junit.jupiter.params.provider.Arguments.of(false, 42, 42), // Empty string, case‑insensitive
        org.junit.jupiter.params.provider.Arguments.of(true, "", 0), // Mixed‑case string, case‑insensitive
        org.junit.jupiter.params.provider.Arguments.of(true, "TeSt", 3556498), // Custom object with overridden hashCode()
        org.junit.jupiter.params.provider.Arguments.of(false, new DummyInstance(), 777), // Boolean true
        org.junit.jupiter.params.provider.Arguments.of(false, Boolean.TRUE, 1231), // Custom object returning Integer.MIN_VALUE
        org.junit.jupiter.params.provider.Arguments.of(false, new NegHashInstance(), Integer.MIN_VALUE));
    }

    @Test
    void computeKeyHashCode_stringCaseSensitive() {
        // case‑sensitive
        TestMap map = new TestMap(false);
        String key = "HelloWorld";
        // case‑sensitive uses normal hashCode
        int expected = key.hashCode();
        int actual = map.computeKeyHashCodePublic(key);
        assertEquals(expected, actual, "Case‑sensitive string should use its own hashCode()");
    }

    @Test
    void computeKeyHashCode_stringCaseInsensitive() {
        // case‑insensitive
        TestMap map = new TestMap(true);
        String key = "HeLLoWoRLd";
        // The utility method used by CompactMap for case‑insensitive hashing.
        int expected = StringUtilities.hashCodeIgnoreCase(key);
        int actual = map.computeKeyHashCodePublic(key);
        assertEquals(expected, actual, "Case‑insensitive string should use StringUtilities.hashCodeIgnoreCase()");
    }

    @Test
    void computeKeyHashCode_nullKey() {
        TestMap map = new TestMap(false);
        int actual = map.computeKeyHashCodePublic(null);
        assertEquals(0, actual, "Null key must produce hash code 0");
    }

    @Test
    void computeKeyHashCode_nonStringKey() {
        TestMap map = new TestMap(false);
        Integer key = 42;
        int expected = key.hashCode();
        int actual = map.computeKeyHashCodePublic(key);
        assertEquals(expected, actual, "Non‑String key should return its own hashCode()");
    }

    @Test
    void computeKeyHashCode_keyIsMapInstance() {
        TestMap map = new TestMap(false);
        // Passing the map itself as the key – should trigger the special 37 value.
        int actual = map.computeKeyHashCodePublic(map);
        assertEquals(37, actual, "When the key is the map instance itself, hash code must be 37");
    }

    @ParameterizedTest(name = "[{index}] caseInsensitive={0}, key={1}")
    @MethodSource("normalCases")
    void computeKeyHashCode_normalBehaviour(boolean caseInsensitive, Object key, int expected) {
        TestMap map = new TestMap(caseInsensitive);
        // For the self‑key case we must use the same instance that was created above.
        if (key instanceof TestMap) {
            // key already is the map instance we want to test with
            assertSame(key, map, "Self‑key test must use the same map instance");
        }
        int actual = map.computeKeyHashCodePublic(key);
        assertEquals(expected, actual, () -> String.format("Unexpected hash for key=%s (caseInsensitive=%b)", key, caseInsensitive));
    }

    @Test
    void computeKeyHashCode_propagatesExceptionFromIsCaseInsensitive() {
        ThrowingCaseMap map = new ThrowingCaseMap();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> map.computeKeyHashCodePublic("anyString"));
        assertEquals("forced", thrown.getMessage());
    }

    @Test
    void computeKeyHashCode_propagatesExceptionFromStringUtilities() {
        // Mock the static utility method to throw an IllegalArgumentException for the specific input.
        try (MockedStatic<StringUtilities> mocked = mockStatic(StringUtilities.class)) {
            mocked.when(() -> StringUtilities.hashCodeIgnoreCase("triggerError")).thenThrow(new IllegalArgumentException("mocked"));
            // case‑insensitive
            TestMap map = new TestMap(true);
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> map.computeKeyHashCodePublic("triggerError"));
            assertEquals("mocked", thrown.getMessage());
        }
    }

    @Test
    void computeKeyHashCode_propagatesRuntimeExceptionFromKeyHashCode() {
        TestMap map = new TestMap(false);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> map.computeKeyHashCodePublic(new RuntimeExceptionHash()));
        assertEquals("runtime from hashCode", thrown.getMessage());
    }

    @Test
    void computeKeyHashCode_propagatesNullPointerExceptionFromKeyHashCode() {
        TestMap map = new TestMap(false);
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> map.computeKeyHashCodePublic(new NullPointerExceptionHash()));
        assertEquals("NPE from hashCode", thrown.getMessage());
    }
}
