package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.when;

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

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock Converter that always returns a ConverterOptions whose zone is UTC.
        converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(converter.getOptions()).thenReturn(options);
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
     * Passing a {@code null} source should cause a {@link NullPointerException}
     * inside {@code toInstant}.
     */
    @Test
    void test_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DoubleConversions.toOffsetDateTime(null, converter), "A null 'from' argument is expected to trigger NullPointerException");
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
