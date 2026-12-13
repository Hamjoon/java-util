package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.*;
import java.sql.Timestamp;
import java.util.stream.Stream;
import java.time.format.DateTimeParseException;

class LocalDateConversions_toBigDecimal_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default options to create a Converter.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    /**
     * Supplies the arguments for {@link #toBigDecimal_successfulConversions(Object, BigDecimal, String)}.
     */
    static Stream<Arguments> successfulConversionProvider() {
        // 1. java.util.Date – 2021‑01‑01T00:00:00Z (epoch seconds 1609459200)
        Date date = Date.from(Instant.parse("2021-01-01T00:00:00Z"));
        BigDecimal expDate = new BigDecimal("1609459200");
        // 2. java.time.Instant with nanoseconds
        Instant instant = Instant.parse("2022-03-14T15:09:26.123456789Z");
        BigDecimal expInstant = new BigDecimal("1647264566.123456789");
        // 3. LocalDateTime (leap‑year day) – assume system default zone is UTC for reproducibility
        LocalDateTime ldt = LocalDateTime.of(2020, 2, 29, 23, 59, 59, 0);
        Instant expLdtInstant = ldt.atZone(ZoneOffset.UTC).toInstant();
        BigDecimal expLdt = new BigDecimal(String.valueOf(expLdtInstant.getEpochSecond()));
        // 4. ZonedDateTime in America/New_York (UTC‑05:00)
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 0, 0, 0, ZoneId.of("America/New_York"));
        // 2022‑01‑01T04:00:00Z
        Instant expZdtInstant = zdt.toInstant();
        BigDecimal expZdt = new BigDecimal("1641015600");
        // 5. OffsetDateTime with +02:00 offset
        OffsetDateTime odt = OffsetDateTime.parse("2023-07-04T12:30:15.500+02:00");
        // 2023‑07‑04T10:30:15.500Z
        Instant expOdtInstant = odt.toInstant();
        BigDecimal expOdt = new BigDecimal("1688485815.5");
        // 6. java.sql.Timestamp (nanosecond precision)
        Timestamp ts = Timestamp.from(Instant.parse("2020-06-01T08:15:30.250Z"));
        // Timestamp stores nanos separately; the Instant derived from it keeps the fraction.
        Instant expTsInstant = ts.toInstant();
        BigDecimal expTs = new BigDecimal("1590999330.25");
        // 7. ISO‑8601 string representation of an instant
        String isoString = "2022-11-30T14:45:00Z";
        Instant expStringInstant = Instant.parse(isoString);
        BigDecimal expString = new BigDecimal("1669829100");
        return Stream.of(Arguments.of(date, expDate, "java.util.Date representing 2021‑01‑01T00:00:00Z"), Arguments.of(instant, expInstant, "java.time.Instant with nanosecond precision"), Arguments.of(ldt, expLdt, "java.time.LocalDateTime (leap‑year day) interpreted as UTC"), Arguments.of(zdt, expZdt, "java.time.ZonedDateTime in America/New_York zone"), Arguments.of(odt, expOdt, "java.time.OffsetDateTime with +02:00 offset"), Arguments.of(ts, expTs, "java.sql.Timestamp preserving fractional seconds"), Arguments.of(isoString, expString, "ISO‑8601 String parsed to Instant"));
    }

    /**
     * Verify that a {@link Date} is correctly converted to a {@link BigDecimal}
     * representing the number of seconds (including fractional part) since the epoch.
     */
    @Test
    void toBigDecimal_fromDate_returnsExpectedBigDecimal() {
        // GIVEN
        // 1 500 ms = 1.5 seconds after the epoch.
        Date date = new Date(1_500L);
        Instant expectedInstant = Instant.ofEpochMilli(date.getTime());
        // Build the expected BigDecimal: seconds + nanos/1_000_000_000
        BigDecimal expected = BigDecimal.valueOf(expectedInstant.getEpochSecond()).add(BigDecimal.valueOf(expectedInstant.getNano(), 9));
        // WHEN
        BigDecimal actual = LocalDateConversions.toBigDecimal(date, converter);
        // THEN
        assertNotNull(actual, "Result should not be null for a non‑null source");
        assertEquals(0, expected.compareTo(actual), () -> "Expected BigDecimal " + expected + " but got " + actual);
    }

    /**
     * Verify that a {@code null} source yields {@code null} as the result.
     */
    @Test
    void toBigDecimal_fromNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        BigDecimal result = LocalDateConversions.toBigDecimal(source, converter);
        // THEN
        assertNull(result, "Converting null should return null");
    }

    /**
     * Verify conversion of a {@link java.time.LocalDate} to {@link BigDecimal}.
     * The {@link Converter} interprets a {@code LocalDate} as the start of the day
     * in the system default zone (which ultimately becomes an {@link Instant}).
     */
    @Test
    void toBigDecimal_fromLocalDate_returnsExpectedBigDecimal() {
        // GIVEN
        java.time.LocalDate localDate = java.time.LocalDate.of(2020, 1, 1);
        // The Converter will turn this into an Instant at start of day in the default zone.
        Instant expectedInstant = localDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant();
        BigDecimal expected = BigDecimal.valueOf(expectedInstant.getEpochSecond()).add(BigDecimal.valueOf(expectedInstant.getNano(), 9));
        // WHEN
        BigDecimal actual = LocalDateConversions.toBigDecimal(localDate, converter);
        // THEN
        assertNotNull(actual);
        assertEquals(0, expected.compareTo(actual), () -> "Expected " + expected + " but got " + actual);
    }

    /**
     * Parameterised test that verifies conversion from a variety of source
     * objects to {@link BigDecimal}.  The expected value is calculated from the
     * {@link Instant} that the source should be mapped to.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successfulConversionProvider")
    void toBigDecimal_successfulConversions(Object source, BigDecimal expected, String description) {
        // WHEN
        BigDecimal actual = LocalDateConversions.toBigDecimal(source, converter);
        // THEN
        assertNotNull(actual, "Result should not be null for source: " + description);
        assertEquals(0, expected.compareTo(actual), () -> "Incorrect conversion for " + description + ". Expected " + expected + " but got " + actual);
    }

    @Test
    void toBigDecimal_nullSource_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toBigDecimal(source, converter), "A null source should trigger NullPointerException");
    }

    @Test
    void toBigDecimal_nullConverter_throwsNullPointerException() {
        // GIVEN
        Object source = new Date();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toBigDecimal(source, null), "A null Converter should trigger NullPointerException");
    }

    @Test
    void toBigDecimal_unsupportedType_throwsIllegalArgumentException() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toBigDecimal(source, converter), "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void toBigDecimal_invalidMonthString_throwsDateTimeParseException() {
        // GIVEN
        String source = "2022-13-01T00:00:00Z";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> LocalDateConversions.toBigDecimal(source, converter), "Invalid month in ISO‑8601 string should cause DateTimeParseException");
    }

    @Test
    void toBigDecimal_malformedString_throwsDateTimeParseException() {
        // GIVEN
        String source = "not-a-date-time";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> LocalDateConversions.toBigDecimal(source, converter), "Malformed date‑time string should cause DateTimeParseException");
    }
}