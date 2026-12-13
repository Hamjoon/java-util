package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_maskNullValue_Test {

    /**
     * Mocked backing map – required only for the constructor of the abstract class.
     */
    @Mock
    private ConcurrentMap<Object, Object> mockInternalMap;

    private TestMap mapUnderTest;

    /**
     * Concrete test subclass that makes {@code maskNullValue} accessible.
     * <p>
     * It uses {@code Object} for both key and value types so that the
     * method can be exercised with values of any type (String, Integer,
     * Boolean, custom objects, etc.) without generic‑type compilation
     * problems.
     * </p>
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        /**
         * Expose the protected method for testing.
         */
        @Override
        public Object maskNullValue(Object value) {
            return super.maskNullValue(value);
        }
    }

    /**
     * Simple user‑defined class used in one of the test cases.
     */
    private static class CustomClass {
        // No state needed – we only care about reference identity.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete subclass with the mocked internal map.
        mapUnderTest = new TestMap(mockInternalMap);
    }

    /**
     * Supplies all non‑null test cases described in the JSON specification.
     *
     * <ul>
     *   <li>String, Integer, Boolean, Double – simple immutable objects.</li>
     *   <li>Sentinel constants – must be returned unchanged because they are non‑null.</li>
     *   <li>CustomClass instance – verifies that user‑defined objects are passed through.</li>
     * </ul>
     *
     * @return a stream of arguments where the first element is the input value
     *         and the second element is the expected return value (the same reference).
     */
    private static Stream<Arguments> nonNullValuesProvider() {
        // Instances that need to be reused for reference equality checks
        CustomClass customInstance = new CustomClass();
        return Stream.of(// String case
        Arguments.of("testString", "testString"), // Integer case
        Arguments.of(Integer.valueOf(123), Integer.valueOf(123)), // Sentinel representing a null value – already non‑null
        Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE), // Boolean case
        Arguments.of(Boolean.TRUE, Boolean.TRUE), // Double case (including zero)
        Arguments.of(Double.valueOf(0.0), Double.valueOf(0.0)), // Custom user‑defined class instance
        Arguments.of(customInstance, customInstance), // The other sentinel (NULL_KEY) – also non‑null
        Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY, AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY));
    }

    @Test
    void maskNullValue_returnsSentinelWhenValueIsNull() {
        // GIVEN a null value
        Object input = null;
        // WHEN the protected method is invoked via the public wrapper
        Object result = mapUnderTest.maskNullValue(input);
        // THEN the result must be the sentinel representing a null value
        assertSame(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, result, "maskNullValue should return NullSentinel.NULL_VALUE for a null argument");
    }

    @Test
    void maskNullValue_returnsSameInstanceWhenValueIsNonNull() {
        // GIVEN a non‑null value
        Object input = "someValue";
        // WHEN the protected method is invoked via the public wrapper
        Object result = mapUnderTest.maskNullValue(input);
        // THEN the original value should be returned unchanged
        assertSame(input, result, "maskNullValue should return the original non‑null value unchanged");
    }

    /* --------------------------------------------------------------
     *  Non‑null handling – parameterised tests covering all supplied cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] value={0} → expected={1}")
    @MethodSource("nonNullValuesProvider")
    void maskNullValue_returnsSameInstanceForNonNull(Object input, Object expected) {
        // WHEN the protected method is invoked via the public wrapper
        Object result = mapUnderTest.maskNullValue(input);
        // THEN the original (non‑null) reference must be returned unchanged
        assertSame(expected, result, () -> "maskNullValue should return the original instance for input: " + input);
    }
}
