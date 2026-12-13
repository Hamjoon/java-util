package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Stream;
import java.time.format.DateTimeParseException;
// <-- added import for Mockito
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toLocalDateTime_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use a mock Converter because the concrete ConverterOptions class is abstract.
        converter = Mockito.mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        // 1. Instant (UTC)
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        LocalDateTime ldtInstant = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        // 2. java.util.Date
        Date date = Date.from(instant);
        LocalDateTime ldtDate = ldtInstant;
        // 3. java.sql.Timestamp
        Timestamp ts = Timestamp.valueOf("2023-03-15 12:34:56");
        LocalDateTime ldtTimestamp = LocalDateTime.of(2023, 3, 15, 12, 34, 56);
        // 4. ZonedDateTime in UTC
        ZonedDateTime zdtUtc = ZonedDateTime.of(2023, 3, 15, 12, 34, 56, 0, ZoneId.of("UTC"));
        LocalDateTime ldtZdt = LocalDateTime.of(2023, 3, 15, 12, 34, 56);
        // 5. OffsetDateTime +02:00 (should drop offset)
        OffsetDateTime odtPlus2 = OffsetDateTime.parse("2023-03-15T12:34:56+02:00");
        LocalDateTime ldtOdt = LocalDateTime.of(2023, 3, 15, 10, 34, 56);
        // 6. LocalDateTime (already a LocalDateTime)
        LocalDateTime ldtAlready = LocalDateTime.of(2023, 3, 15, 12, 34, 56);
        // 7. Calendar set to UTC
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MARCH, 15, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);
        LocalDateTime ldtCal = LocalDateTime.of(2023, 3, 15, 12, 34, 56);
        // 8. Long epoch‑millis
        // corresponds to 2023‑03‑15T12:34:56Z
        Long epochMilli = 1678887296000L;
        LocalDateTime ldtLong = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneOffset.UTC);
        // 9. ISO‑8601 string
        String isoString = "2023-03-15T12:34:56Z";
        LocalDateTime ldtString = LocalDateTime.of(2023, 3, 15, 12, 34, 56);
        // 10. BigDecimal epoch seconds
        BigDecimal bdSeconds = BigDecimal.valueOf(1678887296.000);
        LocalDateTime ldtBigDecimal = LocalDateTime.ofInstant(Instant.ofEpochSecond(bdSeconds.longValue()), ZoneOffset.UTC);
        return Stream.of(Arguments.of(instant, ldtInstant, "Convert an Instant (UTC) to LocalDateTime"), Arguments.of(date, ldtDate, "Convert a java.util.Date to LocalDateTime"), Arguments.of(ts, ldtTimestamp, "Convert a java.sql.Timestamp to LocalDateTime"), Arguments.of(zdtUtc, ldtZdt, "Convert a ZonedDateTime in UTC to LocalDateTime"), Arguments.of(odtPlus2, ldtOdt, "Convert an OffsetDateTime with +02:00 offset to LocalDateTime"), Arguments.of(ldtAlready, ldtAlready, "Pass-through when source is already a LocalDateTime"), Arguments.of(cal, ldtCal, "Convert a Calendar set to UTC to LocalDateTime"), Arguments.of(epochMilli, ldtLong, "Convert epoch‑millisecond Long to LocalDateTime"), Arguments.of(isoString, ldtString, "Convert an ISO‑8601 string to LocalDateTime"), Arguments.of(bdSeconds, ldtBigDecimal, "Convert a BigDecimal epoch seconds to LocalDateTime"));
    }

    @Test
    void shouldConvertFromInstant() {
        // GIVEN
        Instant instant = Instant.parse("2023-03-15T10:20:30.123Z");
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(instant, converter);
        // THEN
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertFromZonedDateTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2022, 5, 10, 12, 30, 45, 0, ZoneId.of("America/New_York"));
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(zdt, converter);
        // THEN
        // The conversion should drop the zone but keep the same local fields
        assertEquals(zdt.toLocalDateTime(), result);
    }

    @Test
    void shouldConvertFromOffsetDateTime() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(odt, converter);
        // THEN
        assertEquals(odt.toLocalDateTime(), result);
    }

    @Test
    void shouldConvertFromDate() {
        // GIVEN
        Instant instant = Instant.parse("2020-01-01T00:00:00Z");
        Date date = Date.from(instant);
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(date, converter);
        // THEN
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertFromLongEpochMilli() {
        // GIVEN
        // corresponds to 2020‑09‑13T12:26:40Z
        long epochMilli = 1_600_000_000_000L;
        Instant instant = Instant.ofEpochMilli(epochMilli);
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(epochMilli, converter);
        // THEN
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertFromMapContainingInstant() {
        // GIVEN
        Instant instant = Instant.parse("2022-08-20T15:45:00Z");
        Map<String, Object> map = new LinkedHashMap<>();
        // MapConversions expects the key "time" (epoch‑millis) for date/time types
        map.put("time", instant.toEpochMilli());
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(map, converter);
        // THEN
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(source, converter);
        // THEN
        assertNull(result);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void shouldConvertValidInputs(Object from, LocalDateTime expected, String description) {
        // WHEN
        LocalDateTime result = InstantConversions.toLocalDateTime(from, converter);
        // THEN
        assertEquals(expected, result, description);
    }

    @Test
    void shouldThrowWhenSourceIsUnsupportedType_Boolean() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> InstantConversions.toLocalDateTime(source, converter), "Unsupported source type (Boolean) should cause IllegalArgumentException");
    }

    @Test
    void shouldThrowWhenStringIsNotParseable() {
        // GIVEN
        String badString = "not-a-date";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> InstantConversions.toLocalDateTime(badString, converter), "Non‑parseable string should cause DateTimeParseException");
    }

    @Test
    void shouldThrowWhenConverterIsNull() {
        // GIVEN
        Instant instant = Instant.now();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toLocalDateTime(instant, null), "Null converter argument should cause NullPointerException");
    }

    @Test
    void shouldThrowWhenMapMissingInstantKey() {
        // GIVEN
        Map<String, Object> map = Map.of("foo", "2023-03-15T12:34:56Z");
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> InstantConversions.toLocalDateTime(map, converter), "Map without required INSTANT key should cause IllegalArgumentException");
    }

    @Test
    void shouldThrowWhenMapInstantValueIsInvalidString() {
        // GIVEN
        Map<String, Object> map = Map.of(MapConversions.INSTANT, "not-an-instant");
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> InstantConversions.toLocalDateTime(map, converter), "Map containing non‑parsable instant string should cause DateTimeParseException");
    }

    @Test
    void shouldThrowWhenBigIntegerExceedsLongRange() {
        // GIVEN
        // Long.MAX_VALUE + 1
        BigInteger tooBig = new BigInteger("9223372036854775808");
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> InstantConversions.toLocalDateTime(tooBig, converter), "Numeric value exceeding Long.MAX_VALUE should cause DateTimeException");
    }

    @Test
    void shouldThrowWhenSqlDateProvided() {
        // GIVEN
        java.sql.Date sqlDate = java.sql.Date.valueOf("2023-03-15");
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> InstantConversions.toLocalDateTime(sqlDate, converter), "java.sql.Date lacks time component, should cause DateTimeException");
    }

    @Test
    void shouldThrowWhenLocalDateProvided() {
        // GIVEN
        LocalDate localDate = LocalDate.of(2023, 3, 15);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> InstantConversions.toLocalDateTime(localDate, converter), "LocalDate lacks time information, should cause DateTimeException");
    }

    @Test
    void shouldThrowWhenLocalTimeProvided() {
        // GIVEN
        LocalTime localTime = LocalTime.of(12, 34, 56);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> InstantConversions.toLocalDateTime(localTime, converter), "LocalTime lacks date information, should cause DateTimeException");
    }

    @Test
    void shouldThrowWhenSourceIsUnsupportedType_UUID() {
        // GIVEN
        UUID uuid = UUID.randomUUID();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> InstantConversions.toLocalDateTime(uuid, converter), "Unsupported source type (UUID) should cause IllegalArgumentException");
    }
}
