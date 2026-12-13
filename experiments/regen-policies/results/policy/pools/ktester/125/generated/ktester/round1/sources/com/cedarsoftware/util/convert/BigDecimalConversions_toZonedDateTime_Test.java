package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.*;
import java.math.*;
import java.sql.Timestamp;
import java.util.stream.Stream;
import java.time.temporal.ChronoUnit;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toZonedDateTime_Test {

    /**
     * Converter used for all tests.
     */
    private Converter converter;

    /**
     * The ZoneId we force the converter to use – UTC makes assertions deterministic.
     */
    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Use a mocked Converter that returns a ConverterOptions with the desired zone.
        converter = mockConverter(TEST_ZONE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        converter = null;
    }

    /* ---------------------------------------------------------------------- */
//     private static Converter mockConverter(ZoneId zone) {
//         ConverterOptions options = mock(ConverterOptions.class);
//         when(options.getZoneId()).thenReturn(zone);
//         Converter conv = mock(Converter.class);
//         when(conv.getOptions()).thenReturn(options);
//         return conv;
//     }

    /* ---------------------------------------------------------------------- */
    private static Stream<Arguments> successfulConversionsProvider() {
        return Stream.of(// Instant → UTC
        Arguments.of(Instant.parse("2023-03-15T10:20:30.123Z"), ZoneId.of("UTC"), "2023-03-15T10:20:30.123Z[UTC]", "Instant is passed directly; should keep same instant in UTC."), // java.util.Date → America/New_York
        Arguments.of(Date.from(Instant.parse("2022-12-01T08:15:00Z")), ZoneId.of("America/New_York"), "2022-12-01T03:15:00-05:00[America/New_York]", "Date converted to Instant then expressed in New York zone."), // GregorianCalendar → Asia/Tokyo
        Arguments.of(GregorianCalendar.from(ZonedDateTime.of(2021, 5, 10, 14, 30, 0, 0, ZoneId.of("Europe/Paris"))), ZoneId.of("Asia/Tokyo"), "2021-05-10T21:30:00+09:00[Asia/Tokyo]", "Calendar → Instant → Tokyo zone."), // Long epoch seconds → UTC
        Arguments.of(Long.valueOf(1672531199L), ZoneId.of("UTC"), "2023-01-01T00:59:59Z[UTC]", "Long epoch seconds converted to Instant in UTC."), // BigDecimal with fractional seconds → UTC
        Arguments.of(new BigDecimal("1672531199.456"), ZoneId.of("UTC"), "2023-01-01T00:59:59.456Z[UTC]", "BigDecimal split into seconds & nanos, kept in UTC."), // ISO‑8601 string with offset → Europe/London
        Arguments.of("2020-06-30T12:45:30+02:00", ZoneId.of("Europe/London"), "2020-06-30T11:45:30Z[Europe/London]", "String with offset parsed to Instant then expressed in London."), // LocalDateTime → Europe/Berlin
        Arguments.of(LocalDateTime.of(2021, 12, 25, 15, 30, 0), ZoneId.of("Europe/Berlin"), "2021-12-25T15:30:00+01:00[Europe/Berlin]", "LocalDateTime interpreted in Berlin zone."), // OffsetDateTime → UTC
        Arguments.of(OffsetDateTime.parse("2022-07-04T10:00:00-04:00"), ZoneId.of("UTC"), "2022-07-04T14:00:00Z[UTC]", "OffsetDateTime converted to Instant then to UTC."), // ZonedDateTime (Los Angeles) → Asia/Kolkata
        Arguments.of(ZonedDateTime.of(2023, 3, 1, 5, 0, 0, 0, ZoneId.of("America/Los_Angeles")), ZoneId.of("Asia/Kolkata"), "2023-03-01T18:30:00+05:30[Asia/Kolkata]", "ZonedDateTime from LA re‑zoned to Kolkata."), // Timestamp with nanoseconds → UTC
        Arguments.of(Timestamp.from(Instant.parse("2020-01-01T00:00:00.123456789Z")), ZoneId.of("UTC"), "2020-01-01T00:00:00.123456789Z[UTC]", "Timestamp preserves nanosecond fraction in UTC."), // BigInteger epoch seconds → UTC
        Arguments.of(new BigInteger("1672531199"), ZoneId.of("UTC"), "2023-01-01T00:59:59Z[UTC]", "BigInteger interpreted as epoch seconds in UTC."), // Double with fractional seconds → UTC
        Arguments.of(Double.valueOf(1672531199.456), ZoneId.of("UTC"), "2023-01-01T00:59:59.456Z[UTC]", "Double split into seconds & nanos, result in UTC."), // String without offset → America/New_York
        Arguments.of("2022-11-05T08:15:00", ZoneId.of("America/New_York"), "2022-11-05T08:15:00-05:00[America/New_York]", "Local date‑time string interpreted in New York zone."));
    }

    /* ---------------------------------------------------------------------- */
//     private static Stream<Arguments> errorCasesProvider() {
//         return Stream.of(// null source → NPE
//         Arguments.of(null, mockConverter(TEST_ZONE), NullPointerException.class, "null source should trigger NullPointerException"), // unsupported Boolean → ConversionException
//         Arguments.of(Boolean.TRUE, mockConverter(TEST_ZONE), ConversionException.class, "Unsupported Boolean should cause ConversionException"), // null converter → NPE
//         Arguments.of(Instant.parse("2023-03-15T10:20:30Z"), null, NullPointerException.class, "Null converter argument should trigger NullPointerException"), // converter with null zoneId → NPE (atZone(null))
//         Arguments.of(Instant.parse("2023-03-15T10:20:30Z"), mockConverter(null), NullPointerException.class, "Converter returning null ZoneId should cause NullPointerException"), // malformed string → ConversionException
//         Arguments.of("not-a-valid-date-time", mockConverter(TEST_ZONE), ConversionException.class, "Invalid date‑time string should cause ConversionException"), // Double.NaN → ConversionException
//         Arguments.of(Double.NaN, mockConverter(TEST_ZONE), ConversionException.class, "NaN Double cannot be converted to Instant"), // LocalDate (no time) → ConversionException
//         Arguments.of(LocalDate.of(2022, 5, 10), mockConverter(TEST_ZONE), ConversionException.class, "LocalDate lacks time component, conversion should fail"), // LocalTime (no date) → ConversionException
//         Arguments.of(LocalTime.of(14, 30, 0), mockConverter(TEST_ZONE), ConversionException.class, "LocalTime lacks date component, conversion should fail"));
//     }

    /**
     * Verify that an {@link Instant} is converted to a {@link ZonedDateTime}
     * with the same instant and the converter's zone.
     */
    @Test
    void toZonedDateTime_fromInstant() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        ZonedDateTime expected = now.atZone(TEST_ZONE);
        ZonedDateTime actual = BigDecimalConversions.toZonedDateTime(now, converter);
        assertEquals(expected, actual, "ZonedDateTime derived from Instant should match expected zone and instant");
    }

    /**
     * Verify that a {@link Date} (java.util) is converted correctly.
     */
    @Test
    void toZonedDateTime_fromDate() {
        Date date = new Date();
        Instant instant = date.toInstant();
        ZonedDateTime expected = instant.atZone(TEST_ZONE);
        ZonedDateTime actual = BigDecimalConversions.toZonedDateTime(date, converter);
        assertEquals(expected, actual, "ZonedDateTime derived from Date should match expected zone and instant");
    }

    /**
     * Verify that a {@link java.sql.Timestamp} is converted correctly.
     */
    @Test
    void toZonedDateTime_fromTimestamp() {
        Timestamp ts = Timestamp.from(Instant.now().truncatedTo(ChronoUnit.MILLIS));
        Instant instant = ts.toInstant();
        ZonedDateTime expected = instant.atZone(TEST_ZONE);
        ZonedDateTime actual = BigDecimalConversions.toZonedDateTime(ts, converter);
        assertEquals(expected, actual, "ZonedDateTime derived from Timestamp should match expected zone and instant");
    }

    /**
     * Verify that a {@link LocalDateTime} is interpreted as being in the converter's zone.
     */
    @Test
    void toZonedDateTime_fromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 12, 30, 45);
        ZonedDateTime expected = ldt.atZone(TEST_ZONE);
        ZonedDateTime actual = BigDecimalConversions.toZonedDateTime(ldt, converter);
        assertEquals(expected, actual, "ZonedDateTime derived from LocalDateTime should be placed in the converter's zone");
    }

    /**
     * Verify that {@code null} input returns {@code null} (consistent with Converter's null handling).
     */
    @Test
    void toZonedDateTime_nullInput() {
        assertNull(BigDecimalConversions.toZonedDateTime(null, converter), "Conversion of null should return null");
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("successfulConversionsProvider")
    void toZonedDateTime_successful(Object from, ZoneId zone, String expectedZdtString, String description) {
        // Arrange
        Converter conv = mockConverter(zone);
        ZonedDateTime expected = ZonedDateTime.parse(expectedZdtString);
        // Act
        ZonedDateTime actual = BigDecimalConversions.toZonedDateTime(from, conv);
        // Assert
        assertEquals(expected, actual, description);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("errorCasesProvider")
    void toZonedDateTime_error(Object from, Converter converter, Class<? extends Throwable> exceptionClass, String description) {
        // Act & Assert
        assertThrows(exceptionClass, () -> BigDecimalConversions.toZonedDateTime(from, converter), description);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void toZonedDateTime_fromInstant_simple() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Converter conv = mockConverter(TEST_ZONE);
        ZonedDateTime expected = now.atZone(TEST_ZONE);
        ZonedDateTime actual = BigDecimalConversions.toZonedDateTime(now, conv);
        assertEquals(expected, actual);
    }
}