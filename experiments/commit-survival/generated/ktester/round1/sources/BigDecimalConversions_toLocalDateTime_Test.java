package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toLocalDateTime_Test {

    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // Initialise a Converter with default options.
        // ConverterOptions is abstract; create an anonymous concrete instance.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    /**
     * Parses an ISO‑8601 date‑time string (with optional nanos) into a {@link LocalDateTime}.
     */
    private static LocalDateTime parse(String iso) {
        return LocalDateTime.parse(iso);
    }

    /**
     * Provides a {@link Calendar} instance set to the given epoch‑millis in the supplied zone.
     */
    private static Calendar calendarAt(long epochMilli, ZoneId zone) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zone));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    private static Stream<Arguments> validUtcConversions() {
        return Stream.of(// ZonedDateTime (UTC)
        Arguments.of(ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC")), "2023-05-10T15:30:45", "When the source object is already a ZonedDateTime, toLocalDateTime should return its LocalDateTime component unchanged."), // OffsetDateTime (+02:00)
        Arguments.of(OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.ofHours(2)), "2023-05-10T13:30:45", "OffsetDateTime is first converted to an instant, then to a ZonedDateTime in UTC; the resulting LocalDateTime reflects the UTC time (offset subtracted)."), // Instant
        Arguments.of(Instant.ofEpochSecond(1620000000L), "2021-05-03T00:00:00", "Instant is interpreted as an epoch second in UTC and converted to the corresponding LocalDateTime."), // java.util.Date (milliseconds)
        Arguments.of(new Date(1620000000000L), "2021-05-03T00:00:00", "java.util.Date (milliseconds since epoch) is converted to UTC ZonedDateTime, then to LocalDateTime."), // java.sql.Timestamp with nanos
        Arguments.of(Timestamp.valueOf("2021-05-03 12:34:56.789"), "2021-05-03T12:34:56.789", "SQL Timestamp is treated as an instant in the default zone (UTC for the test) and converted to LocalDateTime preserving nanoseconds."), // Long epoch seconds
        Arguments.of(Long.valueOf(1620000000L), "2021-05-03T00:00:00", "Long interpreted as epoch seconds (UTC) is converted to the matching LocalDateTime."), // ISO‑8601 string with trailing 'Z'
        Arguments.of("2021-05-03T00:00:00Z", "2021-05-03T00:00:00", "ISO‑8601 string with a trailing 'Z' (UTC) is parsed to an Instant and then to LocalDateTime."), // Calendar in UTC
        Arguments.of(calendarAt(1620000000000L, ZoneId.of("UTC")), "2021-05-03T00:00:00", "Calendar instance with UTC timezone is converted to a ZonedDateTime and then to LocalDateTime."), // BigDecimal with fractional seconds
        Arguments.of(new BigDecimal("1620000000.123456789"), "2021-05-03T00:00:00.123456789", "BigDecimal representing seconds with fractional nanoseconds is split into whole seconds and nanos, then converted to LocalDateTime."));
    }

    private static Stream<Arguments> validNonUtcConversions() {
        return Stream.of(// ZonedDateTime America/New_York (UTC‑4 on 2023‑05‑10)
        Arguments.of(ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("America/New_York")), "2023-05-10T19:30:45", "ZonedDateTime in America/New_York (UTC‑4) is converted to UTC first; the resulting LocalDateTime reflects the UTC instant."), // OffsetDateTime -05:00
        Arguments.of(OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.ofHours(-5)), "2023-05-10T20:30:45", "OffsetDateTime with a negative offset (‑05:00) is normalised to UTC before extracting the LocalDateTime component."), // Calendar in America/Los_Angeles (same instant as UTC)
        Arguments.of(calendarAt(1620000000000L, ZoneId.of("America/Los_Angeles")), "2021-05-03T00:00:00", "A Calendar created in the Pacific time‑zone but holding the same instant is converted to UTC and then to LocalDateTime."), // BigInteger epoch seconds
        Arguments.of(BigInteger.valueOf(1620000000L), "2021-05-03T00:00:00", "BigInteger is treated like a Long representing epoch seconds; conversion yields the corresponding UTC LocalDateTime."), // ISO‑8601 string with positive offset
        Arguments.of("2021-05-03T12:34:56+02:00", "2021-05-03T10:34:56", "ISO‑8601 string with a positive offset is first parsed to an OffsetDateTime, normalised to UTC, and then the LocalDateTime part is returned."), // ISO‑8601 string without zone (interpreted in default zone, which is UTC for tests)
        Arguments.of("2021-05-03T12:34:56", "2021-05-03T12:34:56", "ISO‑8601 string without zone information is interpreted as a LocalDateTime in the default zone (UTC for the test) and returned unchanged."));
    }

    private static Stream<Arguments> invalidStringFormats() {
        return Stream.of(Arguments.of("2021-13-01T00:00:00Z", DateTimeParseException.class, "Month value 13 is invalid; parsing should fail."), Arguments.of("2021-05-03T25:00:00Z", DateTimeParseException.class, "Hour value 25 exceeds the valid range; parsing must fail."), Arguments.of("not-a-date", DateTimeParseException.class, "A completely non‑date string cannot be parsed."), Arguments.of("2021-05-03T12:34:56+25:00", DateTimeParseException.class, "Offset +25:00 is outside the allowed range; parsing must fail."));
    }

    @Test
    void toLocalDateTime_givenZonedDateTime_returnsItsLocalDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(zdt, converter);
        assertEquals(zdt.toLocalDateTime(), result, "The conversion should strip the zone information and return the same local date‑time.");
    }

    @Test
    void toLocalDateTime_givenLocalDateTime_returnsSameInstance() {
        LocalDateTime ldt = LocalDateTime.of(2022, Month.DECEMBER, 31, 23, 59, 59);
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(ldt, converter);
        assertEquals(ldt, result, "When the source is already a LocalDateTime, the conversion should be a no‑op.");
    }

    @Test
    void toLocalDateTime_givenBigDecimalEpochSeconds_returnsCorrectLocalDateTime() {
        // 1622505600 seconds since the epoch = 2021‑06‑01T00:00:00Z
        BigDecimal epochSeconds = new BigDecimal("1622505600");
        ZoneId utc = ZoneId.of("UTC");
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochSecond(1622505600L), utc);
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(epochSeconds, converter);
        assertEquals(expected, result, "A BigDecimal representing epoch seconds should be converted to the corresponding LocalDateTime in UTC.");
    }

    @Test
    void toLocalDateTime_givenDate_returnsLocalDateTimeInSystemDefaultZone() {
        Instant instant = Instant.parse("2020-01-01T12:00:00Z");
        Date date = Date.from(instant);
        ZoneId systemZone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, systemZone);
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(date, converter);
        assertEquals(expected, result, "Conversion from java.util.Date should respect the system default time‑zone.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validUtcConversions")
    void toLocalDateTime_validUtcConversions(Object from, String expectedIso, String description) {
        LocalDateTime expected = parse(expectedIso);
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validNonUtcConversions")
    void toLocalDateTime_validNonUtcConversions(Object from, String expectedIso, String description) {
        LocalDateTime expected = parse(expectedIso);
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(from, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void toLocalDateTime_zeroEpochSeconds_returnsEpoch() {
        Long zero = Long.valueOf(0L);
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(zero, converter);
        assertEquals(expected, result, "Zero epoch seconds should map to the Unix epoch LocalDateTime.");
    }

    @Test
    void toLocalDateTime_longMaxValue_throwsDateTimeException() {
        Long max = Long.valueOf(Long.MAX_VALUE);
        Executable exec = () -> BigDecimalConversions.toLocalDateTime(max, converter);
        assertThrows(DateTimeException.class, exec, "Epoch seconds larger than the range supported by LocalDateTime must cause a DateTimeException.");
    }

    @Test
    void toLocalDateTime_bigDecimalMaxNanos_preservesNanoseconds() {
        BigDecimal bd = new BigDecimal("1620000000.999999999");
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochSecond(1620000000L, 999_999_999L), ZoneOffset.UTC);
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(bd, converter);
        assertEquals(expected, result, "BigDecimal with maximum nanosecond precision should be correctly split into seconds and nanos.");
    }

//     @Test
//     void toLocalDateTime_booleanInput_throwsConversionException() {
//         assertThrows(ConversionException.class, () -> BigDecimalConversions.toLocalDateTime(Boolean.TRUE, converter), "Unsupported source type (Boolean) should result in a ConversionException.");
//     }

    @Test
    void toLocalDateTime_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toLocalDateTime(null, converter), "Passing a null source object must raise a NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidStringFormats")
    void toLocalDateTime_invalidStringFormats(String input, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> BigDecimalConversions.toLocalDateTime(input, converter), description);
    }

//     @Test
//     void toLocalDateTime_uuidInput_throwsConversionException() {
//         UUID uuid = new UUID(0L, 0L);
//         assertThrows(ConversionException.class, () -> BigDecimalConversions.toLocalDateTime(uuid, converter), "UUID is not a supported source type for LocalDateTime conversion.");
//     }

//     @Test
//     void toLocalDateTime_floatInput_throwsConversionException() {
//         Float f = Float.valueOf(1.23f);
//         assertThrows(ConversionException.class, () -> BigDecimalConversions.toLocalDateTime(f, converter), "Floating‑point numbers are not handled by the conversion logic.");
//     }

//     @Test
//     void toLocalDateTime_doubleInput_throwsConversionException() {
//         Double d = Double.valueOf(1.23);
//         assertThrows(ConversionException.class, () -> BigDecimalConversions.toLocalDateTime(d, converter), "Double values are unsupported for LocalDateTime conversion.");
//     }

    @Test
    void toLocalDateTime_instantMax_throwsDateTimeException() {
        assertThrows(DateTimeException.class, () -> BigDecimalConversions.toLocalDateTime(Instant.MAX, converter), "Instant.MAX is far beyond the range that LocalDateTime can represent.");
    }

    @Test
    void toLocalDateTime_dateMaxValue_throwsDateTimeException() {
        Date maxDate = new Date(Long.MAX_VALUE);
        assertThrows(DateTimeException.class, () -> BigDecimalConversions.toLocalDateTime(maxDate, converter), "A java.util.Date with the maximum long value overflows the epoch‑second range accepted by LocalDateTime.");
    }

    @Test
    void toLocalDateTime_bigDecimalTooLarge_throwsDateTimeException() {
        // > Long.MAX_VALUE
        BigDecimal huge = new BigDecimal("9223372036854775808");
        assertThrows(DateTimeException.class, () -> BigDecimalConversions.toLocalDateTime(huge, converter), "BigDecimal representing epoch seconds larger than Long.MAX_VALUE cannot be converted.");
    }
}