package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toSqlDate_Test {

    /**
     * The Converter is required by the API but is not used for the
     *  specific scenarios we test (epoch‑millis map and null input).
     */
    @Mock
    private Converter mockConverter;

    /**
     * Preserve the original default timezone so we can restore it after the tests.
     */
    private static TimeZone originalDefaultTZ;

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
     * When the source object contains the {@code epochMillis} (and optionally {@code nanos})
     * keys, {@code MapConversions.toSqlDate} should compute the date from those values.
     */
    @Test
    void toSqlDate_WithEpochMillisMap_ReturnsCorrectDate() {
        // Arrange
        Map<String, Object> source = new HashMap<>();
        // base milliseconds
        long epochMillis = 123_456_789L;
        // 0.5 seconds → 500 ms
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
    void toSqlDate_WithDateInstance_ReturnsSameInstant() {
        // Arrange: a java.util.Date representing 2023‑03‑15T12:34:56.789Z
        Date source = Date.from(Instant.parse("2023-03-15T12:34:56.789Z"));
        // Act
        Date result = MapConversions.toSqlDate(source, mockConverter);
        // Assert
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(), "When the source is a Date, the returned Date must represent the same instant.");
    }

    @Test
    void toSqlDate_WithEpochMillisAndNanosMap_ReturnsCorrectDate() {
        // Arrange
        Map<String, Object> source = new HashMap<>();
        // 2021‑01‑01T00:00:00Z
        long epochMillis = 1609459200000L;
        // +0.5 s → +500 ms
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
        // 2021‑06‑01T00:00:00Z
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
        // retains nanos internally
        Timestamp ts = Timestamp.from(instant);
        // Act
        Date result = MapConversions.toSqlDate(ts, mockConverter);
        // Assert
        assertNotNull(result);
        // truncates to milliseconds
        long expectedMillis = instant.toEpochMilli();
        assertEquals(expectedMillis, result.getTime(), "Timestamp should be converted to Date with millisecond precision only.");
    }

    @Test
    void toSqlDate_WithDateKeyMap_ReturnsDateValue() {
        // Arrange
        Map<String, Object> source = new HashMap<>();
        Date date = Date.from(Instant.parse("2022-12-31T23:59:59Z"));
        source.put("date", date);
        // Act
        Date result = MapConversions.toSqlDate(source, mockConverter);
        // Assert
        assertNotNull(result);
        assertEquals(date.getTime(), result.getTime(), "When map contains a 'date' entry, that Date must be returned unchanged.");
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
        long expected = LocalTime.of(13, 45, 30).toSecondOfDay() * // milliseconds since epoch at UTC
        1000L;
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
        Date source = new Date();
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
        // wrong type
        source.put("time", new Date());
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
