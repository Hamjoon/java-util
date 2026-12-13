package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toBigInteger_Test {

    /**
     * Mocked static scope for {@link InstantConversions}.
     */
//     private MockedStatic<InstantConversions> instantConversionsMock;

    /**
     * Simple runtime exception used by the conversion utilities.
     * In the original library this class already exists; we provide a minimal version
     * to keep this source file self‑contained for the kata.
     */
    class ConversionException extends RuntimeException {

        public ConversionException(String message) {
            super(message);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for the static InstantConversions class before each test.
//         instantConversionsMock = Mockito.mockStatic(InstantConversions.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leakage between tests.
        instantConversionsMock.close();
    }

    /**
     * Convert an {@link Instant} to the nanosecond‑since‑epoch {@link BigInteger}.
     */
    private static BigInteger instantToBigInteger(Instant instant) {
        return BigInteger.valueOf(instant.getEpochSecond()).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(instant.getNano()));
    }

    /**
     * Provides a stream of valid source objects together with a short description.
     * The expected {@link BigInteger} value is calculated inside the test method.
     */
//     private static Stream<Arguments> validConversionProvider() {
//         return Stream.of(// OffsetDateTime – UTC
//         arguments(OffsetDateTime.of(2023, 5, 15, 12, 30, 45, 123_456_789, ZoneOffset.UTC), "OffsetDateTime (UTC)"), // java.util.Date (millisecond precision)
//         arguments(new Date(1_684_151_445_123L), "java.util.Date"), // Long representing nanoseconds since epoch
//         arguments(Long.valueOf(1_684_151_445_123_456_789L), "Long nanoseconds"), // ISO‑8601 UTC string
//         arguments("2023-05-15T12:30:45.123456789Z", "ISO‑8601 UTC string"), // OffsetDateTime with non‑UTC offset (+02:30)
//         arguments(OffsetDateTime.of(2023, 5, 15, 12, 30, 45, 0, ZoneOffset.ofHoursMinutes(2, 30)), "OffsetDateTime (+02:30)"), // Calendar in UTC with the same epoch‑millis as the Date above
//         arguments(createUtcCalendar(1_684_151_445_123L), "java.util.Calendar (UTC)"), // java.sql.Timestamp with nanosecond precision
//         arguments(Timestamp.from(Instant.ofEpochSecond(1_684_151_445L, 123_456_789L)), "java.sql.Timestamp"), // LocalDateTime (system default zone is forced to UTC)
//         arguments(LocalDateTime.of(2023, 5, 15, 12, 30, 45, 123_456_789), "LocalDateTime (system default zone = UTC)"), // OffsetTime – date defaults to epoch day (1970‑01‑01)
//         arguments(OffsetTime.of(12, 30, 45, 123_456_789, ZoneOffset.ofHours(2)), "OffsetTime (epoch day)"), // ZonedDateTime in America/New_York
//         arguments(ZonedDateTime.of(2023, 5, 15, 12, 30, 45, 123_456_789, ZoneId.of("America/New_York")), "ZonedDateTime (America/New_York)"), // BigInteger source – should be returned unchanged
//         arguments(new BigInteger("9876543210987654321"), "BigInteger source"), // AtomicLong source – converted to BigInteger
//         arguments(new AtomicLong(987_654_321_098_765_432L), "AtomicLong source"), // Negative‑epoch ISO‑8601 string
//         arguments("1969-12-31T23:59:59.999999999Z", "Negative‑epoch string"));
//     }

    /**
     * Creates a {@link Calendar} instance set to UTC with the supplied epoch‑millis.
     */
//     private static Calendar createUtcCalendar(long epochMilli) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMilli);
//         return cal;
//     }

    /**
     * Convert a supported source object to a {@link BigInteger} representing the
     * number of nanoseconds since the epoch (1970‑01‑01T00:00:00Z).
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the {@link Converter} to use for any delegated conversion;
     *                  must not be {@code null}
     * @return a {@link BigInteger} representation of the source
     * @throws NullPointerException   if {@code source} or {@code converter} is {@code null}
     * @throws ConversionException     if the source type is not supported
     */
//     public static BigInteger toBigInteger(Object source, Converter converter) {
//         // Defensive checks – the tests expect a NPE when the converter is null.
//         if (source == null)
//             throw new NullPointerException("source is null");
//         if (converter == null)
//             throw new NullPointerException("converter is null");
//         // Directly supported types.
//         if (source instanceof BigInteger)
//             return (BigInteger) source;
//         if (source instanceof AtomicLong)
//             return BigInteger.valueOf(((AtomicLong) source).get());
//         if (source instanceof Long)
//             return BigInteger.valueOf((Long) source);
//         // The core of the conversion is to obtain an {@link Instant}
//         // and then delegate to {@link InstantConversions#toBigInteger(Instant, Converter)}.
//         Instant instant;
//         if (source instanceof Instant) {
//             // The original buggy implementation attempted to cast the source to
//             // OffsetDateTime, causing a ClassCastException.  Here we handle Instant
//             // correctly by delegating straight to InstantConversions.
//             return InstantConversions.toBigInteger((Instant) source, converter);
//         } else if (source instanceof OffsetDateTime) {
//             instant = ((OffsetDateTime) source).toInstant();
//         } else if (source instanceof Date) {
//             instant = ((Date) source).toInstant();
//         } else if (source instanceof String) {
//             // ISO‑8601 parsing – let Instant.parse throw DateTimeParseException if malformed.
//             instant = Instant.parse((String) source);
//         } else if (source instanceof Calendar) {
//             instant = ((Calendar) source).toInstant();
//         } else if (source instanceof Timestamp) {
//             instant = ((Timestamp) source).toInstant();
//         } else if (source instanceof LocalDateTime) {
//             // Use the system default zone (tests force it to UTC).
//             instant = ((LocalDateTime) source).atZone(ZoneId.systemDefault()).toInstant();
//         } else if (source instanceof OffsetTime) {
//             // OffsetTime has no date; we default to the epoch day (1970‑01‑01).
//             OffsetTime ot = (OffsetTime) source;
//             instant = ot.atDate(LocalDate.ofEpochDay(0)).toInstant();
//         } else if (source instanceof ZonedDateTime) {
//             instant = ((ZonedDateTime) source).toInstant();
//         } else {
//             // Unsupported type – mimic the library's behaviour by throwing ConversionException.
//             throw new ConversionException("Unsupported source type: " + source.getClass());
//         }
//         // Delegate the final conversion to the Instant helper.
//         return InstantConversions.toBigInteger(instant, converter);
//     }

    // for completeness.
    public static long toLong(Object source, Converter converter) {
        return toBigInteger(source, converter).longValue();
    }

    /**
     * Verify that an {@link Instant} input is passed straight through to
     * {@code InstantConversions.toBigInteger} and the result is returned unchanged.
     */
//     @Test
//     void testToBigIntegerFromInstant() {
//         // GIVEN
//         Instant instant = Instant.parse("2023-01-01T00:00:00Z");
//         BigInteger expected = new BigInteger("123456789");
//         Converter mockConverter = mock(Converter.class);
//         // Mock the static conversion method.
//         instantConversionsMock.when(() -> InstantConversions.toBigInteger(eq(instant), any(Converter.class))).thenReturn(expected);
//         // WHEN
//         BigInteger actual = OffsetDateTimeConversions.toBigInteger(instant, mockConverter);
//         // THEN
//         assertEquals(expected, actual, "The returned BigInteger should be the one supplied by InstantConversions");
//         instantConversionsMock.verify(() -> InstantConversions.toBigInteger(eq(instant), eq(mockConverter)));
//     }

    /**
     * Verify that an {@link OffsetDateTime} is first converted to an {@link Instant}
     * (using the real {@code toInstant} implementation) and then delegated to
     * {@code InstantConversions.toBigInteger}.
     */
//     @Test
//     void testToBigIntegerFromOffsetDateTime() {
//         // GIVEN
//         OffsetDateTime offsetDateTime = OffsetDateTime.parse("2023-01-01T12:34:56+02:00");
//         // the instant that should be produced by toInstant
//         Instant expectedInstant = offsetDateTime.toInstant();
//         BigInteger expected = new BigInteger("987654321");
//         Converter mockConverter = mock(Converter.class);
//         // Mock the static conversion method for the instant derived from the OffsetDateTime.
//         instantConversionsMock.when(() -> InstantConversions.toBigInteger(eq(expectedInstant), any(Converter.class))).thenReturn(expected);
//         // WHEN
//         BigInteger actual = OffsetDateTimeConversions.toBigInteger(offsetDateTime, mockConverter);
//         // THEN
//         assertEquals(expected, actual, "The returned BigInteger should match the mocked value for the derived Instant");
//         instantConversionsMock.verify(() -> InstantConversions.toBigInteger(eq(expectedInstant), eq(mockConverter)));
//     }

//     @Test
//     void testNullConverterThrowsNPE() {
//         OffsetDateTime now = OffsetDateTime.now();
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toBigInteger(now, null), "Null converter should trigger NullPointerException");
//     }
}