package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toLong_Test {

    /**
     * Converter used for all tests – created once for the whole test run.
     */
    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; instantiate via an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /* --------------------------------------------------------------------- */
    static Stream<Arguments> successfulConversionProvider() {
        // 2021‑06‑01 12:00:00 UTC → epoch milli
        long epoch = 1_622_548_800_000L;
        return Stream.of(// Instant
        Arguments.of("Instant → epoch milli", Instant.ofEpochMilli(epoch), epoch), // java.util.Date
        Arguments.of("Date → epoch milli", new Date(epoch), epoch), // java.sql.Timestamp
        Arguments.of("Timestamp → epoch milli", Timestamp.valueOf("2021-06-01 12:00:00"), epoch), // Long wrapper
        Arguments.of("Long → epoch milli", Long.valueOf(epoch), epoch), // String numeric (no whitespace)
        Arguments.of("String numeric → epoch milli", "1622548800000", epoch), // LocalDateTime (interpreted as UTC)
        Arguments.of("LocalDateTime → epoch milli (UTC)", LocalDateTime.of(2021, 6, 1, 12, 0, 0), epoch), // LocalDate (start of day UTC)
        Arguments.of("LocalDate → epoch milli (start of day UTC)", LocalDate.of(2021, 6, 1), 1_622_505_600_000L), // ZonedDateTime (UTC)
        Arguments.of("ZonedDateTime → epoch milli (UTC)", ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC), epoch), // OffsetDateTime (UTC)
        Arguments.of("OffsetDateTime → epoch milli (UTC)", OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC), epoch), // YearMonth (first day of month start of day UTC)
        Arguments.of("YearMonth → epoch milli (first day start of day UTC)", YearMonth.of(2021, 6), 1_622_505_600_000L), // Year (Jan 1 start of day UTC)
        Arguments.of("Year → epoch milli (Jan 1 start of day UTC)", Year.of(2021), 1_609_459_200_000L), // Calendar (UTC, set to epoch)
        Arguments.of("Calendar → epoch milli (UTC)", utcCalendarWithMillis(epoch), epoch), // BigDecimal (exact long value)
        Arguments.of("BigDecimal → epoch milli", BigDecimal.valueOf(epoch), epoch), // BigInteger (exact long value)
        Arguments.of("BigInteger → epoch milli", BigInteger.valueOf(epoch), epoch), // AtomicLong
        Arguments.of("AtomicLong → epoch milli", new AtomicLong(epoch), epoch), // String with leading/trailing whitespace
        Arguments.of("String with whitespace → epoch milli", " 1622548800000 ", epoch), // Negative numeric String
        Arguments.of("Negative numeric String → epoch milli", "-1000", -1000L), // Double (exact integer value)
        Arguments.of("Double (exact integer) → epoch milli", Double.valueOf(1_622_548_800_000.0), epoch));
    }

    /**
     * Helper that creates a {@link Calendar} in UTC set to the supplied epoch millis.
     */
    private static Calendar utcCalendarWithMillis(long millis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(millis);
        return cal;
    }

    /* --------------------------------------------------------------------- */
    static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Null source – per JSON spec expects NullPointerException
        Arguments.of("Null source → NPE", null, converter, NullPointerException.class), // Null converter – regardless of valid source
        Arguments.of("Null converter → NPE", Instant.ofEpochMilli(1622548800000L), null, NullPointerException.class), // Unsupported Boolean
        Arguments.of("Boolean → IllegalArgumentException", Boolean.TRUE, converter, IllegalArgumentException.class), // Unsupported Character
        Arguments.of("Character → IllegalArgumentException", Character.valueOf('a'), converter, IllegalArgumentException.class), // Unsupported Float wrapper
        Arguments.of("Float → IllegalArgumentException", Float.valueOf(1.23f), converter, IllegalArgumentException.class), // Arbitrary Object
        Arguments.of("Object → IllegalArgumentException", new Object(), converter, IllegalArgumentException.class), // Non‑numeric String
        Arguments.of("Non‑numeric String → IllegalArgumentException", "notANumber", converter, IllegalArgumentException.class), // Empty String
        Arguments.of("Empty String → IllegalArgumentException", "", converter, IllegalArgumentException.class), // Whitespace‑only String
        Arguments.of("Whitespace‑only String → IllegalArgumentException", "   ", converter, IllegalArgumentException.class), // Mixed alphanumeric String
        Arguments.of("Mixed String → IllegalArgumentException", "123abc", converter, IllegalArgumentException.class), // BigDecimal overflow
        Arguments.of("BigDecimal overflow → IllegalArgumentException", BigDecimal.valueOf(Long.MAX_VALUE).add(BigDecimal.ONE), converter, IllegalArgumentException.class), // BigInteger overflow
        Arguments.of("BigInteger overflow → IllegalArgumentException", BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE), converter, IllegalArgumentException.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toLong_fromInstant_returnsEpochMilli() {
        Instant instant = Instant.ofEpochMilli(1_620_640_215_123L);
        long result = LocalDateTimeConversions.toLong(instant, converter);
        assertEquals(instant.toEpochMilli(), result, "toLong should return the same epoch milli as the source Instant");
    }

    @Test
    void toLong_fromLocalDateTime_returnsEpochMilli_usingUTC() {
        // Create a LocalDateTime that corresponds to a known epoch milli in UTC.
        LocalDateTime ldt = LocalDateTime.ofInstant(Instant.ofEpochMilli(1_620_640_215_123L), ZoneOffset.UTC);
        long result = LocalDateTimeConversions.toLong(ldt, converter);
        assertEquals(1_620_640_215_123L, result, "toLong should correctly convert a LocalDateTime (interpreted as UTC) to epoch milli");
    }

    @Test
    void toLong_fromDate_returnsEpochMilli() {
        Date date = new Date(1_620_640_215_123L);
        long result = LocalDateTimeConversions.toLong(date, converter);
        assertEquals(date.getTime(), result, "toLong should return the same epoch milli as the source java.util.Date");
    }

    @Test
    void toLong_fromStringNumber_returnsParsedEpochMilli() {
        String epochString = "1620640215123";
        long result = LocalDateTimeConversions.toLong(epochString, converter);
        assertEquals(1_620_640_215_123L, result, "toLong should parse a numeric String into the corresponding epoch milli");
    }

    @Test
    void toLong_fromMapWithTimeKey_returnsEpochMilli() {
        // The Converter recognises a map with a "time" key for date/time conversions.
        Map<String, Object> map = Map.of("time", 1_620_640_215_123L);
        long result = LocalDateTimeConversions.toLong(map, converter);
        assertEquals(1_620_640_215_123L, result, "toLong should extract the 'time' entry from a Map and convert it to epoch milli");
    }

    @Test
    void toLong_fromNull_returnsZero() {
        // According to earlier test expectations, null source yields 0 for numeric primitives.
        long result = LocalDateTimeConversions.toLong(null, converter);
        assertEquals(0L, result, "toLong should return 0 when the source object is null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    void toLong_successful(String description, Object from, long expected) {
        long actual = LocalDateTimeConversions.toLong(from, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionConversionProvider")
    void toLong_throwsException(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateTimeConversions.toLong(from, conv), description);
    }
}
