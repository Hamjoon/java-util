package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.*;
import java.sql.Timestamp;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toZonedDateTime_Test {

    /**
     * Converter used for all tests – created with a deterministic zone (UTC).
     */
    private static Converter converter;

    /**
     * The ZoneId that the ConverterOptions will expose.
     */
    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    @BeforeAll
    static void setupBeforeAll() {
        // Use a mock Converter that returns the deterministic zone.
        converter = mockConverter(TEST_ZONE);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Helper to create a mock {@link Converter} that returns the supplied {@link ZoneId}.
     */
    private static Converter mockConverter(ZoneId zone) {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zone);
        return converter;
    }

    /**
     * Helper to create a mock {@link Converter} whose {@link ConverterOptions} is {@code null}.
     */
    private static Converter mockConverterWithNullOptions() {
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(null);
        return converter;
    }

    /**
     * Helper to create a mock {@link Converter} whose {@link ConverterOptions#getZoneId()} returns {@code null}.
     */
    private static Converter mockConverterWithNullZoneId() {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(null);
        return converter;
    }

    @Test
    void toZonedDateTime_fromInstant_returnsSameInstantInConfiguredZone() {
        // GIVEN
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(instant, converter);
        // THEN
        ZonedDateTime expected = instant.atZone(TEST_ZONE);
        assertEquals(expected, result, "ZonedDateTime should match the instant at the converter's zone");
    }

    @Test
    void toZonedDateTime_fromDate_returnsCorrectZonedDateTime() {
        // GIVEN
        // 2022-01-01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        Date date = new Date(epochMilli);
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(date, converter);
        // THEN
        Instant expectedInstant = Instant.ofEpochMilli(epochMilli);
        ZonedDateTime expected = expectedInstant.atZone(TEST_ZONE);
        assertEquals(expected, result);
    }

    @Test
    void toZonedDateTime_fromCalendar_returnsCorrectZonedDateTime() {
        // GIVEN
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // 2022-01-01T00:00:00Z
        cal.setTimeInMillis(1_640_995_200_000L);
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(cal, converter);
        // THEN
        Instant expectedInstant = Instant.ofEpochMilli(cal.getTimeInMillis());
        ZonedDateTime expected = expectedInstant.atZone(TEST_ZONE);
        assertEquals(expected, result);
    }

    @Test
    void toZonedDateTime_fromLocalDateTime_assumesConverterZone() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, Month.APRIL, 5, 10, 15, 30);
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(ldt, converter);
        // THEN
        ZonedDateTime expected = ldt.atZone(TEST_ZONE);
        assertEquals(expected, result);
    }

    @Test
    void toZonedDateTime_fromZonedDateTime_preservesInstantAndZone() {
        // GIVEN
        ZonedDateTime original = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(original, converter);
        // THEN
        // The conversion first turns the source into an Instant, then applies the
        // converter's zone (UTC). Therefore the resulting zone must be TEST_ZONE,
        // but the instant (epoch second) must stay the same.
        Instant instant = original.toInstant();
        ZonedDateTime expected = instant.atZone(TEST_ZONE);
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fromDate() {
        // GIVEN
        // 2023-01-01T12:00:00Z
        Date date = new Date(1672574400000L);
        Converter converter = mockConverter(ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(date, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1672574400000L), ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fromInstant() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        Converter converter = mockConverter(ZoneId.of("America/New_York"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(instant, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, ZoneId.of("America/New_York"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fromZonedDateTime() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneId.of("Europe/Paris"));
        Converter converter = mockConverter(ZoneId.of("Asia/Tokyo"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(source, converter);
        // THEN
        // The source is first turned into an Instant, then the converter's zone is applied.
        ZonedDateTime expected = source.toInstant().atZone(ZoneId.of("Asia/Tokyo"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fromTimestamp() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:00:00");
        Converter converter = mockConverter(ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(ts, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(ts.getTime()), ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fromLongEpochMillis() {
        // GIVEN
        Long epochMillis = 1672574400000L;
        Converter converter = mockConverter(ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(epochMillis, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fromLocalDateTime() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 0);
        Converter converter = mockConverter(ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(ldt, converter);
        // THEN
        ZonedDateTime expected = ldt.atZone(ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fromCalendar() {
        // GIVEN
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles"));
        // 2023-01-01T12:00:00Z
        cal.setTimeInMillis(1672574400000L);
        Converter converter = mockConverter(ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(cal, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(cal.getTimeInMillis()), ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fromSqlDate() {
        // GIVEN
        java.sql.Date sqlDate = java.sql.Date.valueOf("2023-01-01");
        Converter converter = mockConverter(ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(sqlDate, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(sqlDate.getTime()), ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fromLocalDate() {
        // GIVEN
        LocalDate ld = LocalDate.of(2023, 1, 1);
        Converter converter = mockConverter(ZoneId.of("Europe/Paris"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(ld, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.of(ld, LocalTime.MIDNIGHT, ZoneId.of("Europe/Paris"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fromOffsetDateTime() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneOffset.ofHours(-5));
        Converter converter = mockConverter(ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(odt, converter);
        // THEN
        ZonedDateTime expected = odt.toInstant().atZone(ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fromYear() {
        // GIVEN
        Year year = Year.of(2023);
        Converter converter = mockConverter(ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(year, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.of(LocalDate.of(2023, 1, 1), LocalTime.MIDNIGHT, ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_negativeEpochMillis() {
        // GIVEN
        // 1969-12-31T00:00:00Z
        Long epochMillis = -86_400_000L;
        Converter converter = mockConverter(ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(epochMillis, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_instantWithNanos() {
        // GIVEN
        Instant instant = Instant.ofEpochSecond(0, 123_456_789);
        Converter converter = mockConverter(ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(instant, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));
        assertEquals(expected, result);
    }

    @Test
    void validConversion_fixedOffsetZoneInConverter() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        ZoneId fixedOffset = ZoneOffset.ofHours(2);
        Converter converter = mockConverter(fixedOffset);
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(instant, converter);
        // THEN
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, fixedOffset);
        assertEquals(expected, result);
    }

    @Test
    void nullFrom_throwsNullPointerException() {
        Converter converter = mockConverter(ZoneId.of("UTC"));
        assertThrows(NullPointerException.class, () -> NumberConversions.toZonedDateTime(null, converter));
    }

    @Test
    void nullConverter_throwsNullPointerException() {
        Date date = new Date();
        assertThrows(NullPointerException.class, () -> NumberConversions.toZonedDateTime(date, null));
    }

    @Test
    void converterWithNullOptions_throwsNullPointerException() {
        Date date = new Date();
        Converter converter = mockConverterWithNullOptions();
        assertThrows(NullPointerException.class, () -> NumberConversions.toZonedDateTime(date, converter));
    }

    @Test
    void converterWithNullZoneId_throwsNullPointerException() {
        Date date = new Date();
        Converter converter = mockConverterWithNullZoneId();
        assertThrows(NullPointerException.class, () -> NumberConversions.toZonedDateTime(date, converter));
    }

    @Test
    void exception_offsetTime_noDate() {
        OffsetTime ot = OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(2));
        Converter converter = mockConverter(ZoneId.of("UTC"));
        assertThrows(DateTimeException.class, () -> NumberConversions.toZonedDateTime(ot, converter));
    }

    @Test
    void exception_localTime_noDate() {
        LocalTime lt = LocalTime.of(12, 30);
        Converter converter = mockConverter(ZoneId.of("UTC"));
        assertThrows(DateTimeException.class, () -> NumberConversions.toZonedDateTime(lt, converter));
    }

    @Test
    void exception_unparsableString() {
        String bad = "not-a-date";
        Converter converter = mockConverter(ZoneId.of("UTC"));
        assertThrows(java.time.format.DateTimeParseException.class, () -> NumberConversions.toZonedDateTime(bad, converter));
    }

    @Test
    void exception_unsupportedBoolean() {
        Boolean bool = Boolean.TRUE;
        Converter converter = mockConverter(ZoneId.of("UTC"));
        assertThrows(ClassCastException.class, () -> NumberConversions.toZonedDateTime(bool, converter));
    }

    @Test
    void exception_unsupportedUUID() {
        UUID uuid = UUID.randomUUID();
        Converter converter = mockConverter(ZoneId.of("UTC"));
        assertThrows(ClassCastException.class, () -> NumberConversions.toZonedDateTime(uuid, converter));
    }
}
