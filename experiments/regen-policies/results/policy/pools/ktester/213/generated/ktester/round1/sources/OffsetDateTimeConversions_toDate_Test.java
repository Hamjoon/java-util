package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicLong;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toDate_Test {

    private static Converter converter;

    private static Converter defaultConverter;

    @Mock
    private Converter // used for custom‑converter scenarios
    mockConverter;

    /**
     * Simple placeholder used for custom‑converter tests.
     */
    private static class MyCustomType {
        // no fields required – just a distinct type
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Use the no‑arg constructor of Converter (it provides default options internally)
//         defaultConverter = new Converter();
        // also initialise the regular converter used in many tests
//         converter = new Converter();
    }

    @BeforeEach
    void setupBeforeEach() {
        // reset mock between tests
        reset(mockConverter);
    }

    private static List<Arguments> numericConversionProvider() {
        return List.of(// long literal (epoch millis)
        Arguments.of("Long value interpreted as epoch millis", 1622548800000L, 1622548800000L), // int literal (treated as millis, not seconds)
        Arguments.of("Integer value interpreted as epoch millis", 1622548800, 1622548800L), // short value
        Arguments.of("Short value interpreted as epoch millis", Short.valueOf((short) 12345), 12345L), // double value
        Arguments.of("Double value interpreted as epoch millis", 1622548800000.0d, 1622548800000L), // float value
        Arguments.of("Float value interpreted as epoch millis", 1622548800000.0f, 1622548800000L), // BigDecimal
        Arguments.of("BigDecimal containing epoch millis", new BigDecimal("1622548800000"), 1622548800000L), // BigInteger
        Arguments.of("BigInteger containing epoch millis", new BigInteger("1622548800000"), 1622548800000L), // AtomicLong
        Arguments.of("AtomicLong containing epoch millis", new AtomicLong(1622548800000L), 1622548800000L));
    }

    private static List<Arguments> temporalConversionProvider() {
        ZoneId utc = ZoneId.of("UTC");
        return List.of(Arguments.of("Instant → epoch millis", Instant.ofEpochMilli(1622548800000L), 1622548800000L), Arguments.of("LocalDateTime interpreted in system default zone (UTC for tests)", LocalDateTime.of(2021, 6, 1, 12, 0, 0), 1622548800000L), Arguments.of("ZonedDateTime (UTC) → epoch millis", ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, utc), 1622548800000L), Arguments.of("OffsetDateTime (UTC) → epoch millis", OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC), 1622548800000L), Arguments.of("LocalDate → start of day UTC", LocalDate.of(2021, 6, 1), 1622505600000L), Arguments.of("Year → Jan 1st start of day UTC", Year.of(2021), 1609459200000L), Arguments.of("YearMonth → first day start of day UTC", YearMonth.of(2021, 6), 1622505600000L), Arguments.of("ZonedDateTime (America/New_York) → correct UTC instant", ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("America/New_York")), 1622563200000L), Arguments.of("OffsetDateTime (‑04:00) → same instant as above", OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(-4)), 1622563200000L));
    }

    private static List<Arguments> mapConversionProvider() {
        return List.of(Arguments.of("Map with epochMillis key", Map.of("epochMillis", 1622548800000L), 1622548800000L), Arguments.of("Map with epochSecond key (seconds → millis)", Map.of("epochSecond", 1622548800L), 1622548800000L), Arguments.of("Map with both keys – epochMillis takes precedence", Map.of("epochMillis", 1622548800000L, "epochSecond", 1622548800L), 1622548800000L));
    }

    private static List<Arguments> stringConversionProvider() {
        return List.of(Arguments.of("Numeric epoch millis string", "1622548800000", 1622548800000L), Arguments.of("ISO‑8601 instant string", "2021-06-01T12:00:00Z", 1622548800000L));
    }

    private static List<Arguments> unsupportedTemporalProvider() {
        return List.of(Arguments.of("LocalTime (no date)", LocalTime.of(12, 0)), Arguments.of("OffsetTime (no date)", OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC)), Arguments.of("MonthDay (no year)", MonthDay.of(2, 29)));
    }

    private static List<Arguments> malformedStringProvider() {
        return List.of(Arguments.of("Non‑numeric string", "not-a-number"), Arguments.of("Invalid ISO‑8601 date", "2021-02-30T00:00:00Z"), Arguments.of("Empty string", ""));
    }

    private static List<Arguments> invalidMapProvider() {
        return List.of(Arguments.of("Map without epoch keys", Map.of("someKey", 12345L)), Arguments.of("epochSecond with non‑numeric value", Map.of("epochSecond", "not-a-number")), Arguments.of("epochMillis with null value", Map.of("epochMillis", null)));
    }

    private static List<Arguments> unsupportedCollectionProvider() {
        return List.of(Arguments.of("List of epoch millis", List.of(1622548800000L)), Arguments.of("Primitive int array", new int[] { 1622548800, 0 }));
    }

    private static List<Arguments> numericOverflowProvider() {
        return List.of(Arguments.of("BigDecimal > Long.MAX_VALUE", new BigDecimal("9223372036854775808")), Arguments.of("BigInteger < Long.MIN_VALUE", new BigInteger("-9223372036854775809")));
    }

    @Test
    void toDate_fromDate_returnsSameInstant() {
        // 2021‑09‑01T00:00:00Z
        Date source = new Date(1_630_454_400_000L);
        Date result = OffsetDateTimeConversions.toDate(source, converter);
        assertEquals(source, result, "Converting a java.util.Date should yield an equal Date");
    }

    @Test
    void toDate_fromLong_returnsCorrespondingDate() {
        Long source = 1_630_454_400_000L;
        Date expected = new Date(source);
        Date result = OffsetDateTimeConversions.toDate(source, converter);
        assertEquals(expected, result, "Converting a Long should produce a Date with the same epoch millis");
    }

    @Test
    void toDate_fromInstant_returnsCorrespondingDate() {
        Instant instant = Instant.ofEpochMilli(1_630_454_400_000L);
        Date expected = Date.from(instant);
        Date result = OffsetDateTimeConversions.toDate(instant, converter);
        assertEquals(expected, result, "Converting an Instant should produce the same Date");
    }

    @Test
    void toDate_fromLocalDateTime_returnsCorrespondingDate() {
        LocalDateTime ldt = LocalDateTime.of(2021, Month.SEPTEMBER, 1, 12, 30, 45);
        // Use the Converter itself to obtain the expected value – it already knows the default zone handling
        Date expected = converter.convert(ldt, Date.class);
        Date result = OffsetDateTimeConversions.toDate(ldt, converter);
        assertEquals(expected, result, "Converting a LocalDateTime should match Converter's conversion");
    }

    @Test
    void toDate_fromOffsetDateTime_returnsCorrespondingDate() {
        OffsetDateTime odt = OffsetDateTime.of(2021, 9, 1, 12, 30, 45, 0, ZoneOffset.ofHours(-4));
        Date expected = converter.convert(odt, Date.class);
        Date result = OffsetDateTimeConversions.toDate(odt, converter);
        assertEquals(expected, result, "Converting an OffsetDateTime should match Converter's conversion");
    }

    @Test
    void toDate_fromZonedDateTime_returnsCorrespondingDate() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 9, 1, 12, 30, 45, 0, ZoneId.of("Europe/Paris"));
        Date expected = converter.convert(zdt, Date.class);
        Date result = OffsetDateTimeConversions.toDate(zdt, converter);
        assertEquals(expected, result, "Converting a ZonedDateTime should match Converter's conversion");
    }

    @Test
    void toDate_fromCalendar_returnsCorrespondingDate() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_630_454_400_000L);
        Date expected = cal.getTime();
        Date result = OffsetDateTimeConversions.toDate(cal, converter);
        assertEquals(expected, result, "Converting a Calendar should produce its time as Date");
    }

    @Test
    void toDate_fromTimestamp_returnsCorrespondingDate() {
        Timestamp ts = Timestamp.valueOf("2021-06-01 12:00:00");
        Date expected = new Date(ts.getTime());
        Date result = OffsetDateTimeConversions.toDate(ts, defaultConverter);
        assertEquals(expected, result, "Timestamp should be converted to a Date with same epoch millis");
    }

    @Test
    void toDate_fromNull_returnsEpochZeroDate() {
        Date result = OffsetDateTimeConversions.toDate(null, converter);
        assertEquals(new Date(0L), result, "Converting null should yield a Date at epoch (0)");
    }

    /* --------------------------------------------------------------
     *  Valid conversions – numeric primitive / wrapper types
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericConversionProvider")
    void toDate_numericTypes(String description, Object source, long expectedEpochMillis) {
        Date result = OffsetDateTimeConversions.toDate(source, defaultConverter);
        assertEquals(new Date(expectedEpochMillis), result, () -> "Numeric conversion failed: " + description);
    }

    @Test
    void toDate_fromSqlDate_returnsCorrespondingDate() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2021-06-01");
        Date expected = new Date(sqlDate.getTime());
        Date result = OffsetDateTimeConversions.toDate(sqlDate, defaultConverter);
        assertEquals(expected, result, "java.sql.Date should be converted to an equivalent java.util.Date");
    }

    /* --------------------------------------------------------------
     *  Valid conversions – java.time API types
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("temporalConversionProvider")
    void toDate_temporalTypes(String description, Object source, long expectedEpochMillis) {
        Date result = OffsetDateTimeConversions.toDate(source, defaultConverter);
        assertEquals(new Date(expectedEpochMillis), result, () -> "Temporal conversion failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mapConversionProvider")
    void toDate_fromMap(String description, Map<String, Object> source, long expectedEpochMillis) {
        Date result = OffsetDateTimeConversions.toDate(source, defaultConverter);
        assertEquals(new Date(expectedEpochMillis), result, () -> "Map conversion failed: " + description);
    }

    /* --------------------------------------------------------------
     *  Valid conversions – String representations
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringConversionProvider")
    void toDate_fromString(String description, String source, long expectedEpochMillis) {
        Date result = OffsetDateTimeConversions.toDate(source, defaultConverter);
        assertEquals(new Date(expectedEpochMillis), result, () -> "String conversion failed: " + description);
    }

    /* --------------------------------------------------------------
     *  Custom Converter usage
     * -------------------------------------------------------------- */
    @Test
    void toDate_customConverterReturnsEpochMillis() {
        // Simulate a converter that, for any input, returns the expected epoch millis as Long
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(1622548800000L);
        MyCustomType custom = new MyCustomType();
        Date result = OffsetDateTimeConversions.toDate(custom, mockConverter);
        assertEquals(new Date(1622548800000L), result, "Custom converter should supply epoch millis used by toDate");
        verify(mockConverter, times(1)).convert(eq(custom), eq(Long.class));
    }

    @Test
    void toDate_customConverterReturnsNull_throwsNPE() {
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(null);
        MyCustomType custom = new MyCustomType();
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toDate(custom, mockConverter), "Converter returning null should cause NullPointerException in toDate");
    }

    @Test
    void toDate_customConverterThrowsRuntimeException_propagates() {
        when(mockConverter.convert(any(), eq(Long.class))).thenThrow(new RuntimeException("boom"));
        MyCustomType custom = new MyCustomType();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> OffsetDateTimeConversions.toDate(custom, mockConverter), "RuntimeException from Converter should propagate");
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Invalid inputs – unsupported types / malformed data
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTemporalProvider")
    void toDate_unsupportedTemporalTypes(String description, Object source) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toDate(source, defaultConverter), () -> "Unsupported temporal type should throw IllegalArgumentException: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("malformedStringProvider")
    void toDate_malformedStringThrows(String description, String source) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toDate(source, defaultConverter), () -> "Malformed string should cause IllegalArgumentException: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidMapProvider")
    void toDate_invalidMapThrows(String description, Map<String, Object> source) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toDate(source, defaultConverter), () -> "Invalid map should cause IllegalArgumentException: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedCollectionProvider")
    void toDate_unsupportedCollectionThrows(String description, Object source) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toDate(source, defaultConverter), () -> "Unsupported collection type should throw IllegalArgumentException: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericOverflowProvider")
    void toDate_numericOverflowThrows(String description, Number source) {
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toDate(source, defaultConverter), () -> "Numeric overflow should cause IllegalArgumentException: " + description);
    }
}