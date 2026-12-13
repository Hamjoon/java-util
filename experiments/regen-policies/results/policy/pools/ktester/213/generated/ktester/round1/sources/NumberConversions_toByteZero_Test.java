package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toByteZero_Test {

    /**
     * A mock {@link Converter} – the method does not use it, but we need a non‑null instance.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A mock that throws on any interaction – used to ensure the method truly ignores the converter.
     */
    private Converter exceptionThrowingConverter;

    @BeforeEach
    void setUp() {
        // Create a mock that throws RuntimeException for any method call.
        exceptionThrowingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
    }

    /**
     * Provides all combinations described in the JSON test cases.
     *
     * @return a stream of arguments: the source object, the converter to use, and a description.
     */
    private static Stream<Arguments> toByteZeroArguments() {
        return Stream.of(// Both arguments null
        Arguments.of(null, null, "Both arguments are null; method should still return the constant Byte zero."), // Non‑null source, null converter
        Arguments.of(123, null, "Non‑null source object with a null converter; method ignores inputs and returns Byte zero."), // Null source, valid mock converter
        Arguments.of(null, "mock", "Null source object but a valid Converter instance; method still returns Byte zero."), // Both non‑null, different types
        Arguments.of("anyString", "mock", "Both parameters are non‑null (different types); method should consistently return Byte zero."), // Generic Object source, exception‑throwing converter
        Arguments.of(new Object(), "exception", "Pass a generic Object as source and a Converter whose methods would throw if invoked; method should ignore both arguments and still return Byte zero without throwing."), // int array source, null converter
        Arguments.of(new int[] { 1, 2, 3 }, null, "Array source with null converter; verifies that array types do not affect the constant return value."), // Empty collection source, mock converter
        Arguments.of(Collections.emptyList(), "mock", "Empty collection as source and a normal mock Converter; confirms consistent Byte zero output."), // AtomicInteger source, mock converter
        Arguments.of(new AtomicInteger(5), "mock", "AtomicInteger source with a mock Converter; ensures atomic types are ignored."), // Byte wrapper (non‑zero) source, mock converter
        Arguments.of(Byte.valueOf((byte) 7), "mock", "Byte wrapper instance (non‑zero) as source; method should still return the constant zero Byte."), // BigDecimal source, mock converter
        Arguments.of(new BigDecimal("123.45"), "mock", "BigDecimal source value; validates that numeric objects of any type do not influence the result."), // BigInteger source, mock converter
        Arguments.of(new BigInteger("9876543210"), "mock", "BigInteger source value; confirms consistent constant return."), // Date source, mock converter
        Arguments.of(new Date(), "mock", "Date instance as source; method should ignore date objects and still return Byte zero."), // Calendar source, mock converter
        Arguments.of(Calendar.getInstance(), "mock", "Calendar instance as source; checks that temporal objects do not affect the constant return."));
    }

    @Test
    void toByteZero_returnsZeroByte_whenSourceIsNull() {
        Byte result = NumberConversions.toByteZero(null, mockConverter);
        assertEquals(Byte.valueOf((byte) 0), result, "Expected BYTE_ZERO for null source");
    }

    @Test
    void toByteZero_returnsZeroByte_whenSourceIsString() {
        Byte result = NumberConversions.toByteZero("any string", mockConverter);
        assertEquals(Byte.valueOf((byte) 0), result, "Expected BYTE_ZERO for a String source");
    }

    @Test
    void toByteZero_returnsZeroByte_whenSourceIsNumber() {
        Byte result = NumberConversions.toByteZero(12345, mockConverter);
        assertEquals(Byte.valueOf((byte) 0), result, "Expected BYTE_ZERO for a numeric source");
    }

    @Test
    void toByteZero_returnsZeroByte_whenConverterIsNull() {
        // Although the method signature expects a Converter, it does not use it.
        // Passing null should still yield BYTE_ZERO.
        Byte result = NumberConversions.toByteZero("test", null);
        assertEquals(Byte.valueOf((byte) 0), result, "Expected BYTE_ZERO when converter is null");
    }

    /**
     * Parameterized test that iterates over all defined cases.
     *
     * @param from        the source object passed to {@code toByteZero}
     * @param converterId a marker indicating which converter to use:
     *                    {@code null} → null,
     *                    {@code "mock"} → the injected {@link #mockConverter},
     *                    {@code "exception"} → the exception‑throwing mock.
     * @param description textual description of the test case (used only for readability).
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("toByteZeroArguments")
    void toByteZero_returnsConstantByteZero(Object from, String converterId, String description) {
        Converter converterToUse;
        if ("mock".equals(converterId)) {
            converterToUse = mockConverter;
        } else if ("exception".equals(converterId)) {
            converterToUse = exceptionThrowingConverter;
        } else {
            // Covers both null and any future explicit null marker.
            converterToUse = null;
        }
        // Act
        Byte result = NumberConversions.toByteZero(from, converterToUse);
        // Assert – the method must always return the shared constant instance.
        assertEquals(Byte.valueOf((byte) 0), result, () -> "Expected BYTE_ZERO for case: " + description);
        // Additionally verify that the returned instance is exactly the constant (if accessible).
        // Since CommonValues.BYTE_ZERO is package‑private, we rely on value equality.
    }
}
