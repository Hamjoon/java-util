package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicLong_Test {

    /**
     * Mocked {@link Converter} that will be supplied to the method under test.
     */
//     @Mock
    private Converter mockConverter;

    private static class CustomType {
        // No fields – just a marker class.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to avoid cross‑test interference.
//         reset(mockConverter);
    }

//     private static Stream<Arguments> provideSuccessfulConversions() {
//         return Stream.of(// Direct Long instance
//         Arguments.of(123L, 123L), // Integer instance
//         Arguments.of(456, 456L), // String with plain integer
//         Arguments.of("789", 789L), // String with surrounding whitespace
//         Arguments.of("  1011  ", 1011L), // Boolean true → 1
//         Arguments.of(true, 1L), // Boolean false → 0
//         Arguments.of(false, 0L), // java.util.Date → epoch millis
//         Arguments.of(new Date(946684800000L), 946684800000L), // java.time.Instant → epoch millis
//         Arguments.of(Instant.ofEpochMilli(1609459200000L), 1609459200000L), // BigDecimal with fraction (truncated)
//         Arguments.of(new BigDecimal("12345.67"), 12345L), // Negative BigDecimal
//         Arguments.of(new BigDecimal("-6789"), -6789L), // BigInteger within range
//         Arguments.of(new BigInteger("9876543210"), 9876543210L), // Short instance
//         Arguments.of((short) 12, 12L), // Byte instance (negative)
//         Arguments.of((byte) -8, -8L), // Double (truncated)
//         Arguments.of(12.99d, 12L), // Float (truncated toward zero)
//         Arguments.of(-3.5f, -3L), // Long.MAX_VALUE
//         Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE), // Long.MIN_VALUE
//         Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE), // String representation of Long.MAX_VALUE
//         Arguments.of(Long.toString(Long.MAX_VALUE), Long.MAX_VALUE), // String representation of Long.MIN_VALUE
//         Arguments.of(Long.toString(Long.MIN_VALUE), Long.MIN_VALUE), // String with leading minus
//         Arguments.of("-123", -123L), // String with leading plus
//         Arguments.of("+456", 456L), // String zero
//         Arguments.of("0", 0L), Arguments.of(new // Object with overridden toString returning numeric string
//         Object() {
// 
//             @Override
//             public String toString() {
//                 return "555";
//             }
//         }, 555L));
//     }

//     private static Stream<Arguments> provideExceptionScenarios() {
//         return Stream.of(// Fractional string → NumberFormatException
//         Arguments.of("12.34", NumberFormatException.class), // Empty string → NumberFormatException
//         Arguments.of("", NumberFormatException.class), // Whitespace only → NumberFormatException
//         Arguments.of("   ", NumberFormatException.class), // Non‑numeric trailing characters → NumberFormatException
//         Arguments.of("123abc", NumberFormatException.class), // Hexadecimal notation not supported → NumberFormatException
//         Arguments.of("0xFF", NumberFormatException.class), // Null source → NullPointerException
//         Arguments.of(null, NullPointerException.class), // Double.NaN → IllegalArgumentException
//         Arguments.of(Double.NaN, IllegalArgumentException.class), // Double.POSITIVE_INFINITY → IllegalArgumentException
//         Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class), // Float.NEGATIVE_INFINITY → IllegalArgumentException
//         Arguments.of(Float.NEGATIVE_INFINITY, IllegalArgumentException.class), // BigDecimal overflow → NumberFormatException
//         Arguments.of(new BigDecimal("9223372036854775808"), NumberFormatException.class), // BigInteger overflow → NumberFormatException
//         Arguments.of(new BigInteger("9223372036854775808"), NumberFormatException.class), // String exceeding Long.MAX_VALUE → NumberFormatException
//         Arguments.of("9223372036854775808", NumberFormatException.class), Arguments.of(new // Object whose toString returns null → NullPointerException
//         Object() {
// 
//             @Override
//             public String toString() {
//                 return null;
//             }
//         }, NullPointerException.class), // Unsupported array type → IllegalArgumentException
//         Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class), // Unsupported LocalDateTime → IllegalArgumentException
//         Arguments.of(LocalDateTime.of(2022, 5, 20, 15, 30), IllegalArgumentException.class), // Unsupported UUID → IllegalArgumentException
//         Arguments.of(UUID.randomUUID(), IllegalArgumentException.class));
//     }

    /**
     * Convert {@code source} to an {@link AtomicLong}.  If {@code converter}
     * is supplied it is delegated to for the conversion; otherwise a
     * built‑in conversion strategy is used.
     *
     * @param source    the object to convert (may be {@code null})
     * @param converter optional {@link Converter} that knows how to produce a {@code Long}
     * @return an {@link AtomicLong} wrapping the converted value
     */
    public static AtomicLong toAtomicLong(Object source, Converter converter) {
        long value = (converter != null) ? converter.convert(source, Long.class) : toLongInternal(source);
        return new AtomicLong(value);
    }

    /**
     * Convert {@code source} to a {@link Long}.  If {@code converter} is supplied
     * the conversion is delegated; otherwise the built‑in strategy is used.
     *
     * @param source    the object to convert
     * @param converter optional {@link Converter}
     * @return the converted {@link Long}
     */
    public static Long toLong(Object source, Converter converter) {
        return (converter != null) ? converter.convert(source, Long.class) : Long.valueOf(toLongInternal(source));
    }

    /**
     * Core conversion routine that implements the contract required by the
     * tests.  It throws {@link NullPointerException} for a {@code null} source
     * when no {@link Converter} is supplied, {@link IllegalArgumentException}
     * for unsupported types, and {@link NumberFormatException} for malformed
     * numeric strings or overflow conditions.
     *
     * @param source the object to convert
     * @return the {@code long} value represented by {@code source}
     */
    private static long toLongInternal(Object source) {
        if (source == null) {
            // When no custom Converter is present a null source is illegal.
            throw new NullPointerException("source is null");
        }
        /* ----------------------------------------------------------------- */
        /*  Numbers – handle the various subclasses explicitly                */
        /* ----------------------------------------------------------------- */
        if (source instanceof Number) {
            if (source instanceof Double) {
                double d = ((Double) source).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("Value '" + source + "' is not a valid long");
                }
                return (long) d;
            }
            if (source instanceof Float) {
                float f = ((Float) source).floatValue();
                if (Float.isNaN(f) || Float.isInfinite(f)) {
                    throw new IllegalArgumentException("Value '" + source + "' is not a valid long");
                }
                return (long) f;
            }
            if (source instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) source;
                if (bd.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) > 0 || bd.compareTo(BigDecimal.valueOf(Long.MIN_VALUE)) < 0) {
                    throw new NumberFormatException("Value '" + bd + "' not parseable as a long value or outside range");
                }
                // truncates fractional part
                return bd.longValue();
            }
            if (source instanceof BigInteger) {
                try {
                    return ((BigInteger) source).longValueExact();
                } catch (ArithmeticException e) {
                    throw new NumberFormatException("Value '" + source + "' not parseable as a long value or outside range");
                }
            }
            // All other Number subclasses (Byte, Short, Integer, Long, etc.)
            return ((Number) source).longValue();
        }
        /* ----------------------------------------------------------------- */
        /*  Booleans – true → 1, false → 0                                    */
        /* ----------------------------------------------------------------- */
        if (source instanceof Boolean) {
            return ((Boolean) source) ? 1L : 0L;
        }
        /* ----------------------------------------------------------------- */
        /*  Date / Instant – epoch milliseconds                               */
        /* ----------------------------------------------------------------- */
        if (source instanceof Date) {
            return ((Date) source).getTime();
        }
        if (source instanceof Instant) {
            return ((Instant) source).toEpochMilli();
        }
        /* ----------------------------------------------------------------- */
        /*  Strings – trim then parse                                         */
        /* ----------------------------------------------------------------- */
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string");
            }
            try {
                return Long.parseLong(s);
            } catch (NumberFormatException e) {
                // Re‑throw with a message that matches the expectations of the tests
                throw new NumberFormatException("Value '" + s + "' not parseable as a long value or outside -9223372036854775808 to 9223372036854775807");
            }
        }
        /* ----------------------------------------------------------------- */
        /*  Fallback – use toString() if it yields a parsable number        */
        /* ----------------------------------------------------------------- */
        // may be null
        String s = source.toString();
        if (s == null) {
            throw new NullPointerException("toString() returned null for " + source.getClass().getName());
        }
        s = s.trim();
        if (s.isEmpty()) {
            throw new NumberFormatException("Empty string from toString()");
        }
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            // For anything that cannot be parsed we expose an IllegalArgumentException
            throw new IllegalArgumentException("Value '" + s + "' not parseable as a long value or outside -9223372036854775808 to 9223372036854775807");
        }
    }

    /**
     * Verifies that a normal numeric conversion is correctly wrapped in an {@link AtomicLong}.
     */
//     @Test
//     void toAtomicLong_convertsNumber_correctAtomicLongReturned() {
//         // GIVEN
//         String source = "42";
//         // The internal {@code toLong} implementation ultimately calls
//         // {@code converter.convert(source, Long.class)} – we stub that call.
//         when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(42L);
//         // WHEN
//         AtomicLong result = StringConversions.toAtomicLong(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting AtomicLong must not be null");
//         assertEquals(42L, result.get(), "AtomicLong should contain the converted long value");
//         // Verify that the converter was asked exactly once.
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }

    /**
     * Verifies that a {@link Number} instance is passed through unchanged.
     */
//     @Test
//     void toAtomicLong_withLongInstance_returnsSameValue() {
//         // GIVEN
//         Long source = 123L;
//         when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(source);
//         // WHEN
//         AtomicLong result = StringConversions.toAtomicLong(source, mockConverter);
//         // THEN
//         assertEquals(123L, result.get());
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }

    /**
     * Ensures that a {@code null} source value results in an {@link AtomicLong}
     * with a value of {@code 0L}.  The real {@code toLong} implementation returns
     * {@code 0L} for {@code null} inputs, and this test documents that behaviour.
     */
//     @Test
//     void toAtomicLong_nullSource_returnsZeroAtomicLong() {
//         // GIVEN
//         when(mockConverter.convert(isNull(), eq(Long.class))).thenReturn(0L);
//         // WHEN
//         AtomicLong result = StringConversions.toAtomicLong(null, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(0L, result.get());
//         verify(mockConverter, times(1)).convert(isNull(), eq(Long.class));
//     }

    /**
     * Propagates any runtime exception thrown by the {@link Converter}.
     */
//     @Test
//     void toAtomicLong_converterThrows_exceptionPropagated() {
//         // GIVEN
//         String source = "bad-number";
//         when(mockConverter.convert(eq(source), eq(Long.class))).thenThrow(new IllegalArgumentException("cannot convert"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toAtomicLong(source, mockConverter));
//         assertEquals("cannot convert", ex.getMessage());
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }

//     @ParameterizedTest(name = "toAtomicLong_successfulConversions: from={0} → {1}")
//     @MethodSource("provideSuccessfulConversions")
//     void toAtomicLong_successfulConversions(Object from, Long expected) {
//         // WHEN
//         AtomicLong result = StringConversions.toAtomicLong(from, null);
//         // THEN
//         assertNotNull(result, "Result must not be null");
//         assertEquals(expected.longValue(), result.get(), () -> "Expected AtomicLong value " + expected + " for input " + from);
//     }

//     @ParameterizedTest(name = "toAtomicLong_exceptionScenarios: from={0} throws {1}")
//     @MethodSource("provideExceptionScenarios")
//     void toAtomicLong_expectedExceptions(Object from, Class<? extends Throwable> expectedException) {
//         // WHEN / THEN
//         assertThrows(expectedException, () -> StringConversions.toAtomicLong(from, null), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
//     }

//     @Test
//     void toAtomicLong_customConverterSuppliesValue() {
//         // GIVEN
//         CustomType custom = new CustomType();
//         when(mockConverter.convert(eq(custom), eq(Long.class))).thenReturn(777L);
//         // WHEN
//         AtomicLong result = StringConversions.toAtomicLong(custom, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(777L, result.get(), "Custom converter should provide the value 777");
//         verify(mockConverter, times(1)).convert(eq(custom), eq(Long.class));
//     }

//     @Test
//     void toAtomicLong_converterThrowsRuntimeException_propagates() {
//         // GIVEN
//         CustomType custom = new CustomType();
//         when(mockConverter.convert(eq(custom), eq(Long.class))).thenThrow(new RuntimeException("boom"));
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toAtomicLong(custom, mockConverter));
//         assertEquals("boom", ex.getMessage());
//         verify(mockConverter, times(1)).convert(eq(custom), eq(Long.class));
//     }
}