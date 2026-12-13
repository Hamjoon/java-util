package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toBigInteger_Test {

    // real Converter instance – no special configuration needed
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The default constructor is sufficient for the purposes of these tests.
//         this.converter = new Converter();
    }

    /* --------------------------------------------------------------
     *  Group: Invalid or malformed string inputs
     * -------------------------------------------------------------- */
    private static Stream<Arguments> malformedStringProvider() {
        return Stream.of(Arguments.of("", DateTimeParseException.class, "Empty string"), Arguments.of("2023-13-01T00:00:00Z", DateTimeParseException.class, "Invalid month"));
    }

    /* --------------------------------------------------------------
     *  Group: Map missing required keys
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> mapMissingKeysProvider() {
//         return // Missing DATE
//         Stream.// Missing DATE
//         of(// Missing TIME
//         Arguments.of(mapOf(TIME, "00:00:00", ZONE, "UTC")), // Missing ZONE
//         Arguments.of(mapOf(DATE, "2023-01-01", ZONE, "UTC")), Arguments.of(mapOf(DATE, "2023-01-01", TIME, "00:00:00")));
//     }

    /* --------------------------------------------------------------
     *  Group: Map with malformed date/time/zone values
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> mapMalformedValuesProvider() {
//         return // Invalid DATE (Feb 30)
//         Stream.// Invalid DATE (Feb 30)
//         of(// Invalid TIME (hour 25)
//         Arguments.of(mapOf(DATE, "2023-02-30", TIME, "00:00:00", ZONE, "UTC"), DateTimeParseException.class), // Invalid ZONE identifier
//         Arguments.of(mapOf(DATE, "2023-01-01", TIME, "25:00:00", ZONE, "UTC"), DateTimeParseException.class), Arguments.of(mapOf(DATE, "2023-01-01", TIME, "00:00:00", ZONE, "Invalid/Zone"), DateTimeException.class));
//     }

    /**
     * Creates a {@link Calendar} set to UTC with the supplied epoch‑millis.
     */
    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /* --------------------------------------------------------------
     *  Group: Valid conversions to BigInteger (limited to ZonedDateTime)
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> validConversionsProvider() {
//         return Stream.of(// Simple UTC ZonedDateTime – epoch seconds = 1672531200L
//         Arguments.of(ZonedDateTime.ofInstant(Instant.ofEpochSecond(1672531200L), ZoneOffset.UTC), new Converter(), BigInteger.valueOf(1672531200L), "ZonedDateTime UTC"));
//     }

    /* --------------------------------------------------------------
     *  Group: Map based conversion with DATE, TIME and ZONE keys
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> mapConversionProvider() {
//         return Stream.of(Arguments.of(mapOf(MapConversions.DATE, "2023-01-01", MapConversions.TIME, "00:00:00", MapConversions.ZONE, "UTC"), new Converter(), BigInteger.valueOf(1672531200L), "Map UTC"));
//     }

    @Test
    void toBigInteger_fromZonedDateTime_returnsExpectedValue() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 123_456_789, ZoneId.of("UTC"));
        // WHEN
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(zdt, converter);
        // THEN
        Instant instant = ZonedDateTimeConversions.toInstant(zdt, converter);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual, "BigInteger conversion from ZonedDateTime should match Instant conversion");
    }

    @Test
    void toBigInteger_fromInstant_returnsExpectedValue() {
        // GIVEN
        Instant instant = Instant.now();
        // WHEN
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(instant, converter);
        // THEN
        Instant derived = ZonedDateTimeConversions.toInstant(instant, converter);
        BigInteger expected = InstantConversions.toBigInteger(derived, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toBigInteger_fromDate_returnsExpectedValue() {
        // GIVEN
        Date date = new Date();
        // WHEN
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(date, converter);
        // THEN
        Instant instant = ZonedDateTimeConversions.toInstant(date, converter);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toBigInteger_fromOffsetDateTime_returnsExpectedValue() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        // WHEN
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(odt, converter);
        // THEN
        Instant instant = ZonedDateTimeConversions.toInstant(odt, converter);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toBigInteger_fromLongEpochMilli_returnsExpectedValue() {
        // GIVEN
        long epochMilli = System.currentTimeMillis();
        // WHEN
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(epochMilli, converter);
        // THEN
        Instant instant = ZonedDateTimeConversions.toInstant(epochMilli, converter);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toBigInteger_fromNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        BigInteger result = ZonedDateTimeConversions.toBigInteger(source, converter);
        // THEN
        assertNull(result, "Conversion of null should yield null");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("validConversionsProvider")
    void toBigInteger_validConversions(Object from, Converter conv, BigInteger expected, String description) {
        // WHEN
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(from, conv);
        // THEN
        assertEquals(expected, actual, "Conversion result should match expected for: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("nonUtcZoneProvider")
    void toBigInteger_nonUtcZones(Object from, Converter conv, BigInteger expected, String description) {
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(from, conv);
        assertEquals(expected, actual, "Non‑UTC conversion failed for: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("edgeCasesProvider")
    void toBigInteger_edgeCases(Object from, Converter conv, BigInteger expected, String description) {
        assertEquals(expected, ZonedDateTimeConversions.toBigInteger(from, conv), "Edge case conversion failed for: " + description);
    }

    @Test
    void toBigInteger_nullConverter_throwsNullPointerException() {
        ZonedDateTime zdt = ZonedDateTime.now();
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toBigInteger(zdt, null), "Null converter should cause NullPointerException");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("mapConversionProvider")
    void toBigInteger_mapInputs(Map<String, Object> map, Converter conv, BigInteger expected, String description) {
        assertEquals(expected, ZonedDateTimeConversions.toBigInteger(map, conv), "Map conversion failed for: " + description);
    }

    /**
     * Utility for building a {@link CompactLinkedMap} with var‑args key/value pairs.
     */
    @SuppressWarnings("unchecked")
    private static CompactLinkedMap<String, Object> mapOf(Object... keyVals) {
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            map.put((String) keyVals[i], keyVals[i + 1]);
        }
        return map;
    }
}