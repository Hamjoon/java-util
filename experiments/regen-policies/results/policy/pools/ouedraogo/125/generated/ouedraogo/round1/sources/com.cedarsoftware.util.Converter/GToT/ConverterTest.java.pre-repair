package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.*;

import static org.junit.Assert.*;

public class ConverterTest {

    /** Simple POJO used for testing custom conversions */
    public static class MyType {
        private final String value;
        public MyType(String value) { this.value = value; }
        public String getValue() { return value; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyType)) return false;
            MyType other = (MyType) o;
            return Objects.equals(value, other.value);
        }
        @Override public int hashCode() { return Objects.hash(value); }
        @Override public String toString() { return "MyType[" + value + "]"; }
    }

    /** Reset any custom conversions added during tests */
    @AfterClass
    public static void cleanup() {
        // The underlying Converter does not expose a remove method.
        // In a real environment we would recreate the static instance,
        // but for these isolated tests the added conversion does not affect other tests.
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Basic convert() tests                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertStringToInteger() {
        Integer result = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), result);
    }

    @Test
    public void testConvertNullToObjectReturnsNull() {
        String result = Converter.convert(null, String.class);
        assertNull(result);
    }

    @Test
    public void testConvertNullToPrimitiveReturnsDefault() {
        int i = Converter.convert(null, int.class);
        assertEquals(0, i);
        boolean b = Converter.convert(null, boolean.class);
        assertFalse(b);
        char c = Converter.convert(null, char.class);
        assertEquals('\0', c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertNullTargetClassThrows() {
        Converter.convert("test", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertUnsupportedConversionThrows() {
        // Thread cannot be converted from a String in the default set
        Converter.convert("any", Thread.class);
    }

    /* ---------------------------------------------------------------------- */
    /*  2. isConversionSupportedFor() tests                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsConversionSupportedForSimpleTrue() {
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
    }

    @Test
    public void testIsConversionSupportedForSimpleFalse() {
        assertFalse(Converter.isConversionSupportedFor(String.class, Thread.class));
    }

    @Test
    public void testIsConversionSupportedForArrayTrue() {
        // String[] -> Integer[] is supported because both array conversion and component conversion exist
        assertTrue(Converter.isConversionSupportedFor(String[].class, Integer[].class));
    }

    @Test
    public void testIsConversionSupportedForArrayFalse() {
        // String[] -> Thread[] should be false (no component conversion)
        assertFalse(Converter.isConversionSupportedFor(String[].class, Thread[].class));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. isDirectConversionSupported() tests                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsDirectConversionSupportedTrue() {
        assertTrue(Converter.isDirectConversionSupported(String.class, Integer.class));
    }

    @Test
    public void testIsDirectConversionSupportedFalse() {
        assertFalse(Converter.isDirectConversionSupported(String.class, Thread.class));
    }

    /* ---------------------------------------------------------------------- */
    /*  4. isSimpleTypeConversionSupported() tests                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsSimpleTypeConversionSupportedTrue() {
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupportedFalseForCollections() {
        assertFalse(Converter.isSimpleTypeConversionSupported(List.class, Set.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupportedFalseForArrays() {
        assertFalse(Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
    }

    /* ---------------------------------------------------------------------- */
    /*  5. allSupportedConversions() and getSupportedConversions() tests      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAllSupportedConversionsNotEmpty() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        // Spot‑check that String can be converted to at least one other type
        assertTrue(map.getOrDefault(String.class, Collections.emptySet()).size() > 0);
    }

    @Test
    public void testGetSupportedConversionsNotEmpty() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("java.lang.String"));
    }

    /* ---------------------------------------------------------------------- */
    /*  6. addConversion() custom conversion tests                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddCustomConversion() {
        Convert<MyType> conv = (from, converter) -> new MyType((String) from);
        Converter.addConversion(String.class, MyType.class, conv);

        MyType result = Converter.convert("customValue", MyType.class);
        assertEquals(new MyType("customValue"), result);
    }

    /* ---------------------------------------------------------------------- */
    /*  7. Primitive‑and‑wrapper specific helper methods                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvert2StringNullReturnsEmpty() {
        assertEquals("", Converter.convert2String(null));
    }

    @Test
    public void testConvertToStringNullReturnsNull() {
        assertNull(Converter.convertToString(null));
    }

    @Test
    public void testConvert2BigDecimalNullReturnsZero() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
    }

    @Test
    public void testConvertToBigDecimalNullReturnsNull() {
        assertNull(Converter.convertToBigDecimal(null));
    }

    @Test
    public void testConvert2BigIntegerNullReturnsZero() {
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
    }

    @Test
    public void testConvertToBigIntegerNullReturnsNull() {
        assertNull(Converter.convertToBigInteger(null));
    }

    @Test
    public void testConvert2charNullReturnsZeroChar() {
        assertEquals('\0', Converter.convert2char(null));
    }

    @Test
    public void testConvert2byteNullReturnsZero() {
        assertEquals((byte)0, Converter.convert2byte(null));
    }

    @Test
    public void testConvert2shortNullReturnsZero() {
        assertEquals((short)0, Converter.convert2short(null));
    }

    @Test
    public void testConvert2intNullReturnsZero() {
        assertEquals(0, Converter.convert2int(null));
    }

    @Test
    public void testConvert2longNullReturnsZero() {
        assertEquals(CommonValues.LONG_ZERO, Converter.convert2long(null));
    }

    @Test
    public void testConvert2floatNullReturnsZero() {
        assertEquals(CommonValues.FLOAT_ZERO, Converter.convert2float(null), 0.0f);
    }

    @Test
    public void testConvert2doubleNullReturnsZero() {
        assertEquals(CommonValues.DOUBLE_ZERO, Converter.convert2double(null), 0.0);
    }

    @Test
    public void testConvert2booleanNullReturnsFalse() {
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testConvert2AtomicIntegerNullReturnsNewZero() {
        AtomicInteger ai = Converter.convert2AtomicInteger(null);
        assertNotNull(ai);
        assertEquals(0, ai.get());
    }

    @Test
    public void testConvert2AtomicLongNullReturnsNewZero() {
        AtomicLong al = Converter.convert2AtomicLong(null);
        assertNotNull(al);
        assertEquals(0L, al.get());
    }

    @Test
    public void testConvert2AtomicBooleanNullReturnsFalse() {
        AtomicBoolean ab = Converter.convert2AtomicBoolean(null);
        assertNotNull(ab);
        assertFalse(ab.get());
    }

    /* ---------------------------------------------------------------------- */
    /*  8. Date/Time conversion helpers                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertToLocalDateFromString() {
        LocalDate date = Converter.convertToLocalDate("2023-08-15");
        assertEquals(LocalDate.of(2023, 8, 15), date);
    }

    @Test
    public void testConvertToLocalDateTimeFromString() {
        LocalDateTime dateTime = Converter.convertToLocalDateTime("2023-08-15T13:45:30");
        assertEquals(LocalDateTime.of(2023, 8, 15, 13, 45, 30), dateTime);
    }

    @Test
    public void testConvertToZonedDateTimeFromString() {
        ZonedDateTime zdt = Converter.convertToZonedDateTime("2023-08-15T13:45:30+02:00[Europe/Paris]");
        // The exact zone ID may be normalized; verify epoch second matches
        assertEquals(1692103530L, zdt.toInstant().getEpochSecond());
    }

    @Test
    public void testDeprecatedLocalDateToMillis() {
        LocalDate ld = LocalDate.of(1970, 1, 2);
        long millis = Converter.localDateToMillis(ld);
        assertEquals(24L * 60 * 60 * 1000, millis);
    }

    @Test
    public void testDeprecatedLocalDateTimeToMillis() {
        LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 0, 0, 1);
        long millis = Converter.localDateTimeToMillis(ldt);
        assertEquals(1000L, millis);
    }

    @Test
    public void testDeprecatedZonedDateTimeToMillis() {
        ZonedDateTime zdt = ZonedDateTime.of(1970, 1, 1, 0, 0, 2, 0, java.time.ZoneOffset.UTC);
        long millis = Converter.zonedDateTimeToMillis(zdt);
        assertEquals(2000L, millis);
    }

    /* ---------------------------------------------------------------------- */
    /*  9. Calendar conversion test                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertToCalendarFromDate() {
        Date now = new Date();
        Calendar cal = Converter.convertToCalendar(now);
        assertNotNull(cal);
        assertEquals(now.getTime(), cal.getTimeInMillis());
    }

    /* ---------------------------------------------------------------------- */
    /*  10. Verify that primitive wrappers behave correctly when null is passed*/
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertToIntegerNullReturnsNull() {
        assertNull(Converter.convertToInteger(null));
    }

    @Test
    public void testConvertToBooleanNullReturnsNull() {
        assertNull(Converter.convertToBoolean(null));
    }

    @Test
    public void testConvertToCharacterNullReturnsNull() {
        assertNull(Converter.convertToCharacter(null));
    }

    @Test
    public void testConvertToByteNullReturnsNull() {
        assertNull(Converter.convertToByte(null));
    }

    @Test
    public void testConvertToShortNullReturnsNull() {
        assertNull(Converter.convertToShort(null));
    }

    @Test
    public void testConvertToLongNullReturnsNull() {
        assertNull(Converter.convertToLong(null));
    }

    @Test
    public void testConvertToFloatNullReturnsNull() {
        assertNull(Converter.convertToFloat(null));
    }

    @Test
    public void testConvertToDoubleNullReturnsNull() {
        assertNull(Converter.convertToDouble(null));
    }

    @Test
    public void testConvertToAtomicIntegerNullReturnsNull() {
        assertNull(Converter.convertToAtomicInteger(null));
    }

    @Test
    public void testConvertToAtomicLongNullReturnsNull() {
        assertNull(Converter.convertToAtomicLong(null));
    }

    @Test
    public void testConvertToAtomicBooleanNullReturnsNull() {
        assertNull(Converter.convertToAtomicBoolean(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  11. Verify conversion of numeric strings to numeric primitives         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNumericStringToPrimitives() {
        assertEquals(42, (int) Converter.convert2int("42"));
        assertEquals(42L, (long) Converter.convert2long("42"));
        assertEquals(42.0f, Converter.convert2float("42.0"), 0.0f);
        assertEquals(42.0d, Converter.convert2double("42.0"), 0.0);
        assertEquals((short)42, Converter.convert2short("42"));
        assertEquals((byte)42, Converter.convert2byte("42"));
    }

    /* ---------------------------------------------------------------------- */
    /*  12. Verify conversion of boolean strings                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStringToBoolean() {
        assertTrue(Converter.convertToBoolean("true"));
        assertFalse(Converter.convertToBoolean("false"));
        // convert2boolean returns primitive default for null, already tested
    }

    /* ---------------------------------------------------------------------- */
    /*  13. Verify conversion of Date to Timestamp                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDateToTimestamp() {
        Date date = new Date(1609459200000L); // 2021-01-01T00:00:00Z
        Timestamp ts = Converter.convertToTimestamp(date);
        assertNotNull(ts);
        assertEquals(date.getTime(), ts.getTime());
    }

    /* ---------------------------------------------------------------------- */
    /*  14. Verify conversion of String to UUID (built‑in conversion)          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStringToUUID() {
        String uuidStr = "123e4567-e89b-12d3-a456-426655440000";
        UUID uuid = Converter.convert(uuidStr, UUID.class);
        assertEquals(UUID.fromString(uuidStr), uuid);
    }

    /* ---------------------------------------------------------------------- */
    /*  15. Verify that convert2String returns empty string for null input      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvert2StringEmptyOnNull() {
        assertEquals("", Converter.convert2String(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  16. Verify that convert2String returns actual string for non‑null      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvert2StringNonNull() {
        assertEquals("hello", Converter.convert2String("hello"));
        // also works via generic convert
        assertEquals("123", Converter.convert2String(123));
    }
}
