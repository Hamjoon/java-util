package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.UUID;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toInstant_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    /**
     * A mock {@link Converter} used for tests that need custom behaviour.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple POJO used to verify that a user‑defined type can be converted
     * to a {@link ZonedDateTime} via a custom {@link Converter}.
     */
    private static final class MyCustomTemporal {

        final int year, month, day, hour, minute, second;

        final ZoneId zone;

        MyCustomTemporal(int year, int month, int day, int hour, int minute, int second, ZoneId zone) {
            this.year = year;
            this.month = month;
            this.day = day;
            this.hour = hour;
            this.minute = minute;
            this.second = second;
            this.zone = zone;
        }
    }

    /**
     * Set up shared resources once before any test runs.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Release shared resources after all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Parameter source for the “Valid ZonedDateTime conversion” group.
     */
    private static Stream<Arguments> validZonedDateTimeProvider() {
        return Stream.of(Arguments.of(ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC")), Instant.parse("2023-01-01T12:00:00Z")), Arguments.of(ZonedDateTime.of(2023, 6, 15, 8, 30, 0, 0, ZoneId.of("America/New_York")), Instant.parse("2023-06-15T12:30:00Z")), Arguments.of(ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneId.of("Asia/Tokyo")), Instant.parse("1969-12-31T15:00:00Z")), Arguments.of(ZonedDateTime.of(9999, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC")), Instant.parse("9999-12-31T23:59:59Z")));
    }

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to an {@link Instant}.
     * The {@code toInstant} method should delegate to {@code toZonedDateTime} and then call {@code toInstant()}.
     */
    @Test
    void toInstant_givenZonedDateTime_returnsCorrespondingInstant() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 14, 12, 30, 45, 123_000_000, ZoneId.of("America/New_York"));
        Instant result = StringConversions.toInstant(zdt, converter);
        assertNotNull(result, "Resulting Instant should not be null");
        assertEquals(zdt.toInstant(), result, "Instant should match the one produced by ZonedDateTime");
    }

    /**
     * Verify that a {@code null} source value results in {@code null} being returned.
     * When {@code toZonedDateTime} cannot produce a value it returns {@code null},
     * and {@code toInstant} should propagate that {@code null}.
     */
    @Test
    void toInstant_givenNull_returnsNull() {
        Instant result = StringConversions.toInstant(null, converter);
        assertNull(result, "Result should be null when the source value is null");
    }

    /**
     * Verify that a {@link java.util.Date} is converted to an {@link Instant}.
     * The internal conversion chain should ultimately produce the correct instant.
     */
    @Test
    void toInstant_givenDate_returnsCorrespondingInstant() {
        Date date = new Date(1_600_000_000_000L);
        Instant expected = date.toInstant();
        Instant result = StringConversions.toInstant(date, converter);
        assertNotNull(result, "Resulting Instant should not be null");
        assertEquals(expected, result, "Instant should match the one derived from the Date");
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("validZonedDateTimeProvider")
    void toInstant_validZonedDateTime_returnsExpectedInstant(ZonedDateTime input, Instant expected) {
        Instant result = StringConversions.toInstant(input, converter);
        assertEquals(expected, result);
    }

    /**
     * Null handling when the source cannot be converted (mocked converter returns null).
     */
    @Test
    void toInstant_unparseableString_withMockConverter_returnsNull() {
        when(mockConverter.convert(eq("unparseable string"), eq(ZonedDateTime.class))).thenReturn(null);
        Instant result = StringConversions.toInstant("unparseable string", mockConverter);
        assertNull(result, "When the converter cannot produce a ZonedDateTime, toInstant must return null");
    }

    /**
     * Direct handling of {@link Instant} values – the result must be identical.
     */
    @Test
    void toInstant_givenInstant_returnsSameInstant() {
        Instant src = Instant.parse("2025-12-31T23:59:59Z");
        Instant result = StringConversions.toInstant(src, converter);
        assertSame(src, result, "An Instant input should be returned unchanged");
    }

    /**
     * Direct handling of {@link Instant#EPOCH}.
     */
    @Test
    void toInstant_givenEpochInstant_returnsEpochInstant() {
        Instant result = StringConversions.toInstant(Instant.EPOCH, converter);
        assertEquals(Instant.EPOCH, result);
    }

    /**
     * Conversion of a {@link LocalDateTime} using the JVM default zone.
     */
    @Test
    void toInstant_givenLocalDateTime_usesSystemDefaultZone() {
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 10, 15, 30, 45);
        ZonedDateTime expectedZdt = ZonedDateTime.of(ldt, ZoneId.systemDefault());
        Instant expected = expectedZdt.toInstant();
        Instant result = StringConversions.toInstant(ldt, converter);
        assertEquals(expected, result);
    }

    /**
     * Conversion of an {@link OffsetDateTime} to an {@link Instant}.
     */
    @Test
    void toInstant_givenOffsetDateTime_normalisesToUtc() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 11, 5, 9, 0, 0, 0, ZoneOffset.ofHours(-5));
        Instant expected = Instant.parse("2022-11-05T14:00:00Z");
        Instant result = StringConversions.toInstant(odt, converter);
        assertEquals(expected, result);
    }

    /**
     * Conversion of a {@link YearMonth} (first day at start of day, system default zone).
     */
    @Test
    void toInstant_givenYearMonth_usesFirstDayAtStartOfDay() {
        YearMonth ym = YearMonth.of(2021, 7);
        ZonedDateTime expectedZdt = ZonedDateTime.of(2021, 7, 1, 0, 0, 0, 0, ZoneId.systemDefault());
        Instant expected = expectedZdt.toInstant();
        Instant result = StringConversions.toInstant(ym, converter);
        assertEquals(expected, result);
    }

    /**
     * Converter‑driven conversion of an ISO‑8601 string to a {@link ZonedDateTime}.
     */
    @Test
    void toInstant_stringParsedByMockConverter_returnsCorrectInstant() {
        String iso = "2024-02-29T10:15:30+02:00[Europe/Paris]";
        ZonedDateTime zdt = ZonedDateTime.parse(iso);
        when(mockConverter.convert(eq(iso), eq(ZonedDateTime.class))).thenReturn(zdt);
        Instant result = StringConversions.toInstant(iso, mockConverter);
        assertEquals(zdt.toInstant(), result);
    }

    /**
     * Converter‑driven conversion of a {@link Date} to a {@link ZonedDateTime}.
     */
    @Test
    void toInstant_dateConvertedByMockConverter_returnsCorrectInstant() {
        Date date = Date.from(Instant.parse("2022-12-01T05:00:00Z"));
        ZonedDateTime zdt = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        when(mockConverter.convert(eq(date), eq(ZonedDateTime.class))).thenReturn(zdt);
        Instant result = StringConversions.toInstant(date, mockConverter);
        assertEquals(date.toInstant(), result);
    }

    /**
     * String‑only date (no time) parsed by a mock converter.
     */
    @Test
    void toInstant_dateOnlyStringViaMockConverter_returnsMidnightUtcInstant() {
        String dateOnly = "2020-02-29";
        ZonedDateTime zdt = ZonedDateTime.of(2020, 2, 29, 0, 0, 0, 0, ZoneOffset.UTC);
        when(mockConverter.convert(eq(dateOnly), eq(ZonedDateTime.class))).thenReturn(zdt);
        Instant result = StringConversions.toInstant(dateOnly, mockConverter);
        assertEquals(zdt.toInstant(), result);
    }

    /**
     * Custom user‑defined temporal object converted by a mock converter.
     */
    @Test
    void toInstant_customObjectViaMockConverter_returnsCorrectInstant() {
        MyCustomTemporal custom = new MyCustomTemporal(2024, 4, 15, 12, 45, 0, ZoneId.of("Europe/Paris"));
        ZonedDateTime zdt = ZonedDateTime.of(custom.year, custom.month, custom.day, custom.hour, custom.minute, custom.second, 0, custom.zone);
        when(mockConverter.convert(eq(custom), eq(ZonedDateTime.class))).thenReturn(zdt);
        Instant result = StringConversions.toInstant(custom, mockConverter);
        assertEquals(zdt.toInstant(), result);
    }

    /**
     * Converter that throws an unchecked exception – the exception must propagate.
     */
    @Test
    void toInstant_converterThrowsException_propagatesIt() {
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenThrow(new IllegalArgumentException("conversion failed"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toInstant("any value", mockConverter));
        assertEquals("conversion failed", ex.getMessage());
    }

    /**
     * Converter returns a type that is not a {@link ZonedDateTime} – result should be {@code null}.
     */
    @Test
    void toInstant_converterReturnsNonZonedDateTime_returnsNull() {
        // Force the mock to return a LocalDateTime while the generic signature expects ZonedDateTime.
        when(mockConverter.convert(eq(12345), eq(ZonedDateTime.class))).thenReturn((ZonedDateTime) (Object) LocalDateTime.of(2022, 1, 1, 0, 0));
        Instant result = StringConversions.toInstant(12345, mockConverter);
        assertNull(result, "Non‑ZonedDateTime return from the converter must lead to a null Instant");
    }

    /**
     * String with offset but without a region identifier – parsed by mock converter.
     */
    @Test
    void toInstant_offsetOnlyStringViaMockConverter_returnsCorrectInstant() {
        String src = "2023-08-01T10:00:00-04:00";
        ZonedDateTime zdt = ZonedDateTime.parse(src);
        when(mockConverter.convert(eq(src), eq(ZonedDateTime.class))).thenReturn(zdt);
        Instant result = StringConversions.toInstant(src, mockConverter);
        assertEquals(zdt.toInstant(), result);
    }

    /**
     * ZonedDateTime with the maximum positive offset (+14:00).
     */
    @Test
    void toInstant_zonedDateTimeExtremeFutureOffset_normalisesToUtc() {
        ZonedDateTime zdt = ZonedDateTime.of(2038, 1, 19, 3, 14, 7, 0, // +14:00
        ZoneId.of("Pacific/Kiritimati"));
        Instant expected = Instant.parse("2038-01-18T15:14:07Z");
        Instant result = StringConversions.toInstant(zdt, converter);
        assertEquals(expected, result);
    }

    /**
     * Passing a non‑null source with a {@code null} converter – expect NPE.
     */
    @Test
    void toInstant_nonNullSource_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toInstant("2023-01-01T00:00:00Z", null));
    }

    /**
     * Malformed ISO‑8601 string without a custom converter – expect parsing exception.
     */
    @Test
    void toInstant_malformedString_throwsDateTimeParseException() {
        String bad = "2023-02-30T25:61:00";
        assertThrows(DateTimeParseException.class, () -> StringConversions.toInstant(bad, converter));
    }

    /**
     * Invalid zone identifier in the string – expect {@link DateTimeException}.
     */
    @Test
    void toInstant_invalidZoneIdentifier_throwsDateTimeException() {
        String badZone = "2023-08-01T10:00:00[Invalid/Zone]";
        assertThrows(DateTimeException.class, () -> StringConversions.toInstant(badZone, converter));
    }

    /**
     * ZonedDateTime beyond the supported Instant range – expect {@link DateTimeException}.
     */
    @Test
    void toInstant_zonedDateTimeBeyondInstantRange_throwsDateTimeException() {
        ZonedDateTime farFuture = ZonedDateTime.of(10000, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        assertThrows(DateTimeException.class, () -> StringConversions.toInstant(farFuture, converter));
    }

    /**
     * Converter returns an incompatible type that leads to a {@link ClassCastException}.
     */
    @Test
    void toInstant_converterReturnsIncompatibleType_throwsClassCastException() {
        when(mockConverter.convert(eq("any value"), eq(ZonedDateTime.class))).thenReturn((ZonedDateTime) (Object) UUID.randomUUID());
        assertThrows(ClassCastException.class, () -> StringConversions.toInstant("any value", mockConverter));
    }
}