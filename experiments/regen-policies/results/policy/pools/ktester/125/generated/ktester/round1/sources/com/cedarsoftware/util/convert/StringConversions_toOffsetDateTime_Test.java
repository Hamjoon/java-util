package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toOffsetDateTime_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /* --------------------------------------------------------------------- */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
        // Since ConverterOptions is abstract, we instantiate an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
        realConverter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
        realConverter = null;
    }

    private static Stream<Arguments> happyPathProvider() {
        return // 1 – already a ZonedDateTime
        Stream.// 1 – already a ZonedDateTime
        of(Arguments.of("ZonedDateTime input should be converted preserving instant & offset", ZonedDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneId.of("Europe/Paris")), (java.util.function.Consumer<Converter>) mock -> {
            when(mock.convert(any(), eq(ZonedDateTime.class))).thenAnswer(inv -> inv.getArgument(0));
        }, // 2 – parsable ISO‑8601 string
        OffsetDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneOffset.ofHours(2))), Arguments.of("String parsed to ZonedDateTime should yield correct OffsetDateTime", "2023-05-15T10:30:00+02:00[Europe/Paris]", (java.util.function.Consumer<Converter>) mock -> {
            when(mock.convert(any(), eq(ZonedDateTime.class))).thenAnswer(inv -> ZonedDateTime.parse((String) inv.getArgument(0), DateTimeFormatter.ISO_ZONED_DATE_TIME));
        }, // 3 – null source but converter supplies default UTC epoch
        OffsetDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneOffset.ofHours(2))), Arguments.of("Null source with converter supplying UTC epoch ZonedDateTime", null, (java.util.function.Consumer<Converter>) mock -> {
            when(mock.convert(isNull(), eq(ZonedDateTime.class))).thenReturn(ZonedDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC));
        }, // 4 – OffsetDateTime input (converter returns equivalent ZonedDateTime)
        OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC)), Arguments.of("OffsetDateTime input should survive round‑trip unchanged", OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5)), (java.util.function.Consumer<Converter>) mock -> {
            when(mock.convert(any(), eq(ZonedDateTime.class))).thenAnswer(inv -> ((OffsetDateTime) inv.getArgument(0)).toZonedDateTime());
        }, // 5 – Instant → UTC ZonedDateTime
        OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5))), Arguments.of("Instant converted to UTC ZonedDateTime should keep the same instant", Instant.parse("2022-03-10T12:00:00Z"), (java.util.function.Consumer<Converter>) mock -> {
            when(mock.convert(any(), eq(ZonedDateTime.class))).thenAnswer(inv -> ZonedDateTime.ofInstant((Instant) inv.getArgument(0), ZoneOffset.UTC));
        }, // 6 – java.util.Date → system default zone
        OffsetDateTime.of(2022, 3, 10, 12, 0, 0, 0, ZoneOffset.UTC)), Arguments.of("Date converted using system default zone", new Date(0L), (java.util.function.Consumer<Converter>) mock -> {
            when(mock.convert(any(), eq(ZonedDateTime.class))).thenAnswer(inv -> ZonedDateTime.ofInstant(((Date) inv.getArgument(0)).toInstant(), ZoneId.systemDefault()));
        }, // 7 – Timestamp → Europe/Berlin (UTC+2 in summer)
        OffsetDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault())), Arguments.of("Timestamp converted to Europe/Berlin zone", Timestamp.valueOf("2023-07-01 15:45:30"), (java.util.function.Consumer<Converter>) mock -> {
            when(mock.convert(any(), eq(ZonedDateTime.class))).thenAnswer(inv -> ZonedDateTime.ofInstant(((Timestamp) inv.getArgument(0)).toInstant(), ZoneId.of("Europe/Berlin")));
        }, // 8 – LocalDateTime → America/New_York (standard time, UTC‑5)
        OffsetDateTime.of(2023, 7, 1, 15, 45, 30, 0, ZoneOffset.ofHours(2))), Arguments.of("LocalDateTime attached to America/New_York zone (standard time)", LocalDateTime.of(2024, 2, 29, 8, 0), (java.util.function.Consumer<Converter>) mock -> {
            when(mock.convert(any(), eq(ZonedDateTime.class))).thenAnswer(inv -> ZonedDateTime.of((LocalDateTime) inv.getArgument(0), ZoneId.of("America/New_York")));
        }, // 9 – DST fall‑back transition string
        OffsetDateTime.of(2024, 2, 29, 8, 0, 0, 0, ZoneOffset.ofHours(-5))), Arguments.of("String on DST fall‑back transition must keep explicit offset", "2023-11-05T01:30:00-04:00[America/New_York]", (java.util.function.Consumer<Converter>) mock -> {
            when(mock.convert(any(), eq(ZonedDateTime.class))).thenAnswer(inv -> ZonedDateTime.parse((String) inv.getArgument(0), DateTimeFormatter.ISO_ZONED_DATE_TIME));
        }, // 10 – ZonedDateTime with non‑hour offset (+05:30)
        OffsetDateTime.of(2023, 11, 5, 1, 30, 0, 0, ZoneOffset.ofHours(-4))), Arguments.of("ZonedDateTime with +05:30 offset should preserve exact offset", ZonedDateTime.of(2023, 12, 31, 23, 0, 0, 0, ZoneId.of("Asia/Kolkata")), (java.util.function.Consumer<Converter>) mock -> {
            when(mock.convert(any(), eq(ZonedDateTime.class))).thenAnswer(inv -> inv.getArgument(0));
        }, OffsetDateTime.of(2023, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30))));
    }

    @Test
    void shouldConvertStringRepresentingZonedDateTimeToOffsetDateTime() {
        // GIVEN
        String isoString = "2023-08-15T12:34:56+02:00[Europe/Paris]";
        // WHEN
        OffsetDateTime result = StringConversions.toOffsetDateTime(isoString, converter);
        // THEN
        assertNotNull(result, "Result should not be null for a valid ISO string");
        ZonedDateTime expectedZdt = ZonedDateTime.parse(isoString, DateTimeFormatter.ISO_ZONED_DATE_TIME);
        OffsetDateTime expected = expectedZdt.toOffsetDateTime();
        assertEquals(expected, result, "Converted OffsetDateTime does not match expected value");
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        OffsetDateTime result = StringConversions.toOffsetDateTime(source, realConverter);
        // THEN
        assertNull(result, "Result should be null when the source object is null");
    }

    @Test
    void shouldReturnNullWhenUnderlyingConversionFails() {
        // GIVEN
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(ZonedDateTime.class))).thenReturn(null);
        // WHEN
        OffsetDateTime result = StringConversions.toOffsetDateTime(new Object(), mock);
        // THEN
        assertNull(result, "Result should be null when toZonedDateTime cannot produce a ZonedDateTime");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("happyPathProvider")
    void happyPathTests(String description, Object from, java.util.function.Consumer<Converter> mockConfigurer, OffsetDateTime expected) {
        // GIVEN
        Converter mock = mock(Converter.class);
        mockConfigurer.accept(mock);
        // WHEN
        OffsetDateTime result = StringConversions.toOffsetDateTime(from, mock);
        // THEN
        assertEquals(expected, result, () -> "Unexpected OffsetDateTime for case: " + description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void whenConverterReturnsNull_thenResultIsNull() {
        // GIVEN
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(ZonedDateTime.class))).thenReturn(null);
        // WHEN
        OffsetDateTime result = StringConversions.toOffsetDateTime("any", mock);
        // THEN
        assertNull(result, "Expected null when the Converter cannot produce a ZonedDateTime");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldThrowNPEWhenConverterIsNull() {
        // GIVEN
        Object source = "anyValue";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toOffsetDateTime(source, null), "NullPointerException expected when converter argument is null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldPropagateIllegalArgumentExceptionFromConverter() {
        // GIVEN
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(ZonedDateTime.class))).thenThrow(new IllegalArgumentException("Unsupported type"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toOffsetDateTime(new Object(), mock), "IllegalArgumentException should bubble up unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldPropagateDateTimeParseExceptionFromConverter() {
        // GIVEN
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(ZonedDateTime.class))).thenThrow(new DateTimeParseException("Invalid date", "2023-02-30T10:00:00", 0));
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> StringConversions.toOffsetDateTime("2023-02-30T10:00:00", mock), "DateTimeParseException must propagate");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldPropagateUncheckedExceptionFromConverter() {
        // GIVEN
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(ZonedDateTime.class))).thenThrow(new IllegalStateException("Unexpected state"));
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> StringConversions.toOffsetDateTime("2023-01-01T00:00:00Z", mock), "Unchecked exceptions must not be swallowed");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shouldPropagateRuntimeExceptionFromConverter() {
        // GIVEN
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(ZonedDateTime.class))).thenThrow(new RuntimeException("Boom"));
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> StringConversions.toOffsetDateTime(ZonedDateTime.of(2023, 6, 15, 12, 0, 0, 0, ZoneId.of("UTC")), mock), "RuntimeException must propagate");
    }
}
