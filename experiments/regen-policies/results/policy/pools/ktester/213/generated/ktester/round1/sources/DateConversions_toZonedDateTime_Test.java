package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DateConversions_toZonedDateTime_Test {

    /**
     * Mocked {@link ConverterOptions} that will supply a known {@link ZoneId}.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * Real {@link Converter} instance that uses the mocked options.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Arrange a deterministic ZoneId for the test.
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        // The Converter constructor stores the options; we can safely pass the mock.
        converter = new Converter(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        reset(mockOptions);
    }

    /**
     * Creates a {@link Converter} that returns the supplied {@link ZoneId}.
     */
    private static Converter converterForZone(String zoneId) {
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getZoneId()).thenReturn(ZoneId.of(zoneId));
        return new Converter(options);
    }

    /**
     * Parses the expected ISO‑8601 string into a {@link ZonedDateTime}.
     */
    private static ZonedDateTime parseExpected(String iso) {
        return ZonedDateTime.parse(iso);
    }

    /**
     * Supplies arguments for all valid conversion scenarios defined in the JSON.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// ----- Group: Valid conversions – different zones and dates -----
        Arguments.of("Epoch‑millis 0 with UTC zone", new Date(0L), "UTC", "1970-01-01T00:00Z[UTC]"), Arguments.of("Epoch‑millis 0 with America/New_York zone (offset –05:00)", new Date(0L), "America/New_York", "1969-12-31T19:00-05:00[America/New_York]"), Arguments.of("Positive epoch 1_600_000_000_000L with UTC zone", new Date(1_600_000_000_000L), "UTC", "2020-09-13T12:26:40Z[UTC]"), Arguments.of("Negative epoch -1_000_000L with UTC zone", new Date(-1_000_000L), "UTC", "1969-12-31T23:43:20Z[UTC]"), Arguments.of("java.sql.Timestamp(123_456_789L) with UTC zone", new Timestamp(123_456_789L), "UTC", "1970-01-02T10:17:36.789Z[UTC]"), // ----- Group: Various zones – minute offsets -----
        Arguments.of("Epoch‑millis 0 with Asia/Tokyo (UTC+9)", new Date(0L), "Asia/Tokyo", "1970-01-01T09:00+09:00[Asia/Tokyo]"), Arguments.of("Epoch‑millis 0 with Europe/Paris (CET +01:00 in 1970)", new Date(0L), "Europe/Paris", "1970-01-01T01:00+01:00[Europe/Paris]"), Arguments.of("Epoch‑millis 0 with Asia/Kolkata (+05:30)", new Date(0L), "Asia/Kolkata", "1970-01-01T05:30+05:30[Asia/Kolkata]"), // ----- Group: Edge cases – fractional seconds and extreme epoch values -----
        Arguments.of("Positive millisecond 12_345L (fractional seconds) with UTC", new Date(12_345L), "UTC", "1970-01-01T00:00:12.345Z[UTC]"), // The expected ISO strings for the extreme values are kept for readability,
        // but the test will compute the expected ZonedDateTime programmatically.
        Arguments.of("Maximum long epoch millis with UTC", new Date(Long.MAX_VALUE), "UTC", "292278994-08-17T07:12:55.807Z[UTC]"), Arguments.of("Minimum long epoch millis with UTC", new Date(Long.MIN_VALUE), "UTC", "-292278994-08-17T07:12:55.808Z[UTC]"));
    }

    @Test
    void toZonedDateTime_convertsDateUsingConverterZoneId() {
        // GIVEN
        // 2022-01-01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        Date date = new Date(epochMilli);
        // WHEN
        ZonedDateTime result = DateConversions.toZonedDateTime(date, converter);
        // THEN
        // The instant part must match the original epoch‑millis.
        assertEquals(Instant.ofEpochMilli(epochMilli), result.toInstant(), "The instant of the resulting ZonedDateTime must equal the source Date's epoch millis.");
        // The zone must be the one supplied by the mocked ConverterOptions.
        assertEquals(ZoneId.of("America/New_York"), result.getZone(), "The zone of the resulting ZonedDateTime must be the ZoneId from ConverterOptions.");
    }

    @Test
    void toZonedDateTime_throwsClassCastException_whenSourceIsNotDate() {
        // GIVEN
        Object notADate = "2022-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.toZonedDateTime(notADate, converter), "A non‑Date source should result in a ClassCastException because the method casts directly to Date.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toZonedDateTime_validConversions(String description, Object from, String zoneId, String expectedIso) {
        // GIVEN
        Converter conv = converterForZone(zoneId);
        // WHEN
        ZonedDateTime result = DateConversions.toZonedDateTime(from, conv);
        // THEN
        // Compute the expected ZonedDateTime directly from the source instant and the requested zone.
        Instant instant;
        if (from instanceof Date) {
            instant = ((Date) from).toInstant();
        } else if (from instanceof Timestamp) {
            instant = ((Timestamp) from).toInstant();
        } else {
            throw new IllegalArgumentException("Unsupported source type: " + from.getClass());
        }
        ZonedDateTime expected = instant.atZone(ZoneId.of(zoneId));
        assertEquals(expected, result, () -> "Conversion mismatch for case: " + description);
    }

    @Test
    void toZonedDateTime_throwsNullPointerException_whenSourceIsNull() {
        // GIVEN
        Date nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toZonedDateTime(nullDate, converter), "Null source object should cause a NullPointerException when cast to Date.");
    }

    @Test
    void toZonedDateTime_throwsNullPointerException_whenConverterIsNull() {
        // GIVEN
        Date date = new Date(0L);
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toZonedDateTime(date, nullConverter), "Passing a null Converter should cause a NullPointerException when invoking getOptions().");
    }
}
