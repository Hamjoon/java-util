package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Date;
import java.sql.Time;

class Converter_convertToSqlDate_Test {

    @Test
    void convertNullReturnsNull() {
        Date result = Converter.convertToSqlDate(null);
        assertNull(result, "Converting null should return null");
    }

    @Test
    void convertDateReturnsSameInstant() {
        java.util.Date now = new java.util.Date();
        Date result = Converter.convertToSqlDate(now);
        assertNotNull(result);
        assertEquals(now.getTime(), result.getTime(), "Converting a java.util.Date should preserve the instant");
    }

    @Test
    void convertTimestampPreservesInstant() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        Date result = Converter.convertToSqlDate(ts);
        assertNotNull(result);
        assertEquals(ts.getTime(), result.getTime(), "Converting a java.sql.Timestamp should preserve the instant");
    }

    @Test
    void convertInstantPreservesInstant() {
        Instant instant = Instant.now();
        Date result = Converter.convertToSqlDate(instant);
        assertNotNull(result);
        assertEquals(instant.toEpochMilli(), result.getTime(), "Converting an Instant should preserve the instant");
    }

    @Test
    void convertLocalDateAtStartOfDay() {
        LocalDate localDate = LocalDate.of(2023, 3, 15);
        ZoneId zone = ZoneId.systemDefault();
        long expectedMillis = localDate.atStartOfDay(zone).toInstant().toEpochMilli();
        Date result = Converter.convertToSqlDate(localDate);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Converting a LocalDate should produce a Date at start of day in the system default zone");
    }

    @Test
    void convertLocalDateTimeWithSystemZone() {
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 34, 56, 123_000_000);
        ZoneId zone = ZoneId.systemDefault();
        long expectedMillis = ldt.atZone(zone).toInstant().toEpochMilli();
        Date result = Converter.convertToSqlDate(ldt);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Converting a LocalDateTime should produce a Date using the system default zone");
    }

    @Test
    void convertCalendarPreservesInstant() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(System.currentTimeMillis());
        java.util.Date expected = cal.getTime();
        Date result = Converter.convertToSqlDate(cal);
        assertNotNull(result);
        assertEquals(expected.getTime(), result.getTime(), "Converting a Calendar should preserve its instant");
    }

    @Test
    void convertLongEpochMillis() {
        long epochMillis = System.currentTimeMillis();
        Date result = Converter.convertToSqlDate(epochMillis);
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "Converting a Long representing epoch millis should produce a Date with the same instant");
    }

    @Test
    void convertMapWithTimeKey() {
        long epochMillis = System.currentTimeMillis();
        Map<String, Object> map = new HashMap<>();
        map.put("time", epochMillis);
        Date result = Converter.convertToSqlDate(map);
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "Converting a Map with a 'time' key should produce a Date using that value");
    }

    @Test
    void convertSqlDatePreservesInstant() {
        // 2023‑03‑15 00:00:00 UTC
        long epoch = 1_678_896_000_000L;
        Date sqlDate = new Date(epoch);
        Date result = Converter.convertToSqlDate(sqlDate);
        assertNotNull(result);
        assertEquals(epoch, result.getTime(), "java.sql.Date should be converted to java.util.Date preserving the same instant");
    }

    @Test
    void convertIso8601String() {
        String iso = "2023-03-15T12:34:56Z";
        // 1678889696000
        long expected = Instant.parse(iso).toEpochMilli();
        Date result = Converter.convertToSqlDate(iso);
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "ISO‑8601 UTC string should be parsed and converted to a Date representing that instant");
    }

    @Test
    void convertDateOnlyString() {
        String dateOnly = "2023-03-15";
        LocalDate ld = LocalDate.parse(dateOnly);
        ZoneId zone = ZoneId.systemDefault();
        long expected = ld.atStartOfDay(zone).toInstant().toEpochMilli();
        Date result = Converter.convertToSqlDate(dateOnly);
        assertNotNull(result);
        assertEquals(expected, result.getTime(), "Date‑only string should be parsed as start of day in the default time‑zone");
    }

    @Test
    void convertInvalidStringThrows() {
        String bad = "not-a-date";
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(bad), "An invalid date string should cause an IllegalArgumentException");
    }

    @Test
    void convertUuidThrows() {
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(uuid), "A type with no registered conversion (UUID) should result in IllegalArgumentException");
    }

    @Test
    void convertBooleanThrows() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(Boolean.TRUE), "A Boolean value cannot be converted to java.util.Date and should raise IllegalArgumentException");
    }

    @Test
    void convertLocalTimeThrows() {
        LocalTime lt = LocalTime.of(12, 34, 56);
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(lt), "java.time.LocalTime (time‑only) has no date component, conversion to Date is unsupported");
    }

    @Test
    void convertSqlTimeThrows() {
        // java.sql.Time stores only a time‑of‑day; epochMilli is the time since 1970‑01‑01 UTC
        Time sqlTime = new Time(1_234_567_890L);
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(sqlTime), "java.sql.Time represents only a time of day; conversion to java.util.Date should fail");
    }

    @Test
    void convertCharBufferThrows() {
        CharBuffer cb = CharBuffer.wrap("2023-03-15");
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(cb), "CharBuffer is not a registered source type for Date conversion");
    }

    @Test
    void convertByteBufferThrows() {
        ByteBuffer bb = ByteBuffer.wrap(new byte[] { 0, 0, 0, 0 });
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(bb), "ByteBuffer is not a supported source type for Date conversion");
    }

    @Test
    void convertIntArrayThrows() {
        int[] arr = new int[] { 2023, 3, 15 };
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(arr), "An array of primitives cannot be interpreted as a date and should trigger an exception");
    }

    @Test
    void convertArrayListThrows() {
        List<Object> list = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(list), "A Collection (ArrayList) has no defined conversion to java.util.Date");
    }

    @Test
    void convertEmptyMapThrows() {
        Map<String, Object> map = new HashMap<>();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(map), "A Map without a recognised date key should not be convertible to java.util.Date");
    }

    @Test
    void convertLongMaxValueThrows() {
        long tooBig = Long.MAX_VALUE;
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToSqlDate(tooBig), "Long.MAX_VALUE exceeds the representable range of java.util.Date and should cause an exception");
    }
}
