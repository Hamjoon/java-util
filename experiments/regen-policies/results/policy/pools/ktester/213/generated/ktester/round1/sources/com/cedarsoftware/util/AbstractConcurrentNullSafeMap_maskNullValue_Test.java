package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#maskNullValue(Object)}.
 */
@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMapMaskNullValueTest {

    @Mock
    private ConcurrentMap<Object, Object> mockInternalMap;

    private TestMap mapUnderTest;

    /**
     * Concrete test subclass that makes {@code maskNullValue} accessible.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {
        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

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
    void setup() {
        // Initialise the concrete subclass with the mocked internal map.
        mapUnderTest = new TestMap(mockInternalMap);
    }

    /**
     * Supplies all non‑null test cases.
     *
     * @return a stream of arguments where the first element is the input value
     *         and the second element is the expected return value (the same reference).
     */
    private static Stream<Arguments> nonNullValuesProvider() {
        CustomClass customInstance = new CustomClass();
        return Stream.of(
                Arguments.of("testString", "testString"),
                Arguments.of(Integer.valueOf(123), Integer.valueOf(123)),
                Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE,
                              AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE),
                Arguments.of(Boolean.TRUE, Boolean.TRUE),
                Arguments.of(Double.valueOf(0.0), Double.valueOf(0.0)),
                Arguments.of(customInstance, customInstance),
                Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY,
                              AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY)
        );
    }

    @Test
    void maskNullValue_returnsSentinelWhenValueIsNull() {
        Object result = mapUnderTest.maskNullValue(null);
        assertSame(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, result,
                "maskNullValue should return NullSentinel.NULL_VALUE for a null argument");
    }

    @Test
    void maskNullValue_returnsSameInstanceWhenValueIsNonNull() {
        Object input = "someValue";
        Object result = mapUnderTest.maskNullValue(input);
        assertSame(input, result,
                "maskNullValue should return the original non‑null value unchanged");
    }

    @ParameterizedTest(name = "[{index}] value={0} → expected={1}")
    @MethodSource("nonNullValuesProvider")
    void maskNullValue_returnsSameInstanceForNonNull(Object input, Object expected) {
        Object result = mapUnderTest.maskNullValue(input);
        assertSame(expected, result,
                () -> "maskNullValue should return the original instance for input: " + input);
    }
}