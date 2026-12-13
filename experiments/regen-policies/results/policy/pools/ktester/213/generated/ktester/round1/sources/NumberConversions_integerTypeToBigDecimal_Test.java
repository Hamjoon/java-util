package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_integerTypeToBigDecimal_Test {

    /**
     * Converter instance used for all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; create an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Provides a stream of arguments for {@link #integerInput_isConvertedToBigDecimal(Object, long)}.
     *
     * The set includes:
     * <ul>
     *   <li>primitive wrapper types (Byte, Short, Integer, Long)</li>
     *   <li>atomic integer types (AtomicInteger, AtomicLong)</li>
     *   <li>boundary values (zero, negative, max long)</li>
     *   <li>a numeric {@link String} – {@code toLong} can parse strings representing numbers</li>
     * </ul>
     */
    private static Stream<Arguments> integerSourceProvider() {
        return Stream.of(// Primitive wrappers
        Arguments.of((Byte) (byte) 5, 5L), Arguments.of((Short) (short) 7, 7L), Arguments.of((Integer) 42, 42L), Arguments.of((Long) 1_234_567_890_123L, 1_234_567_890_123L), // Negative numbers
        Arguments.of((Integer) (-15), -15L), Arguments.of((Long) (-9_999_999_999L), -9_999_999_999L), // Zero
        Arguments.of((Integer) 0, 0L), // Atomic types
        Arguments.of(new AtomicInteger(10), 10L), Arguments.of(new AtomicLong(20L), 20L), // String representation of a number
        Arguments.of("12345", 12_345L), // Max long value (edge case)
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE));
    }

//     @Test
//     void integerInput_isConvertedToBigDecimal() {
//         BigDecimal result = NumberConversions.integerTypeToBigDecimal(source, converter);
//         assertEquals(BigDecimal.valueOf(expected), result, () -> "Conversion of " + source + " should yield BigDecimal " + expected);
//     }

    @Test
    void longInput_isConvertedToBigDecimal() {
        Long src = 1_234_567_890_123L;
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(src, converter);
        assertEquals(BigDecimal.valueOf(1_234_567_890_123L), result);
    }

    @Test
    void shortInput_isConvertedToBigDecimal() {
        Short src = 7;
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(src, converter);
        assertEquals(BigDecimal.valueOf(7L), result);
    }

    @Test
    void byteInput_isConvertedToBigDecimal() {
        Byte src = 5;
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(src, converter);
        assertEquals(BigDecimal.valueOf(5L), result);
    }

    @Test
    void atomicIntegerInput_isConvertedToBigDecimal() {
        AtomicInteger src = new AtomicInteger(10);
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(src, converter);
        assertEquals(BigDecimal.valueOf(10L), result);
    }

    @Test
    void atomicLongInput_isConvertedToBigDecimal() {
        AtomicLong src = new AtomicLong(20L);
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(src, converter);
        assertEquals(BigDecimal.valueOf(20L), result);
    }

    @Test
    void nullInput_isConvertedToZeroBigDecimal() {
        BigDecimal result = NumberConversions.integerTypeToBigDecimal(null, converter);
        assertEquals(BigDecimal.ZERO, result);
    }

    /**
     * Ensures that an unsupported source type results in a {@link NumberFormatException}
     * (the behaviour of {@code NumberConversions.toLong} for non‑numeric inputs).
     */
    @Test
    void unsupportedType_throwsNumberFormatException() {
        Object unsupported = new Object();
        assertThrows(NumberFormatException.class, () -> NumberConversions.integerTypeToBigDecimal(unsupported, converter), "Unsupported source type should cause NumberFormatException");
    }
}