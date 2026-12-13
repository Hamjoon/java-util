package com.cedarsoftware.util;

import java.sql.Timestamp;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeParseException;
import com.cedarsoftware.util.convert.Converter;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Date;
import java.util.TimeZone;
import java.util.Calendar;
import java.util.Collections;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.UUID;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToLocalDateTime_Test {

    private static Stream<Arguments> happyConversionProvider() {
        ZoneId zone = ZoneId.systemDefault();
        // LocalDateTime – same instance/value
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45);
        // LocalDate – start of day
        LocalDate ld = LocalDate.of(2022, 12, 31);
        LocalDateTime expectedFromLocalDate = ld.atStartOfDay();
        // java.util.Date – epoch millis conversion
        // 2023-01-01T00:59:59Z
        Date date = new Date(1672531199000L);
        LocalDateTime expectedFromDate = Instant.ofEpochMilli(date.getTime()).atZone(zone).toLocalDateTime();
        // java.sql.Timestamp
        Timestamp ts = Timestamp.valueOf("2021-07-20 14:22:33");
        LocalDateTime expectedFromTimestamp = ts.toLocalDateTime();
        // java.time.Instant
        Instant instant = Instant.parse("2020-03-10T08:15:30Z");
        LocalDateTime expectedFromInstant = instant.atZone(zone).toLocalDateTime();
        // java.util.Calendar (UTC)
        Calendar calUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calUtc.set(2024, Calendar.JANUARY, 5, 9, 0, 0);
        calUtc.set(Calendar.MILLISECOND, 0);
        LocalDateTime expectedFromCalUtc = Instant.ofEpochMilli(calUtc.getTimeInMillis()).atZone(zone).toLocalDateTime();
        // ISO‑8601 string
        String isoString = "2022-11-30T13:45:20";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        // Date‑only string – interpreted as midnight
        String dateOnlyString = "2022-11-30";
        LocalDateTime expectedFromDateOnlyString = LocalDate.parse(dateOnlyString).atStartOfDay();
        // Long epoch millis
        long epochMilli = 1672531199000L;
        LocalDateTime expectedFromLong = Instant.ofEpochMilli(epochMilli).atZone(zone).toLocalDateTime();
        // Map with "time" and "nanos"
        Map<String, Object> map = new HashMap<>();
        map.put("time", 1_600_000_000_000L);
        map.put("nanos", 123_456_789);
        Instant mapInstant = Instant.ofEpochMilli(1_600_000_000_000L).plusNanos(123_456_789);
        LocalDateTime expectedFromMap = mapInstant.atZone(zone).toLocalDateTime();
        // java.sql.Date
        java.sql.Date sqlDate = java.sql.Date.valueOf("2022-03-01");
        LocalDateTime expectedFromSqlDate = sqlDate.toLocalDate().atStartOfDay();
        // ZonedDateTime – zone offset ignored
        ZonedDateTime zoned = ZonedDateTime.of(2021, 12, 25, 15, 30, 0, 0, ZoneId.of("Europe/Paris"));
        LocalDateTime expectedFromZoned = zoned.toLocalDateTime();
        // OffsetDateTime – offset ignored
        OffsetDateTime offset = OffsetDateTime.parse("2022-08-15T10:20:30+02:00");
        LocalDateTime expectedFromOffset = offset.toLocalDateTime();
        // CharBuffer containing ISO‑8601 string
        CharBuffer charBuf = CharBuffer.wrap("2023-04-01T12:00:00");
        LocalDateTime expectedFromCharBuffer = LocalDateTime.parse("2023-04-01T12:00:00");
        // ByteBuffer containing UTF‑8 bytes of ISO‑8601 string
        ByteBuffer byteBuf = ByteBuffer.wrap("2023-04-01T12:00:00".getBytes(StandardCharsets.UTF_8));
        LocalDateTime expectedFromByteBuffer = LocalDateTime.parse("2023-04-01T12:00:00");
        // Calendar in default zone
        Calendar calDefault = Calendar.getInstance();
        calDefault.set(2022, Calendar.MAY, 10, 14, 45, 30);
        calDefault.set(Calendar.MILLISECOND, 0);
        LocalDateTime expectedFromCalDefault = Instant.ofEpochMilli(calDefault.getTimeInMillis()).atZone(zone).toLocalDateTime();
        // Epoch 0 Date
        Date epochZero = new Date(0L);
        LocalDateTime expectedFromEpochZero = Instant.ofEpochMilli(0L).atZone(zone).toLocalDateTime();
        // Negative epoch Date (one day before epoch)
        Date negativeEpoch = new Date(-86_400_000L);
        LocalDateTime expectedFromNegativeEpoch = Instant.ofEpochMilli(-86_400_000L).atZone(zone).toLocalDateTime();
        return Stream.of(Arguments.of(ldt, ldt, "LocalDateTime should be returned unchanged"), Arguments.of(ld, expectedFromLocalDate, "LocalDate should become start‑of‑day LocalDateTime"), Arguments.of(date, expectedFromDate, "java.util.Date converted via system default zone"), Arguments.of(ts, expectedFromTimestamp, "java.sql.Timestamp converted to LocalDateTime"), Arguments.of(instant, expectedFromInstant, "Instant converted via system default zone"), Arguments.of(calUtc, expectedFromCalUtc, "UTC Calendar converted correctly"), Arguments.of(isoString, expectedFromString, "ISO‑8601 string parsed successfully"), Arguments.of(dateOnlyString, expectedFromDateOnlyString, "Date‑only string parsed as midnight"), Arguments.of(epochMilli, expectedFromLong, "Long epoch millis converted correctly"), Arguments.of(map, expectedFromMap, "Map with time & nanos converted correctly"), Arguments.of(sqlDate, expectedFromSqlDate, "java.sql.Date converted to start‑of‑day LocalDateTime"), Arguments.of(zoned, expectedFromZoned, "ZonedDateTime converted by dropping zone offset"), Arguments.of(offset, expectedFromOffset, "OffsetDateTime converted by dropping offset"), Arguments.of(charBuf, expectedFromCharBuffer, "CharBuffer containing ISO‑8601 parsed correctly"), Arguments.of(byteBuf, expectedFromByteBuffer, "ByteBuffer containing ISO‑8601 parsed correctly"), Arguments.of(calDefault, expectedFromCalDefault, "Calendar in default zone converted correctly"), Arguments.of(epochZero, expectedFromEpochZero, "Date representing epoch 0 converted correctly"), Arguments.of(negativeEpoch, expectedFromNegativeEpoch, "Negative epoch Date converted correctly"));
    }

    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of(UUID.randomUUID(), "UUID is not a supported source type"), Arguments.of(new Object(), "Arbitrary Object should be unsupported"), Arguments.of(Arrays.asList(1, 2, 3), "List should be unsupported"), Arguments.of(Collections.singletonMap("key", "value"), "Map without time/nanos keys should be unsupported"));
    }

    private static Stream<Arguments> invalidDataProvider() {
        return Stream.of(Arguments.of("2022-02-30T10:00:00", "Impossible date string should cause parse exception"), Arguments.of("", "Empty string should cause parse exception"), Arguments.of("   ", "Whitespace‑only string should cause parse exception"), Arguments.of(CharBuffer.wrap("not-a-date"), "CharBuffer with invalid content should cause parse exception"), Arguments.of(ByteBuffer.wrap("bad-data".getBytes(StandardCharsets.UTF_8)), "ByteBuffer with invalid content should cause parse exception"));
    }

//     @Test
//     void givenLocalDateTime_whenConvertToLocalDateTime_thenReturnsSameInstance() {
//         // given
//         LocalDateTime now = LocalDateTime.now();
//         // when
//         LocalDateTime result = Converter.convertToLocalDateTime(now);
//         // then
//         assertNotNull(result);
//         assertEquals(now, result);
//     }

//     @Test
//     void givenDate_whenConvertToLocalDateTime_thenConvertsCorrectly() {
//         // given
//         // 2020‑09‑13T12:26:40Z
//         Date date = new Date(1_600_000_000_000L);
//         LocalDateTime expected = Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDateTime();
//         // when
//         LocalDateTime result = Converter.convertToLocalDateTime(date);
//         // then
//         assertEquals(expected, result);
//     }

//     @Test
//     void givenTimestamp_whenConvertToLocalDateTime_thenConvertsCorrectly() {
//         // given
//         Timestamp ts = Timestamp.valueOf("2022-03-15 10:20:30.123456789");
//         LocalDateTime expected = ts.toLocalDateTime();
//         // when
//         LocalDateTime result = Converter.convertToLocalDateTime(ts);
//         // then
//         assertEquals(expected, result);
//     }

//     @Test
//     void givenStringIso_whenConvertToLocalDateTime_thenParsesSuccessfully() {
//         // given
//         String iso = "2023-07-01T14:30:45";
//         LocalDateTime expected = LocalDateTime.parse(iso);
//         // when
//         LocalDateTime result = Converter.convertToLocalDateTime(iso);
//         // then
//         assertEquals(expected, result);
//     }

//     @Test
//     void givenLongEpochMilli_whenConvertToLocalDateTime_thenConvertsCorrectly() {
//         // given
//         // 2022‑04‑13T12:00:00Z
//         long epochMilli = 1_650_000_000_000L;
//         LocalDateTime expected = Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalDateTime();
//         // when
//         LocalDateTime result = Converter.convertToLocalDateTime(epochMilli);
//         // then
//         assertEquals(expected, result);
//     }

//     @Test
//     void givenMapWithTimeAndNanos_whenConvertToLocalDateTime_thenBuildsFromMap() {
//         // given
//         Map<String, Object> map = new HashMap<>();
//         map.put("time", 1_600_000_000_000L);
//         map.put("nanos", 123_456_789);
//         Instant instant = Instant.ofEpochMilli(1_600_000_000_000L).plusNanos(123_456_789);
//         LocalDateTime expected = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
//         // when
//         LocalDateTime result = Converter.convertToLocalDateTime(map);
//         // then
//         assertEquals(expected, result);
//     }

//     @Test
//     void givenNull_whenConvertToLocalDateTime_thenReturnsNull() {
//         // when
//         LocalDateTime result = Converter.convertToLocalDateTime(null);
//         // then
//         assertNull(result, "Null source should result in null output");
//     }

//     @Test
//     void givenUnsupportedType_whenConvertToLocalDateTime_thenThrowsException() {
//         // given
//         Object unsupported = new Object();
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToLocalDateTime(unsupported), "Conversion from Object to LocalDateTime should not be supported");
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("happyConversionProvider")
//     void givenSupportedSource_whenConvertToLocalDateTime_thenReturnsExpected(Object source, LocalDateTime expected, String description) {
//         // when
//         LocalDateTime result = Converter.convertToLocalDateTime(source);
//         // then
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {1}")
//     @MethodSource("unsupportedSourceProvider")
//     void givenUnsupportedSource_whenConvertToLocalDateTime_thenThrowsIllegalArgument(Object source, String description) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToLocalDateTime(source), description);
//     }

//     @ParameterizedTest(name = "{index}: {1}")
//     @MethodSource("invalidDataProvider")
//     void givenInvalidData_whenConvertToLocalDateTime_thenThrowsParseException(Object source, String description) {
//         assertThrows(DateTimeParseException.class, () -> Converter.convertToLocalDateTime(source), description);
//     }

//     @Test
//     void givenBoolean_whenConvertToLocalDateTime_thenThrowsIllegalArgument() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToLocalDateTime(true), "Boolean source should not be convertible to LocalDateTime");
//     }
}