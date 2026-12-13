package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompactMap_computeValueHashCode_Test {

    private TestCompactMap map;

    /**
     * Simple subclass that makes {@code computeValueHashCode} publicly accessible.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {

        // Minimal overrides required for the base class constructor
        @Override
        protected int compactSize() {
            // any value >= 2 is acceptable
            return 3;
        }

        @Override
        protected java.util.Map<Object, Object> getNewMap() {
            return new java.util.HashMap<>();
        }

        /**
         * Exposes the protected method for testing.
         */
        public int exposeComputeValueHashCode(Object value) {
            return computeValueHashCode(value);
        }
    }

    class FixedHash {

        private final int fixed;

        FixedHash(int fixed) {
            this.fixed = fixed;
        }

        @Override
        public int hashCode() {
            return fixed;
        }
    }

    /**
     * Helper class whose {@code hashCode()} returns a fixed value.
     */
    private static class CustomHashObject {

        private final int fixed;

        CustomHashObject(int fixed) {
            this.fixed = fixed;
        }

        @Override
        public int hashCode() {
            return fixed;
        }
    }

    /**
     * An object that is *equal* to a given {@link CompactMap} instance
     * (via overridden {@code equals}) but is not the same reference.
     * Its {@code hashCode()} returns a known constant (9999).
     */
    private static class EqualsMapButNotSame {

        private CompactMap<?, ?> mapRef;

        EqualsMapButNotSame() {
        }

        void setMapRef(CompactMap<?, ?> map) {
            this.mapRef = map;
        }

        @Override
        public boolean equals(Object o) {
            // Equality is based on reference equality to the provided map
            return o == mapRef;
        }

        @Override
        public int hashCode() {
            return 9999;
        }
    }

    /**
     * Object whose {@code hashCode()} throws a {@link RuntimeException}.
     */
    private static class ExceptionThrowingHashObject {

        @Override
        public int hashCode() {
            throw new RuntimeException("Intentional exception from hashCode()");
        }
    }

    /**
     * Object whose {@code hashCode()} throws an {@link Error} (e.g., AssertionError).
     */
    private static class ErrorThrowingHashObject {

        @Override
        public int hashCode() {
            throw new AssertionError("Intentional error from hashCode()");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestCompactMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test
        map = null;
    }

    /**
     * Provides a stream of values for the parameterized test above.
     */
    private static Stream<Arguments> valueProvider() {
        return Stream.of(Arguments.of("Integer.valueOf(42)", Integer.valueOf(42)), Arguments.of("String \"test\"", "test"), Arguments.of("Boolean.TRUE", Boolean.TRUE), Arguments.of("CustomHashObject(12345)", new CustomHashObject(12345)), Arguments.of("CustomHashObject(-1)", new CustomHashObject(-1)), Arguments.of("CustomHashObject(Integer.MIN_VALUE)", new CustomHashObject(Integer.MIN_VALUE)), Arguments.of("CustomHashObject(Integer.MAX_VALUE)", new CustomHashObject(Integer.MAX_VALUE)));
    }

    @Test
    void computeValueHashCode_selfReference_returnsConstant() {
        // The map should recognise its own instance and return the constant 17
        int hash = map.exposeComputeValueHashCode(map);
        assertEquals(17, hash, "When the value is the map itself, computeValueHashCode should return 17");
    }

    @Test
    void computeValueHashCode_null_returnsZero() {
        int hash = map.exposeComputeValueHashCode(null);
        assertEquals(0, hash, "When the value is null, computeValueHashCode should return 0");
    }

    @Test
    void computeValueHashCode_regularObject_returnsObjectHashCode() {
        String value = "testString";
        int expected = value.hashCode();
        int actual = map.exposeComputeValueHashCode(value);
        assertEquals(expected, actual, "For a regular non‑null object, computeValueHashCode should delegate to its hashCode()");
    }

    @Test
    void computeValueHashCode_customObject_hashCodeIsUsed() {
        // An object with a known hashCode implementation
        class FixedHash {

            private final int fixed;

            FixedHash(int fixed) {
                this.fixed = fixed;
            }

            @Override
            public int hashCode() {
                return fixed;
            }
        }
        FixedHash obj = new FixedHash(123456);
        int actual = map.exposeComputeValueHashCode(obj);
        assertEquals(123456, actual, "computeValueHashCode must return the hashCode of the supplied object");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("valueProvider")
    void computeValueHashCode_variousTypes(String description, Object value) {
        // Expected value is simply value.hashCode() (or 0 for null which is already covered)
        int expected = value.hashCode();
        int actual = map.exposeComputeValueHashCode(value);
        assertEquals(expected, actual, () -> "Failed for case: " + description);
    }

    @Test
    void computeValueHashCode_equalsMapButNotSame_treatedAsNormalObject() {
        // Prepare an object that equals the map (via overridden equals) but is a distinct instance
        EqualsMapButNotSame obj = new EqualsMapButNotSame();
        // give it a reference to the map under test
        obj.setMapRef(map);
        int actual = map.exposeComputeValueHashCode(obj);
        assertEquals(9999, actual, "Object that equals the map but is not the same reference should have its own hashCode used");
    }

    @Test
    void computeValueHashCode_exceptionFromHashCode_propagatesRuntimeException() {
        ExceptionThrowingHashObject obj = new ExceptionThrowingHashObject();
        Executable call = () -> map.exposeComputeValueHashCode(obj);
        RuntimeException thrown = assertThrows(RuntimeException.class, call, "RuntimeException from value.hashCode() should propagate unchanged");
        assertEquals("Intentional exception from hashCode()", thrown.getMessage());
    }

    @Test
    void computeValueHashCode_errorFromHashCode_propagatesError() {
        ErrorThrowingHashObject obj = new ErrorThrowingHashObject();
        Executable call = () -> map.exposeComputeValueHashCode(obj);
        AssertionError thrown = assertThrows(AssertionError.class, call, "Error from value.hashCode() should propagate unchanged");
        assertEquals("Intentional error from hashCode()", thrown.getMessage());
    }
}