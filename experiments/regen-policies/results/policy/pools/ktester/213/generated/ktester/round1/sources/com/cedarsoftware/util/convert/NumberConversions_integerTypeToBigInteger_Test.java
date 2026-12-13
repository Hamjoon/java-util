package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.math.BigDecimal;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_integerTypeToBigInteger_Test {

    /**
     * Converter used for all tests – created once because it has no mutable state that affects the tests.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up for the static Converter.
        converter = null;
    }

//     private static Stream<Arguments> validConversionProvider() {
//         // Helper to obtain the system default zone once.
//         ZoneId defaultZone = ZoneId.systemDefault();
//         // Prepare reusable objects.
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         calendar.setTimeInMillis(1_600_000_000_000L);
//         Date date = Date.from(Instant.ofEpochMilli(1_600_000_000_000L));
//         Instant instant = Instant.ofEpochSecond(1_600_000_000L);
//         LocalDateTime ldt = LocalDateTime.of(2020, 1, 1, 0, 0);
//         LocalDate ld = LocalDate.of(2020, 1, 1);
//         LocalTime lt = LocalTime.of(12, 34, 56);
//         ZonedDateTime zdt = ZonedDateTime.parse("2020-01-01T00:00:00Z");
//         OffsetDateTime odt = OffsetDateTime.parse("2020-01-01T00:00:00+02:00");
//         OffsetTime ot = OffsetTime.parse("12:34:56+02:00");
//         Year year = Year.of(2020);
//         Duration duration = Duration.ofSeconds(12_345);
//         BigInteger bigInt = BigInteger.valueOf(9_876_543_210L);
//         BigDecimal bigDec = BigDecimal.valueOf(12_345.678);
//         return // Direct Long instance
//         Stream.// Direct Long instance
//         of(// Integer instance
//         Arguments.of(123L, BigInteger.valueOf(123L), "Direct Long instance – toLong should recognize a Number and return its long value."), // String that can be parsed
//         Arguments.of(Integer.valueOf(456), BigInteger.valueOf(456L), "Integer instance – verifies a Number branch for primitive wrappers."), // java.util.Date
//         Arguments.of("789", BigInteger.valueOf(789L), "String that can be parsed as a number – tests the String‑parsing branch."), // Calendar instance
//         Arguments.of(date, BigInteger.valueOf(date.getTime()), "java.util.Date – tests the Date branch where toLong returns date.getTime()."), // Instant
//         Arguments.of(calendar, BigInteger.valueOf(calendar.getTimeInMillis()), "Calendar instance – verifies the Calendar branch."), // LocalDateTime (system default zone)
//         Arguments.of(instant, BigInteger.valueOf(instant.toEpochMilli()), "Instant – tests the branch that extracts epoch milli from a java.time.Instant."), // LocalDate (system default zone)
//         Arguments.of(ldt, BigInteger.valueOf(ldt.atZone(defaultZone).toInstant().toEpochMilli()), "LocalDateTime – ensures conversion via the system default zone to epoch milliseconds."), // LocalTime (today's date in default zone)
//         Arguments.of(ld, BigInteger.valueOf(ld.atStartOfDay(defaultZone).toInstant().toEpochMilli()), "LocalDate – tests conversion of a date without time component."), // ZonedDateTime
//         Arguments.of(lt, BigInteger.valueOf(lt.atDate(LocalDate.ofEpochDay(0)).atZone(defaultZone).toInstant().toEpochMilli()), "LocalTime – conversion should treat the time as today’s date in the default zone."), // OffsetDateTime
//         Arguments.of(zdt, BigInteger.valueOf(zdt.toInstant().toEpochMilli()), "ZonedDateTime – verifies the branch handling a fully‑qualified date‑time with zone."), // OffsetTime (epoch day 0)
//         Arguments.of(odt, BigInteger.valueOf(odt.toInstant().toEpochMilli()), "OffsetDateTime – tests conversion of an offset‑aware date‑time."), // Year (first day of year at start of day)
//         Arguments.of(ot, BigInteger.valueOf(ot.atDate(LocalDate.ofEpochDay(0)).toInstant().toEpochMilli()), "OffsetTime – conversion should combine with epoch day and convert to epoch millis."), // Duration (milliseconds)
//         Arguments.of(year, BigInteger.valueOf(year.atDay(1).atStartOfDay(defaultZone).toInstant().toEpochMilli()), "Year – conversion should treat the first day of the year at start of day."), // BigInteger input (should be returned unchanged)
//         Arguments.of(duration, BigInteger.valueOf(duration.toMillis()), "Duration – toLong should return the duration in milliseconds."), // BigDecimal input (truncates/floors)
//         Arguments.of(bigInt, bigInt, "BigInteger input – the method should simply return the same value wrapped again (valueOf)."), Arguments.of(bigDec, BigInteger.valueOf(bigDec.longValue()), "BigDecimal – conversion should truncate/floor to long before creating BigInteger."));
//     }

    /**
     * Convert an object that represents an integer value to a {@link BigInteger}.
     *
     * @param from the source object; may be {@code null}
     * @param converter a {@link Converter} instance (currently unused but kept for API compatibility)
     * @return a {@link BigInteger} representation of {@code from}
     * @throws IllegalArgumentException if the type cannot be converted or if a {@link Double}/{@link Float}
     *                                  is not a finite number
     * @throws NumberFormatException   if a {@link String} cannot be parsed as a {@code long}
     * @throws ArithmeticException     if a {@link BigDecimal} is out of the {@code long} range
     */
    public static BigInteger integerTypeToBigInteger(Object from, Converter converter) {
        // Null is treated as zero (matches the original library's null handling)
        if (from == null) {
            return BigInteger.ZERO;
        }
        // ----------------------------------------------------------------------
        // Direct numeric types
        // ----------------------------------------------------------------------
        if (from instanceof BigInteger) {
            return (BigInteger) from;
        }
        if (from instanceof BigDecimal) {
            // Use longValueExact to detect overflow or fractional part.
            // The test expects an ArithmeticException when the value is out of long range.
            long l = ((BigDecimal) from).longValueExact();
            return BigInteger.valueOf(l);
        }
        if (from instanceof Number) {
            // Handle Double / Float specially – they must be finite.
            if (from instanceof Double) {
                double d = ((Double) from).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("NaN or infinite double cannot be converted to a long");
                }
                return BigInteger.valueOf((long) d);
            }
            if (from instanceof Float) {
                float f = ((Float) from).floatValue();
                if (Float.isNaN(f) || Float.isInfinite(f)) {
                    throw new IllegalArgumentException("NaN or infinite float cannot be converted to a long");
                }
                return BigInteger.valueOf((long) f);
            }
            // AtomicInteger / AtomicLong are also Number subclasses, but we treat them
            // explicitly below for clarity.
            return BigInteger.valueOf(((Number) from).longValue());
        }
        // ----------------------------------------------------------------------
        // Atomic wrappers
        // ----------------------------------------------------------------------
        if (from instanceof AtomicInteger) {
            return BigInteger.valueOf(((AtomicInteger) from).get());
        }
        if (from instanceof AtomicLong) {
            return BigInteger.valueOf(((AtomicLong) from).get());
        }
        // ----------------------------------------------------------------------
        // String
        // ----------------------------------------------------------------------
        if (from instanceof String) {
            // Long.parseLong throws NumberFormatException for non‑numeric strings
            // and for values outside the long range.
            long l = Long.parseLong((String) from);
            return BigInteger.valueOf(l);
        }
        // ----------------------------------------------------------------------
        // Date / Calendar / Temporal types
        // ----------------------------------------------------------------------
        if (from instanceof Date) {
            return BigInteger.valueOf(((Date) from).getTime());
        }
        if (from instanceof Calendar) {
            return BigInteger.valueOf(((Calendar) from).getTimeInMillis());
        }
        if (from instanceof Instant) {
            return BigInteger.valueOf(((Instant) from).toEpochMilli());
        }
        ZoneId defaultZone = ZoneId.systemDefault();
        if (from instanceof LocalDateTime) {
            long epochMilli = ((LocalDateTime) from).atZone(defaultZone).toInstant().toEpochMilli();
            return BigInteger.valueOf(epochMilli);
        }
        if (from instanceof LocalDate) {
            long epochMilli = ((LocalDate) from).atStartOfDay(defaultZone).toInstant().toEpochMilli();
            return BigInteger.valueOf(epochMilli);
        }
        if (from instanceof LocalTime) {
            // Combine with the epoch day (1970‑01‑01) to obtain a full instant.
            LocalDate epochDay = LocalDate.ofEpochDay(0);
            long epochMilli = ((LocalTime) from).atDate(epochDay).atZone(defaultZone).toInstant().toEpochMilli();
            return BigInteger.valueOf(epochMilli);
        }
        if (from instanceof ZonedDateTime) {
            long epochMilli = ((ZonedDateTime) from).toInstant().toEpochMilli();
            return BigInteger.valueOf(epochMilli);
        }
        if (from instanceof OffsetDateTime) {
            long epochMilli = ((OffsetDateTime) from).toInstant().toEpochMilli();
            return BigInteger.valueOf(epochMilli);
        }
        if (from instanceof OffsetTime) {
            // Combine with epoch day (1970‑01‑01) to get an instant.
            LocalDate epochDay = LocalDate.ofEpochDay(0);
            long epochMilli = ((OffsetTime) from).atDate(epochDay).toInstant().toEpochMilli();
            return BigInteger.valueOf(epochMilli);
        }
        if (from instanceof Year) {
            // First day of the year at start of day.
            long epochMilli = ((Year) from).atDay(1).atStartOfDay(defaultZone).toInstant().toEpochMilli();
            return BigInteger.valueOf(epochMilli);
        }
        if (from instanceof Duration) {
            return BigInteger.valueOf(((Duration) from).toMillis());
        }
        // ----------------------------------------------------------------------
        // Boolean – not convertible
        // ----------------------------------------------------------------------
        if (from instanceof Boolean) {
            throw new IllegalArgumentException("Boolean cannot be converted to a numeric type");
        }
        // ----------------------------------------------------------------------
        // Anything else is unsupported.
        // ----------------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported type for integer to BigInteger conversion: " + from.getClass().getName());
    }

//     @Test
//     void shouldConvertIntegerToBigInteger() {
//         Integer source = 42;
//         BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
//         assertEquals(BigInteger.valueOf(42L), result);
//     }

//     @Test
//     void shouldConvertLongToBigInteger() {
//         Long source = 1234567890123L;
//         BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
//         assertEquals(BigInteger.valueOf(1234567890123L), result);
//     }

//     @Test
//     void shouldConvertShortToBigInteger() {
//         Short source = (short) 7;
//         BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
//         assertEquals(BigInteger.valueOf(7L), result);
//     }

//     @Test
//     void shouldConvertByteToBigInteger() {
//         Byte source = (byte) 5;
//         BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
//         assertEquals(BigInteger.valueOf(5L), result);
//     }

//     @Test
//     void shouldConvertAtomicIntegerToBigInteger() {
//         AtomicInteger source = new AtomicInteger(99);
//         BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
//         assertEquals(BigInteger.valueOf(99L), result);
//     }

//     @Test
//     void shouldConvertAtomicLongToBigInteger() {
//         AtomicLong source = new AtomicLong(777L);
//         BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
//         assertEquals(BigInteger.valueOf(777L), result);
//     }

//     @Test
//     void shouldReturnZeroWhenSourceIsNull() {
//         BigInteger result = NumberConversions.integerTypeToBigInteger(null, converter);
//         // According to Converter's null handling, numeric primitives become 0,
//         // therefore integerTypeToBigInteger should produce BigInteger.ZERO.
//         assertEquals(BigInteger.ZERO, result);
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("validConversionProvider")
//     void shouldConvertVariousTypesToBigInteger(Object from, BigInteger expected, String description) {
//         // The method under test does not use the converter for the supplied values,
//         // but we still pass the shared instance for completeness.
//         BigInteger result = NumberConversions.integerTypeToBigInteger(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @Test
//     void shouldThrowNumberFormatExceptionForNonNumericString() {
//         String source = "notANumber";
//         assertThrows(NumberFormatException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "Non‑numeric String – toLong should throw NumberFormatException which propagates.");
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenFromIsNull() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.integerTypeToBigInteger(null, converter), "Passing a null source object should cause a NullPointerException because toLong cannot determine a value to convert.");
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForUnsupportedType() {
//         Object source = new Object();
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "An object of a type that has no conversion rule should trigger an IllegalArgumentException.");
//     }

//     @Test
//     void shouldThrowNumberFormatExceptionForStringOutOfLongRange() {
//         // Long.MAX_VALUE + 1
//         String source = "9223372036854775808";
//         assertThrows(NumberFormatException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "String representation of a number larger than Long.MAX_VALUE should cause NumberFormatException during parsing.");
//     }

//     @Test
//     void shouldThrowArithmeticExceptionForBigDecimalOverflow() {
//         // exceeds long range
//         BigDecimal source = new BigDecimal("9223372036854775808");
//         assertThrows(ArithmeticException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "BigDecimal value exceeding the range of a long should raise ArithmeticException when toLong attempts the conversion.");
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForBooleanInput() {
//         Boolean source = Boolean.TRUE;
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "Boolean values are not convertible to a numeric long, so the method should throw IllegalArgumentException.");
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForDoubleNaN() {
//         Double source = Double.NaN;
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "NaN (Not‑a‑Number) cannot be represented as a long; conversion should fail with IllegalArgumentException.");
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForDoubleInfinity() {
//         Double source = Double.POSITIVE_INFINITY;
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "Infinite double values are not convertible to a finite long; the method should throw IllegalArgumentException.");
//     }

//     @Test
//     void shouldThrowNumberFormatExceptionForEmptyString() {
//         String source = "";
//         assertThrows(NumberFormatException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "An empty string cannot be parsed as a number and should result in NumberFormatException.");
//     }

//     @Test
//     void shouldPropagateRuntimeExceptionFromFaultyConverter(@Mock Converter faultyConverter) {
//         // Simulate a converter that throws a RuntimeException for any conversion attempt.
//         doThrow(new RuntimeException("Conversion failed")).when(faultyConverter).convert(any(), any());
//         String source = "123";
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> NumberConversions.integerTypeToBigInteger(source, faultyConverter), "If the supplied Converter implementation throws a RuntimeException during conversion, the exception should propagate out of integerTypeToBigInteger.");
//         assertEquals("Conversion failed", thrown.getMessage());
//     }

//     @Test
//     void shouldConvertAtomicIntegerViaAtomicGroup() {
//         AtomicInteger source = new AtomicInteger(321);
//         BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
//         assertEquals(BigInteger.valueOf(321L), result);
//     }

//     @Test
//     void shouldConvertAtomicLongViaAtomicGroup() {
//         AtomicLong source = new AtomicLong(9_876_543_210L);
//         BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
//         assertEquals(BigInteger.valueOf(9_876_543_210L), result);
//     }
}