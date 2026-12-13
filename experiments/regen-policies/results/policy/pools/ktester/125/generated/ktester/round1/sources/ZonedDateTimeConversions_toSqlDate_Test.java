package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toSqlDate_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Using the default constructor of ConverterOptions provides the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> numericAndStringEpochMillisProvider() {
        return Stream.of(// long literal
        Arguments.of(123_456_789L, 123_456_789L), // integer literal (auto‑widened to long)
        Arguments.of(42, 42L), // numeric string
        Arguments.of("1609459200000", 1_609_459_200_000L));
    }

    @Test
    void toSqlDate_nullInput_returnsEpochDate() {
        Date result = ZonedDateTimeConversions.toSqlDate(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "null input should be converted to epoch (0 ms)");
    }

    @Test
    void toSqlDate_javaUtilDate_isReturnedUnchanged() {
        Date source = new Date(123_456_789L);
        Date result = ZonedDateTimeConversions.toSqlDate(source, converter);
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(), "java.util.Date should be converted to a Date with the same epoch milliseconds");
    }

    @Test
    void toSqlDate_sqlTimestamp_isConvertedToDate() {
        Timestamp source = new Timestamp(987_654_321L);
        // nanos are ignored for java.util.Date
        source.setNanos(123_456_789);
        Date result = ZonedDateTimeConversions.toSqlDate(source, converter);
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(), "java.sql.Timestamp should be converted to a Date with the same epoch milliseconds");
    }

    @Test
    void toSqlDate_instant_isConvertedToDate() {
        Instant instant = Instant.ofEpochMilli(555_555_555L);
        Date expected = Date.from(instant);
        Date result = ZonedDateTimeConversions.toSqlDate(instant, converter);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Instant should be converted to a Date with the same epoch milliseconds");
    }

    @Test
    void toSqlDate_zonedDateTime_isConvertedToDate() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 15, 0, ZoneId.of("UTC"));
        long expectedMillis = zdt.toInstant().toEpochMilli();
        Date result = ZonedDateTimeConversions.toSqlDate(zdt, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "ZonedDateTime should be converted to a Date representing the same instant");
    }

    @Test
    void toSqlDate_stringIsoInstant_isConvertedToDate() {
        String iso = "2023-05-10T12:30:15Z";
        Instant instant = Instant.parse(iso);
        long expectedMillis = instant.toEpochMilli();
        Date result = ZonedDateTimeConversions.toSqlDate(iso, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "ISO‑8601 string should be parsed and converted to a Date with the correct epoch milliseconds");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("numericAndStringEpochMillisProvider")
    void toSqlDate_numericOrStringEpochMillis_isConvertedToDate(Object from, long expectedMillis) {
        Date result = ZonedDateTimeConversions.toSqlDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Numeric or numeric‑string input should be interpreted as epoch milliseconds");
    }

    @Test
    void toSqlDate_localDateTime_isConvertedUsingSystemDefaultZone() {
        // The expected epoch millis depend on the JVM default zone.
        LocalDateTime ldt = LocalDateTime.of(2020, 5, 15, 12, 30, 45);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        long expectedMillis = zdt.toInstant().toEpochMilli();
        Date result = ZonedDateTimeConversions.toSqlDate(ldt, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "LocalDateTime should be interpreted in the system default zone");
    }

    @Test
    void toSqlDate_zonedDateTimeWithOffset_isConvertedToUtcInstant() {
        ZonedDateTime zdt = ZonedDateTime.parse("2021-07-20T10:15:30+02:00[Europe/Paris]");
        long expectedMillis = zdt.toInstant().toEpochMilli();
        Date result = ZonedDateTimeConversions.toSqlDate(zdt, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "ZonedDateTime should be converted to its UTC instant");
    }

    @Test
    void toSqlDate_stringWithCustomConverter_isParsedCorrectly() {
        // Mock a Converter that knows how to turn the ISO‑8601 string into epoch millis.
        Converter mockConverter = mock(Converter.class);
        String iso = "2023-03-01T12:00:00Z";
        long expectedMillis = Instant.parse(iso).toEpochMilli();
        // The internal implementation of ZonedDateTimeConversions.toLong eventually calls
        // converter.convert(source, Long.class).  We stub that behaviour.
        when(mockConverter.convert(eq(iso), eq(Long.class))).thenReturn(expectedMillis);
        Date result = ZonedDateTimeConversions.toSqlDate(iso, mockConverter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Custom converter should provide the epoch millis for the ISO‑8601 string");
    }

    @Test
    void toSqlDate_nullSource_throwsNullPointerException() {
        // According to the JSON spec, a null source should cause a NPE from toLong().
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toSqlDate(null, converter), "Null source object should result in NullPointerException");
    }

    @Test
    void toSqlDate_booleanSource_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate(true, converter), "Unsupported Boolean source should cause IllegalArgumentException");
    }

    @Test
    void toSqlDate_emptyMap_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate(Collections.emptyMap(), converter), "Empty map cannot be converted to a date");
    }

    @Test
    void toSqlDate_mapWithMalformedDate_throwsIllegalArgumentException() {
        Map<String, Object> badMap = Map.of(// invalid month
        "date", "2021-13-01", "time", "12345", "zone", "UTC");
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate(badMap, converter), "Map containing an invalid date string should cause IllegalArgumentException");
    }

    @Test
    void toSqlDate_nonNumericString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate("not-a-number", converter), "Non‑numeric string should cause IllegalArgumentException");
    }

    @Test
    void toSqlDate_unrecognizedObject_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate(new Object(), converter), "Plain Object is not convertible to a date");
    }

    @Test
    void toSqlDate_arrayInput_throwsIllegalArgumentException() {
        int[] arr = { 1, 2, 3 };
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toSqlDate(arr, converter), "Array input is not a recognized conversion source");
    }

    @Test
    void toSqlDate_mapWithNullDateValue_throwsNullPointerException() {
        Map<String, Object> mapWithNull = Map.of("date", null, "time", 12_345, "zone", "UTC");
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toSqlDate(mapWithNull, converter), "Map containing null for required 'date' key should cause NullPointerException");
    }
}