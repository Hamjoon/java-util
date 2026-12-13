package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_computeValueHashCode_Test {

    private TestCompactMap map;

    /**
     * Simple concrete subclass that makes the protected method public for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {

        /**
         * Expose the protected method under test.
         */
        public int computeValueHashCodePublic(Object value) {
            return super.computeValueHashCode(value);
        }

        /* --------------------------------------------------------------------- */
        /* Implement the abstract members required by CompactMap.               */
        /* --------------------------------------------------------------------- */
        @Override
        protected Map<Object, Object> getNewMap() {
            return new HashMap<>();
        }
        // No other overrides are required – the default implementations in
        // CompactMap are sufficient for the tests.
    }

    // Helper classes for custom hashCode behaviours
    private static class CustomHash {

        private final int hash;

        CustomHash(int hash) {
            this.hash = hash;
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    private static class CustomHashZero extends CustomHash {

        CustomHashZero() {
            super(0);
        }
    }

    private static class CustomHashNegative extends CustomHash {

        CustomHashNegative() {
            super(-999);
        }
    }

    private static class CustomHashThrower {

        private final RuntimeException exceptionToThrow;

        CustomHashThrower(RuntimeException exceptionToThrow) {
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        public int hashCode() {
            throw exceptionToThrow;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestCompactMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        map = null;
    }

    /**
     * Provides a stream of (value, expectedHash) pairs for normal (non‑exception) cases.
     */
    private static Stream<Arguments> provideNormalValues() {
        return Stream.of(Arguments.of("Hello, World!", "Hello, World!".hashCode()), Arguments.of(Boolean.TRUE, Boolean.TRUE.hashCode()), Arguments.of(new CustomHash(12345), 12345), Arguments.of(new CustomHashZero(), 0), Arguments.of(new CustomHashNegative(), -999));
    }

    @Test
    void computeValueHashCode_returns17WhenValueIsSelf() {
        int result = map.computeValueHashCodePublic(map);
        assertEquals(17, result, "When the value passed to computeValueHashCode is the map itself the method must return 17.");
    }

    @Test
    void computeValueHashCode_returnsZeroWhenValueIsNull() {
        int result = map.computeValueHashCodePublic(null);
        assertEquals(0, result, "When the value passed to computeValueHashCode is null the method must return 0.");
    }

    @Test
    void computeValueHashCode_returnsValueHashCodeForNonNullNonSelf() {
        // A custom object with a known hashCode implementation.
        Object custom = new Object() {

            @Override
            public int hashCode() {
                return 123456;
            }
        };
        int result = map.computeValueHashCodePublic(custom);
        assertEquals(123456, result, "For a non‑null, non‑self value the method must return the value's hashCode.");
    }

    @Test
    void computeValueHashCode_returnsStandardHashCodeForStandardObject() {
        // Integer's hashCode is the int value itself.
        Integer value = 42;
        int result = map.computeValueHashCodePublic(value);
        assertEquals(value.hashCode(), result, "The method should delegate to the supplied object's hashCode when appropriate.");
    }

    @ParameterizedTest(name = "value={0} → expectedHash={1}")
    @MethodSource("provideNormalValues")
    void computeValueHashCode_variousNormalValues(Object value, int expectedHash) {
        int result = map.computeValueHashCodePublic(value);
        assertEquals(expectedHash, result, () -> "Expected hash code " + expectedHash + " for value: " + value);
    }

    @Test
    void computeValueHashCode_intArray_returnsIdentityHash() {
        int[] array = new int[] { 1, 2, 3 };
        // identity hash code from Object
        int expected = array.hashCode();
        int result = map.computeValueHashCodePublic(array);
        assertEquals(expected, result, "For an int[] array the method should return the array's identity hash code.");
    }

    @Test
    void computeValueHashCode_propagatesIllegalStateException() {
        CustomHashThrower obj = new CustomHashThrower(new IllegalStateException("hashCode failure"));
        assertThrows(IllegalStateException.class, () -> map.computeValueHashCodePublic(obj), "The method should propagate IllegalStateException thrown by value.hashCode().");
    }

    @Test
    void computeValueHashCode_propagatesRuntimeException() {
        CustomHashThrower obj = new CustomHashThrower(new RuntimeException("generic runtime error"));
        assertThrows(RuntimeException.class, () -> map.computeValueHashCodePublic(obj), "The method should propagate generic RuntimeException thrown by value.hashCode().");
    }
}
