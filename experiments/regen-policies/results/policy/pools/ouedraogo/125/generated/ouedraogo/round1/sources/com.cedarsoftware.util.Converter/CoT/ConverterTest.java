package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ConverterTest {

    /* ---------------------------------------------------------------------- */
    /*  List of public static methods (extracted from the source)            */
    /* ---------------------------------------------------------------------- */
    // 1. <T> T convert(Object from, Class<T> toType)
    // 2. boolean isConversionSupportedFor(Class<?> source, Class<?> target)
    // 3. boolean isDirectConversionSupported(Class<?> source, Class<?> target)
    // 4. boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target)
    // 5. Map<Class<?>, Set<Class<?>>> allSupportedConversions()
    // 6. Map<String, Set<String>> getSupportedConversions()
    // 7. Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversionFunction)
    // 8. String convert2String(Object fromInstance)
    // 9. String convertToString(Object fromInstance)
    // 10. BigDecimal convert2BigDecimal(Object fromInstance)
    // 11. BigDecimal convertToBigDecimal(Object fromInstance)
    // 12. BigInteger convert2BigInteger(Object fromInstance)
    // 13. BigInteger convertToBigInteger(Object fromInstance)
    // 14. java.sql.Date convertToSqlDate(Object fromInstance)
    // 15. Timestamp convertToTimestamp(Object fromInstance)
    // 16. Date convertToDate(Object fromInstance)
    // 17. LocalDate convertToLocalDate(Object fromInstance)
    // 18. LocalDateTime convertToLocalDateTime(Object fromInstance)
    // 19. ZonedDateTime convertToZonedDateTime(Object fromInstance)
    // 20. Calendar convertToCalendar(Object fromInstance)
    // 21. char convert2char(Object fromInstance)
    // 22. Character convertToCharacter(Object fromInstance)
    // 23. byte convert2byte(Object fromInstance)
    // 24. Byte convertToByte(Object fromInstance)
    // 25. short convert2short(Object fromInstance)
    // 26. Short convertToShort(Object fromInstance)
    // 27. int convert2int(Object fromInstance)
    // 28. Integer convertToInteger(Object fromInstance)
    // 29. long convert2long(Object fromInstance)
    // 30. Long convertToLong(Object fromInstance)
    // 31. float convert2float(Object fromInstance)
    // 32. Float convertToFloat(Object fromInstance)
    // 33. double convert2double(Object fromInstance)
    // 34. Double convertToDouble(Object fromInstance)
    // 35. boolean convert2boolean(Object fromInstance)
    // 36. Boolean convertToBoolean(Object fromInstance)
    // 37. AtomicInteger convert2AtomicInteger(Object fromInstance)
    // 38. AtomicInteger convertToAtomicInteger(Object fromInstance)
    // 39. AtomicLong convert2AtomicLong(Object fromInstance)
    // 40. AtomicLong convertToAtomicLong(Object fromInstance)
    // 41. AtomicBoolean convert2AtomicBoolean(Object fromInstance)
    // 42. AtomicBoolean convertToAtomicBoolean(Object fromInstance)
    // 43. @Deprecated long localDateToMillis(LocalDate localDate)
    // 44. @Deprecated long localDateTimeToMillis(LocalDateTime localDateTime)
    // 45. @Deprecated long zonedDateTimeToMillis(ZonedDateTime zonedDateTime)

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertStringToInteger() {
        Integer result = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), result);
    }

    @Test
    public void testConvertIntegerToString() {
        String result = Converter.convert(456, String.class);
        assertEquals("456", result);
    }

    @Test
    public void testConvertNullToObjectReturnsNull() {
        assertNull(Converter.convert(null, String.class));
        assertNull(Converter.convert(null, Date.class));
    }

    @Test
    public void testConvertNullToPrimitiveDefaults() {
        assertEquals(0, (int) Converter.convert(null, int.class));
        assertEquals(0L, (long) Converter.convert(null, long.class));
        assertEquals(0.0f, (float) Converter.convert(null, float.class), 0.0f);
        assertEquals(0.0d, (double) Converter.convert(null, double.class), 0.0d);
        assertEquals((short) 0, (short) Converter.convert(null, short.class));
        assertEquals((byte) 0, (byte) Converter.convert(null, byte.class));
        assertEquals(false, (boolean) Converter.convert(null, boolean.class));
        assertEquals('\u0000', (char) Converter.convert(null, char.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertNullTargetClassThrows() {
        Converter.convert("test", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertUnsupportedConversionThrows() {
        // Attempt to convert a String to Thread (no built‑in conversion)
        Converter.convert("abc", Thread.class);
    }

    @Test
    public void testConvert2StringHandlesNull() {
        assertEquals("", Converter.convert2String(null));
        assertEquals("hello", Converter.convert2String("hello"));
    }

    @Test
    public void testConvertToStringHandlesNull() {
        assertNull(Converter.convertToString(null));
        assertEquals("world", Converter.convertToString("world"));
    }

    @Test
    public void testConvert2BigDecimalNullAndEmpty() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(""));
    }

    @Test
    public void testConvertToBigDecimalNullAndEmpty() {
        assertNull(Converter.convertToBigDecimal(null));
        assertEquals(BigDecimal.ZERO, Converter.convertToBigDecimal(""));
    }

    @Test
    public void testConvert2BigIntegerNullAndEmpty() {
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));
    }

    @Test
    public void testConvertToBigIntegerNullAndEmpty() {
        assertNull(Converter.convertToBigInteger(null));
        assertEquals(BigInteger.ZERO, Converter.convertToBigInteger(""));
    }

    @Test
    public void testPrimitiveDefaultHelperMethods() {
        assertEquals(0, Converter.convert2int(null));
        assertEquals(0L, Converter.convert2long(null));
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);
        assertEquals(0.0d, Converter.convert2double(null), 0.0d);
        assertEquals((short) 0, Converter.convert2short(null));
        assertEquals((byte) 0, Converter.convert2byte(null));
        assertEquals(false, Converter.convert2boolean(null));
        assertEquals('\u0000', Converter.convert2char(null));
    }

    @Test
    public void testAtomicDefaultHelperMethods() {
        assertEquals(new AtomicInteger(0), Converter.convert2AtomicInteger(null));
        assertEquals(new AtomicLong(0L), Converter.convert2AtomicLong(null));
        assertEquals(new AtomicBoolean(false), Converter.convert2AtomicBoolean(null));
    }

    @Test
    public void testConvertToAtomicIntegerNonNull() {
        AtomicInteger ai = Converter.convertToAtomicInteger(5);
        assertEquals(5, ai.get());
    }

    @Test
    public void testConvertToAtomicLongNonNull() {
        AtomicLong al = Converter.convertToAtomicLong(10L);
        assertEquals(10L, al.get());
    }

    @Test
    public void testConvertToAtomicBooleanNonNull() {
        AtomicBoolean ab = Converter.convertToAtomicBoolean(true);
        assertTrue(ab.get());
    }

    @Test
    public void testDateTimeConversions() {
        LocalDate ld = LocalDate.of(2023, 3, 15);
        LocalDate result = Converter.convertToLocalDate("2023-03-15");
        assertEquals(ld, result);

        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 30, 45);
        LocalDateTime resultLdt = Converter.convertToLocalDateTime("2023-03-15T12:30:45");
        assertEquals(ldt, resultLdt);
    }

    @Test
    public void testDeprecatedMillisMethods() {
        LocalDate ld = LocalDate.of(1970, 1, 2); // one day after epoch
        long expected = ld.atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli();
        assertEquals(expected, Converter.localDateToMillis(ld));

        LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 0, 0, 1);
        expected = ldt.toInstant(java.time.ZoneOffset.UTC).toEpochMilli();
        assertEquals(expected, Converter.localDateTimeToMillis(ldt));

        ZonedDateTime zdt = ZonedDateTime.of(1970, 1, 1, 0, 0, 2, 0, java.time.ZoneOffset.UTC);
        expected = zdt.toInstant().toEpochMilli();
        assertEquals(expected, Converter.zonedDateTimeToMillis(zdt));
    }

    /* ---------------------------------------------------------------------- */
    /*  Support‑query methods tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsConversionSupportedForPositive() {
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue(Converter.isConversionSupportedFor(Integer.class, String.class));
    }

    @Test
    public void testIsConversionSupportedForNegative() {
        assertFalse(Converter.isConversionSupportedFor(Thread.class, String.class));
    }

    @Test
    public void testIsDirectConversionSupported() {
        assertTrue(Converter.isDirectConversionSupported(String.class, Integer.class));
        // Direct conversion for same class should be true
        assertTrue(Converter.isDirectConversionSupported(String.class, String.class));
        assertFalse(Converter.isDirectConversionSupported(Thread.class, String.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupported() {
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(LocalDate.class, LocalDate.class));
        // Collections should be false
        assertFalse(Converter.isSimpleTypeConversionSupported(List.class, Set.class));
        // Arrays should be false
        assertFalse(Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
    }

    @Test
    public void testAllSupportedConversionsNotEmpty() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        // Spot‑check that String can be converted to at least Integer
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets);
        assertTrue(targets.contains(Integer.class));
    }

    @Test
    public void testGetSupportedConversionsNamesNotEmpty() {
        Map<String, Set<String>> nameMap = Converter.getSupportedConversions();
        assertNotNull(nameMap);
        assertFalse(nameMap.isEmpty());
        Set<String> stringTargets = nameMap.get("java.lang.String");
        assertNotNull(stringTargets);
        assertTrue(stringTargets.contains("java.lang.Integer"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Custom conversion registration tests                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddCustomConversionAndOverride() {
        // Simple custom converter: String -> UUID (using UUID.fromString)
        Convert<UUID> stringToUuid = (from, conv) -> UUID.fromString((String) from);
        Convert<?> previous = Converter.addConversion(String.class, UUID.class, stringToUuid);
        // No previous conversion for this exact pair, so previous should be null
        assertNull(previous);

        UUID uuid = Converter.convert("123e4567-e89b-12d3-a456-426614174000", UUID.class);
        assertEquals(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), uuid);

        // Register another converter for the same pair to test overriding
        Convert<UUID> altConverter = (from, conv) -> new UUID(0L, 0L);
        Convert<?> overwritten = Converter.addConversion(String.class, UUID.class, altConverter);
        assertNotNull(overwritten); // should be the first converter we added

        UUID overriddenUuid = Converter.convert("any-string", UUID.class);
        assertEquals(new UUID(0L, 0L), overriddenUuid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddConversionNullSourceClassThrows() {
        Convert<Object> dummy = (from, conv) -> from;
        Converter.addConversion(null, String.class, dummy);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddConversionNullTargetClassThrows() {
        Convert<Object> dummy = (from, conv) -> from;
        Converter.addConversion(String.class, null, dummy);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddConversionNullFunctionThrows() {
        Converter.addConversion(String.class, Integer.class, null);
    }
}
