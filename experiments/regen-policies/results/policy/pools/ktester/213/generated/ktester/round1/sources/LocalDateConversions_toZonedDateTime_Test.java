package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toZonedDateTime_Test {

    /**
     * The mock Converter that will be passed to the method under test.
     */
    @Mock
    Converter mockConverter;

    /**
     * The mock ConverterOptions returned by {@code mockConverter.getOptions()}.
     */
    @Mock
    ConverterOptions mockOptions;

    /**
     * A constant ZoneId used for all assertions.
     */
    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    /**
     * A constant ZoneId used for default assertions.
     */
    private static final ZoneId DEFAULT_ZONE = ZoneId.of("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy so that
        // converter.getOptions().getZoneId() returns the TEST_ZONE.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mocks to avoid interference between tests.
        reset(mockConverter, mockOptions);
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(Arguments.of("Standard conversion: UTC", LocalDate.of(2023, 5, 17), ZoneId.of("UTC"), ZonedDateTime.of(LocalDate.of(2023, 5, 17), LocalTime.MIDNIGHT, ZoneId.of("UTC"))), Arguments.of("Non‑UTC zone (America/New_York)", LocalDate.of(2021, 12, 31), ZoneId.of("America/New_York"), ZonedDateTime.of(LocalDate.of(2021, 12, 31), LocalTime.MIDNIGHT, ZoneId.of("America/New_York"))), Arguments.of("Leap‑year date (Asia/Tokyo)", LocalDate.of(2000, 2, 29), ZoneId.of("Asia/Tokyo"), ZonedDateTime.of(LocalDate.of(2000, 2, 29), LocalTime.MIDNIGHT, ZoneId.of("Asia/Tokyo"))));
    }

    private static Stream<Arguments> boundaryDateProvider() {
        return Stream.of(Arguments.of("Minimum supported LocalDate (UTC)", LocalDate.MIN, ZoneId.of("UTC"), ZonedDateTime.of(LocalDate.MIN, LocalTime.MIDNIGHT, ZoneId.of("UTC"))), Arguments.of("Maximum supported LocalDate (America/Los_Angeles)", LocalDate.MAX, ZoneId.of("America/Los_Angeles"), ZonedDateTime.of(LocalDate.MAX, LocalTime.MIDNIGHT, ZoneId.of("America/Los_Angeles"))));
    }

    private static Stream<Arguments> fixedOffsetProvider() {
        return Stream.of(Arguments.of("Fixed offset +01:30", LocalDate.of(2022, 3, 27), ZoneOffset.ofHoursMinutes(1, 30), ZonedDateTime.of(LocalDate.of(2022, 3, 27), LocalTime.MIDNIGHT, ZoneOffset.ofHoursMinutes(1, 30))), Arguments.of("GMT+05:30 offset", LocalDate.of(1970, 1, 1), ZoneId.of("GMT+05:30"), ZonedDateTime.of(LocalDate.of(1970, 1, 1), LocalTime.MIDNIGHT, ZoneId.of("GMT+05:30"))));
    }

    private static Stream<Arguments> dstEdgeCaseProvider() {
        return Stream.of(Arguments.of("After spring‑forward (Europe/Paris)", LocalDate.of(2021, 3, 28), ZoneId.of("Europe/Paris"), ZonedDateTime.of(LocalDate.of(2021, 3, 28), LocalTime.MIDNIGHT, ZoneId.of("Europe/Paris"))), Arguments.of("Before fall‑back (Europe/Paris)", LocalDate.of(2021, 10, 31), ZoneId.of("Europe/Paris"), ZonedDateTime.of(LocalDate.of(2021, 10, 31), LocalTime.MIDNIGHT, ZoneId.of("Europe/Paris"))));
    }

    private static Stream<Arguments> epochBasedProvider() {
        return Stream.of(Arguments.of("Epoch day 0 (UTC)", LocalDate.ofEpochDay(0), ZoneId.of("UTC"), ZonedDateTime.of(LocalDate.of(1970, 1, 1), LocalTime.MIDNIGHT, ZoneId.of("UTC"))), Arguments.of("Epoch day -1 (UTC)", LocalDate.ofEpochDay(-1), ZoneId.of("UTC"), ZonedDateTime.of(LocalDate.of(1969, 12, 31), LocalTime.MIDNIGHT, ZoneId.of("UTC"))));
    }

    @Test
    void toZonedDateTime_returnsZonedDateTimeAtMidnightInConfiguredZone() {
        // GIVEN
        LocalDate localDate = LocalDate.of(2023, Month.MAY, 10);
        // WHEN
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(localDate, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(localDate, result.toLocalDate(), "The date part must match the input LocalDate");
        assertEquals(LocalTime.MIDNIGHT, result.toLocalTime(), "Time should be 00:00:00");
        assertEquals(TEST_ZONE, result.getZone(), "Zone must be the one supplied via ConverterOptions");
    }

    @Test
    void toZonedDateTime_withDifferentZone_returnsCorrectZone() {
        // GIVEN
        ZoneId anotherZone = ZoneId.of("America/New_York");
        when(mockOptions.getZoneId()).thenReturn(anotherZone);
        LocalDate localDate = LocalDate.of(1999, 12, 31);
        // WHEN
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(localDate, mockConverter);
        // THEN
        assertEquals(anotherZone, result.getZone(), "Zone should reflect the overridden ZoneId");
        assertEquals(localDate, result.toLocalDate(), "Date part must still match the input");
        assertEquals(LocalTime.MIDNIGHT, result.toLocalTime(), "Time should remain midnight");
    }

    /* --------------------------------------------------------------
     *  Valid Conversions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toZonedDateTime_validConversions(String description, LocalDate inputDate, ZoneId zoneId, ZonedDateTime expected) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // WHEN
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(inputDate, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expected.toLocalDate(), result.toLocalDate(), "Date part must match expected");
        assertEquals(expected.toLocalTime(), result.toLocalTime(), "Time part must be midnight");
        assertEquals(expected.getZone(), result.getZone(), "Zone must match the one supplied via ConverterOptions");
    }

    /* --------------------------------------------------------------
     *  Invalid Inputs – Null / Wrong Types
     * -------------------------------------------------------------- */
    @Test
    void toZonedDateTime_nullFrom_throwsNullPointerException() {
        // GIVEN
        LocalDate nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toZonedDateTime(nullDate, mockConverter), "Passing null 'from' should throw NullPointerException");
    }

    @Test
    void toZonedDateTime_wrongTypeFrom_throwsClassCastException() {
        // GIVEN
        String notALocalDate = "2023-05-17";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toZonedDateTime(notALocalDate, mockConverter), "Passing a non‑LocalDate should throw ClassCastException");
    }

    @Test
    void toZonedDateTime_nullConverter_throwsNullPointerException() {
        // GIVEN
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toZonedDateTime(date, nullConverter), "Null converter should cause NullPointerException");
    }

    @Test
    void toZonedDateTime_converterReturnsNullOptions_throwsNullPointerException() {
        // GIVEN
        LocalDate date = LocalDate.of(2023, 5, 17);
        // options == null
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toZonedDateTime(date, mockConverter), "Null options should cause NullPointerException");
    }

    @Test
    void toZonedDateTime_optionsReturnNullZoneId_throwsNullPointerException() {
        // GIVEN
        LocalDate date = LocalDate.of(2023, 5, 17);
        // zoneId == null
        when(mockOptions.getZoneId()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toZonedDateTime(date, mockConverter), "Null ZoneId should cause NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Boundary Dates
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryDateProvider")
    void toZonedDateTime_boundaryDates(String description, LocalDate inputDate, ZoneId zoneId, ZonedDateTime expected) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // WHEN
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(inputDate, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Fixed Offset Zones
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("fixedOffsetProvider")
    void toZonedDateTime_fixedOffsetZones(String description, LocalDate inputDate, ZoneId zoneId, ZonedDateTime expected) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // WHEN
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(inputDate, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  DST Edge Cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dstEdgeCaseProvider")
    void toZonedDateTime_dstEdgeCases(String description, LocalDate inputDate, ZoneId zoneId, ZonedDateTime expected) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // WHEN
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(inputDate, mockConverter);
        // THEN
        assertEquals(expected, result, description);
        // Additional sanity: ensure the offset matches what the zone expects at midnight
        ZoneOffset expectedOffset = zoneId.getRules().getOffset(result.toInstant());
        assertEquals(expectedOffset, result.getOffset(), "Offset at midnight should be as expected for DST edge case");
    }

    /* --------------------------------------------------------------
     *  Epoch‑Based Dates
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("epochBasedProvider")
    void toZonedDateTime_epochBasedDates(String description, LocalDate inputDate, ZoneId zoneId, ZonedDateTime expected) {
        // GIVEN
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // WHEN
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(inputDate, mockConverter);
        // THEN
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  ZoneId Equality Verification
     * -------------------------------------------------------------- */
    @Test
    void toZonedDateTime_zoneIdIdentityVerification() {
        // GIVEN
        LocalDate date = LocalDate.of(2023, 5, 17);
        ZoneId zoneId = ZoneId.of("UTC");
        when(mockOptions.getZoneId()).thenReturn(zoneId);
        // WHEN
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(date, mockConverter);
        // THEN
        assertSame(zoneId, result.getZone(), "The ZonedDateTime should retain the exact ZoneId instance supplied by ConverterOptions");
    }

    /* --------------------------------------------------------------
     *  Invalid ZonedDateTime – DST Gap Exception
     * -------------------------------------------------------------- */
    @Test
    void toZonedDateTime_dstGapThrowsDateTimeException() {
        // GIVEN
        // DST start at 00:00 in Sao Paulo
        LocalDate problematicDate = LocalDate.of(2018, 11, 4);
        ZoneId saoPaulo = ZoneId.of("America/Sao_Paulo");
        when(mockOptions.getZoneId()).thenReturn(saoPaulo);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> LocalDateConversions.toZonedDateTime(problematicDate, mockConverter), "Midnight that does not exist due to DST transition should throw DateTimeException");
    }
}