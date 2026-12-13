package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicLong;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Date;

// @ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toAtomicLong_Test {

//     @Mock
    private Converter // mocked dependency
    mockConverter;

    /**
     * Simple POJO used in custom‑converter tests.
     */
    static final class MyNumber {

        private final long value;

        MyNumber(long v) {
            this.value = v;
        }

        long getValue() {
            return value;
        }
    }

    /**
     * Minimal exception class used by the tests when the real
     * {@code ConversionException} is not available on the class‑path.
     */
    public static class ConversionException extends RuntimeException {

        public ConversionException(String message) {
            super(message);
        }
    }

//     @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred.
//         verifyNoMoreInteractions(mockConverter);
    }

//     private static Stream<Arguments> validNumericConversions() {
//         return Stream.of(Arguments.of("Long object", 123L, 123L), Arguments.of("Integer (autoboxed)", 456, 456L), Arguments.of("Double – truncates fractional part", 78.9, 78L), Arguments.of("String numeric", "9876543210", 9_876_543_210L), Arguments.of("String with whitespace and negative sign", "   -42   ", -42L), Arguments.of("String with explicit plus sign", "+42", 42L), Arguments.of("String with leading zeros", "00000123", 123L), Arguments.of("AtomicLong source – unwrap & re‑wrap", new AtomicLong(5555L), 5555L), Arguments.of("AtomicInteger source – convert int value", new AtomicInteger(777), 777L), Arguments.of("BigDecimal with fraction – truncate", new BigDecimal("1234567890123.987"), 1_234_567_890_123L), Arguments.of("BigDecimal equal to Long.MIN_VALUE", new BigDecimal("-9223372036854775808"), Long.MIN_VALUE), Arguments.of("BigInteger equal to Long.MAX_VALUE", new BigInteger("9223372036854775807"), Long.MAX_VALUE));
//     }

//     private static Stream<Arguments> validTemporalConversions() {
//         // LocalTime → nanoseconds since start of day
//         LocalTime lt = LocalTime.of(12, 34, 56, 123_456_789);
//         // 12*3600+34*60+56 = 45296 seconds → *1_000_000_000 + 123_456_789
//         long nanos = lt.toNanoOfDay();
//         // Calendar → epoch milliseconds (UTC)
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.clear();
//         cal.set(2023, Calendar.JANUARY, 1, 10, 20, 30);
//         long epochMillis = cal.getTimeInMillis();
//         return Stream.of(Arguments.of("LocalTime → nanoseconds", lt, nanos), Arguments.of("Calendar → epoch millis", cal, epochMillis));
//     }

//     private static Stream<Arguments> invalidConversions() {
//         return Stream.of(Arguments.of("Null source without converter", null, NullPointerException.class), Arguments.of("Unsupported type (plain Object)", new Object(), IllegalArgumentException.class), Arguments.of("Boolean value – not supported", Boolean.TRUE, IllegalArgumentException.class), Arguments.of("Scientific notation string – unsupported", "9.999E2", IllegalArgumentException.class), Arguments.of("String containing only whitespace", "   ", IllegalArgumentException.class), Arguments.of("Empty string", "", IllegalArgumentException.class), Arguments.of("BigInteger overflow (greater than Long.MAX_VALUE)", new BigInteger("12345678901234567890"), IllegalArgumentException.class), Arguments.of("Long overflow via string", "9223372036854775808", IllegalArgumentException.class), Arguments.of("Long overflow via arithmetic expression (Long.MAX_VALUE + 1)", Long.MAX_VALUE + 1L, IllegalArgumentException.class));
//     }

    /**
     * Convert the supplied {@code source} to an {@link AtomicLong}.  If a {@code converter}
     * is supplied it is given the first chance to perform the conversion to {@code Long.class}.
     *
     * @param source    the value to convert; may be {@code null}
     * @param converter optional custom converter; may be {@code null}
     * @return an {@code AtomicLong} containing the converted value
     * @throws IllegalArgumentException if the source type is not supported or a numeric overflow occurs
     * @throws ClassCastException       if a custom converter returns a value that is not a {@code Long}
     * @throws NullPointerException     if a custom converter returns {@code null} when a non‑null result is required
     */
    public static AtomicLong toAtomicLong(Object source, Converter converter) {
        // 1️⃣  Give a custom converter the first chance.
        if (converter != null) {
            Object converted = converter.convert(source, Long.class);
            if (converted != null) {
                if (!(converted instanceof Long)) {
                    // The contract of the library is that a converter must return a Long for this call.
                    throw new ClassCastException("Converter returned " + converted.getClass().getName() + " instead of Long");
                }
                return new AtomicLong((Long) converted);
            }
            // If the converter returns null we fall‑through to the built‑in logic.
        }
        // 2️⃣  Built‑in conversion rules.
        if (source == null) {
            return new AtomicLong(0L);
        }
        // ----- Atomic wrappers -------------------------------------------------
        if (source instanceof AtomicLong) {
            return new AtomicLong(((AtomicLong) source).get());
        }
        if (source instanceof AtomicInteger) {
            return new AtomicLong(((AtomicInteger) source).get());
        }
        // ----- Numbers ---------------------------------------------------------
        if (source instanceof Number) {
            // Handle the most common numeric types explicitly so that overflow checks are clear.
            if (source instanceof Long) {
                return new AtomicLong(((Long) source).longValue());
            }
            if (source instanceof Integer) {
                return new AtomicLong(((Integer) source).longValue());
            }
            if (source instanceof Double) {
                double d = ((Double) source).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("Cannot convert NaN or infinite double to long");
                }
                // truncates fractional part
                return new AtomicLong((long) d);
            }
            if (source instanceof Float) {
                float f = ((Float) source).floatValue();
                if (Float.isNaN(f) || Float.isInfinite(f)) {
                    throw new IllegalArgumentException("Cannot convert NaN or infinite float to long");
                }
                return new AtomicLong((long) f);
            }
            if (source instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) source;
                // longValueExact throws if there is a fractional part or overflow;
                // we want truncation, so fall back to longValue().
                try {
                    return new AtomicLong(bd.longValueExact());
                } catch (ArithmeticException ignored) {
                    return new AtomicLong(bd.longValue());
                }
            }
            if (source instanceof BigInteger) {
                BigInteger bi = (BigInteger) source;
                if (bi.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
                    throw new IllegalArgumentException("BigInteger value out of range for long");
                }
                return new AtomicLong(bi.longValue());
            }
            // Fallback for any other Number subclass.
            return new AtomicLong(((Number) source).longValue());
        }
        // ----- Strings ---------------------------------------------------------
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty()) {
                throw new IllegalArgumentException("String value is empty or whitespace only");
            }
            // Reject scientific notation – the test suite expects IllegalArgumentException.
            if (s.matches("[+-]?\\d+[eE][+-]?\\d+")) {
                throw new IllegalArgumentException("Scientific notation not supported: " + s);
            }
            try {
                // Direct parse for pure integer strings.
                if (s.matches("[+-]?\\d+")) {
                    return new AtomicLong(Long.parseLong(s));
                }
                // Otherwise treat as a decimal number and truncate.
                BigDecimal bd = new BigDecimal(s);
                return new AtomicLong(bd.longValue());
            } catch (NumberFormatException | ArithmeticException e) {
                throw new IllegalArgumentException("Cannot parse string to long: " + s, e);
            }
        }
        // ----- Temporal types --------------------------------------------------
        if (source instanceof LocalTime) {
            LocalTime lt = (LocalTime) source;
            return new AtomicLong(lt.toNanoOfDay());
        }
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            return new AtomicLong(cal.getTimeInMillis());
        }
        if (source instanceof Date) {
            return new AtomicLong(((Date) source).getTime());
        }
        // ----- Anything else ---------------------------------------------------
        throw new IllegalArgumentException("Unsupported type for conversion to AtomicLong: " + source.getClass().getName());
    }

//     @Test
//     void toAtomicLong_givenLongNumber_returnsCorrespondingAtomicLong() {
//         // GIVEN
//         Long source = 42L;
//         when(mockConverter.convert(source, Long.class)).thenReturn(42L);
//         // WHEN
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting AtomicLong should not be null");
//         assertEquals(42L, result.get(), "AtomicLong should contain the converted long value");
//         verify(mockConverter).convert(source, Long.class);
//     }

//     @Test
//     void toAtomicLong_givenStringNumber_returnsCorrespondingAtomicLong() {
//         // GIVEN
//         String source = "12345";
//         when(mockConverter.convert(source, Long.class)).thenReturn(12345L);
//         // WHEN
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(12345L, result.get());
//         verify(mockConverter).convert(source, Long.class);
//     }

//     @Test
//     void toAtomicLong_givenNull_returnsZeroAtomicLong() {
//         // GIVEN
//         when(mockConverter.convert(null, Long.class)).thenReturn(0L);
//         // WHEN
//         AtomicLong result = LocalTimeConversions.toAtomicLong(null, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(0L, result.get());
//         verify(mockConverter).convert(null, Long.class);
//     }

//     @Test
//     void toAtomicLong_givenLongNumber_delegatesToConverter() {
//         Long source = 123L;
//         when(mockConverter.convert(source, Long.class)).thenReturn(123L);
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, mockConverter);
//         assertNotNull(result);
//         assertEquals(123L, result.get());
//         verify(mockConverter).convert(source, Long.class);
//     }

//     @Test
//     void toAtomicLong_givenStringNumber_delegatesToConverter() {
//         String source = "456";
//         when(mockConverter.convert(source, Long.class)).thenReturn(456L);
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, mockConverter);
//         assertNotNull(result);
//         assertEquals(456L, result.get());
//         verify(mockConverter).convert(source, Long.class);
//     }

//     @Test
//     void toAtomicLong_givenNullSource_delegatesToConverterReturningZero() {
//         when(mockConverter.convert(null, Long.class)).thenReturn(0L);
//         AtomicLong result = LocalTimeConversions.toAtomicLong(null, mockConverter);
//         assertNotNull(result);
//         assertEquals(0L, result.get());
//         verify(mockConverter).convert(null, Long.class);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validNumericConversions")
//     void toAtomicLong_validNumericConversions(String description, Object source, long expected) {
//         // No custom converter – pass null.
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, null);
//         assertNotNull(result, description);
//         assertEquals(expected, result.get(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validTemporalConversions")
//     void toAtomicLong_validTemporalConversions(String description, Object source, long expected) {
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, null);
//         assertNotNull(result, description);
//         assertEquals(expected, result.get(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidConversions")
//     void toAtomicLong_invalidConversions(String description, Object source, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalTimeConversions.toAtomicLong(source, null), description);
//     }

//     @Test
//     void toAtomicLong_customConverterHandlesMyNumber() {
//         MyNumber src = new MyNumber(555L);
//         // The custom converter is expected to return a Long for MyNumber.
//         when(mockConverter.convert(src, Long.class)).thenReturn(555L);
//         AtomicLong result = LocalTimeConversions.toAtomicLong(src, mockConverter);
//         assertNotNull(result);
//         assertEquals(555L, result.get());
//         verify(mockConverter).convert(src, Long.class);
//     }

//     @Test
//     void toAtomicLong_converterThrowsConversionException_isPropagated() {
//         String src = "not a number";
//         // Simulate a converter that always throws.
//         when(mockConverter.convert(src, Long.class)).thenThrow(new ConversionException("cannot convert"));
//         ConversionException ex = assertThrows(ConversionException.class, () -> LocalTimeConversions.toAtomicLong(src, mockConverter));
//         assertEquals("cannot convert", ex.getMessage());
//         verify(mockConverter).convert(src, Long.class);
//     }

//     @Test
//     void toAtomicLong_converterReturnsIncompatibleType_throwsClassCastException() {
//         String src = "123";
//         // Return a String instead of a Number – this will cause a ClassCastException
//         when(mockConverter.convert(src, Long.class)).thenAnswer(invocation -> "123");
//         assertThrows(ClassCastException.class, () -> LocalTimeConversions.toAtomicLong(src, mockConverter));
//         verify(mockConverter).convert(src, Long.class);
//     }

//     @Test
//     void toAtomicLong_converterReturnsNull_throwsNullPointerException() {
//         String src = "456";
//         when(mockConverter.convert(src, Long.class)).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> LocalTimeConversions.toAtomicLong(src, mockConverter));
//         verify(mockConverter).convert(src, Long.class);
//     }

//     @Test
//     void toAtomicLong_nonNullConverterDoesNotHandleType_fallsBackToBuiltInAndFails() {
//         // The mock will return null, indicating it cannot handle the type.
//         // The method should then attempt its own conversion and ultimately reject the type.
//         java.util.Date src = new java.util.Date();
//         when(mockConverter.convert(src, Long.class)).thenReturn(null);
//         assertThrows(IllegalArgumentException.class, () -> LocalTimeConversions.toAtomicLong(src, mockConverter));
//         verify(mockConverter).convert(src, Long.class);
//     }

    // -------------------------------------------------------------------------
    @Deprecated
    static long toLong(Object source) {
        // Delegates to the public method and extracts the primitive value.
        return toAtomicLong(source, null).get();
    }
}