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
import java.util.concurrent.atomic.AtomicLong;
import java.sql.Timestamp;
import static com.cedarsoftware.util.convert.MapConversions.DATE;
import static com.cedarsoftware.util.convert.MapConversions.TIME;
import static com.cedarsoftware.util.convert.MapConversions.ZONE;
import java.util.stream.Stream;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toBigInteger_Test {

    // real Converter instance – no special configuration needed
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The default constructor now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------
     *  Group: Valid conversions to BigInteger
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> validConversionsProvider() {
//         return Stream.of(// ZonedDateTime in UTC
//         Arguments.of(ZonedDateTime.parse("2023-01-01T00:00:00Z"), new Converter(new ConverterOptions()), BigInteger.valueOf(1672531200L), "ZonedDateTime UTC"), // OffsetDateTime with zero offset
//         Arguments.of(OffsetDateTime.parse("2023-01-01T00:00:00+00:00"), new Converter(new ConverterOptions()), BigInteger.valueOf(1672531200L), "OffsetDateTime zero offset"), // java.util.Date (epoch millis)
//         Arguments.of(new Date(1672531200000L), new Converter(new ConverterOptions()), BigInteger.valueOf(1672531200L), "java.util.Date"), // java.sql.Timestamp
//         Arguments.of(Timestamp.valueOf("2023-01-01 00:00:00"), new Converter(new ConverterOptions()), BigInteger.valueOf(1672531200L), "java.sql.Timestamp"), // Calendar set to UTC
//         Arguments.of(createUtcCalendar(1672531200000L), new Converter(new ConverterOptions()), BigInteger.valueOf(1672531200L), "Calendar UTC"), // Long epoch millis
//         Arguments.of(Long.valueOf(1672531200000L), new Converter(new ConverterOptions()), BigInteger.valueOf(1672531200L), "Long epoch millis"), // ISO‑8601 string
//         Arguments.of("2023-01-01T00:00:00Z", new Converter(new ConverterOptions()), BigInteger.valueOf(1672531200L), "ISO‑8601 string"));
//     }

    /* --------------------------------------------------------------
     *  Group: Non‑UTC zone conversions
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> nonUtcZoneProvider() {
//         return Stream.of(Arguments.of(ZonedDateTime.parse("2023-01-01T00:00:00-05:00[America/New_York]"), new Converter(new ConverterOptions()), BigInteger.valueOf(1672549200L), "ZonedDateTime America/New_York -05:00"), Arguments.of(OffsetDateTime.parse("2023-01-01T02:00:00+02:00"), new Converter(new ConverterOptions()), BigInteger.valueOf(1672531200L), "OffsetDateTime +02:00 matching UTC instant"));
//     }

    /* --------------------------------------------------------------
     *  Group: Instant and epoch‑second edge cases
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> edgeCasesProvider() {
//         return Stream.of(Arguments.of(Instant.ofEpochSecond(0), new Converter(new ConverterOptions()), BigInteger.ZERO, "Instant epoch 0"), Arguments.of(Instant.ofEpochSecond(-1), new Converter(new ConverterOptions()), BigInteger.valueOf(-1), "Instant epoch -1"), Arguments.of(Long.valueOf(0L), new Converter(new ConverterOptions()), BigInteger.ZERO, "Long epoch millis 0"), Arguments.of(new AtomicLong(1672531200000L), new Converter(new ConverterOptions()), BigInteger.valueOf(1672531200L), "AtomicLong epoch millis"));
//     }

    /* --------------------------------------------------------------
     *  Group: Invalid or malformed string inputs
     * -------------------------------------------------------------- */
    private static Stream<Arguments> malformedStringProvider() {
        return Stream.of(Arguments.of("", DateTimeParseException.class, "Empty string"), Arguments.of("2023-13-01T00:00:00Z", DateTimeParseException.class, "Invalid month"));
    }

    /* --------------------------------------------------------------
     *  Group: Map based conversion with DATE, TIME and ZONE keys
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> mapConversionProvider() {
//         return Stream.of(Arguments.of(mapOf(DATE, "2023-01-01", TIME, "00:00:00", ZONE, "UTC"), new Converter(new ConverterOptions()), BigInteger.valueOf(1672531200L), "Map UTC"), Arguments.of(mapOf(DATE, "2023-01-01", TIME, "00:00:00", ZONE, "America/New_York"), new Converter(new ConverterOptions()), BigInteger.valueOf(1672549200L), "Map America/New_York"));
//     }

    /* --------------------------------------------------------------
     *  Group: Map missing required keys
     * -------------------------------------------------------------- */
    private static Stream<Arguments> mapMissingKeysProvider() {
        return Stream.of(// Missing DATE
        Arguments.of(mapOf(TIME, "00:00:00", ZONE, "UTC")), // Missing TIME
        Arguments.of(mapOf(DATE, "2023-01-01", ZONE, "UTC")), // Missing ZONE
        Arguments.of(mapOf(DATE, "2023-01-01", TIME, "00:00:00")));
    }

    /* --------------------------------------------------------------
     *  Group: Map with malformed date/time/zone values
     * -------------------------------------------------------------- */
    private static Stream<Arguments> mapMalformedValuesProvider() {
        return Stream.of(// Invalid DATE (Feb 30)
        Arguments.of(mapOf(DATE, "2023-02-30", TIME, "00:00:00", ZONE, "UTC"), DateTimeParseException.class), // Invalid TIME (hour 25)
        Arguments.of(mapOf(DATE, "2023-01-01", TIME, "25:00:00", ZONE, "UTC"), DateTimeParseException.class), // Invalid ZONE identifier
        Arguments.of(mapOf(DATE, "2023-01-01", TIME, "00:00:00", ZONE, "Invalid/Zone"), DateTimeException.class));
    }

    /**
     * Creates a {@link Calendar} set to UTC with the supplied epoch‑millis.
     */
    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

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

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("malformedStringProvider")
//     void toBigInteger_malformedStrings(String input, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> ZonedDateTimeConversions.toBigInteger(input, new Converter(new ConverterOptions())), "Expected exception for malformed string: " + description);
//     }

    /* --------------------------------------------------------------
     *  Group: Null input handling
     * -------------------------------------------------------------- */
//     @Test
//     void toBigInteger_nullSource_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toBigInteger(null, new Converter(new ConverterOptions())), "Null source should cause NullPointerException");
//     }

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

    /* --------------------------------------------------------------
     *  Group: Unsupported source type
     * -------------------------------------------------------------- */
//     @Test
//     void toBigInteger_unsupportedSource_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toBigInteger(Boolean.TRUE, new Converter(new ConverterOptions())), "Unsupported Boolean source should cause IllegalArgumentException");
//     }

    /* --------------------------------------------------------------
     *  Group: Unsupported numeric type (Integer)
     * -------------------------------------------------------------- */
//     @Test
//     void toBigInteger_unsupportedNumeric_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toBigInteger(Integer.valueOf(1672531200), new Converter(new ConverterOptions())), "Unsupported Integer source should cause IllegalArgumentException");
//     }

    /* --------------------------------------------------------------
     *  Group: SQL Date conversion not supported
     * -------------------------------------------------------------- */
//     @Test
//     void toBigInteger_sqlDate_throwsDateTimeException() {
//         java.sql.Date sqlDate = java.sql.Date.valueOf("2023-01-01");
//         assertThrows(DateTimeException.class, () -> ZonedDateTimeConversions.toBigInteger(sqlDate, new Converter(new ConverterOptions())), "java.sql.Date should cause DateTimeException");
//     }

    /* --------------------------------------------------------------
     *  Group: LocalDate without time component
     * -------------------------------------------------------------- */
//     @Test
//     void toBigInteger_localDate_throwsDateTimeException() {
//         LocalDate ld = LocalDate.parse("2023-01-01");
//         assertThrows(DateTimeException.class, () -> ZonedDateTimeConversions.toBigInteger(ld, new Converter(new ConverterOptions())), "LocalDate without time should cause DateTimeException");
//     }

    /* --------------------------------------------------------------
     *  Group: LocalTime without date component
     * -------------------------------------------------------------- */
//     @Test
//     void toBigInteger_localTime_throwsDateTimeException() {
//         LocalTime lt = LocalTime.parse("12:34:56");
//         assertThrows(DateTimeException.class, () -> ZonedDateTimeConversions.toBigInteger(lt, new Converter(new ConverterOptions())), "LocalTime without date should cause DateTimeException");
//     }

//     @ParameterizedTest
//     @MethodSource("mapMissingKeysProvider")
//     void toBigInteger_mapMissingKeys_throwsIllegalArgumentException(Map<String, Object> incompleteMap) {
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toBigInteger(incompleteMap, new Converter(new ConverterOptions())), "Map missing required keys should cause IllegalArgumentException");
//     }

//     @ParameterizedTest
//     @MethodSource("mapMalformedValuesProvider")
//     void toBigInteger_mapMalformedValues_throwsException(Map<String, Object> map, Class<? extends Throwable> expected) {
//         assertThrows(expected, () -> ZonedDateTimeConversions.toBigInteger(map, new Converter(new ConverterOptions())), "Malformed map values should trigger " + expected.getSimpleName());
//     }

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