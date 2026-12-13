package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.stream.Stream;
import java.util.concurrent.atomic.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert2AtomicInteger_Test {

    /**
     * Original static instance – restored after all tests.
     */
    private static Converter ORIGINAL_INSTANCE;

    /**
     * Mocked instance used during the tests.
     */
    private Converter mockInstance;

    @BeforeAll
    static void captureOriginalInstance() {
        Field f = Converter.class.getDeclaredField("instance");
        f.setAccessible(true);
//         ORIGINAL_INSTANCE = (com.cedarsoftware.util.convert.Converter) f.get(null);
    }

    @BeforeEach
    void setUpMock() throws Exception {
        // create mock and install it into the static field
//         mockInstance = mock(com.cedarsoftware.util.convert.Converter.class);
        Field f = Converter.class.getDeclaredField("instance");
        f.setAccessible(true);
        f.set(null, mockInstance);
        // generic behaviour for the mock – covers all supported conversions used in the tests
        when(mockInstance.convert(any(), eq(AtomicInteger.class))).thenAnswer(invocation -> {
            Object from = invocation.getArgument(0);
            if (from == null) {
                return new AtomicInteger(0);
            }
            // Primitive wrappers & simple types
            if (from instanceof Integer) {
                return new AtomicInteger((Integer) from);
            }
            if (from instanceof Long) {
                return new AtomicInteger(((Long) from).intValue());
            }
            if (from instanceof Double) {
                return new AtomicInteger(((Double) from).intValue());
            }
            if (from instanceof Boolean) {
                return new AtomicInteger(((Boolean) from) ? 1 : 0);
            }
            if (from instanceof String) {
                String s = ((String) from).trim();
                if (s.equalsIgnoreCase("true")) {
                    return new AtomicInteger(1);
                }
                if (s.equalsIgnoreCase("false")) {
                    return new AtomicInteger(0);
                }
                return new AtomicInteger(Integer.parseInt(s));
            }
            // Atomic types
            if (from instanceof AtomicInteger) {
                return new AtomicInteger(((AtomicInteger) from).get());
            }
            if (from instanceof AtomicLong) {
                return new AtomicInteger(((AtomicLong) from).intValue());
            }
            if (from instanceof AtomicBoolean) {
                return new AtomicInteger(((AtomicBoolean) from).get() ? 1 : 0);
            }
            // Character handling
            if (from instanceof Character) {
                char c = (Character) from;
                if (Character.isDigit(c)) {
                    return new AtomicInteger(Character.getNumericValue(c));
                }
                throw new NumberFormatException("Non‑numeric character");
            }
            // BigInteger – truncates to lower 32 bits
            if (from instanceof BigInteger) {
                return new AtomicInteger(((BigInteger) from).intValue());
            }
            // Anything else is considered unsupported for the purpose of these tests
            throw new RuntimeException("Conversion not supported for type: " + from.getClass());
        });
    }

    /**
     * Ensure that the mock does not leak into other tests.
     */
    @AfterEach
    void clearMock() throws Exception {
        // Reset the static field to the original instance after each test method,
        // just in case a test forgets to restore it.
        Field f = Converter.class.getDeclaredField("instance");
        f.setAccessible(true);
        f.set(null, ORIGINAL_INSTANCE);
    }

    @AfterAll
    static void restoreOriginalInstance() throws Exception {
        Field f = Converter.class.getDeclaredField("instance");
        f.setAccessible(true);
        f.set(null, ORIGINAL_INSTANCE);
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Simple numeric types
        Arguments.of(42, 42, null), Arguments.of("123", 123, null), Arguments.of(7.0, 7, null), Arguments.of(true, 1, null), Arguments.of(false, 0, null), // Boundary numeric values
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, null), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, null), // overflow -> intValue() == -1
        Arguments.of(Long.MAX_VALUE, -1, null), // overflow -> intValue() == 0
        Arguments.of(Long.MIN_VALUE, 0, null), Arguments.of(new BigInteger("123456789012345678901234567890"), 0, null), Arguments.of(new BigInteger("-123456789012345678901234567890"), 0, null), // String edge cases
        Arguments.of("   42   ", 42, null), Arguments.of("+007", 7, null), Arguments.of("true", 1, null), Arguments.of("FALSE", 0, null), // Atomic types
        Arguments.of(new AtomicInteger(55), 55, null), Arguments.of(new AtomicLong(12345L), 12345, null), Arguments.of(new AtomicBoolean(true), 1, null), Arguments.of(new AtomicBoolean(false), 0, null), // Character conversions
        Arguments.of('5', 5, null));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(// Unconvertible object
        Arguments.of(new Object(), RuntimeException.class), // String parsing failures
        Arguments.of("", NumberFormatException.class), Arguments.of("   ", NumberFormatException.class), Arguments.of("12.34", NumberFormatException.class), Arguments.of("abc123", NumberFormatException.class), // Character non‑numeric
        Arguments.of('A', NumberFormatException.class), // Unsupported types
        Arguments.of(new Date(), RuntimeException.class), Arguments.of(LocalDate.of(2023, 1, 1), RuntimeException.class), Arguments.of(ZonedDateTime.parse("2023-01-01T12:00:00+01:00[Europe/Paris]"), RuntimeException.class), // String overflow cases
        Arguments.of("2147483648", NumberFormatException.class), Arguments.of("-2147483649", NumberFormatException.class));
    }

    /**
     * When a {@code null} value is supplied, the method must return an {@link AtomicInteger}
     * whose value is the logical zero (0).
     */
    @Test
    void convertNullReturnsZeroAtomicInteger() {
        AtomicInteger result = Converter.convert2AtomicInteger(null);
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.get(), "AtomicInteger value should be 0 for null input");
    }

    /**
     * Verify that an {@link Integer} is correctly converted to an {@link AtomicInteger}
     * preserving the numeric value.
     */
    @Test
    void convertIntegerReturnsAtomicIntegerWithSameValue() {
        int source = 42;
        AtomicInteger result = Converter.convert2AtomicInteger(source);
        assertNotNull(result, "Result should never be null");
        assertEquals(source, result.get(), "AtomicInteger should contain the same int value");
    }

    /**
     * Verify that a {@link String} representing a numeric value is converted to an
     * {@link AtomicInteger} with the parsed integer.
     * This conversion is part of the library's supported conversions.
     */
    @Test
    void convertStringReturnsAtomicIntegerWithParsedValue() {
        String source = "7";
        AtomicInteger result = Converter.convert2AtomicInteger(source);
        assertNotNull(result, "Result should never be null");
        assertEquals(7, result.get(), "AtomicInteger should contain the parsed integer value");
    }

    /**
     * Verify that a {@link Long} value is converted correctly.
     */
    @Test
    void convertLongReturnsAtomicIntegerWithCastedValue() {
        long source = 123L;
        AtomicInteger result = Converter.convert2AtomicInteger(source);
        assertNotNull(result, "Result should never be null");
        assertEquals((int) source, result.get(), "AtomicInteger should contain the int‑casted long value");
    }

    @ParameterizedTest(name = "[{index}] convert {0} → {1}")
    @MethodSource("validConversionProvider")
    void testValidConversions(Object input, int expected, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> Converter.convert2AtomicInteger(input));
        } else {
            AtomicInteger result = Converter.convert2AtomicInteger(input);
            assertNotNull(result, "Result must not be null");
            assertEquals(expected, result.get(), () -> "AtomicInteger should contain expected value for input: " + input);
        }
    }

    @ParameterizedTest(name = "[{index}] convert {0} throws {1}")
    @MethodSource("invalidConversionProvider")
    void testInvalidConversions(Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert2AtomicInteger(input), () -> "Expected exception for input: " + input);
    }
}