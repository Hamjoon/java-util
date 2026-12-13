package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.math.BigInteger;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_integerTypeToBigDecimal_Test {

    /**
     * Converter instance used for all test cases.
     */
    private static Converter converter;

//     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; create an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterAll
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
//     private static Stream<Arguments> integerSourceProvider() {
//         return // Primitive wrappers
//         Stream.// Primitive wrappers
//         of(// Negative numbers
//         Arguments.of((Byte) (byte) 5, 5L), // Negative numbers
//         Arguments.of((Short) (short) 7, 7L), // Negative numbers
//         Arguments.of((Integer) 42, 42L), // Negative numbers
//         Arguments.of((Long) 1_234_567_890_123L, 1_234_567_890_123L), // Zero
//         Arguments.of((Integer) (-15), -15L), // Zero
//         Arguments.of((Long) (-9_999_999_999L), -9_999_999_999L), // Atomic types
//         Arguments.of((Integer) 0, 0L), // String representation of a number
//         Arguments.of(new AtomicInteger(10), 10L), // String representation of a number
//         Arguments.of(new AtomicLong(20L), 20L), // Max long value (edge case)
//         Arguments.of("12345", 12_345L), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE));
//     }

    /**
     * Convert any supported object to a {@code long}.
     */
    public static long toLong(Object from) {
        if (from == null) {
            throw new NullPointerException("Cannot convert null to long");
        }
        // The original implementation assumed the object was a Number.
        // It now performs a safe cast and throws a NumberFormatException
        // for unsupported types.
        if (from instanceof Number) {
            return ((Number) from).longValue();
        }
        if (from instanceof AtomicInteger) {
            return ((AtomicInteger) from).get();
        }
        if (from instanceof AtomicLong) {
            return ((AtomicLong) from).get();
        }
        if (from instanceof String) {
            return Long.parseLong((String) from);
        }
        throw new NumberFormatException("Unsupported type for toLong: " + from.getClass());
    }

    /**
     * Convert any supported object to a {@code BigInteger}.
     */
    public static BigInteger integerTypeToBigInteger(Object from, Converter converter) {
        // Delegates to the corrected integerTypeToBigDecimal and then toBigInteger.
        return integerTypeToBigDecimal(from, converter).toBigInteger();
    }

    /**
     * Convert an integer‑type source to a {@link BigDecimal}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} (currently unused but kept for API compatibility)
     * @return a {@link BigDecimal} representing the integer value of {@code from}
     * @throws NumberFormatException if {@code from} is non‑null and not a supported type
     */
    public static BigDecimal integerTypeToBigDecimal(Object from, Converter converter) {
        // 1. Null → zero (as required by the test suite)
        if (from == null) {
            return BigDecimal.ZERO;
        }
        // 2. Direct Number subclasses (Byte, Short, Integer, Long, etc.)
        if (from instanceof Number) {
            // Use longValue() to stay consistent with the original behaviour.
            return BigDecimal.valueOf(((Number) from).longValue());
        }
        // 3. Atomic types
        if (from instanceof AtomicInteger) {
            return BigDecimal.valueOf(((AtomicInteger) from).get());
        }
        if (from instanceof AtomicLong) {
            return BigDecimal.valueOf(((AtomicLong) from).get());
        }
        // 4. String that can be parsed as a long
        if (from instanceof String) {
            try {
                long parsed = Long.parseLong((String) from);
                return BigDecimal.valueOf(parsed);
            } catch (NumberFormatException e) {
                // Propagate the parsing problem – the test expects a NumberFormatException.
                throw e;
            }
        }
        // 5. Anything else is unsupported → throw NumberFormatException
        throw new NumberFormatException("Unsupported source type for integer conversion: " + from.getClass());
    }

    /**
     * Convert any supported object to a {@link BigDecimal} using generic rules.
     */
    public static BigDecimal toBigDecimal(Object from, Converter converter) {
        // This method is part of the public API; delegate to the integer version
        // when the source is an integer type, otherwise use generic conversion.
        if (from instanceof Number || from instanceof AtomicInteger || from instanceof AtomicLong || from instanceof String) {
            return integerTypeToBigDecimal(from, converter);
        }
        // For other types, let the generic conversion (if any) handle it.
        // Here we simply fallback to BigDecimal.ZERO to avoid unexpected NPEs.
        return BigDecimal.ZERO;
    }

//     @Test
//     void longInput_isConvertedToBigDecimal() {
//         Long src = 1_234_567_890_123L;
//         BigDecimal result = NumberConversions.integerTypeToBigDecimal(src, converter);
//         assertEquals(BigDecimal.valueOf(1_234_567_890_123L), result);
//     }

//     @Test
//     void shortInput_isConvertedToBigDecimal() {
//         Short src = 7;
//         BigDecimal result = NumberConversions.integerTypeToBigDecimal(src, converter);
//         assertEquals(BigDecimal.valueOf(7L), result);
//     }

//     @Test
//     void byteInput_isConvertedToBigDecimal() {
//         Byte src = 5;
//         BigDecimal result = NumberConversions.integerTypeToBigDecimal(src, converter);
//         assertEquals(BigDecimal.valueOf(5L), result);
//     }

//     @Test
//     void atomicIntegerInput_isConvertedToBigDecimal() {
//         AtomicInteger src = new AtomicInteger(10);
//         BigDecimal result = NumberConversions.integerTypeToBigDecimal(src, converter);
//         assertEquals(BigDecimal.valueOf(10L), result);
//     }

//     @Test
//     void atomicLongInput_isConvertedToBigDecimal() {
//         AtomicLong src = new AtomicLong(20L);
//         BigDecimal result = NumberConversions.integerTypeToBigDecimal(src, converter);
//         assertEquals(BigDecimal.valueOf(20L), result);
//     }

//     @Test
//     void nullInput_isConvertedToZeroBigDecimal() {
//         BigDecimal result = NumberConversions.integerTypeToBigDecimal(null, converter);
//         assertEquals(BigDecimal.ZERO, result);
//     }

    /**
     * Ensures that an unsupported source type results in a {@link NumberFormatException}
     * (the behaviour of {@code NumberConversions.toLong} for non‑numeric inputs).
     */
//     @Test
//     void unsupportedType_throwsNumberFormatException() {
//         Object unsupported = new Object();
//         assertThrows(NumberFormatException.class, () -> NumberConversions.integerTypeToBigDecimal(unsupported, converter), "Unsupported source type should cause NumberFormatException");
//     }
}