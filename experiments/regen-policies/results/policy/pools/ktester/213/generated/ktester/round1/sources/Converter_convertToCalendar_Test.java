package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.time.*;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Method;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

class Converter_convertToCalendar_Test {

    /**
     * Helper that extracts the epoch‑millis from a Calendar for comparison.
     */
    private static long calendarMillis(Calendar cal) {
        return cal.getTimeInMillis();
    }

    static Stream<Arguments> validConversionProvider() {
        // Fixed epoch for reproducibility: 2021‑10‑01T00:00:00Z  == 1633024800000L
        long epoch = 1633024800000L;
        ZoneId systemDefault = ZoneId.systemDefault();
        return Stream.of(// Direct Calendar (GregorianCalendar)
        Arguments.of("Direct Calendar (GregorianCalendar)", GregorianCalendar.getInstance(), // The instance's own millis – we fetch it at runtime
        GregorianCalendar.getInstance().getTimeInMillis()), // java.util.Date
        Arguments.of("java.util.Date", new Date(epoch), epoch), // java.time.Instant
        Arguments.of("java.time.Instant", Instant.ofEpochMilli(epoch), epoch), // java.time.LocalDateTime (system default zone)
        Arguments.of("java.time.LocalDateTime", LocalDateTime.of(2021, 10, 1, 12, 30, 45), LocalDateTime.of(2021, 10, 1, 12, 30, 45).atZone(systemDefault).toInstant().toEpochMilli()), // java.time.ZonedDateTime (UTC)
        Arguments.of("java.time.ZonedDateTime (UTC)", ZonedDateTime.of(2021, 10, 1, 12, 30, 45, 0, ZoneId.of("UTC")), ZonedDateTime.of(2021, 10, 1, 12, 30, 45, 0, ZoneId.of("UTC")).toInstant().toEpochMilli()), // java.sql.Timestamp
        Arguments.of("java.sql.Timestamp", new Timestamp(epoch), epoch), // String ISO‑8601
        Arguments.of("String ISO‑8601", "2021-10-01T12:30:45Z", Instant.parse("2021-10-01T12:30:45Z").toEpochMilli()), // Long epoch milliseconds
        Arguments.of("Long epoch milliseconds", epoch, epoch));
    }

    @Test
    void convertFromDate_returnsEquivalentCalendar() {
        Date now = new Date();
        Calendar cal = Converter.convertToCalendar(now);
        assertNotNull(cal, "Conversion from Date should not produce null");
        assertEquals(now.getTime(), cal.getTimeInMillis(), "Calendar time should match the source Date time");
    }

    @Test
    void convertFromLongTimestamp_returnsEquivalentCalendar() {
        long epochMillis = System.currentTimeMillis();
        Calendar cal = Converter.convertToCalendar(epochMillis);
        assertNotNull(cal);
        assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar should represent the same instant as the long timestamp");
    }

    @Test
    void convertFromInstant_returnsEquivalentCalendar() {
        Instant instant = Instant.now();
        Calendar cal = Converter.convertToCalendar(instant);
        assertNotNull(cal);
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis(), "Calendar should represent the same instant as the Instant");
    }

    @Test
    void convertFromLocalDateTime_returnsEquivalentCalendar() {
        LocalDateTime ldt = LocalDateTime.now();
        // Assume system default zone for conversion
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        Calendar cal = Converter.convertToCalendar(ldt);
        assertNotNull(cal);
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis(), "Calendar should represent the same instant as the LocalDateTime in the system default zone");
    }

    @Test
    void convertFromZonedDateTime_returnsEquivalentCalendar() {
        ZonedDateTime zdt = ZonedDateTime.now();
        Calendar cal = Converter.convertToCalendar(zdt);
        assertNotNull(cal);
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis(), "Calendar should represent the same instant as the ZonedDateTime");
    }

    @Test
    void convertFromTimestamp_returnsEquivalentCalendar() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        Calendar cal = Converter.convertToCalendar(ts);
        assertNotNull(cal);
        assertEquals(ts.getTime(), cal.getTimeInMillis(), "Calendar should represent the same instant as the Timestamp");
    }

    @Test
    void convertFromCalendar_returnsSameInstanceOrEqual() {
        Calendar original = Calendar.getInstance();
        Calendar result = Converter.convertToCalendar(original);
        assertNotNull(result);
        // The implementation may return the same instance or a copy; we only require equality of the instant.
        assertEquals(original.getTimeInMillis(), result.getTimeInMillis(), "Converted Calendar should have the same time as the original");
    }

    @Test
    void convertFromNull_returnsNull() {
        Calendar cal = Converter.convertToCalendar(null);
        assertNull(cal, "Conversion of null should return null for object target types");
    }

    @Test
    void convertFromUnsupportedType_throwsException() {
        // An arbitrary unsupported type (e.g., a plain Object) should trigger an IllegalArgumentException
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToCalendar(unsupported), "Unsupported source type should cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void validConversions(String description, Object source, long expectedEpochMillis) {
        Calendar cal = Converter.convertToCalendar(source);
        assertNotNull(cal, description + " – result must not be null");
        assertEquals(expectedEpochMillis, calendarMillis(cal), description + " – epoch milliseconds must match");
    }

    @Test
    void nullInputReturnsNull() {
        assertNull(Converter.convertToCalendar(null), "convertToCalendar(null) must return null");
    }

    @ParameterizedTest(name = "{index}: Unsupported source {0}")
    // Boolean values will be autoboxed
    @ValueSource(strings = { "true", "false" })
    void unsupportedBooleanThrows(String boolStr) {
        Boolean bool = Boolean.valueOf(boolStr);
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToCalendar(bool), "Boolean source should cause IllegalArgumentException");
    }

    @Test
    void unsupportedObjectThrows() {
        Object obj = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToCalendar(obj), "Generic Object source should cause IllegalArgumentException");
    }

    @Test
    void invalidIsoStringThrowsDateTimeParseException() {
        // Feb 30 does not exist
        String invalid = "2021-02-30T12:00:00Z";
        // The Converter is expected to delegate to java.time parsing which throws DateTimeParseException
        assertThrows(DateTimeParseException.class, () -> Converter.convertToCalendar(invalid), "Invalid ISO‑8601 date should result in DateTimeParseException");
    }

    /**
     * Example of how to invoke a private method via reflection.
     * Not used by the current tests because {@code convertToCalendar} is public,
     * but kept as a reference for future private‑method testing.
     */
    @SuppressWarnings("unused")
    private Calendar invokePrivateConvertToCalendar(Object source) throws Exception {
        Method m = Converter.class.getDeclaredMethod("convertToCalendar", Object.class);
        m.setAccessible(true);
        return (Calendar) m.invoke(null, source);
    }
}
