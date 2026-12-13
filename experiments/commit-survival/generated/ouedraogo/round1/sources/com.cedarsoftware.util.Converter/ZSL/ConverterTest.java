package com.cedarsoftware.util;

// imports required for the tests
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter as InternalConverter; // internal converter type
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ConverterTest {

    // -------------------------------------------------------------------------
    // Helper to create an instance of the utility class (its constructor is private)
    // -------------------------------------------------------------------------
    private Converter createUtilityInstance() throws Exception {
        Constructor<Converter> ctor = Converter.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }

    // -------------------------------------------------------------------------
    // Null‑handling tests for the “convert2*” family (primitive defaults)
    // -------------------------------------------------------------------------
    @Test
    public void testConvert2String_NullReturnsEmpty() {
        assertEquals("", Converter.convert2String(null));
    }

    @Test
    public void testConvert2String_NonNull() {
        assertEquals("123", Converter.convert2String(123));
    }

    @Test
    public void testConvertToString_NullReturnsNull() {
        assertNull(Converter.convertToString(null));
    }

    @Test
    public void testConvertToString_NonNull() {
        assertEquals("true", Converter.convertToString(true));
    }

    @Test
    public void testConvert2BigDecimal_NullReturnsZero() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
    }

    @Test
    public void testConvert2BigDecimal_EmptyStringReturnsZero() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(""));
    }

    @Test
    public void testConvert2BigDecimal_ValidString() {
        assertEquals(new BigDecimal("123.45"), Converter.convert2BigDecimal("123.45"));
    }

    @Test
    public void testConvertToBigDecimal_NullReturnsNull() {
        assertNull(Converter.convertToBigDecimal(null));
    }

    @Test
    public void testConvertToBigDecimal_EmptyStringReturnsZero() {
        assertEquals(BigDecimal.ZERO, Converter.convertToBigDecimal(""));
    }

    @Test
    public void testConvertToBigDecimal_ValidString() {
        assertEquals(new BigDecimal("99.99"), Converter.convertToBigDecimal("99.99"));
    }

    @Test
    public void testConvert2BigInteger_NullReturnsZero() {
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
    }

    @Test
    public void testConvert2BigInteger_EmptyStringReturnsZero() {
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));
    }

    @Test
    public void testConvert2BigInteger_ValidString() {
        assertEquals(new BigInteger("12345678901234567890"), Converter.convert2BigInteger("12345678901234567890"));
    }

    @Test
    public void testConvertToBigInteger_NullReturnsNull() {
        assertNull(Converter.convertToBigInteger(null));
    }

    @Test
    public void testConvertToBigInteger_EmptyStringReturnsZero() {
        assertEquals(BigInteger.ZERO, Converter.convertToBigInteger(""));
    }

    @Test
    public void testConvertToBigInteger_ValidString() {
        assertEquals(new BigInteger("-42"), Converter.convertToBigInteger("-42"));
    }

    @Test
    public void testConvert2char_NullReturnsZeroChar() {
        assertEquals((char) 0, Converter.convert2char(null));
    }

    @Test
    public void testConvert2char_FromString() {
        assertEquals('Z', Converter.convert2char("Z"));
    }

    @Test
    public void testConvertToCharacter_NullReturnsNull() {
        assertNull(Converter.convertToCharacter(null));
    }

    @Test
    public void testConvertToCharacter_FromString() {
        assertEquals(Character.valueOf('Q'), Converter.convertToCharacter("Q"));
    }

    @Test
    public void testConvert2byte_NullReturnsZero() {
        assertEquals((byte) 0, Converter.convert2byte(null));
    }

    @Test
    public void testConvert2byte_FromString() {
        assertEquals((byte) 7, Converter.convert2byte("7"));
    }

    @Test
    public void testConvertToByte_NullReturnsNull() {
        assertNull(Converter.convertToByte(null));
    }

    @Test
    public void testConvertToByte_FromString() {
        assertEquals(Byte.valueOf((byte) 8), Converter.convertToByte("8"));
    }

    @Test
    public void testConvert2short_NullReturnsZero() {
        assertEquals((short) 0, Converter.convert2short(null));
    }

    @Test
    public void testConvert2short_FromString() {
        assertEquals((short) 123, Converter.convert2short("123"));
    }

    @Test
    public void testConvertToShort_NullReturnsNull() {
        assertNull(Converter.convertToShort(null));
    }

    @Test
    public void testConvertToShort_FromString() {
        assertEquals(Short.valueOf((short) 321), Converter.convertToShort("321"));
    }

    @Test
    public void testConvert2int_NullReturnsZero() {
        assertEquals(0, Converter.convert2int(null));
    }

    @Test
    public void testConvert2int_FromString() {
        assertEquals(42, Converter.convert2int("42"));
    }

    @Test
    public void testConvertToInteger_NullReturnsNull() {
        assertNull(Converter.convertToInteger(null));
    }

    @Test
    public void testConvertToInteger_FromString() {
        assertEquals(Integer.valueOf(1001), Converter.convertToInteger("1001"));
    }

    @Test
    public void testConvert2long_NullReturnsZero() {
        assertEquals(0L, Converter.convert2long(null));
    }

    @Test
    public void testConvert2long_FromString() {
        assertEquals(123456789L, Converter.convert2long("123456789"));
    }

    @Test
    public void testConvertToLong_NullReturnsNull() {
        assertNull(Converter.convertToLong(null));
    }

    @Test
    public void testConvertToLong_FromString() {
        assertEquals(Long.valueOf(9876543210L), Converter.convertToLong("9876543210"));
    }

    @Test
    public void testConvert2float_NullReturnsZero() {
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);
    }

    @Test
    public void testConvert2float_FromString() {
        assertEquals(3.14f, Converter.convert2float("3.14"), 0.0001f);
    }

    @Test
    public void testConvertToFloat_NullReturnsNull() {
        assertNull(Converter.convertToFloat(null));
    }

    @Test
    public void testConvertToFloat_FromString() {
        assertEquals(Float.valueOf(2.718f), Converter.convertToFloat("2.718"));
    }

    @Test
    public void testConvert2double_NullReturnsZero() {
        assertEquals(0.0d, Converter.convert2double(null), 0.0d);
    }

    @Test
    public void testConvert2double_FromString() {
        assertEquals(6.022e23, Converter.convert2double("6.022e23"), 1e10);
    }

    @Test
    public void testConvertToDouble_NullReturnsNull() {
        assertNull(Converter.convertToDouble(null));
    }

    @Test
    public void testConvertToDouble_FromString() {
        assertEquals(Double.valueOf(1.618), Converter.convertToDouble("1.618"));
    }

    @Test
    public void testConvert2boolean_NullReturnsFalse() {
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testConvert2boolean_FromStringTrue() {
        assertTrue(Converter.convert2boolean("true"));
    }

    @Test
    public void testConvert2boolean_FromStringFalse() {
        assertFalse(Converter.convert2boolean("false"));
    }

    @Test
    public void testConvertToBoolean_NullReturnsNull() {
        assertNull(Converter.convertToBoolean(null));
    }

    @Test
    public void testConvertToBoolean_FromString() {
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
    }

    // -------------------------------------------------------------------------
    // Atomic types – default handling and conversion from strings
    // -------------------------------------------------------------------------
    @Test
    public void testConvert2AtomicInteger_NullReturnsZeroAtomic() {
        AtomicInteger ai = Converter.convert2AtomicInteger(null);
        assertNotNull(ai);
        assertEquals(0, ai.get());
    }

    @Test
    public void testConvert2AtomicInteger_FromString() {
        AtomicInteger ai = Converter.convert2AtomicInteger("123");
        assertEquals(123, ai.get());
    }

    @Test
    public void testConvertToAtomicInteger_NullReturnsNull() {
        assertNull(Converter.convertToAtomicInteger(null));
    }

    @Test
    public void testConvertToAtomicInteger_FromString() {
        AtomicInteger ai = Converter.convertToAtomicInteger("456");
        assertEquals(456, ai.get());
    }

    @Test
    public void testConvert2AtomicLong_NullReturnsZeroAtomic() {
        AtomicLong al = Converter.convert2AtomicLong(null);
        assertNotNull(al);
        assertEquals(0L, al.get());
    }

    @Test
    public void testConvert2AtomicLong_FromString() {
        AtomicLong al = Converter.convert2AtomicLong("789");
        assertEquals(789L, al.get());
    }

    @Test
    public void testConvertToAtomicLong_NullReturnsNull() {
        assertNull(Converter.convertToAtomicLong(null));
    }

    @Test
    public void testConvertToAtomicLong_FromString() {
        AtomicLong al = Converter.convertToAtomicLong("101112");
        assertEquals(101112L, al.get());
    }

    @Test
    public void testConvert2AtomicBoolean_NullReturnsFalseAtomic() {
        AtomicBoolean ab = Converter.convert2AtomicBoolean(null);
        assertNotNull(ab);
        assertFalse(ab.get());
    }

    @Test
    public void testConvert2AtomicBoolean_FromStringTrue() {
        AtomicBoolean ab = Converter.convert2AtomicBoolean("true");
        assertTrue(ab.get());
    }

    @Test
    public void testConvertToAtomicBoolean_NullReturnsNull() {
        assertNull(Converter.convertToAtomicBoolean(null));
    }

    @Test
    public void testConvertToAtomicBoolean_FromStringFalse() {
        AtomicBoolean ab = Converter.convertToAtomicBoolean("false");
        assertFalse(ab.get());
    }

    // -------------------------------------------------------------------------
    // Date / Time conversions
    // -------------------------------------------------------------------------
    @Test
    public void testConvertToSqlDate_NullReturnsNull() {
        assertNull(Converter.convertToSqlDate(null));
    }

    @Test
    public void testConvertToTimestamp_NullReturnsNull() {
        assertNull(Converter.convertToTimestamp(null));
    }

    @Test
    public void testConvertToDate_NullReturnsNull() {
        assertNull(Converter.convertToDate(null));
    }

    @Test
    public void testConvertToLocalDate_NullReturnsNull() {
        assertNull(Converter.convertToLocalDate(null));
    }

    @Test
    public void testConvertToLocalDateTime_NullReturnsNull() {
        assertNull(Converter.convertToLocalDateTime(null));
    }

    @Test
    public void testConvertToZonedDateTime_NullReturnsNull() {
        assertNull(Converter.convertToZonedDateTime(null));
    }

    @Test
    public void testConvertToCalendar_NullReturnsNull() {
        assertNull(Converter.convertToCalendar(null));
    }

    @Test
    public void testConvertToCalendar_FromDate() {
        Date now = new Date();
        Calendar cal = Converter.convertToCalendar(now);
        assertNotNull(cal);
        assertEquals(now.getTime(), cal.getTimeInMillis());
    }

    // -------------------------------------------------------------------------
    // Support‑query methods
    // -------------------------------------------------------------------------
    @Test
    public void testIsConversionSupportedFor_KnownConversion() {
        // String -> Integer is a standard conversion
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
    }

    @Test
    public void testIsConversionSupportedFor_UnknownConversion() {
        // String -> Thread is not supported
        assertFalse(Converter.isConversionSupportedFor(String.class, Thread.class));
    }

    @Test
    public void testAllSupportedConversions_NotEmpty() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        // At least one entry should exist (e.g., String -> Integer)
        assertTrue(map.size() > 0);
        assertTrue(map.get(String.class).contains(Integer.class));
    }

    @Test
    public void testGetSupportedConversions_NotEmpty() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map);
        assertTrue(map.size() > 0);
        assertTrue(map.get("java.lang.String").contains("java.lang.Integer"));
    }

    // -------------------------------------------------------------------------
    // Custom conversion via addConversion (tested via reflection to create an instance)
    // -------------------------------------------------------------------------
    @Test
    public void testAddCustomConversion_StringToDate() throws Exception {
        // Create an instance of the utility class via reflection
        Converter utils = createUtilityInstance();

        // Define a conversion from String (epoch millis) to java.util.Date
        Convert<Date> stringToDate = new Convert<Date>() {
            @Override
            public Date convert(Object from, com.cedarsoftware.util.convert.Converter internal) {
                long epoch = Long.parseLong((String) from);
                return new Date(epoch);
            }
        };

        // Register the conversion
        utils.addConversion(String.class, Date.class, stringToDate);

        // Verify that the conversion now works
        long nowMillis = System.currentTimeMillis();
        Date result = Converter.convert(Long.toString(nowMillis), Date.class);
        assertNotNull(result);
        assertEquals(nowMillis, result.getTime());
    }

    // -------------------------------------------------------------------------
    // Deprecated epoch‑millis helpers
    // -------------------------------------------------------------------------
    @Test
    public void testLocalDateToMillis_Epoch() {
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        assertEquals(0L, Converter.localDateToMillis(epoch));
    }

    @Test
    public void testLocalDateTimeToMillis_Epoch() {
        LocalDateTime epoch = LocalDateTime.ofEpochSecond(0, 0, ZoneOffset.UTC);
        assertEquals(0L, Converter.localDateTimeToMillis(epoch));
    }

    @Test
    public void testZonedDateTimeToMillis_Epoch() {
        ZonedDateTime epoch = ZonedDateTime.ofInstant(java.time.Instant.EPOCH, ZoneOffset.UTC);
        assertEquals(0L, Converter.zonedDateTimeToMillis(epoch));
    }

    // -------------------------------------------------------------------------
    // Verify that primitive default constants from CommonValues are used
    // -------------------------------------------------------------------------
    @Test
    public void testCommonValuesUsedForZeroPrimitives() {
        assertEquals(CommonValues.LONG_ZERO.longValue(), Converter.convert2long(null));
        assertEquals(CommonValues.FLOAT_ZERO.floatValue(), Converter.convert2float(null), 0.0f);
        assertEquals(CommonValues.DOUBLE_ZERO.doubleValue(), Converter.convert2double(null), 0.0d);
        assertEquals(CommonValues.BYTE_ZERO.byteValue(), Converter.convert2byte(null));
        assertEquals(CommonValues.SHORT_ZERO.shortValue(), Converter.convert2short(null));
        assertEquals(CommonValues.INTEGER_ZERO.intValue(), Converter.convert2int(null));
    }
}
