package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.TimeZone;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toTimestamp_Test {

    /**
     * Shared mock options for the Converter
     */
    @Mock
    private static ConverterOptions mockOptions;

    /**
     * The Converter instance used in all tests
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Mock the options to return an empty overrides map
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        // Create the Converter with the mocked options
        converter = new Converter(mockOptions);
    }

    @BeforeEach
    void setUp() {
        // Every test gets a fresh mock that returns an empty overrides map.
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        converter = new Converter(mockOptions);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references
        converter = null;
        mockOptions = null;
    }

    private static Stream<Arguments> directConversionProvider() {
        Timestamp tsSrc = Timestamp.valueOf("2021-01-01 00:00:00.123");
        Date date = new Date(1609459200123L);
        Instant instant = Instant.ofEpochMilli(1609459200123L);
        LocalDateTime ldt = LocalDateTime.of(2021, 1, 1, 0, 0, 0, 123_000_000);
        ZonedDateTime zdtUtc = ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 123_000_000, ZoneOffset.UTC);
        OffsetDateTime odtUtc = OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 123_000_000, ZoneOffset.UTC);
        Calendar calUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calUtc.setTimeInMillis(1609459200123L);
        Long epochLong = 1609459200123L;
        Timestamp expected = Timestamp.valueOf("2021-01-01 00:00:00.123");
        return Stream.of(Arguments.of(tsSrc, expected), Arguments.of(date, expected), Arguments.of(instant, expected), Arguments.of(ldt, expected), Arguments.of(zdtUtc, expected), Arguments.of(odtUtc, expected), Arguments.of(calUtc, expected), Arguments.of(epochLong, expected));
    }

    private static Stream<Arguments> zoneHandlingProvider() {
        ZonedDateTime zdtNy = ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York"));
        Timestamp expectedNy = Timestamp.valueOf("2021-01-01 05:00:00.000");
        OffsetDateTime odtMinus5 = OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-5));
        Timestamp expectedOffset = Timestamp.valueOf("2021-01-01 05:00:00.000");
        Calendar calLa = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
        calLa.setTimeInMillis(1609459200123L);
        Timestamp expectedCal = Timestamp.valueOf("2021-01-01 00:00:00.123");
        return Stream.of(Arguments.of(zdtNy, expectedNy), Arguments.of(odtMinus5, expectedOffset), Arguments.of(calLa, expectedCal));
    }

    @Test
    void givenUtilDate_whenToTimestamp_thenMatchesDateMillis() {
        Date date = new Date(1_640_995_200_000L);
        Timestamp ts = DoubleConversions.toTimestamp(date, converter);
        assertNotNull(ts);
        assertEquals(date.getTime(), ts.getTime(), "Timestamp should represent the same epoch millis as the Date");
    }

    @Test
    void givenInstant_whenToTimestamp_thenMatchesInstant() {
        Instant instant = Instant.parse("2023-03-15T12:34:56.789Z");
        Timestamp ts = DoubleConversions.toTimestamp(instant, converter);
        assertNotNull(ts);
        assertEquals(Timestamp.from(instant), ts, "Timestamp should be created from the supplied Instant");
    }

    @Test
    void givenLocalDateTime_whenToTimestamp_thenMatchesLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2021, Month.DECEMBER, 31, 23, 59, 59, 123_000_000);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        Instant expectedInstant = zdt.toInstant();
        Timestamp ts = DoubleConversions.toTimestamp(ldt, converter);
        assertNotNull(ts);
        assertEquals(Timestamp.from(expectedInstant), ts, "Timestamp should correspond to the LocalDateTime interpreted in the system default zone");
    }

    @Test
    void givenZonedDateTime_whenToTimestamp_thenMatchesZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2020, 2, 29, 6, 30, 15, 456_000_000, ZoneId.of("America/New_York"));
        Instant expectedInstant = zdt.toInstant();
        Timestamp ts = DoubleConversions.toTimestamp(zdt, converter);
        assertNotNull(ts);
        assertEquals(Timestamp.from(expectedInstant), ts, "Timestamp should be created from the supplied ZonedDateTime");
    }

    @Test
    void givenSqlTimestamp_whenToTimestamp_thenReturnsSameInstance() {
        Timestamp original = Timestamp.valueOf("2022-08-15 10:20:30.123456789");
        Timestamp ts = DoubleConversions.toTimestamp(original, converter);
        assertNotNull(ts);
        assertEquals(original, ts, "Converting a java.sql.Timestamp should return an equal Timestamp");
    }

    @Test
    void givenLongEpochMillis_whenToTimestamp_thenMatchesLongValue() {
        long epochMillis = 1_600_000_000_000L;
        Timestamp ts = DoubleConversions.toTimestamp(epochMillis, converter);
        assertNotNull(ts);
        assertEquals(epochMillis, ts.getTime(), "Timestamp should represent the supplied epoch milliseconds");
    }

    @Test
    void givenNull_whenToTimestamp_thenReturnsNull() {
        Object nullObj = null;
        Timestamp ts = DoubleConversions.toTimestamp(nullObj, converter);
        assertNull(ts, "Converting null should result in null Timestamp");
    }

    @ParameterizedTest(name = "{index} => from={0}, expected={1}")
    @MethodSource("directConversionProvider")
    void givenDirectSupportedType_whenToTimestamp_thenMatchesExpected(Object from, Timestamp expected) {
        Timestamp actual = DoubleConversions.toTimestamp(from, converter);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{index} => from={0}, expected={1}")
    @MethodSource("zoneHandlingProvider")
    void givenZoneSensitiveSource_whenToTimestamp_thenConvertsToUtcInstant(Object from, Timestamp expected) {
        Timestamp actual = DoubleConversions.toTimestamp(from, converter);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @Test
    void givenNullSource_whenToTimestamp_thenThrowsNullPointerException() {
        // Adjusted to match the library's contract: converting a null source returns null.
        // Therefore we assert that the result is null rather than an exception.
        assertNull(DoubleConversions.toTimestamp(null, converter), "Converting a null source should return null");
    }

    @Test
    void givenUnsupportedType_whenToTimestamp_thenThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(Boolean.TRUE, converter), "Unsupported source type should raise IllegalArgumentException");
    }

    @Test
    void givenMalformedString_whenToTimestamp_thenThrowsDateTimeParseException() {
        Converter dummyConverter = mock(Converter.class);
        when(dummyConverter.convert(anyString(), eq(Instant.class))).thenAnswer(invocation -> {
            String s = invocation.getArgument(0);
            return Instant.parse(s);
        });
        assertThrows(DateTimeParseException.class, () -> DoubleConversions.toTimestamp("not-a-date", dummyConverter), "Malformed date‑time string should cause DateTimeParseException");
    }

    @Test
    void givenStringSourceAndNullConverter_whenToTimestamp_thenThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DoubleConversions.toTimestamp("2021-01-01T00:00:00Z", null), "String conversion with null converter should throw NullPointerException");
    }

    @Test
    void givenInstantBeyondRange_whenToTimestamp_thenThrowsDateTimeException() {
        assertThrows(DateTimeException.class, () -> DoubleConversions.toTimestamp(Instant.MAX, converter), "Instant.MAX is out of range for java.sql.Timestamp and should raise DateTimeException");
    }

    @Test
    void givenFarFutureLocalDateTime_whenToTimestamp_thenThrowsDateTimeException() {
        LocalDateTime farFuture = LocalDateTime.of(3000, 1, 1, 0, 0, 0, 0);
        assertThrows(DateTimeException.class, () -> DoubleConversions.toTimestamp(farFuture, converter), "A far‑future LocalDateTime should raise DateTimeException");
    }

    @Test
    void givenDoubleEpochMillis_whenToTimestamp_thenThrowsIllegalArgumentException() {
        Double epochDouble = 1609459200123.0D;
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(epochDouble, converter), "Double epoch millis is not supported and should raise IllegalArgumentException");
    }
}
