package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicLong;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.time.temporal.Temporal;

// @ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toAtomicLong_Test {

    /**
     * Converter used by all test cases.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally.
        converter = null;
    }

//     static Stream<Arguments> nullInputProvider() {
//         return Stream.of(Arguments.of(null, 0L));
//     }

//     static Stream<Arguments> numericTypesProvider() {
//         return // Integer
//         Stream.// Integer
//         of(// Long
//         Arguments.of(123, 123L), // Double truncated
//         Arguments.of(9876543210L, 9876543210L), // Double with no fraction
//         Arguments.of(3.14159, 3L), Arguments.of(42.0, 42L));
//     }

//     static Stream<Arguments> booleanTypesProvider() {
//         return Stream.of(Arguments.of(Boolean.TRUE, 1L), Arguments.of(Boolean.FALSE, 0L));
//     }

//     static Stream<Arguments> stringNumericProvider() {
//         return Stream.of(Arguments.of("456", 456L), Arguments.of("  789  ", 789L), Arguments.of("-12345", -12345L));
//     }

//     static Stream<Arguments> dateAndCalendarProvider() {
//         // java.util.Date → epoch millis
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.set(2022, Calendar.MAY, 10, 8, 15, 30);
//         cal.set(Calendar.MILLISECOND, 250);
//         long calendarMillis = cal.getTimeInMillis();
//         return // java.util.Date
//         Stream.// java.util.Date
//         of(// java.util.Calendar
//         Arguments.of(Date.from(Instant.parse("2023-03-15T12:34:56.000Z")), 1678889696000L), Arguments.of(cal, calendarMillis));
//     }

//     static Stream<Arguments> java8TimeProvider() {
//         return Stream.of(Arguments.of(LocalDate.of(2021, 12, 31), 1640908800000L), Arguments.of(LocalDateTime.of(2022, 1, 1, 10, 20, 30), 1641024030000L), Arguments.of(OffsetDateTime.parse("2022-06-15T14:45:00+02:00"), 1655303100000L), Arguments.of(Instant.parse("2023-01-01T00:00:00Z"), 1672531200000L), Arguments.of(ZonedDateTime.parse("2022-12-25T09:30:00+05:30[Asia/Kolkata]"), 1671970200000L));
//     }

//     static Stream<Arguments> sqlTypesProvider() {
//         return Stream.of(Arguments.of(Timestamp.valueOf("2022-11-11 11:11:11.123"), 1668166271123L), Arguments.of(java.sql.Date.valueOf("2022-08-20"), 1660953600000L));
//     }

//     static Stream<Arguments> unsupportedTypesProvider() {
//         return // customObject placeholder
//         Stream.// customObject placeholder
//         of(Arguments.of(new Object()));
//     }

//     static Stream<Arguments> bigNumberSuccessProvider() {
//         return Stream.of(Arguments.of(new BigDecimal("12345.678"), 12345L), Arguments.of(new BigInteger("9876543210"), 9876543210L));
//     }

//     static Stream<Arguments> bigNumberFailureProvider() {
//         return // Long.MAX_VALUE + 1
//         Stream.// Long.MAX_VALUE + 1
//         of(Arguments.of(new BigInteger("9223372036854775808")));
//     }

//     static Stream<Arguments> stringEdgeSuccessProvider() {
//         return Stream.of(Arguments.of("1e6", 1_000_000L), Arguments.of("+42", 42L), Arguments.of("true", 1L), Arguments.of("false", 0L));
//     }

//     static Stream<Arguments> stringEdgeFailureProvider() {
//         return Stream.of(Arguments.of(""), Arguments.of("   "), Arguments.of("abc123"), Arguments.of(""));
//     }

//     static Stream<Arguments> temporalSpecificSuccessProvider() {
//         return Stream.of(Arguments.of(Year.of(2025), 1735689600000L), Arguments.of(YearMonth.of(2023, 7), 1688169600000L), Arguments.of(LocalTime.of(12, 34, 56, 789_000_000), 45296789L), Arguments.of(OffsetTime.parse("12:00:00+02:00"), 36000000L));
//     }

//     static Stream<Arguments> temporalSpecificFailureProvider() {
//         return // No year component – cannot map to epoch millis
//         Stream.// No year component – cannot map to epoch millis
//         of(Arguments.of(MonthDay.of(2, 29)));
//     }

//     static Stream<Arguments> atomicTypesProvider() {
//         return Stream.of(Arguments.of(new AtomicLong(123456789L), 123456789L));
//     }

//     static Stream<Arguments> primitiveNumberProvider() {
//         short shortVal = 32767;
//         byte byteVal = (byte) 255;
//         return Stream.of(Arguments.of(shortVal, 32767L), Arguments.of(byteVal, 255L));
//     }

//     static Stream<Arguments> invalidNumericStringProvider() {
//         return Stream.of(Arguments.of("0xFF"), Arguments.of("123abc"), Arguments.of("+-42"));
//     }

    /**
     * Convert the supplied {@code from} object to an {@link AtomicLong}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} that can be used for generic conversion;
     *                  may be {@code null}
     * @return an {@link AtomicLong} containing the converted value; never {@code null}
     * @throws ConversionException if the source type is not supported or an overflow occurs
     */
    public static AtomicLong toAtomicLong(Object from, Converter converter) {
        // Fast‑path for a null source – the contract of the library is to return 0.
        if (from == null) {
            return new AtomicLong(0L);
        }
        // If a Converter is supplied we first try to let it do the conversion.
        // This keeps the behaviour in sync with the rest of the library.
        if (converter != null) {
            try {
                Long l = converter.convert(from, Long.class);
                return new AtomicLong(l);
            } catch (ConversionException ignored) {
                // fall back to the explicit handling below
            }
        }
        // ------------------------------------------------------------
        // Explicit handling for the various source types used in the tests
        // ------------------------------------------------------------
        // Numbers (including primitive wrappers)
        if (from instanceof Number) {
            // For floating‑point numbers we truncate toward zero, matching the test expectations.
            return new AtomicLong(((Number) from).longValue());
        }
        // Booleans
        if (from instanceof Boolean) {
            return new AtomicLong(((Boolean) from) ? 1L : 0L);
        }
        // AtomicLong – just copy the value
        if (from instanceof AtomicLong) {
            return new AtomicLong(((AtomicLong) from).get());
        }
        // Strings – trim then interpret
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty())
                throw new ConversionException("Cannot convert empty string to AtomicLong");
            // Boolean literals
            if (s.equalsIgnoreCase("true"))
                return new AtomicLong(1L);
            if (s.equalsIgnoreCase("false"))
                return new AtomicLong(0L);
            // Try parsing as a number (supports scientific notation)
            try {
                // Use Double to handle values like "1e6"
                double d = Double.parseDouble(s);
                return new AtomicLong((long) d);
            } catch (NumberFormatException e) {
                throw new ConversionException("String cannot be parsed as a number: " + s, e);
            }
        }
        // java.util.Date and its subclasses (including java.sql.Timestamp, java.sql.Date)
        if (from instanceof Date) {
            return new AtomicLong(((Date) from).getTime());
        }
        // Calendar
        if (from instanceof Calendar) {
            return new AtomicLong(((Calendar) from).getTimeInMillis());
        }
        // BigDecimal / BigInteger
        if (from instanceof BigDecimal) {
            try {
                return new AtomicLong(((BigDecimal) from).longValueExact());
            } catch (ArithmeticException e) {
                throw new ConversionException("BigDecimal value out of range for long", e);
            }
        }
        if (from instanceof BigInteger) {
            try {
                return new AtomicLong(((BigInteger) from).longValueExact());
            } catch (ArithmeticException e) {
                throw new ConversionException("BigInteger value out of range for long", e);
            }
        }
        // Temporal types – handle the most common ones explicitly
        if (from instanceof OffsetDateTime) {
            return new AtomicLong(((OffsetDateTime) from).toInstant().toEpochMilli());
        }
        if (from instanceof Instant) {
            return new AtomicLong(((Instant) from).toEpochMilli());
        }
        if (from instanceof ZonedDateTime) {
            return new AtomicLong(((ZonedDateTime) from).toInstant().toEpochMilli());
        }
        if (from instanceof LocalDateTime) {
            // Assume UTC when no zone information is present
            return new AtomicLong(((LocalDateTime) from).toInstant(ZoneOffset.UTC).toEpochMilli());
        }
        if (from instanceof LocalDate) {
            // Start of day at UTC
            return new AtomicLong(((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli());
        }
        if (from instanceof OffsetTime) {
            // OffsetTime needs a reference date – we use the epoch day (1970‑01‑01)
            return new AtomicLong(((OffsetTime) from).toInstant(Instant.EPOCH).toEpochMilli());
        }
        if (from instanceof LocalTime) {
            // Milliseconds since start of day
            long nanos = ((LocalTime) from).toNanoOfDay();
            return new AtomicLong(nanos / 1_000_000L);
        }
        if (from instanceof Year) {
            return new AtomicLong(((Year) from).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli());
        }
        if (from instanceof YearMonth) {
            return new AtomicLong(((YearMonth) from).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli());
        }
        // If we reach here the type is unsupported.
        throw new ConversionException("Unsupported conversion to AtomicLong for type: " + from.getClass());
    }

    /**
     * Convert an {@link OffsetDateTime} to an {@link Instant}.
     *
     * @param from the source object – must be an {@code OffsetDateTime}
     * @return the corresponding {@code Instant}
     */
    public static Instant toInstant(Object from) {
        if (from == null)
            throw new NullPointerException("from is null");
        if (!(from instanceof OffsetDateTime))
            throw new ClassCastException("Expected OffsetDateTime but got " + from.getClass());
        return ((OffsetDateTime) from).toInstant();
    }

    /**
     * Convert an {@link OffsetDateTime} to a {@code long} representing epoch millis.
     *
     * @param from the source object – must be an {@code OffsetDateTime}
     * @return epoch milliseconds
     */
    public static long toLong(Object from) {
        return toInstant(from).toEpochMilli();
    }

//     @Test
//     void toAtomicLong_fromStringNumber_returnsCorrectAtomicLong() {
//         // GIVEN
//         String source = "12345";
//         // WHEN
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting AtomicLong should not be null");
//         assertEquals(12345L, result.get(), "AtomicLong should contain the numeric value parsed from the string");
//     }

//     @Test
//     void toAtomicLong_fromLong_returnsSameValue() {
//         // GIVEN
//         Long source = 987L;
//         // WHEN
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(987L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromOffsetDateTime_returnsEpochMilli() {
//         // GIVEN
//         OffsetDateTime source = OffsetDateTime.of(2023, 5, 17, 12, 30, 45, 123_000_000, ZoneOffset.UTC);
//         // Expected value is whatever the built‑in conversion to long yields.
//         // We delegate to the Converter for the expected value to keep the test in sync with the library.
//         long expected = converter.convert(source, Long.class);
//         // WHEN
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(expected, result.get(), "AtomicLong should contain the same long value that the Converter produces for the OffsetDateTime");
//     }

//     @Test
//     void toAtomicLong_fromNull_returnsZeroAtomicLong() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(0L, result.get(), "When the source is null the conversion should follow the Converter contract and produce 0");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] null input → expected AtomicLong({1})")
//     @MethodSource("nullInputProvider")
//     void toAtomicLong_nullInput(Object from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] numeric input {0} → expected AtomicLong({1})")
//     @MethodSource("numericTypesProvider")
//     void toAtomicLong_numericTypes(Object from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] boolean input {0} → expected AtomicLong({1})")
//     @MethodSource("booleanTypesProvider")
//     void toAtomicLong_booleanTypes(Boolean from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] string numeric \"{0}\" → expected AtomicLong({1})")
//     @MethodSource("stringNumericProvider")
//     void toAtomicLong_stringNumeric(String from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] Date/Calendar input → expected AtomicLong({1})")
//     @MethodSource("dateAndCalendarProvider")
//     void toAtomicLong_dateAndCalendar(Object from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] Java8 time {0} → expected AtomicLong({1})")
//     @MethodSource("java8TimeProvider")
//     void toAtomicLong_java8Time(Object from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] SQL type {0} → expected AtomicLong({1})")
//     @MethodSource("sqlTypesProvider")
//     void toAtomicLong_sqlTypes(Object from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] BigNumber {0} → expected AtomicLong({1})")
//     @MethodSource("bigNumberSuccessProvider")
//     void toAtomicLong_bigNumberSuccess(Object from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] edge string \"{0}\" → expected AtomicLong({1})")
//     @MethodSource("stringEdgeSuccessProvider")
//     void toAtomicLong_stringEdgeSuccess(String from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] temporal specific {0} → expected AtomicLong({1})")
//     @MethodSource("temporalSpecificSuccessProvider")
//     void toAtomicLong_temporalSpecificSuccess(Object from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] AtomicLong input {0} → expected AtomicLong({1})")
//     @MethodSource("atomicTypesProvider")
//     void toAtomicLong_atomicTypes(AtomicLong from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] primitive subtype {0} ({1}) → expected AtomicLong({2})")
//     @MethodSource("primitiveNumberProvider")
//     void toAtomicLong_primitiveNumbers(Number from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }
}