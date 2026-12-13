package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toLong_Test {

    /**
     * Converter instance required by the method signature – it is not used by the current implementation.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
        // Initialise a real instance so that tests that supply a non‑null Converter work correctly.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required.
        converter = null;
    }

    /**
     * Provides all “Valid conversions” and “Additional valid conversions” test data.
     */
//     private static Stream<Arguments> validConversionProvider() {
//         return Stream.of(// ---- Valid conversions -------------------------------------------------
//         Arguments.of(ZonedDateTime.parse("2023-01-01T00:00:00Z"), 1672531200000L, "Convert a UTC ZonedDateTime at the start of 2023 to epoch milliseconds.", null), Arguments.of(ZonedDateTime.of(2022, 12, 31, 23, 0, 0, 0, // UTC‑5 at that date
//         ZoneId.of("America/New_York")), 1672534800000L, "Non‑UTC zone (America/New_York) should map to the same instant as 2023‑01‑01T04:00:00Z.", null), Arguments.of(ZonedDateTime.ofInstant(Instant.ofEpochMilli(0), ZoneOffset.UTC), 0L, "Edge case: the epoch instant (1970‑01‑01T00:00:00Z).", null), // ---- Additional valid conversions --------------------------------------
//         Arguments.of(ZonedDateTime.ofInstant(Instant.ofEpochMilli(Long.MAX_VALUE), ZoneOffset.UTC), Long.MAX_VALUE, "Maximum long epoch millisecond value should be returned unchanged.", null), Arguments.of(ZonedDateTime.ofInstant(Instant.ofEpochMilli(-123456789L), ZoneOffset.UTC), -123456789L, "Pre‑epoch ZonedDateTime (≈ 1973‑11‑30) – negative epoch milliseconds must be preserved.", null), Arguments.of(ZonedDateTime.of(2021, 3, 14, 2, 30, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)), 1615669200000L, "Non‑standard offset (+05:30) – underlying instant is 2021‑03‑13T21:00Z.", null), Arguments.of(ZonedDateTime.of(2020, 6, 30, 12, 0, 0, 0, ZoneOffset.ofHoursMinutesSeconds(1, 30, 45)), 1593512955000L, "Offset with seconds (+01:30:45) – should compute correct epoch milli.", null), // Non‑null Converter instance should be ignored by the implementation.
//         Arguments.of(ZonedDateTime.parse("2023-01-01T00:00:00Z"), 1672531200000L, "Non‑null Converter instance should be ignored by the implementation.", new Converter(new ConverterOptions())));
//     }

    @Test
    void toLong_returnsEpochMilliForUtcZonedDateTime() {
        // GIVEN
        ZonedDateTime utcDateTime = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        long expected = utcDateTime.toInstant().toEpochMilli();
        // WHEN
        long actual = ZonedDateTimeConversions.toLong(utcDateTime, converter);
        // THEN
        assertEquals(expected, actual, "The epoch milli returned for a UTC ZonedDateTime should match its Instant value.");
    }

    @Test
    void toLong_returnsEpochMilliForNonUtcZonedDateTime() {
        // GIVEN
        ZonedDateTime nyDateTime = ZonedDateTime.of(2023, 5, 10, 12, 30, 15, 123_456_789, ZoneId.of("America/New_York"));
        long expected = nyDateTime.toInstant().toEpochMilli();
        // WHEN
        long actual = ZonedDateTimeConversions.toLong(nyDateTime, converter);
        // THEN
        assertEquals(expected, actual, "The method must convert the ZonedDateTime to an Instant before extracting epoch milliseconds.");
    }

    @Test
    void toLong_throwsNullPointerExceptionWhenSourceIsNull() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLong(nullSource, converter), "A null source should result in a NullPointerException because of the cast to ZonedDateTime.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toLong_validConversions(ZonedDateTime from, Long expected, String description, Converter suppliedConverter) {
        // GIVEN – the parameters are supplied by the method source
        // WHEN
        long actual = ZonedDateTimeConversions.toLong(from, suppliedConverter);
        // THEN
        assertEquals(expected.longValue(), actual, () -> "Expected epoch milli " + expected + " but got " + actual + ". " + description);
    }

    @Test
    void toLong_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLong(nullSource, converter), "A null source should cause a NullPointerException because of the cast to ZonedDateTime.");
    }

    @Test
    void toLong_incompatibleType_throwsClassCastException() {
        // GIVEN
        Object notAZonedDateTime = "2023-01-01T00:00:00Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLong(notAZonedDateTime, converter), "Passing a String (or any non‑ZonedDateTime) must result in a ClassCastException.");
    }

    @Test
    void toLong_overflowBeyondInstantMax_throwsDateTimeException() {
        // GIVEN
        // The date 292278994‑08‑18T00:00:00Z is just beyond Instant.MAX
        ZonedDateTime tooLarge = ZonedDateTime.of(292278994, 8, 18, 0, 0, 0, 0, ZoneOffset.UTC);
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> ZonedDateTimeConversions.toLong(tooLarge, converter), "Converting a ZonedDateTime beyond Instant.MAX should throw DateTimeException.");
    }
}