package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toOffsetDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    /**
     * Simple {@link Converter} that always returns a {@link SimpleOptions}.
     */
//     private static final class StubConverter extends Converter {

        private final ConverterOptions options;

//         StubConverter(ZoneId zoneId) {
            this.options = new SimpleOptions(zoneId);
        }

        @Override
        public ConverterOptions getOptions() {
            return options;
        }
    }

    /**
     * Converter whose {@code getOptions()} returns {@code null}.
     */
//     private static final class StubConverterWithNullOptions extends Converter {

        @Override
        public ConverterOptions getOptions() {
            return null;
        }
    }

    /**
     * Converter whose {@code getOptions()} throws an {@link IllegalStateException}.
     */
//     private static final class StubConverterThrowsOnGetOptions extends Converter {

        @Override
        public ConverterOptions getOptions() {
            throw new IllegalStateException("forced exception from getOptions()");
        }
    }

    /**
     * Converter that returns a {@link BadOptions} instance.
     */
//     private static final class StubConverterWithBadOptions extends Converter {

        @Override
        public ConverterOptions getOptions() {
            return new BadOptions();
        }
    }

    /**
     * Options implementation that simply returns a fixed {@link ZoneId}.
     */
    private static final class SimpleOptions implements ConverterOptions {

        private final ZoneId zoneId;

        SimpleOptions(ZoneId zoneId) {
            this.zoneId = zoneId;
        }

        @Override
        public ZoneId getZoneId() {
            return zoneId;
        }
    }

    /**
     * Options implementation whose {@code getZoneId()} throws {@link IllegalArgumentException}.
     */
    private static final class BadOptions implements ConverterOptions {

        @Override
        public ZoneId getZoneId() {
            throw new IllegalArgumentException("forced exception from getZoneId()");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default behaviour for the generic mock – can be overridden in each test.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test
        reset(mockConverter, mockOptions);
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// UTC zone
        Arguments.of(Timestamp.valueOf("2023-01-01 12:34:56.789"), mockConverterWithZone(ZoneId.of("UTC")), "2023-01-01T12:34:56.789Z", "Converts a valid java.sql.Timestamp to an OffsetDateTime using UTC zone."), // America/New_York – edge of day
        Arguments.of(Timestamp.valueOf("2022-12-31 23:59:59.000"), mockConverterWithZone(ZoneId.of("America/New_York")), "2023-01-01T04:59:59-05:00", "Converts a Timestamp at the edge of a day to an OffsetDateTime using New York zone."), // Asia/Tokyo – leap day
        Arguments.of(Timestamp.valueOf("2020-02-29 00:00:00.000"), mockConverterWithZone(ZoneId.of("Asia/Tokyo")), "2020-02-29T09:00:00+09:00", "Handles a leap‑day Timestamp and converts it to OffsetDateTime using Tokyo zone."));
    }

    private static Converter mockConverterWithZone(ZoneId zoneId) {
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(new SimpleOptions(zoneId));
        return converter;
    }

    private static Converter mockConverterWithNullOptions() {
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        return converter;
    }

    private static Converter mockConverterThrowsOnGetOptions() {
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenThrow(new IllegalStateException("forced exception from getOptions()"));
        return converter;
    }

    private static Converter mockConverterWithBadOptions() {
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(new BadOptions());
        return converter;
    }

    @Test
    void toOffsetDateTime_UtcZone_returnsCorrectOffsetDateTime() {
        // GIVEN
        ZoneId zoneId = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Timestamp timestamp = Timestamp.from(instant);
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(timestamp, mockConverter);
        // THEN
        OffsetDateTime expected = ZonedDateTime.ofInstant(instant, zoneId).toOffsetDateTime();
        assertEquals(expected, result, "OffsetDateTime should match the UTC zone conversion");
    }

    @Test
    void toOffsetDateTime_NyZone_returnsCorrectOffsetDateTime() {
        // GIVEN
        ZoneId zoneId = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // summer time -> EDT (UTC‑04:00)
        Instant instant = Instant.parse("2023-06-15T08:00:00Z");
        Timestamp timestamp = Timestamp.from(instant);
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(timestamp, mockConverter);
        // THEN
        OffsetDateTime expected = ZonedDateTime.ofInstant(instant, zoneId).toOffsetDateTime();
        assertEquals(expected, result, "OffsetDateTime should reflect the New York zone offset");
    }

    @Test
    void toOffsetDateTime_NullTimestamp_throwsClassCastException() {
        // GIVEN
        ZoneId zoneId = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        Object notATimestamp = new Object();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toOffsetDateTime(notATimestamp, mockConverter), "Passing a non‑Timestamp object should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalConversionProvider")
    void toOffsetDateTime_normalConversion(Timestamp from, Converter converter, String expectedIso, String description) {
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(from, converter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
        assertEquals(expected, result, description);
    }

    @Test
    void toOffsetDateTime_nullFrom_throwsNullPointerException() {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(null, mockConverter), "Passing a null `from` argument should result in NullPointerException");
    }

    @Test
    void toOffsetDateTime_wrongType_throwsClassCastException() {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Object notATimestamp = "2023-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toOffsetDateTime(notATimestamp, mockConverter), "Providing an object that is not a Timestamp should cause ClassCastException");
    }

    @Test
    void toOffsetDateTime_nullConverter_throwsNullPointerException() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-01-01 00:00:00.000");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(ts, null), "A null `converter` should cause NullPointerException when getOptions() is invoked");
    }

    @Test
    void toOffsetDateTime_converterWithNullOptions_throwsNullPointerException() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-01-01 00:00:00.000");
        Converter converter = mockConverterWithNullOptions();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toOffsetDateTime(ts, converter), "If Converter#getOptions() returns null, a NullPointerException is expected");
    }

    @Test
    void toOffsetDateTime_nanosecondPrecision_preserved() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-05-15 10:20:30.123456789");
        Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.parse("2023-05-15T10:20:30.123456789Z");
        assertEquals(expected, result, "Nanosecond fraction must be preserved in the result");
    }

    @Test
    void toOffsetDateTime_dstSpringForward_gapHandled() {
        // GIVEN
        // Europe/Paris DST start
        Instant instant = Instant.parse("2021-03-28T01:30:00Z");
        Timestamp ts = Timestamp.from(instant);
        Converter converter = mockConverterWithZone(ZoneId.of("Europe/Paris"));
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.parse("2021-03-28T02:30:00+01:00");
        assertEquals(expected, result, "Spring‑forward gap should resolve to the offset in effect at the instant");
    }

    @Test
    void toOffsetDateTime_dstAutumnOverlap_resolvesEarlierOffset() {
        // GIVEN
        // Europe/Paris DST end
        Instant instant = Instant.parse("2021-10-31T01:30:00Z");
        Timestamp ts = Timestamp.from(instant);
        Converter converter = mockConverterWithZone(ZoneId.of("Europe/Paris"));
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.parse("2021-10-31T03:30:00+02:00");
        assertEquals(expected, result, "During overlap, the earlier offset (+02) should be used");
    }

    @Test
    void toOffsetDateTime_unixEpoch_utc() {
        // GIVEN
        Timestamp ts = Timestamp.from(Instant.EPOCH);
        Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.parse("1970-01-01T00:00:00Z");
        assertEquals(expected, result);
    }

    @Test
    void toOffsetDateTime_preEpoch_oneDayBefore_utc() {
        // GIVEN
        // -1 day in milliseconds
        long oneDayMinus = -86_400_000L;
        Timestamp ts = new Timestamp(Instant.ofEpochMilli(oneDayMinus).toEpochMilli());
        Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.parse("1969-12-31T00:00:00Z");
        assertEquals(expected, result);
    }

    @Test
    void toOffsetDateTime_farFutureDate_utc() {
        // GIVEN
        Timestamp ts = Timestamp.from(Instant.parse("3000-01-01T12:00:00Z"));
        Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.parse("3000-01-01T12:00:00Z");
        assertEquals(expected, result);
    }

    @Test
    void toOffsetDateTime_fixedOffsetZone_correctResult() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-01-01 00:00:00.000");
        Converter converter = mockConverterWithZone(ZoneOffset.ofHoursMinutes(5, 30));
        // WHEN
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(ts, converter);
        // THEN
        OffsetDateTime expected = OffsetDateTime.parse("2023-01-01T05:30:00+05:30");
        assertEquals(expected, result);
    }

    @Test
    void toOffsetDateTime_converterThrowsOnGetOptions_propagatesException() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-01-01 00:00:00.000");
        Converter converter = mockConverterThrowsOnGetOptions();
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> TimestampConversions.toOffsetDateTime(ts, converter));
        assertEquals("forced exception from getOptions()", ex.getMessage());
    }

    @Test
    void toOffsetDateTime_optionsThrowOnGetZoneId_propagatesException() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2023-01-01 00:00:00.000");
        Converter converter = mockConverterWithBadOptions();
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> TimestampConversions.toOffsetDateTime(ts, converter));
        assertEquals("forced exception from getZoneId()", ex.getMessage());
    }
}