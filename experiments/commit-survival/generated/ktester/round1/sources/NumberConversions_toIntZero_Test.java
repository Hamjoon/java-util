package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toIntZero_Test {

    /**
     * A mocked {@link Converter}. The real implementation is not required for this test.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies all argument combinations required by the parameterized test.
     *
     * <p>Each {@link Arguments} entry corresponds to one JSON test case.
     * The expected value is implicitly {@code 0} – the method always returns the
     * constant {@link CommonValues#INTEGER_ZERO}.</p>
     *
     * @return a stream of arguments for the test method
     */
    static Stream<Arguments> toIntZeroArguments() {
        // A Converter that throws on any method invocation – used for the
        // “throwingConverter” scenario. The method under test never calls the
        // converter, so no exception should be observed.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        // A “real” Converter instance (uses default options) – also never used.
        // Since {@code ConverterOptions} is abstract we cannot instantiate it directly.
        // For the purpose of this test any non‑null Converter instance is sufficient,
        // so we create a simple mock that does not throw.
        Converter realConverter = Mockito.mock(Converter.class);
        return Stream.of(// 1. Both parameters null
        Arguments.of(null, null), // 2. String that could be parsed as a number
        Arguments.of("123", null), // 3. Integer input
        Arguments.of(Integer.valueOf(456), null), // 4. Double input
        Arguments.of(Double.valueOf(78.9), null), // 5. Boolean input
        Arguments.of(Boolean.TRUE, null), // 6. Arbitrary custom object
        Arguments.of(new Object(), null), // 7. Null source with a non‑null (dummy) converter
        Arguments.of(null, throwingConverter), // 8. Both parameters non‑null (real converter)
        Arguments.of("any value", realConverter), // 9. Long wrapper input
        Arguments.of(Long.valueOf(123L), null), // 10. Short wrapper input
        Arguments.of(Short.valueOf((short) 5), null), // 11. Byte wrapper input
        Arguments.of(Byte.valueOf((byte) 2), null), // 12. Float wrapper input
        Arguments.of(Float.valueOf(3.14f), null), // 13. BigDecimal input
        Arguments.of(new BigDecimal("12345.678"), null), // 14. BigInteger input
        Arguments.of(new BigInteger("9876543210"), null), // 15. AtomicInteger input
        Arguments.of(new AtomicInteger(10), null), // 16. AtomicLong input
        Arguments.of(new AtomicLong(100L), null), // 17. AtomicBoolean input
        Arguments.of(new AtomicBoolean(true), null), // 18. java.util.Date instance
        Arguments.of(new Date(), null), // 19. java.util.Calendar instance
        Arguments.of(Calendar.getInstance(), null), // 20. int array input
        Arguments.of(new int[] { 1, 2, 3 }, null), // 21. Empty collection input
        Arguments.of(Collections.emptyList(), null), // 22. Enum constant input
        Arguments.of(java.time.DayOfWeek.MONDAY, null), // 23. Non‑null converter that throws on any call
        Arguments.of(new Object(), throwingConverter));
    }

    @Test
    void toIntZeroReturnsZeroWhenInputIsNull() {
        // GIVEN
        Object input = null;
        // WHEN
        Integer result = NumberConversions.toIntZero(input, mockConverter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.intValue(), "Result should be zero for null input");
    }

    @Test
    void toIntZeroReturnsZeroWhenInputIsInteger() {
        // GIVEN
        Object input = Integer.valueOf(42);
        // WHEN
        Integer result = NumberConversions.toIntZero(input, mockConverter);
        // THEN
        assertEquals(0, result.intValue(), "Result should be zero regardless of the integer input");
    }

    @Test
    void toIntZeroReturnsZeroWhenInputIsString() {
        // GIVEN
        Object input = "12345";
        // WHEN
        Integer result = NumberConversions.toIntZero(input, mockConverter);
        // THEN
        assertEquals(0, result.intValue(), "Result should be zero regardless of the string input");
    }

    @Test
    void toIntZeroReturnsZeroWhenInputIsCustomObject() {
        // GIVEN
        Object input = new Object();
        // WHEN
        Integer result = NumberConversions.toIntZero(input, mockConverter);
        // THEN
        assertEquals(0, result.intValue(), "Result should be zero for any object input");
    }

    @Test
    void toIntZeroIgnoresConverterImplementation() {
        // GIVEN
        Object input = "ignored";
        // We deliberately do NOT use the mock; we create a simple mock Converter
        // to prove that the method does not depend on the Converter's behaviour.
        Converter realConverter = Mockito.mock(Converter.class);
        // WHEN
        Integer result = NumberConversions.toIntZero(input, realConverter);
        // THEN
        assertEquals(0, result.intValue(), "Result should still be zero when a real Converter is supplied");
    }

    /**
     * Parameterized test that runs the method under test with every input
     * scenario described in the JSON file.
     *
     * @param from      the source object (may be {@code null})
     * @param converter the {@link Converter} instance (may be {@code null})
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("toIntZeroArguments")
    void toIntZeroAlwaysReturnsZero(Object from, Converter converter) {
        // WHEN
        Integer result = NumberConversions.toIntZero(from, converter);
        // THEN
        assertNotNull(result, "Result must never be null");
        assertEquals(0, result.intValue(), () -> "Expected zero regardless of input: from=" + from + ", converter=" + converter);
    }
}
