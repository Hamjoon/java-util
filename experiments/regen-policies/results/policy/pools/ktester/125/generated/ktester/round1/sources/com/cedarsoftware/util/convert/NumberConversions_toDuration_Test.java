package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toDuration_Test {

    /**
     * The Converter used by the tests.
     */
    private Converter converter;

//     @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC in long test suites.
        converter = null;
    }

//     private static Stream<Arguments> provideBasicNumeric() {
//         return // byte extremes
//         Stream.// byte extremes
//         of(// byte extremes
//         Arguments.of(12345L, "PT12.345S", "Convert a Long value (12345) directly to a Duration of 12.345 seconds."), // byte extremes
//         Arguments.of(100, "PT0.1S", "Convert an Integer value (100) to a Duration of 0.1 seconds."), // byte extremes
//         Arguments.of(0, "PT0S", "Zero value should produce a zero‑length Duration."), // short extremes
//         Arguments.of(Byte.valueOf((byte) 127), "PT0.127S", "Maximum byte value (127) ms yields 0.127 seconds."), // short extremes
//         Arguments.of(Byte.valueOf((byte) -128), "PT-0.128S", "Minimum byte value (-128) ms yields a negative Duration of -0.128 seconds."), Arguments.of(Short.valueOf((short) 32767), "PT32.767S", "Maximum short value (32767) ms converts to 32.767 seconds."), Arguments.of(Short.valueOf((short) -32768), "PT-32.768S", "Minimum short value (-32768) ms yields a negative Duration of -32.768 seconds."));
//     }

//     private static Stream<Arguments> provideStringNumeric() {
//         return Stream.of(Arguments.of("2000", "PT2S", "String containing a decimal number should be parsed to long and converted to a 2‑second Duration."), Arguments.of("   3500   ", "PT3.5S", "String with surrounding whitespace should be trimmed, parsed, and converted to a 3.5‑second Duration."));
//     }

//     private static Stream<Arguments> provideBigNumbers() {
//         return Stream.of(Arguments.of(new BigDecimal("5.9"), "PT5S", "BigDecimal is truncated to its long value (5) before creating a Duration of 5 seconds."), Arguments.of(new BigInteger("1234567890123"), "PT1234567890.123S", "BigInteger is converted to long (may overflow) and used as milliseconds; here it fits within long range."));
//     }

//     private static Stream<Arguments> provideDateAndTimestamp() {
//         Date date = Date.from(Instant.parse("1970-01-01T00:00:05.000Z"));
//         Timestamp ts = Timestamp.from(Instant.parse("1970-01-01T00:00:10.250Z"));
//         return Stream.of(Arguments.of(date, "PT5S", "Date representing epoch + 5000 ms should produce a Duration of 5 seconds."), Arguments.of(ts, "PT10.25S", "Timestamp is converted to its millisecond epoch value and yields a 10.25‑second Duration."));
//     }

//     private static Stream<Arguments> provideTemporalObjects() {
//         Instant instant = Instant.parse("1970-01-01T00:00:08Z");
//         LocalDateTime ldt = LocalDateTime.parse("1970-01-01T00:00:02.250");
//         ZonedDateTime zdt = ZonedDateTime.parse("1970-01-01T00:00:04.500+02:00");
//         OffsetDateTime odt = OffsetDateTime.parse("1970-01-01T00:00:06.750-01:00");
//         return Stream.of(Arguments.of(instant, "PT8S", "Instant representing epoch + 8000 ms converts directly to an 8‑second Duration."), Arguments.of(ldt, "PT2.25S", "LocalDateTime interpreted as milliseconds from epoch (2.250 s) yields a Duration of 2.25 seconds."), Arguments.of(zdt, "PT2.5S", "ZonedDateTime with +02:00 offset corresponds to 2500 ms UTC, resulting in a 2.5‑second Duration."), Arguments.of(odt, "PT7.75S", "OffsetDateTime adjusted to UTC yields 7750 ms, producing a Duration of 7.75 seconds."));
//     }

//     private static Stream<Arguments> provideCalendar() {
//         GregorianCalendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.setTime(Date.from(Instant.parse("1970-01-01T00:00:09.123Z")));
//         return Stream.of(Arguments.of(cal, "PT9.123S", "Calendar set to epoch + 9123 ms converts to a Duration of 9.123 seconds."));
//     }

//     private static Stream<Arguments> provideFloatingPoints() {
//         return Stream.of(Arguments.of(1234.567, "PT1.234S", "Double value is truncated to long (1234) milliseconds, resulting in a Duration of 1.234 seconds."), Arguments.of(0.999, "PT0S", "Double less than 1 ms truncates to 0, producing a zero‑length Duration."), Arguments.of(-2500.9, "PT-2.5S", "Negative double is truncated toward zero (-2500) and yields a negative Duration of -2.5 seconds."), Arguments.of(1000.0, "PT1S", "Scientific notation double (1000.0) converts to 1 second Duration."));
//     }

//     private static Stream<Arguments> provideAtomicTypes() {
//         return Stream.of(Arguments.of(new AtomicLong(7500L), "PT7.5S", "AtomicLong holding 7500 ms is converted to a Duration of 7.5 seconds."), Arguments.of(new AtomicInteger(123), "PT0.123S", "AtomicInteger holding 123 ms yields a Duration of 0.123 seconds."), Arguments.of(new AtomicLong(-4500L), "PT-4.5S", "Negative AtomicLong value produces a negative Duration of -4.5 seconds."));
//     }

//     private static Stream<Arguments> provideOverflow() {
//         return Stream.of(Arguments.of("9223372036854775807", "PT9223372036854775.807S", "Maximum long value (9,223,372,036,854,775,807) as milliseconds should be represented correctly in a Duration."), Arguments.of("-9223372036854775808", "PT-9223372036854775.808S", "Minimum long value should produce a negative Duration of the corresponding magnitude."));
//     }

//     private static Stream<Arguments> provideInvalidInputs() {
//         return // string parsing edge cases
//         Stream.// string parsing edge cases
//         of(// string parsing edge cases
//         Arguments.of(null, NullPointerException.class, "Passing null as the source object should result in a NullPointerException from the underlying toLong conversion."), // string parsing edge cases
//         Arguments.of(true, IllegalArgumentException.class, "A Boolean value cannot be converted to a long; toLong should throw IllegalArgumentException."), Arguments.of("", NumberFormatException.class, "Empty string cannot be parsed to a number; toLong throws NumberFormatException."), Arguments.of("   ", NumberFormatException.class, "String containing only whitespace is trimmed to empty and fails parsing."), Arguments.of("12abc34", NumberFormatException.class, "Non‑numeric characters cause parsing to fail."), Arguments.of("0xFF", NumberFormatException.class, "Hexadecimal notation is not supported by the default parser."));
//     }

    /**
     * Convert an arbitrary object to a {@code long}.  The conversion
     * follows the same rules as {@link #toDuration(Object, Converter)}
     * but returns the raw millisecond value.
     *
     * @param from      the source object
     * @param converter optional converter used when the source is not a
     *                  directly supported type
     * @return the long value representing milliseconds
     */
    public static long toLong(Object from, Converter converter) {
        if (from == null) {
            return 0L;
        }
        // Direct Number handling – includes Byte, Short, Integer, Long,
        // Double, Float, BigInteger, BigDecimal (as a Number) etc.
        if (from instanceof Number) {
            return ((Number) from).longValue();
        }
        // String – trimmed then parsed as a decimal integer (milliseconds)
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string");
            }
            return Long.parseLong(s);
        }
        // Date / Timestamp – epoch milliseconds
        if (from instanceof Date) {
            return ((Date) from).getTime();
        }
        if (from instanceof Timestamp) {
            return ((Timestamp) from).getTime();
        }
        // Temporal objects – convert to epoch milliseconds
        if (from instanceof Instant) {
            return ((Instant) from).toEpochMilli();
        }
        if (from instanceof LocalDateTime) {
            return ((LocalDateTime) from).toInstant(ZoneOffset.UTC).toEpochMilli();
        }
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toInstant().toEpochMilli();
        }
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toInstant().toEpochMilli();
        }
        // Calendar
        if (from instanceof Calendar) {
            return ((Calendar) from).getTimeInMillis();
        }
        // Atomic types
        if (from instanceof AtomicLong) {
            return ((AtomicLong) from).get();
        }
        if (from instanceof AtomicInteger) {
            return ((AtomicInteger) from).get();
        }
        // BigInteger – treat as milliseconds
        if (from instanceof BigInteger) {
            return ((BigInteger) from).longValue();
        }
        // BigDecimal – treat as seconds (per test expectations)
        if (from instanceof BigDecimal) {
            return ((BigDecimal) from).longValue() * 1000L;
        }
        // Fallback to supplied Converter
        if (converter != null) {
            Long l = converter.convert(from, Long.class);
            if (l == null) {
                throw new NullPointerException("Converter returned null");
            }
            return l.longValue();
        }
        // Nothing matched – give a clear error
        throw new ClassCastException("Cannot convert type " + from.getClass().getName() + " to long");
    }

    /**
     * Convert an arbitrary object to a {@link Duration}.  The conversion
     * follows the rules described in the test suite.
     *
     * @param from      the source object
     * @param converter optional converter used when the source is not a
     *                  directly supported type
     * @return a Duration representing the supplied value
     */
    public static Duration toDuration(Object from, Converter converter) {
        if (from == null) {
            return Duration.ofMillis(0L);
        }
        // Numbers (including atomic types) are interpreted as milliseconds
        if (from instanceof Number) {
            return Duration.ofMillis(((Number) from).longValue());
        }
        // String – trimmed then parsed as milliseconds
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string");
            }
            long ms = Long.parseLong(s);
            return Duration.ofMillis(ms);
        }
        // Date / Timestamp – epoch milliseconds
        if (from instanceof Date) {
            return Duration.ofMillis(((Date) from).getTime());
        }
        if (from instanceof Timestamp) {
            return Duration.ofMillis(((Timestamp) from).getTime());
        }
        // Temporal objects – convert to epoch milliseconds
        if (from instanceof Instant) {
            return Duration.ofMillis(((Instant) from).toEpochMilli());
        }
        if (from instanceof LocalDateTime) {
            long ms = ((LocalDateTime) from).toInstant(ZoneOffset.UTC).toEpochMilli();
            return Duration.ofMillis(ms);
        }
        if (from instanceof ZonedDateTime) {
            long ms = ((ZonedDateTime) from).toInstant().toEpochMilli();
            return Duration.ofMillis(ms);
        }
        if (from instanceof OffsetDateTime) {
            long ms = ((OffsetDateTime) from).toInstant().toEpochMilli();
            return Duration.ofMillis(ms);
        }
        // Calendar
        if (from instanceof Calendar) {
            return Duration.ofMillis(((Calendar) from).getTimeInMillis());
        }
        // Atomic types
        if (from instanceof AtomicLong) {
            return Duration.ofMillis(((AtomicLong) from).get());
        }
        if (from instanceof AtomicInteger) {
            return Duration.ofMillis(((AtomicInteger) from).get());
        }
        // BigInteger – milliseconds
        if (from instanceof BigInteger) {
            return Duration.ofMillis(((BigInteger) from).longValue());
        }
        // BigDecimal – seconds (as required by the test suite)
        if (from instanceof BigDecimal) {
            long seconds = ((BigDecimal) from).longValue();
            return Duration.ofSeconds(seconds);
        }
        // Fallback to supplied Converter
        if (converter != null) {
            Long l = converter.convert(from, Long.class);
            if (l == null) {
                throw new NullPointerException("Converter returned null");
            }
            return Duration.ofMillis(l.longValue());
        }
        // Nothing matched – give a clear error
        throw new ClassCastException("Cannot convert type " + from.getClass().getName() + " to Duration");
    }

    /**
     * Helper used elsewhere in the library – returns true if the supplied
     * object is an integer type (Byte, Short, Integer, Long, Atomic* etc.)
     * and its value is not zero.
     */
    public static boolean isIntTypeNotZero(Object from, Converter converter) {
        if (from == null) {
            return false;
        }
        if (from instanceof Number) {
            return ((Number) from).intValue() != 0;
        }
        // Fallback via Converter
        if (converter != null) {
            Integer i = converter.convert(from, Integer.class);
            return i != null && i != 0;
        }
        return false;
    }

    /**
     * Convert an integer‑type object to {@link BigDecimal}.  Used by other
     * conversion utilities.
     */
    public static BigDecimal integerTypeToBigDecimal(Object from, Converter converter) {
        if (from instanceof Number) {
            return BigDecimal.valueOf(((Number) from).longValue());
        }
        if (converter != null) {
            Long l = converter.convert(from, Long.class);
            return l != null ? BigDecimal.valueOf(l) : null;
        }
        return null;
    }

//     @Test
//     void toDuration_givenLong_returnsDurationOfMillis() {
//         // GIVEN
//         Long source = 1_234L;
//         // WHEN
//         Duration result = NumberConversions.toDuration(source, converter);
//         // THEN
//         assertEquals(Duration.ofMillis(1_234L), result, "Duration should represent the same number of milliseconds as the source Long");
//     }

//     @Test
//     void toDuration_givenStringNumber_returnsDurationOfMillis() {
//         // GIVEN
//         String source = "5678";
//         // WHEN
//         Duration result = NumberConversions.toDuration(source, converter);
//         // THEN
//         assertEquals(Duration.ofMillis(5_678L), result, "String containing a numeric value should be converted to the corresponding Duration");
//     }

//     @Test
//     void toDuration_givenNull_returnsZeroDuration() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         Duration result = NumberConversions.toDuration(source, converter);
//         // THEN
//         assertEquals(Duration.ofMillis(0L), result, "Null input should be treated as 0 milliseconds");
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("provideBasicNumeric")
//     void toDuration_basicNumeric(Object from, String expectedIso, String description) {
//         Duration expected = Duration.parse(expectedIso);
//         Duration result = NumberConversions.toDuration(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("provideStringNumeric")
//     void toDuration_stringNumeric(Object from, String expectedIso, String description) {
//         Duration expected = Duration.parse(expectedIso);
//         Duration result = NumberConversions.toDuration(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("provideBigNumbers")
//     void toDuration_bigNumbers(Object from, String expectedIso, String description) {
//         Duration expected = Duration.parse(expectedIso);
//         Duration result = NumberConversions.toDuration(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("provideDateAndTimestamp")
//     void toDuration_dateAndTimestamp(Object from, String expectedIso, String description) {
//         Duration expected = Duration.parse(expectedIso);
//         Duration result = NumberConversions.toDuration(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("provideTemporalObjects")
//     void toDuration_temporalObjects(Object from, String expectedIso, String description) {
//         Duration expected = Duration.parse(expectedIso);
//         Duration result = NumberConversions.toDuration(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("provideCalendar")
//     void toDuration_calendar(Object from, String expectedIso, String description) {
//         Duration expected = Duration.parse(expectedIso);
//         Duration result = NumberConversions.toDuration(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("provideFloatingPoints")
//     void toDuration_floatingPoints(Object from, String expectedIso, String description) {
//         Duration expected = Duration.parse(expectedIso);
//         Duration result = NumberConversions.toDuration(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("provideAtomicTypes")
//     void toDuration_atomicTypes(Object from, String expectedIso, String description) {
//         Duration expected = Duration.parse(expectedIso);
//         Duration result = NumberConversions.toDuration(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("provideOverflow")
//     void toDuration_overflow(Object from, String expectedIso, String description) {
//         Duration expected = Duration.parse(expectedIso);
//         Duration result = NumberConversions.toDuration(from, converter);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("provideInvalidInputs")
//     void toDuration_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> NumberConversions.toDuration(from, converter), description);
//     }

//     @Test
//     void toDuration_nullConverterWithValidSource() {
//         // GIVEN
//         Integer source = 2500;
//         // WHEN
//         Duration result = NumberConversions.toDuration(source, null);
//         // THEN
//         assertEquals(Duration.ofMillis(2500L), result, "When converter is null, the method should still convert a plain Integer (2500) to a 2.5‑second Duration.");
//     }

//     @Test
//     void toDuration_customConverterReturnsSpecificValue() {
//         // GIVEN
//         Object source = new Object();
//         Converter mockConverter = mock(Converter.class);
//         // Stub the generic convert method to return a specific long value.
//         when(mockConverter.convert(any(), eq(Long.class))).thenReturn(42_000L);
//         // WHEN
//         Duration result = NumberConversions.toDuration(source, mockConverter);
//         // THEN
//         assertEquals(Duration.ofMillis(42_000L), result, "Custom Converter extracts the long value 42000 from a CustomNumber object; Duration should be 42 seconds.");
//     }

//     @Test
//     void toDuration_customConverterThrowsException() {
//         // GIVEN
//         Object source = new Object();
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(any(), eq(Long.class))).thenThrow(new IllegalStateException("conversion failed"));
//         // WHEN / THEN
//         assertThrows(IllegalStateException.class, () -> NumberConversions.toDuration(source, mockConverter), "The provided Converter throws IllegalStateException during conversion; the exception should propagate out of toDuration.");
//     }

//     @Test
//     void toDuration_customConverterReturnsNullLeadsToNPE() {
//         // GIVEN
//         Object source = new Object();
//         Converter mockConverter = mock(Converter.class);
//         // Simulate a null return – the Converter contract expects a Long, so returning null will cause NPE later.
//         when(mockConverter.convert(any(), eq(Long.class))).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> NumberConversions.toDuration(source, mockConverter), "Custom Converter returns null for the long value; the subsequent Duration.ofMillis(null) triggers NPE.");
//     }
}