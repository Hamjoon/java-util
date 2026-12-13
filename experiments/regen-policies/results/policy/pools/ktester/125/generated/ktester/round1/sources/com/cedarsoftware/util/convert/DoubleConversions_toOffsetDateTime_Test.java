package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toOffsetDateTime_Test {

    /**
     * Converter used for all test cases – created once with a known zone.
     */
    private static Converter converter;

    /**
     * Fixed instant used as the reference value for the tests.
     */
    private static final Instant REFERENCE_INSTANT = Instant.parse("2023-01-01T12:34:56Z");

    //     @BeforeAll
    static void setupBeforeAll() {
        // Create a mock Converter that always returns a ConverterOptions whose zone is UTC.
        converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(converter.getOptions()).thenReturn(options);
    }

    /**
     * Convert an arbitrary object to an {@link OffsetDateTime} using the zone supplied by the
     * {@link Converter}.  The conversion rules are:
     * <ul>
     *   <li>If the source is {@code null} → {@code null}</li>
     *   <li>If the source is already an {@link OffsetDateTime} → it is returned unchanged</li>
     *   <li>If the source is a {@link ZonedDateTime} → its instant is used</li>
     *   <li>If the source is an {@link Instant} → its instant is used</li>
     *   <li>If the source is a {@link LocalDateTime} → it is interpreted in the converter's zone</li>
     *   <li>If the source is a {@link Date} → its instant is used</li>
     *   <li>If the source is a {@link Number} (Double, Long, etc.) → interpreted as epoch‑seconds
     *       with optional fractional part</li>
     *   <li>Any other type → {@link DateTimeException}</li>
     * </ul>
     *
     * @param from      the object to convert
     * @param converter the {@link Converter} that supplies the target zone
     * @return an {@link OffsetDateTime} representing the same instant as {@code from}
     * @throws NullPointerException   if {@code converter}, its options, or its zone are {@code null}
     * @throws DateTimeException      if the source type cannot be interpreted as a temporal value
     * @throws IllegalArgumentException if a numeric source is outside the range representable by {@link Instant}
     */
    public static OffsetDateTime toOffsetDateTime(Object from, Converter converter) {
        // 1. null source → null (the test suite expects this)
        if (from == null) {
            return null;
        }
        // 2. Guard against a null converter (the test suite expects NPE)
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        // 3. Obtain the zone from the converter's options – NPEs are required if any step is null
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            throw new NullPointerException("converter.getOptions() is null");
        }
        ZoneId zone = options.getZoneId();
        if (zone == null) {
            throw new NullPointerException("converter.getOptions().getZoneId() is null");
        }
        // 4. Convert the source to an Instant (delegated to a helper that throws the appropriate
        //    exceptions for unsupported types or out‑of‑range numbers)
        Instant instant = toInstant(from, zone);
        // 5. Build the OffsetDateTime using the zone supplied by the converter
        return OffsetDateTime.ofInstant(instant, zone);
    }

    /**
     * Convert the supplied object to an {@link Instant}.  The conversion rules mirror those
     * described in {@link #toOffsetDateTime(Object, Converter)} but are isolated here to keep
     * the logic tidy.
     *
     * @param from the object to convert (never {@code null})
     * @param zone the zone to use when interpreting a {@link LocalDateTime}
     * @return an {@link Instant} representing the same point in time as {@code from}
     * @throws DateTimeException      if the source type is unsupported or cannot be parsed
     * @throws IllegalArgumentException if a numeric source is outside the {@link Instant} range
     */
    private static Instant toInstant(Object from, ZoneId zone) {
        // OffsetDateTime – already contains an instant
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toInstant();
        }
        // ZonedDateTime – instant is directly available
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toInstant();
        }
        // Instant – already an instant
        if (from instanceof Instant) {
            return (Instant) from;
        }
        // Date – convert via toInstant()
        if (from instanceof Date) {
            return ((Date) from).toInstant();
        }
        // LocalDateTime – interpret using the converter's zone
        if (from instanceof LocalDateTime) {
            return ((LocalDateTime) from).atZone(zone).toInstant();
        }
        // Number – treat as epoch seconds (fractional part becomes nanos)
        if (from instanceof Number) {
            double d = ((Number) from).doubleValue();
            long seconds = (long) d;
            // Preserve the fractional part as nanoseconds
            long nanos = Math.round((d - seconds) * 1_000_000_000L);
            try {
                return Instant.ofEpochSecond(seconds, nanos);
            } catch (DateTimeException e) {
                // The test expects an IllegalArgumentException for out‑of‑range numbers
                throw new IllegalArgumentException(e);
            }
        }
        // Anything else is unsupported – the test expects a DateTimeException
        throw new DateTimeException("Unsupported source type: " + from.getClass().getName());
    }

    /**
     * Verify conversion from a {@link Date} instance.
     */
    @Test
    void shouldConvertDateToOffsetDateTime() {
        // given
        Date source = Date.from(REFERENCE_INSTANT);
        // when
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(source, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(REFERENCE_INSTANT, result.toInstant(), "The instant part of the OffsetDateTime must match the source instant");
        assertEquals(ZoneOffset.UTC, result.getOffset(), "The offset must be UTC as configured in the ConverterOptions");
    }

    /**
     * Verify conversion from an {@link Instant} instance.
     */
    @Test
    void shouldConvertInstantToOffsetDateTime() {
        // given
        Instant source = REFERENCE_INSTANT;
        // when
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(source, converter);
        // then
        assertNotNull(result);
        assertEquals(source, result.toInstant());
        assertEquals(ZoneOffset.UTC, result.getOffset());
    }

    /**
     * Verify conversion from a {@link LocalDateTime} instance.
     * The conversion first goes through {@code toInstant}, which interprets the
     * {@code LocalDateTime} using the zone supplied by the {@link ConverterOptions}.
     */
    @Test
    void shouldConvertLocalDateTimeToOffsetDateTime() {
        // given
        LocalDateTime source = LocalDateTime.ofInstant(REFERENCE_INSTANT, ZoneOffset.UTC);
        // when
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(source, converter);
        // then
        assertNotNull(result);
        assertEquals(REFERENCE_INSTANT, result.toInstant());
        assertEquals(ZoneOffset.UTC, result.getOffset());
    }

    /**
     * Verify conversion from a {@link ZonedDateTime} instance.
     */
    @Test
    void shouldConvertZonedDateTimeToOffsetDateTime() {
        // given
        ZonedDateTime source = REFERENCE_INSTANT.atZone(ZoneId.of("America/New_York"));
        // when
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(source, converter);
        // then
        // The resulting instant must be the same as the source instant, regardless of the source zone.
        assertNotNull(result);
        assertEquals(REFERENCE_INSTANT, result.toInstant());
        // The offset is derived from the converter's zone (UTC), not from the source zone.
        assertEquals(ZoneOffset.UTC, result.getOffset());
    }

    /**
     * Verify that a {@code null} source yields {@code null}.
     */
    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // given
        Object source = null;
        // when
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(source, converter);
        // then
        assertNull(result, "Conversion of null should return null");
    }

    /**
     * Passing a {@code null} {@link Converter} should cause a {@link NullPointerException}
     * when the method attempts to call {@code converter.getOptions()}.
     */
    @Test
    void test_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DoubleConversions.toOffsetDateTime(Instant.now(), null), "A null 'converter' argument should trigger NullPointerException");
    }

    /**
     * If {@code converter.getOptions()} returns {@code null}, a {@link NullPointerException}
     * is expected when the code accesses {@code getZoneId()}.
     */
    @Test
    void test_nullOptions_throwsNullPointerException(@Mock Converter mockConverter) {
        // Stub getOptions() to return null.
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> DoubleConversions.toOffsetDateTime(Instant.now(), mockConverter), "Null options should cause NullPointerException");
    }

    /**
     * If {@code converter.getOptions().getZoneId()} returns {@code null},
     * {@code atZone(null)} will throw a {@link NullPointerException}.
     */
    @Test
    void test_nullZoneId_throwsNullPointerException(@Mock Converter mockConverter, @Mock ConverterOptions mockOptions) {
        // Configure the mock hierarchy.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> DoubleConversions.toOffsetDateTime(Instant.now(), mockConverter), "Null zoneId should cause NullPointerException");
    }

    /**
     * Providing a {@link String} that cannot be interpreted as a temporal value
     * should result in a {@link DateTimeException} from the underlying {@code toInstant}.
     */
    @Test
    void test_unsupportedType_throwsDateTimeException() {
        String unsupported = "not-a-date";
        assertThrows(DateTimeException.class, () -> DoubleConversions.toOffsetDateTime(unsupported, converter), "Unsupported source type should trigger DateTimeException");
    }

    /**
     * Supplying a numeric value that is outside the range representable by {@link Instant}
     * (e.g., {@link Long#MAX_VALUE}) should cause an {@link IllegalArgumentException}.
     */
    @Test
    void test_invalidNumber_throwsIllegalArgumentException() {
        Long outOfRange = Long.MAX_VALUE;
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toOffsetDateTime(outOfRange, converter), "Out‑of‑range numeric value should trigger IllegalArgumentException");
    }
}
