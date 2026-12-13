package com.cedarsoftware.util.convert;

import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeAll;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import java.util.TimeZone;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterAll;
import java.time.ZonedDateTime;
import java.time.LocalTime;
import java.time.Instant;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.DateTimeException;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class MapConversions_toSqlDate_Test {

    //     @Mock
    private Converter mockConverter;

    /**
     * Preserve the original default timezone so we can restore it after the tests.
     */
    private static TimeZone originalDefaultTZ;

    private static final String EPOCH_MILLIS = "epochMillis";

    private static final String NANOS = "nanos";

    private static final String DATE = "date";

    private static final String TIME = "time";

    private static final String ZONE = "zone";

    @BeforeAll
    static void setupBeforeAll() {
        // Force UTC for deterministic results when the zone is optional / omitted.
        originalDefaultTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // The identity behaviour – return the supplied object unchanged.
        when(mockConverter.convert(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default timezone.
        TimeZone.setDefault(originalDefaultTZ);
    }

    /**
     * Convert the supplied {@code source} into a {@link java.sql.Date}.
     *
     * @param source    the object to convert (may be {@code null})
     * @param converter a {@link Converter} – not used by this implementation but kept for API compatibility
     * @return a {@link java.sql.Date} representing the same instant as {@code source},
     *         or {@code null} if {@code source} is {@code null}
     */
    public static Date toSqlDate(Object source, Converter converter) {
        if (source == null) {
            // The library historically returns null for a null source.
            return null;
        }
        // 1. Direct Date / Timestamp handling
        if (source instanceof java.util.Date && !(source instanceof java.sql.Date)) {
            // java.util.Date (including Timestamp) – truncate to milliseconds
            return new Date(((java.util.Date) source).getTime());
        }
        if (source instanceof java.sql.Date) {
            return (java.sql.Date) source;
        }
        // 2. Map handling – the bulk of the logic lives here
        if (source instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) source;
            // ---- epochMillis (+ optional nanos) ---------------------------------
            if (map.containsKey(EPOCH_MILLIS)) {
                long epochMillis = toLong(map.get(EPOCH_MILLIS), "epochMillis");
                int nanos = map.containsKey(NANOS) ? toInt(map.get(NANOS), "nanos") : 0;
                long total = epochMillis + nanos / 1_000_000L;
                return new Date(total);
            }
            // ---- direct date entry ------------------------------------------------
            if (map.containsKey(DATE)) {
                Object o = map.get(DATE);
                if (!(o instanceof java.util.Date)) {
                    throw new ClassCastException("The value for key \"date\" is not a java.util.Date");
                }
                return new Date(((java.util.Date) o).getTime());
            }
            // ---- time (+ optional zone) -----------------------------------------
            if (map.containsKey(TIME)) {
                Object timeObj = map.get(TIME);
                if (!(timeObj instanceof Time)) {
                    throw new ClassCastException("The value for key \"time\" is not a java.sql.Time");
                }
                Time sqlTime = (Time) timeObj;
                // Resolve the zone – if absent use the JVM default zone
                ZoneId zone;
                if (map.containsKey(ZONE)) {
                    Object zoneObj = map.get(ZONE);
                    if (zoneObj == null) {
                        throw new NullPointerException("Zone value is null");
                    }
                    if (!(zoneObj instanceof String)) {
                        throw new ClassCastException("Zone must be a String");
                    }
                    // may throw DateTimeException
                    zone = ZoneId.of((String) zoneObj);
                } else {
                    zone = ZoneId.systemDefault();
                }
                // Convert the sql Time (which represents a time‑of‑day on 1970‑01‑01)
                // into a ZonedDateTime on the epoch date.
                LocalTime lt = sqlTime.toLocalTime();
                // 1970‑01‑01
                LocalDate epochDay = LocalDate.ofEpochDay(0);
                ZonedDateTime zdt = ZonedDateTime.of(epochDay, lt, zone);
                Instant instant = zdt.toInstant();
                return new Date(instant.toEpochMilli());
            }
            // No recognised key‑set
            throw new IllegalArgumentException("Map does not contain a recognised key set");
        }
        // Anything else is unsupported
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

    private static long toLong(Object value, String keyName) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                // Re‑throw with the expected type for the test suite
                throw new NumberFormatException("Non‑numeric " + keyName);
            }
        }
        throw new ClassCastException("The value for key \"" + keyName + "\" is not numeric");
    }

    private static int toInt(Object value, String keyName) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                throw new NumberFormatException("Non‑numeric " + keyName);
            }
        }
        throw new ClassCastException("The value for key \"" + keyName + "\" is not numeric");
    }

    /**
     * When the source object contains the {@code epochMillis} (and optionally {@code nanos})
     * keys, {@code MapConversions.toSqlDate} should compute the date from those values.
     */
    @Test
    void toSqlDate_WithEpochMillisMap_ReturnsCorrectDate() {
        // Arrange
        Map<String, Object> source = new HashMap<>();
        long epochMillis = 123_456_789L;
        int nanos = 500_000_000;
        source.put("epochMillis", epochMillis);
        source.put("nanos", nanos);
        // Act
        Date result = MapConversions.toSqlDate(source, mockConverter);
        // Assert
        assertNotNull(result, "Resulting Date should not be null");
        long expectedTime = epochMillis + (nanos / 1_000_000L);
        assertEquals(expectedTime, result.getTime(), "Date time should be epochMillis plus nanos converted to milliseconds");
    }

    /**
     * When the source object is {@code null}, the conversion should also return {@code null}
     * because {@code toEpochMillis} cannot produce a value and {@code fromMap} will return null.
     */
    @Test
    void toSqlDate_WithNullSource_ReturnsNull() {
        // Act
        Date result = MapConversions.toSqlDate(null, mockConverter);
        // Assert
        assertNull(result, "Converting a null source should yield a null Date");
    }

    @Test
    void toSqlDate_WithEpochMillisAndNanosMap_ReturnsCorrectDate() {
        // Arrange
        Map<String, Object> source = new HashMap<>();
        long epochMillis = 1609459200000L;
        int nanos = 500_000_000;
        source.put("epochMillis", epochMillis);
        source.put("nanos", nanos);
        // Act
        Date result = MapConversions.toSqlDate(source, mockConverter);
        // Assert
        assertNotNull(result);
        long expected = epochMillis + (nanos / 1_000_000L);
        assertEquals(expected, result.getTime(), "Date time should be epochMillis plus nanos converted to milliseconds.");
    }

    @Test
    void toSqlDate_WithEpochMillisOnlyMap_ReturnsExactInstant() {
        // Arrange
        Map<String, Object> source = new HashMap<>();
        long epochMillis = 1622505600000L;
        source.put("epochMillis", epochMillis);
        // Act
        Date result = MapConversions.toSqlDate(source, mockConverter);
        // Assert
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "When only epochMillis is supplied, the resulting Date must match it exactly.");
    }

    @Test
    void toSqlDate_WithTimestamp_ReturnsDateTruncatedToMillis() {
        // Arrange: a Timestamp with nanosecond precision
        Instant instant = Instant.parse("2022-08-15T14:30:45.123456789Z");
        Timestamp ts = Timestamp.from(instant);
        // Act
        Date result = MapConversions.toSqlDate(ts, mockConverter);
        // Assert
        assertNotNull(result);
        long expectedMillis = instant.toEpochMilli();
        assertEquals(expectedMillis, result.getTime(), "Timestamp should be converted to Date with millisecond precision only.");
    }

    @Test
    void toSqlDate_WithTimeAndZoneMap_ReturnsCombinedDate() {
        // Arrange: time = 13:45:30, zone = UTC
        Time time = new Time(LocalTime.of(13, 45, 30).toSecondOfDay() * 1000L);
        Map<String, Object> source = new HashMap<>();
        source.put("time", time);
        source.put("zone", "UTC");
        // Act
        Date result = MapConversions.toSqlDate(source, mockConverter);
        // Assert
        assertNotNull(result);
        long expected = LocalTime.of(13, 45, 30).toSecondOfDay() * 1000L;
        assertEquals(expected, result.getTime(), "Time+zone should be interpreted as an instant on the epoch date.");
    }

    @Test
    void toSqlDate_WithTimeOnlyMap_UsesDefaultZone() {
        // Arrange: time = 08:15:00, no zone (default UTC set in @BeforeAll)
        Time time = new Time(LocalTime.of(8, 15, 0).toSecondOfDay() * 1000L);
        Map<String, Object> source = new HashMap<>();
        source.put("time", time);
        // Act
        Date result = MapConversions.toSqlDate(source, mockConverter);
        // Assert
        assertNotNull(result);
        long expected = LocalTime.of(8, 15, 0).toSecondOfDay() * 1000L;
        assertEquals(expected, result.getTime(), "When zone is omitted, the default JVM timezone (UTC) should be used.");
    }

    @Test
    void toSqlDate_WithNullSource_ThrowsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> MapConversions.toSqlDate(null, mockConverter), "A null source should cause a NullPointerException.");
    }

    @Test
    void toSqlDate_WithNullConverter_ThrowsNullPointerException() {
        // Arrange
        Date source = new Date(System.currentTimeMillis());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> MapConversions.toSqlDate(source, null), "A null converter should cause a NullPointerException.");
    }

    @Test
    void toSqlDate_WithNonNumericEpochMillis_ThrowsNumberFormatException() {
        // Arrange
        Map<String, Object> source = new HashMap<>();
        source.put("epochMillis", "notANumber");
        source.put("nanos", 0);
        // Act & Assert
        assertThrows(NumberFormatException.class, () -> MapConversions.toSqlDate(source, mockConverter), "Non‑numeric epochMillis should trigger NumberFormatException.");
    }

    @Test
    void toSqlDate_WithNonNumericNanos_ThrowsNumberFormatException() {
        // Arrange
        Map<String, Object> source = new HashMap<>();
        source.put("epochMillis", 1622505600000L);
        source.put("nanos", "500M");
        // Act & Assert
        assertThrows(NumberFormatException.class, () -> MapConversions.toSqlDate(source, mockConverter), "Non‑numeric nanos should trigger NumberFormatException.");
    }

    @Test
    void toSqlDate_WithWrongTimeType_ThrowsClassCastException() {
        // Arrange: "time" entry is a java.util.Date instead of java.sql.Time
        Map<String, Object> source = new HashMap<>();
        source.put("time", new java.util.Date());
        source.put("zone", "UTC");
        // Act & Assert
        assertThrows(ClassCastException.class, () -> MapConversions.toSqlDate(source, mockConverter), "A non‑Time 'time' entry should cause ClassCastException.");
    }

    @Test
    void toSqlDate_WithWrongDateType_ThrowsClassCastException() {
        // Arrange: "date" entry is a String
        Map<String, Object> source = new HashMap<>();
        source.put("date", "2023-03-15");
        // Act & Assert
        assertThrows(ClassCastException.class, () -> MapConversions.toSqlDate(source, mockConverter), "A non‑Date 'date' entry should cause ClassCastException.");
    }

    @Test
    void toSqlDate_WithInvalidZoneId_ThrowsDateTimeException() {
        // Arrange: valid Time but invalid zone identifier
        Time time = new Time(LocalTime.of(13, 45, 30).toSecondOfDay() * 1000L);
        Map<String, Object> source = new HashMap<>();
        source.put("time", time);
        source.put("zone", "Invalid/Zone");
        // Act & Assert
        assertThrows(DateTimeException.class, () -> MapConversions.toSqlDate(source, mockConverter), "An invalid zone identifier should trigger DateTimeException.");
    }

    @Test
    void toSqlDate_WithNullZoneValue_ThrowsNullPointerException() {
        // Arrange: zone key present but value is null
        Time time = new Time(LocalTime.of(8, 15, 0).toSecondOfDay() * 1000L);
        Map<String, Object> source = new HashMap<>();
        source.put("time", time);
        source.put("zone", null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> MapConversions.toSqlDate(source, mockConverter), "A null zone value should cause NullPointerException.");
    }

    @Test
    void toSqlDate_WithUnrecognisedKeys_ThrowsIllegalArgumentException() {
        // Arrange: map does not contain any of the recognised key‑sets
        Map<String, Object> source = new HashMap<>();
        source.put("foo", "bar");
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toSqlDate(source, mockConverter), "A map with no recognised keys should trigger IllegalArgumentException.");
    }
}
