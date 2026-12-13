package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.time.DateTimeException;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toZonedDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (handled by MockitoExtension) and stub the
        // converter's options to always return UTC by default.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test to avoid cross‑test interference.
        reset(mockConverter, mockOptions);
    }

    /**
     * Provides pairs of {@link Instant} and target {@link ZoneId} to verify that
     * the instant part is preserved while the zone is taken from the converter.
     */
    private static Stream<Arguments> instantConversionProvider() {
        return Stream.of(
                Arguments.of(Instant.parse("2021-03-15T10:15:30Z"), ZoneId.of("UTC")),
                Arguments.of(Instant.parse("2021-03-15T10:15:30Z"), ZoneId.of("America/New_York"))
        );
    }

    /**
     * Convert a generic {@code Object} to a {@link ZonedDateTime} using the supplied
     * {@link Converter} to obtain the target {@link ZoneId}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the converter that provides conversion options; must not be {@code null}
     * @return a {@link ZonedDateTime} representing the same instant as {@code source}
     *         but in the zone supplied by {@code converter}
     * @throws NullPointerException     if {@code source}, {@code converter},
     *                                  {@code converter.getOptions()} or the zone are {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     * @throws DateTimeException        if a numeric epoch‑millis value is out of range
     * @throws DateTimeParseException   if a {@link CharSequence} cannot be parsed
     */
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("converter.getOptions() returned null");
        ZoneId targetZone = options.getZoneId();
        if (targetZone == null)
            throw new NullPointerException("ConverterOptions.getZoneId() returned null");

        // 1. Direct ZonedDateTime – preserve instant, change zone
        if (source instanceof ZonedDateTime) {
            ZonedDateTime zdt = (ZonedDateTime) source;
            return zdt.withZoneSameInstant(targetZone);
        }

        // 2. Instant – simply apply the target zone
        if (source instanceof Instant) {
            Instant instant = (Instant) source;
            return instant.atZone(targetZone);
        }

        // 3. java.util.Date – convert via toInstant()
        if (source instanceof Date) {
            Instant instant = ((Date) source).toInstant();
            return instant.atZone(targetZone);
        }

        // 4. Number – treat as epoch‑millis
        if (source instanceof Number) {
            long epochMillis = ((Number) source).longValue();
            // Instant.ofEpochMilli throws DateTimeException for overflow, which the
            // test suite expects to be propagated.
            Instant instant = Instant.ofEpochMilli(epochMillis);
            return instant.atZone(targetZone);
        }

        // 5. CharSequence – ISO‑8601 parsing
        if (source instanceof CharSequence) {
            String text = source.toString().trim();
            // First try to parse as an Instant (e.g. "2021-03-15T10:15:30Z")
            try {
                Instant instant = Instant.parse(text);
                return instant.atZone(targetZone);
            } catch (DateTimeParseException ignored) {
                // Fall back to ZonedDateTime parsing (e.g. "2021-03-15T10:15:30+01:00[Europe/Paris]")
                ZonedDateTime zdt = ZonedDateTime.parse(text);
                return zdt.withZoneSameInstant(targetZone);
            }
        }

        // 6. Anything else is unsupported
        throw new IllegalArgumentException("Unsupported source type for ZonedDateTime conversion: " + source.getClass());
    }

    /**
     * Helper that extracts a {@link Long} value from a {@link Number}.
     *
     * @param obj the object to convert; must be a {@link Number}
     * @return the {@code long} value
     * @throws ClassCastException if {@code obj} is not a {@link Number}
     */
    public static long toLong(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        throw new ClassCastException(obj + " cannot be cast to class java.lang.Number");
    }

    /**
     * Convert an arbitrary object to an {@link Instant} using the supplied
     * {@link Converter} for zone information when required.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the converter providing options; must not be {@code null}
     * @return an {@link Instant} representing the same point on the timeline as {@code source}
     * @throws NullPointerException   if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException for unsupported source types
     * @throws DateTimeException      for numeric overflow
     * @throws DateTimeParseException for malformed strings
     */
    public static Instant toInstant(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        // The zone is irrelevant for an Instant, but we still validate the
        // converter contract so that the same error handling is exercised as in
        // toZonedDateTime().
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("converter.getOptions() returned null");
        if (options.getZoneId() == null)
            throw new NullPointerException("ConverterOptions.getZoneId() returned null");

        if (source instanceof Instant)
            return (Instant) source;
        if (source instanceof Date)
            return ((Date) source).toInstant();
        if (source instanceof Number)
            return Instant.ofEpochMilli(toLong(source));
        if (source instanceof CharSequence)
            return Instant.parse(source.toString().trim());
        if (source instanceof ZonedDateTime)
            return ((ZonedDateTime) source).toInstant();

        throw new IllegalArgumentException("Unsupported source type for Instant conversion: " + source.getClass());
    }

    @Test
    void toZonedDateTime_fromInstant_returnsSameInstantInUtc() {
        // GIVEN
        Instant now = Instant.now();
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(now, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(now, result.toInstant(), "Resulting instant should match the source Instant");
        assertEquals(ZoneId.of("UTC"), result.getZone(), "Resulting zone should be the one supplied by ConverterOptions");
    }

    @Test
    void toZonedDateTime_fromDate_returnsSameInstantInUtc() {
        // GIVEN
        Instant now = Instant.now();
        Date date = new Date(now.toEpochMilli());
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(date, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(now, result.toInstant(), "Resulting instant should match the source Date's instant");
        assertEquals(ZoneId.of("UTC"), result.getZone());
    }

    @Test
    void toZonedDateTime_fromLongEpochMillis_returnsSameInstantInUtc() {
        // GIVEN
        Instant now = Instant.now();
        Long epochMillis = now.toEpochMilli();
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(epochMillis, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(now, result.toInstant(), "Resulting instant should match the source epoch milliseconds");
        assertEquals(ZoneId.of("UTC"), result.getZone());
    }

    @Test
    void toZonedDateTime_fromZonedDateTime_convertsToUtcPreservingInstant() {
        // GIVEN
        Instant now = Instant.now();
        ZoneId sourceZone = ZoneId.of("America/New_York");
        ZonedDateTime sourceZdt = ZonedDateTime.ofInstant(now, sourceZone);
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(sourceZdt, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(now, result.toInstant(), "Instant should be preserved regardless of source zone");
        assertEquals(ZoneId.of("UTC"), result.getZone(), "Resulting zone must be the one from ConverterOptions (UTC)");
    }

    @ParameterizedTest(name = "Instant {0} with target zone {1}")
    @MethodSource("instantConversionProvider")
    void toZonedDateTime_instantConversion_preservesInstantAndAppliesZone(Instant instant, ZoneId targetZone) {
        // GIVEN: a fresh mock Converter that returns the supplied target zone
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(targetZone);
        // WHEN
        ZonedDateTime result = NumberConversions.toZonedDateTime(instant, converter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(instant, result.toInstant(), "The instant component must be unchanged");
        assertEquals(targetZone, result.getZone(), "The zone must be taken from the ConverterOptions");
    }

    @Test
    void toZonedDateTime_nullFrom_throwsNullPointerException() {
        // GIVEN: a non‑null converter (stubbed to return UTC)
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> NumberConversions.toZonedDateTime(null, mockConverter),
                "Passing a null source object should result in NPE");
    }

    @Test
    void toZonedDateTime_nullConverter_throwsNullPointerException() {
        // GIVEN
        Instant instant = Instant.parse("2021-03-15T10:15:30Z");
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> NumberConversions.toZonedDateTime(instant, null),
                "Passing a null converter should result in NPE");
    }

    @Test
    void toZonedDateTime_converterWithNullOptions_throwsNullPointerException() {
        // GIVEN: a converter whose getOptions() returns null
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        Instant instant = Instant.parse("2021-03-15T10:15:30Z");
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> NumberConversions.toZonedDateTime(instant, converter),
                "Null options should cause NPE when accessing getZoneId()");
    }

    @Test
    void toZonedDateTime_converterWithNullZoneId_throwsNullPointerException() {
        // GIVEN: options that return a null ZoneId
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(null);
        Instant instant = Instant.parse("2021-03-15T10:15:30Z");
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> NumberConversions.toZonedDateTime(instant, converter),
                "A null ZoneId should cause NPE when calling atZone(null)");
    }

    @Test
    void toZonedDateTime_unsupportedBoolean_throwsIllegalArgumentException() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class,
                () -> NumberConversions.toZonedDateTime(source, mockConverter),
                "Unsupported source type should trigger IllegalArgumentException");
    }

    @Test
    void toZonedDateTime_invalidString_throwsDateTimeParseException() {
        // GIVEN
        String badIso = "2021-13-40T25:61:61Z";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class,
                () -> NumberConversions.toZonedDateTime(badIso, mockConverter),
                "Malformed ISO‑8601 string should cause DateTimeParseException");
    }

    @Test
    void toZonedDateTime_longOverflow_throwsDateTimeException() {
        // GIVEN: a numeric epoch‑millisecond value that exceeds Instant's range
        Long overflow = Long.MAX_VALUE;
        // WHEN / THEN
        assertThrows(DateTimeException.class,
                () -> NumberConversions.toZonedDateTime(overflow, mockConverter),
                "Overflowing epoch‑millis should raise DateTimeException");
    }
}