package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateConversions_toZonedDateTime_Test {

    // A mock Converter that returns a stubbed ConverterOptions with a known ZoneId
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private Converter mockConverter;

    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    private static final ZoneId TEST_ZONE_UTC = ZoneId.of("UTC");

    /* --------------------------------------------------------------
     * Simple holder class to pass parameters to the parameterised tests.
     * -------------------------------------------------------------- */
    private static final class ArgumentsHolder {

        final Object from;

        final Converter converter;

        final ZonedDateTime expected;

        ArgumentsHolder(Object from, Converter converter, ZonedDateTime expected) {
            this.from = from;
            this.converter = converter;
            this.expected = expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the deep‑stubbed Converter so that getOptions().getZoneId() returns our test zone
        when(mockConverter.getOptions().getZoneId()).thenReturn(TEST_ZONE);
    }

    /* --------------------------------------------------------------
     * Helper to create a Converter stub that returns the supplied ZoneId.
     * -------------------------------------------------------------- */
    private static Converter converterWithZoneId(ZoneId zoneId) {
        Converter converter = mock(Converter.class, Answers.RETURNS_DEEP_STUBS);
        when(converter.getOptions().getZoneId()).thenReturn(zoneId);
        return converter;
    }

    /* --------------------------------------------------------------
     * Helper to create a Converter stub whose getOptions() returns null.
     * -------------------------------------------------------------- */
    private static Converter converterWithNullOptions() {
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        return converter;
    }

    /* --------------------------------------------------------------
     * Parameter sources for the various valid‑conversion groups.
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> validUtcProvider() {
        return Stream.of(new ArgumentsHolder(new Date(0L), converterWithZoneId(ZoneId.of("UTC")), ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.of("UTC"))), new ArgumentsHolder(// 2021‑06‑01T12:00:00Z
        new Date(1_622_548_800_000L), converterWithZoneId(ZoneId.of("UTC")), ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_622_548_800_000L), ZoneId.of("UTC"))));
    }

    private static Stream<ArgumentsHolder> validNonUtcProvider() {
        return Stream.of(new ArgumentsHolder(new Date(0L), converterWithZoneId(ZoneId.of("America/New_York")), ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.of("America/New_York"))), new ArgumentsHolder(// 2021‑06‑01T12:00:00Z
        new Date(1_622_548_800_000L), converterWithZoneId(ZoneId.of("Asia/Tokyo")), ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_622_548_800_000L), ZoneId.of("Asia/Tokyo"))));
    }

    private static Stream<ArgumentsHolder> negativeEpochProvider() {
        return Stream.of(new ArgumentsHolder(// 1969‑12‑31T00:00:00Z
        new Date(-86_400_000L), converterWithZoneId(ZoneId.of("UTC")), ZonedDateTime.ofInstant(Instant.ofEpochMilli(-86_400_000L), ZoneId.of("UTC"))));
    }

    private static Stream<ArgumentsHolder> timestampProvider() {
        return Stream.of(new ArgumentsHolder(new Timestamp(1_622_548_800_000L), converterWithZoneId(ZoneId.of("Asia/Tokyo")), ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_622_548_800_000L), ZoneId.of("Asia/Tokyo"))));
    }

    private static Stream<ArgumentsHolder> fixedOffsetProvider() {
        return Stream.of(new ArgumentsHolder(new Date(0L), converterWithZoneId(ZoneOffset.ofHoursMinutes(5, 30)), ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.ofHoursMinutes(5, 30))));
    }

    private static Stream<ArgumentsHolder> dstTransitionProvider() {
        // 2021‑03‑14 07:30 UTC corresponds to 2021‑03‑14 03:30 EDT (after spring‑forward)
        long epochMilli = ZonedDateTime.of(2021, 3, 14, 7, 30, 0, 0, ZoneOffset.UTC).toInstant().toEpochMilli();
        return Stream.of(new ArgumentsHolder(new Date(epochMilli), converterWithZoneId(ZoneId.of("America/New_York")), ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.of("America/New_York"))));
    }

    @Test
    void toZonedDateTime_convertsDateUsingConverterZone() {
        // GIVEN
        // 2022‑01‑01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        Date date = new Date(epochMilli);
        ZonedDateTime expected = Instant.ofEpochMilli(epochMilli).atZone(TEST_ZONE);
        // WHEN
        ZonedDateTime result = DateConversions.toZonedDateTime(date, mockConverter);
        // THEN
        assertEquals(expected, result, "The ZonedDateTime should reflect the same instant with the Converter's zone");
    }

    @Test
    void toZonedDateTime_withEpochZero() {
        // GIVEN
        // 1970‑01‑01T00:00:00Z
        Date date = new Date(0L);
        ZonedDateTime expected = Instant.ofEpochMilli(0L).atZone(TEST_ZONE);
        // WHEN
        ZonedDateTime result = DateConversions.toZonedDateTime(date, mockConverter);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void toZonedDateTime_nullDate_throwsNullPointerException() {
        // GIVEN
        Date nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toZonedDateTime(nullDate, mockConverter));
    }

    @Test
    void toZonedDateTime_nonDateObject_throwsClassCastException() {
        // GIVEN
        Object notADate = "2022-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.toZonedDateTime(notADate, mockConverter));
    }

    /* --------------------------------------------------------------
     * Valid conversion – UTC zone
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] UTC conversion")
    @MethodSource("validUtcProvider")
    void toZonedDateTime_validUtc(ArgumentsHolder args) {
        ZonedDateTime result = DateConversions.toZonedDateTime(args.from, args.converter);
        assertEquals(args.expected, result, "Converted ZonedDateTime should match expected value for UTC zone");
    }

    /* --------------------------------------------------------------
     * Valid conversion – non‑UTC zones
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Non‑UTC conversion")
    @MethodSource("validNonUtcProvider")
    void toZonedDateTime_validNonUtc(ArgumentsHolder args) {
        ZonedDateTime result = DateConversions.toZonedDateTime(args.from, args.converter);
        assertEquals(args.expected, result, "Converted ZonedDateTime should match expected value for the given non‑UTC zone");
    }

    /* --------------------------------------------------------------
     * Invalid input – null source object
     * -------------------------------------------------------------- */
    @Test
    void toZonedDateTime_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DateConversions.toZonedDateTime(null, converterWithZoneId(TEST_ZONE_UTC)));
    }

    /* --------------------------------------------------------------
     * Invalid input – non‑Date source object
     * -------------------------------------------------------------- */
    @Test
    void toZonedDateTime_nonDateSource_throwsClassCastException() {
        Object notADate = "2021-01-01";
        assertThrows(ClassCastException.class, () -> DateConversions.toZonedDateTime(notADate, converterWithZoneId(TEST_ZONE_UTC)));
    }

    /* --------------------------------------------------------------
     * Invalid input – converter with null ZoneId
     * -------------------------------------------------------------- */
    @Test
    void toZonedDateTime_converterWithNullZoneId_throwsNullPointerException() {
        Converter converter = converterWithZoneId(null);
        Date date = new Date(0L);
        assertThrows(NullPointerException.class, () -> DateConversions.toZonedDateTime(date, converter));
    }

    /* --------------------------------------------------------------
     * Valid conversion – negative epoch (pre‑1970)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Negative epoch")
    @MethodSource("negativeEpochProvider")
    void toZonedDateTime_negativeEpoch(ArgumentsHolder args) {
        ZonedDateTime result = DateConversions.toZonedDateTime(args.from, args.converter);
        assertEquals(args.expected, result, "Conversion should correctly handle dates before 1970");
    }

    /* --------------------------------------------------------------
     * Valid conversion – java.sql.Timestamp (subclass of Date)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Timestamp subclass")
    @MethodSource("timestampProvider")
    void toZonedDateTime_timestampSubclass(ArgumentsHolder args) {
        ZonedDateTime result = DateConversions.toZonedDateTime(args.from, args.converter);
        assertEquals(args.expected, result, "Timestamp should be treated like a normal Date");
    }

    /* --------------------------------------------------------------
     * Valid conversion – fixed ZoneOffset
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Fixed ZoneOffset")
    @MethodSource("fixedOffsetProvider")
    void toZonedDateTime_fixedZoneOffset(ArgumentsHolder args) {
        ZonedDateTime result = DateConversions.toZonedDateTime(args.from, args.converter);
        assertEquals(args.expected, result, "Conversion should work with a ZoneOffset as the ZoneId");
    }

    /* --------------------------------------------------------------
     * Valid conversion – DST transition instant
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] DST transition")
    @MethodSource("dstTransitionProvider")
    void toZonedDateTime_dstTransition(ArgumentsHolder args) {
        ZonedDateTime result = DateConversions.toZonedDateTime(args.from, args.converter);
        assertEquals(args.expected, result, "Conversion during a DST gap should still produce a valid ZonedDateTime");
    }

    /* --------------------------------------------------------------
     * Invalid input – null converter
     * -------------------------------------------------------------- */
    @Test
    void toZonedDateTime_nullConverter_throwsNullPointerException() {
        Date date = new Date(0L);
        assertThrows(NullPointerException.class, () -> DateConversions.toZonedDateTime(date, null));
    }

    /* --------------------------------------------------------------
     * Invalid input – converter with null Options
     * -------------------------------------------------------------- */
    @Test
    void toZonedDateTime_converterWithNullOptions_throwsNullPointerException() {
        Converter converter = converterWithNullOptions();
        Date date = new Date(0L);
        assertThrows(NullPointerException.class, () -> DateConversions.toZonedDateTime(date, converter));
    }
}
