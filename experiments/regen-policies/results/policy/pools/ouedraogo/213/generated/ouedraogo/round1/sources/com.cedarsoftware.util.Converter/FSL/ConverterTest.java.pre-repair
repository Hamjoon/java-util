package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.*;

import static org.junit.Assert.*;

public class ConverterTest {

    /* ----------------------------------------------------------------------
     *  Basic conversion tests (String ↔ primitive/wrapper types)
     * ---------------------------------------------------------------------- */

    @Test
    public void testStringToIntegerAndBack() {
        Integer i = Converter.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), i);

        String s = Converter.convert(i, String.class);
        assertEquals("42", s);
    }

    @Test
    public void testStringToBooleanAndBack() {
        Boolean b = Converter.convert("true", Boolean.class);
        assertTrue(b);

        String s = Converter.convert(b, String.class);
        assertEquals("true", s);
    }

    @Test
    public void testStringToBigDecimalAndBack() {
        BigDecimal bd = Converter.convert("1234.56", BigDecimal.class);
        assertEquals(new BigDecimal("1234.56"), bd);

        String s = Converter.convert(bd, String.class);
        assertEquals("1234.56", s);
    }

    @Test
    public void testStringToBigIntegerAndBack() {
        BigInteger bi = Converter.convert("9876543210", BigInteger.class);
        assertEquals(new BigInteger("9876543210"), bi);

        String s = Converter.convert(bi, String.class);
        assertEquals("9876543210", s);
    }

    @Test
    public void testStringToLocalDate() {
        LocalDate date = Converter.convert("2024-04-27", LocalDate.class);
        assertEquals(LocalDate.of(2024, 4, 27), date);
    }

    @Test
    public void testStringToLocalDateTime() {
        LocalDateTime ldt = Converter.convert("2024-04-27T15:30:45", LocalDateTime.class);
        assertEquals(LocalDateTime.of(2024, 4, 27, 15, 30, 45), ldt);
    }

    @Test
    public void testStringToZonedDateTime() {
        ZonedDateTime zdt = Converter.convert("2024-04-27T15:30:45+02:00[Europe/Paris]",
                ZonedDateTime.class);
        assertEquals(ZonedDateTime.of(2024, 4, 27, 15, 30, 45, 0,
                java.time.ZoneId.of("Europe/Paris")), zdt);
    }

    @Test
    public void testStringToTimestamp() {
        Timestamp ts = Converter.convert("2024-04-27T15:30:45Z", Timestamp.class);
        Instant instant = Instant.parse("2024-04-27T15:30:45Z");
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testStringToDate() {
        Date d = Converter.convert("2024-04-27T15:30:45Z", Date.class);
        Instant instant = Instant.parse("2024-04-27T15:30:45Z");
        assertEquals(Date.from(instant), d);
    }

    @Test
    public void testStringToCalendar() {
        Calendar cal = Converter.convert("2024-04-27T15:30:45Z", Calendar.class);
        Instant instant = Instant.parse("2024-04-27T15:30:45Z");
        assertEquals(Date.from(instant), cal.getTime());
    }

    /* ----------------------------------------------------------------------
     *  Null handling for primitive‑type shortcuts
     * ---------------------------------------------------------------------- */

    @Test
    public void testNullToPrimitiveShortcuts() {
        assertEquals(0, Converter.convert2int(null));
        assertEquals(0L, Converter.convert2long(null));
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);
        assertEquals(0.0d, Converter.convert2double(null), 0.0d);
        assertEquals((byte)0, Converter.convert2byte(null));
        assertEquals((short)0, Converter.convert2short(null));
        assertEquals((char)0, Converter.convert2char(null));
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testNullToWrapperShortcuts() {
        assertNull(Converter.convertToInteger(null));
        assertNull(Converter.convertToLong(null));
        assertNull(Converter.convertToFloat(null));
        assertNull(Converter.convertToDouble(null));
        assertNull(Converter.convertToByte(null));
        assertNull(Converter.convertToShort(null));
        assertNull(Converter.convertToCharacter(null));
        assertNull(Converter.convertToBoolean(null));
    }

    @Test
    public void testNullToBigNumberShortcuts() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
        assertNull(Converter.convertToBigDecimal(null));
        assertNull(Converter.convertToBigInteger(null));
    }

    @Test
    public void testNullToStringShortcuts() {
        assertEquals("", Converter.convert2String(null));
        assertNull(Converter.convertToString(null));
    }

    @Test
    public void testNullToAtomicShortcuts() {
        assertEquals(new AtomicInteger(0), Converter.convert2AtomicInteger(null));
        assertEquals(new AtomicLong(0L), Converter.convert2AtomicLong(null));
        assertEquals(new AtomicBoolean(false), Converter.convert2AtomicBoolean(null));
    }

    /* ----------------------------------------------------------------------
     *  isConversionSupportedFor / isSimpleTypeConversionSupported
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsConversionSupportedFor() {
        // known simple conversion
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
        // identity conversion
        assertTrue(Converter.isConversionSupportedFor(LocalDate.class, LocalDate.class));
        // unsupported conversion (String[] -> Integer[])
        assertFalse(Converter.isConversionSupportedFor(String[].class, Integer[].class));
        // collection conversion (List -> Set) should be false for simple‑type check
        assertFalse(Converter.isConversionSupportedFor(List.class, Set.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupported() {
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(ZonedDateTime.class, ZonedDateTime.class));
        // array conversions are not considered simple
        assertFalse(Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
        // collection conversions are not simple
        assertFalse(Converter.isSimpleTypeConversionSupported(List.class, Set.class));
    }

    /* ----------------------------------------------------------------------
     *  allSupportedConversions / getSupportedConversions
     * ---------------------------------------------------------------------- */

    @Test
    public void testAllSupportedConversionsNotEmpty() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());

        // Spot‑check that a known source (String) has at least one target
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets);
        assertTrue(targets.contains(Integer.class) || targets.contains(Boolean.class));
    }

    @Test
    public void testGetSupportedConversionsStringKeys() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());

        Set<String> stringTargets = map.get("java.lang.String");
        assertNotNull(stringTargets);
        assertTrue(stringTargets.contains("java.lang.Integer") || stringTargets.contains("java.lang.Boolean"));
    }

    /* ----------------------------------------------------------------------
     *  Custom conversion registration (addConversion)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddCustomConversionOverridesExisting() {
        // Original conversion: String -> Integer (42)
        Integer original = Converter.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), original);

        // Register a custom conversion that always returns 99 regardless of input
        Convert<Integer> custom = (from, conv) -> 99;
        Convert<?> previous = Converter.addConversion(String.class, Integer.class, custom);
        assertNotNull(previous); // there was an existing conversion

        Integer overridden = Converter.convert("42", Integer.class);
        assertEquals(Integer.valueOf(99), overridden);
    }

    @Test
    public void testAddNewCustomConversion() {
        // No built‑in conversion from Integer to StringBuilder, so we add one
        Convert<StringBuilder> toBuilder = (from, conv) -> new StringBuilder(from.toString());
        Converter.addConversion(Integer.class, StringBuilder.class, toBuilder);

        StringBuilder sb = Converter.convert(12345, StringBuilder.class);
        assertNotNull(sb);
        assertEquals("12345", sb.toString());
    }

    /* ----------------------------------------------------------------------
     *  Deprecated helpers – they delegate to the main convert method
     * ---------------------------------------------------------------------- */

    @Test
    public void testDeprecatedLocalDateToMillis() {
        LocalDate ld = LocalDate.of(1970, 1, 2); // one day after epoch
        long expected = ld.atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli();
        assertEquals(expected, Converter.localDateToMillis(ld));
    }

    @Test
    public void testDeprecatedLocalDateTimeToMillis() {
        LocalDateTime ldt = LocalDateTime.of(1970, 1, 2, 3, 4, 5);
        long expected = ldt.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertEquals(expected, Converter.localDateTimeToMillis(ldt));
    }

    @Test
    public void testDeprecatedZonedDateTimeToMillis() {
        ZonedDateTime zdt = ZonedDateTime.of(1970, 1, 2, 3, 4, 5, 0, java.time.ZoneOffset.UTC);
        long expected = zdt.toInstant().toEpochMilli();
        assertEquals(expected, Converter.zonedDateTimeToMillis(zdt));
    }

    /* ----------------------------------------------------------------------
     *  Edge cases for collection conversion (Map → UUID)
     * ---------------------------------------------------------------------- */

    @Test
    public void testMapToUUIDConversion() {
        Map<String, Object> uuidMap = new HashMap<>();
        uuidMap.put("mostSigBits", 0x123456789ABCDEFL);
        uuidMap.put("leastSigBits", 0x0FEDCBA987654321L);
        UUID uuid = Converter.convert(uuidMap, UUID.class);
        assertNotNull(uuid);
        assertEquals(new UUID(0x123456789ABCDEFL, 0x0FEDCBA987654321L), uuid);
    }

    /* ----------------------------------------------------------------------
     *  Verify atomic conversion shortcuts return fresh instances for null
     * ---------------------------------------------------------------------- */

    @Test
    public void testAtomicConversionNullCreatesNewInstances() {
        AtomicInteger ai = Converter.convert2AtomicInteger(null);
        AtomicLong al = Converter.convert2AtomicLong(null);
        AtomicBoolean ab = Converter.convert2AtomicBoolean(null);

        assertEquals(0, ai.get());
        assertEquals(0L, al.get());
        assertFalse(ab.get());

        // Ensure they are not the same instance on repeated calls
        assertNotSame(ai, Converter.convert2AtomicInteger(null));
        assertNotSame(al, Converter.convert2AtomicLong(null));
        assertNotSame(ab, Converter.convert2AtomicBoolean(null));
    }

    /* ----------------------------------------------------------------------
     *  Additional primitive shortcut sanity checks
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrimitiveShortcutConversions() {
        assertEquals((byte) 7, Converter.convert2byte("7"));
        assertEquals((short) 12, Converter.convert2short("12"));
        assertEquals(123, Converter.convert2int("123"));
        assertEquals(123L, Converter.convert2long("123"));
        assertEquals(12.34f, Converter.convert2float("12.34"), 0.00001f);
        assertEquals(56.78d, Converter.convert2double("56.78"), 0.0000001);
        assertEquals('A', Converter.convert2char("A"));
        assertTrue(Converter.convert2boolean("true"));
        assertFalse(Converter.convert2boolean("false"));
    }

    /* ----------------------------------------------------------------------
     *  Verify that convert2String returns an empty string for null
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvert2StringNullAndNonNull() {
        assertEquals("", Converter.convert2String(null));
        assertEquals("hello", Converter.convert2String("hello"));
        // Convert an integer to string via the shortcut
        assertEquals("42", Converter.convert2String(42));
    }
}
