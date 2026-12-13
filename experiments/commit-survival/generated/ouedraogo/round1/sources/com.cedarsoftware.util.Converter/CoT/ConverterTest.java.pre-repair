package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ConverterTest {

    /* ----------------------------------------------------------------------
     *  List of public methods (extracted from Converter)
     * ---------------------------------------------------------------------- */
    // static <T> T convert(Object fromInstance, Class<T> toType)
    // static boolean isConversionSupportedFor(Class<?> source, Class<?> target)
    // static Map<Class<?>, Set<Class<?>>> allSupportedConversions()
    // static Map<String, Set<String>> getSupportedConversions()
    // Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversionFunction)
    // static String convert2String(Object fromInstance)
    // static String convertToString(Object fromInstance)
    // static BigDecimal convert2BigDecimal(Object fromInstance)
    // static BigDecimal convertToBigDecimal(Object fromInstance)
    // static BigInteger convert2BigInteger(Object fromInstance)
    // static BigInteger convertToBigInteger(Object fromInstance)
    // static java.sql.Date convertToSqlDate(Object fromInstance)
    // static Timestamp convertToTimestamp(Object fromInstance)
    // static Date convertToDate(Object fromInstance)
    // static LocalDate convertToLocalDate(Object fromInstance)
    // static LocalDateTime convertToLocalDateTime(Object fromInstance)
    // static ZonedDateTime convertToZonedDateTime(Object fromInstance)
    // static Calendar convertToCalendar(Object fromInstance)
    // static char convert2char(Object fromInstance)
    // static Character convertToCharacter(Object fromInstance)
    // static byte convert2byte(Object fromInstance)
    // static Byte convertToByte(Object fromInstance)
    // static short convert2short(Object fromInstance)
    // static Short convertToShort(Object fromInstance)
    // static int convert2int(Object fromInstance)
    // static Integer convertToInteger(Object fromInstance)
    // static long convert2long(Object fromInstance)
    // static Long convertToLong(Object fromInstance)
    // static float convert2float(Object fromInstance)
    // static Float convertToFloat(Object fromInstance)
    // static double convert2double(Object fromInstance)
    // static Double convertToDouble(Object fromInstance)
    // static boolean convert2boolean(Object fromInstance)
    // static Boolean convertToBoolean(Object fromInstance)
    // static AtomicInteger convert2AtomicInteger(Object fromInstance)
    // static AtomicInteger convertToAtomicInteger(Object fromInstance)
    // static AtomicLong convert2AtomicLong(Object fromInstance)
    // static AtomicLong convertToAtomicLong(Object fromInstance)
    // static AtomicBoolean convert2AtomicBoolean(Object fromInstance)
    // static AtomicBoolean convertToAtomicBoolean(Object fromInstance)
    // @Deprecated static long localDateToMillis(LocalDate localDate)
    // @Deprecated static long localDateTimeToMillis(LocalDateTime localDateTime)
    // @Deprecated static long zonedDateTimeToMillis(ZonedDateTime zonedDateTime)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvert2String_NullReturnsEmpty() {
        assertEquals("", Converter.convert2String(null));
    }

    @Test
    public void testConvertToString_NullReturnsNull() {
        assertNull(Converter.convertToString(null));
    }

    @Test
    public void testConvert2String_NonNull() {
        assertEquals("123", Converter.convert2String(123));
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
        assertEquals(new BigDecimal("12.34"), Converter.convert2BigDecimal("12.34"));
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
        assertEquals(new BigInteger("42"), Converter.convertToBigInteger("42"));
    }

    @Test
    public void testConvert2char_NullReturnsZeroChar() {
        assertEquals('\0', Converter.convert2char(null));
    }

    @Test
    public void testConvert2char_ValidString() {
        assertEquals('X', Converter.convert2char("X"));
    }

    @Test
    public void testConvertToCharacter_NullReturnsNull() {
        assertNull(Converter.convertToCharacter(null));
    }

    @Test
    public void testConvertToCharacter_ValidString() {
        assertEquals(Character.valueOf('Y'), Converter.convertToCharacter("Y"));
    }

    @Test
    public void testConvert2byte_NullReturnsZero() {
        assertEquals((byte)0, Converter.convert2byte(null));
    }

    @Test
    public void testConvert2byte_ValidString() {
        assertEquals((byte)127, Converter.convert2byte("127"));
    }

    @Test
    public void testConvertToByte_NullReturnsNull() {
        assertNull(Converter.convertToByte(null));
    }

    @Test
    public void testConvertToByte_ValidString() {
        assertEquals(Byte.valueOf((byte)-128), Converter.convertToByte("-128"));
    }

    @Test
    public void testConvert2short_NullReturnsZero() {
        assertEquals((short)0, Converter.convert2short(null));
    }

    @Test
    public void testConvert2short_ValidString() {
        assertEquals((short)32000, Converter.convert2short("32000"));
    }

    @Test
    public void testConvertToShort_NullReturnsNull() {
        assertNull(Converter.convertToShort(null));
    }

    @Test
    public void testConvertToShort_ValidString() {
        assertEquals(Short.valueOf((short)-12345), Converter.convertToShort("-12345"));
    }

    @Test
    public void testConvert2int_NullReturnsZero() {
        assertEquals(0, Converter.convert2int(null));
    }

    @Test
    public void testConvert2int_ValidString() {
        assertEquals(42, Converter.convert2int("42"));
    }

    @Test
    public void testConvertToInteger_NullReturnsNull() {
        assertNull(Converter.convertToInteger(null));
    }

    @Test
    public void testConvertToInteger_ValidString() {
        assertEquals(Integer.valueOf(-999), Converter.convertToInteger("-999"));
    }

    @Test
    public void testConvert2long_NullReturnsZero() {
        assertEquals(CommonValues.LONG_ZERO.longValue(), Converter.convert2long(null));
    }

    @Test
    public void testConvert2long_ValidString() {
        assertEquals(123456789L, Converter.convert2long("123456789"));
    }

    @Test
    public void testConvertToLong_NullReturnsNull() {
        assertNull(Converter.convertToLong(null));
    }

    @Test
    public void testConvertToLong_ValidString() {
        assertEquals(Long.valueOf(-987654321L), Converter.convertToLong("-987654321"));
    }

    @Test
    public void testConvert2float_NullReturnsZero() {
        assertEquals(CommonValues.FLOAT_ZERO.floatValue(), Converter.convert2float(null), 0.0f);
    }

    @Test
    public void testConvert2float_ValidString() {
        assertEquals(3.14f, Converter.convert2float("3.14"), 0.0001f);
    }

    @Test
    public void testConvertToFloat_NullReturnsNull() {
        assertNull(Converter.convertToFloat(null));
    }

    @Test
    public void testConvertToFloat_ValidString() {
        assertEquals(Float.valueOf(2.718f), Converter.convertToFloat("2.718"));
    }

    @Test
    public void testConvert2double_NullReturnsZero() {
        assertEquals(CommonValues.DOUBLE_ZERO.doubleValue(), Converter.convert2double(null), 0.0);
    }

    @Test
    public void testConvert2double_ValidString() {
        assertEquals(6.283185307, Converter.convert2double("6.283185307"), 1e-9);
    }

    @Test
    public void testConvertToDouble_NullReturnsNull() {
        assertNull(Converter.convertToDouble(null));
    }

    @Test
    public void testConvertToDouble_ValidString() {
        assertEquals(Double.valueOf(1.6180339887), Converter.convertToDouble("1.6180339887"));
    }

    @Test
    public void testConvert2boolean_NullReturnsFalse() {
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testConvert2boolean_ValidStringTrue() {
        assertTrue(Converter.convert2boolean("true"));
    }

    @Test
    public void testConvert2boolean_ValidStringFalse() {
        assertFalse(Converter.convert2boolean("false"));
    }

    @Test
    public void testConvertToBoolean_NullReturnsNull() {
        assertNull(Converter.convertToBoolean(null));
    }

    @Test
    public void testConvertToBoolean_ValidStringTrue() {
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
    }

    @Test
    public void testConvertToBoolean_ValidStringFalse() {
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
    }

    @Test
    public void testConvert2AtomicInteger_NullReturnsZeroAtomic() {
        AtomicInteger ai = Converter.convert2AtomicInteger(null);
        assertNotNull(ai);
        assertEquals(0, ai.get());
    }

    @Test
    public void testConvert2AtomicInteger_ValidString() {
        AtomicInteger ai = Converter.convert2AtomicInteger("57");
        assertEquals(57, ai.get());
    }

    @Test
    public void testConvertToAtomicInteger_NullReturnsNull() {
        assertNull(Converter.convertToAtomicInteger(null));
    }

    @Test
    public void testConvertToAtomicInteger_ValidString() {
        AtomicInteger ai = Converter.convertToAtomicInteger("101");
        assertEquals(101, ai.get());
    }

    @Test
    public void testConvert2AtomicLong_NullReturnsZeroAtomic() {
        AtomicLong al = Converter.convert2AtomicLong(null);
        assertNotNull(al);
        assertEquals(0L, al.get());
    }

    @Test
    public void testConvert2AtomicLong_ValidString() {
        AtomicLong al = Converter.convert2AtomicLong("1234567890123");
        assertEquals(1234567890123L, al.get());
    }

    @Test
    public void testConvertToAtomicLong_NullReturnsNull() {
        assertNull(Converter.convertToAtomicLong(null));
    }

    @Test
    public void testConvertToAtomicLong_ValidString() {
        AtomicLong al = Converter.convertToAtomicLong("9999");
        assertEquals(9999L, al.get());
    }

    @Test
    public void testConvert2AtomicBoolean_NullReturnsFalseAtomic() {
        AtomicBoolean ab = Converter.convert2AtomicBoolean(null);
        assertNotNull(ab);
        assertFalse(ab.get());
    }

    @Test
    public void testConvert2AtomicBoolean_ValidStringTrue() {
        AtomicBoolean ab = Converter.convert2AtomicBoolean("true");
        assertTrue(ab.get());
    }

    @Test
    public void testConvertToAtomicBoolean_NullReturnsNull() {
        assertNull(Converter.convertToAtomicBoolean(null));
    }

    @Test
    public void testConvertToAtomicBoolean_ValidStringFalse() {
        AtomicBoolean ab = Converter.convertToAtomicBoolean("false");
        assertFalse(ab.get());
    }

    @Test
    public void testDeprecatedLocalDateToMillis() {
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        assertEquals(0L, Converter.localDateToMillis(epoch));
    }

    @Test
    public void testDeprecatedLocalDateTimeToMillis() {
        LocalDateTime epoch = LocalDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        assertEquals(0L, Converter.localDateTimeToMillis(epoch));
    }

    @Test
    public void testDeprecatedZonedDateTimeToMillis() {
        ZonedDateTime epoch = ZonedDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC"));
        assertEquals(0L, Converter.zonedDateTimeToMillis(epoch));
    }

    /* ----------------------------------------------------------------------
     *  Edge case & exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvert2int_InvalidStringThrowsException() {
        try {
            Converter.convert2int("not-a-number");
            fail("Expected an exception for non‑numeric string");
        } catch (Exception e) {
            // Accept any RuntimeException thrown by the underlying conversion library
            assertTrue(e instanceof RuntimeException || e instanceof IllegalArgumentException);
        }
    }

    @Test
    public void testConvert2boolean_InvalidStringThrowsException() {
        try {
            Converter.convert2boolean("maybe");
            fail("Expected an exception for invalid boolean string");
        } catch (Exception e) {
            assertTrue(e instanceof RuntimeException || e instanceof IllegalArgumentException);
        }
    }

    @Test
    public void testIsConversionSupportedFor_KnownSupported() {
        // String -> Integer is a core conversion that should be supported
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
    }

    @Test
    public void testIsConversionSupportedFor_KnownUnsupported() {
        // String -> Thread is highly unlikely to be supported
        assertFalse(Converter.isConversionSupportedFor(String.class, Thread.class));
    }

    @Test
    public void testAllSupportedConversions_NotEmpty() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
    }

    @Test
    public void testGetSupportedConversions_NotEmpty() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
    }

    @Test
    public void testAddConversion_AndUseIt() {
        // Add a simple conversion from String to Boolean that treats "yes"/"no"
        Convert<Boolean> yesNoConvert = (from, conv) -> {
            if ("yes".equalsIgnoreCase(String.valueOf(from))) return true;
            if ("no".equalsIgnoreCase(String.valueOf(from))) return false;
            return null;
        };
        Converter.addConversion(String.class, Boolean.class, yesNoConvert);

        // Verify that the new conversion works via the generic convert method
        Boolean resultYes = Converter.convert("yes", Boolean.class);
        Boolean resultNo = Converter.convert("no", Boolean.class);
        assertEquals(Boolean.TRUE, resultYes);
        assertEquals(Boolean.FALSE, resultNo);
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

    @Test
    public void testConvertToSqlDate_FromString() {
        java.sql.Date sqlDate = Converter.convertToSqlDate("2023-01-15");
        assertNotNull(sqlDate);
        // Verify year‑month‑day components
        Calendar cal = Calendar.getInstance();
        cal.setTime(sqlDate);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testConvertToTimestamp_FromString() {
        Timestamp ts = Converter.convertToTimestamp("2023-01-15T12:34:56");
        assertNotNull(ts);
        // Basic sanity check on the string representation
        assertTrue(ts.toString().startsWith("2023-01-15 12:34:56"));
    }

    @Test
    public void testConvertToDate_FromString() {
        Date date = Converter.convertToDate("2023-01-15");
        assertNotNull(date);
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testConvertToLocalDate_FromString() {
        LocalDate ld = Converter.convertToLocalDate("2023-07-04");
        assertEquals(LocalDate.of(2023, 7, 4), ld);
    }

    @Test
    public void testConvertToLocalDateTime_FromString() {
        LocalDateTime ldt = Converter.convertToLocalDateTime("2023-07-04T10:20:30");
        assertEquals(LocalDateTime.of(2023, 7, 4, 10, 20, 30), ldt);
    }

    @Test
    public void testConvertToZonedDateTime_FromString() {
        ZonedDateTime zdt = Converter.convertToZonedDateTime("2023-07-04T10:20:30+02:00[Europe/Paris]");
        assertEquals(ZonedDateTime.parse("2023-07-04T10:20:30+02:00[Europe/Paris]"), zdt);
    }
}
