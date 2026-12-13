package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter as InternalConverter;   // the real implementation
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ConverterTest {

    /* ----------------------------------------------------------------------
     * Helper – reset the static singleton to a fresh instance before each test.
     * This guarantees that custom conversions added in one test do not leak
     * into another test.
     * ---------------------------------------------------------------------- */
    private void resetSingleton() {
        // The static field is package‑private, we can replace it via reflection.
        try {
            java.lang.reflect.Field f = Converter.class.getDeclaredField("instance");
            f.setAccessible(true);
            f.set(null, new com.cedarsoftware.util.convert.Converter(new DefaultConverterOptions()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Null handling and default values (convert2* methods)
     * ---------------------------------------------------------------------- */
    @Test
    public void testConvert2String_NullReturnsEmptyString() {
        resetSingleton();
        assertEquals("", Converter.convert2String(null));
    }

    @Test
    public void testConvert2String_NonNull() {
        resetSingleton();
        assertEquals("123", Converter.convert2String(123));
    }

    @Test
    public void testConvertToString_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToString(null));
    }

    @Test
    public void testConvert2BigDecimal_NullReturnsZero() {
        resetSingleton();
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
    }

    @Test
    public void testConvert2BigDecimal_FromString() {
        resetSingleton();
        BigDecimal expected = new BigDecimal("12.34");
        assertEquals(expected, Converter.convert2BigDecimal("12.34"));
    }

    @Test
    public void testConvertToBigDecimal_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToBigDecimal(null));
    }

    @Test
    public void testConvertToBigDecimal_EmptyStringReturnsZero() {
        resetSingleton();
        assertEquals(BigDecimal.ZERO, Converter.convertToBigDecimal(""));
    }

    @Test
    public void testConvert2BigInteger_NullReturnsZero() {
        resetSingleton();
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
    }

    @Test
    public void testConvert2BigInteger_FromString() {
        resetSingleton();
        BigInteger expected = new BigInteger("987654321");
        assertEquals(expected, Converter.convert2BigInteger("987654321"));
    }

    @Test
    public void testConvertToBigInteger_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToBigInteger(null));
    }

    @Test
    public void testConvertToBigInteger_EmptyStringReturnsZero() {
        resetSingleton();
        assertEquals(BigInteger.ZERO, Converter.convertToBigInteger(""));
    }

    @Test
    public void testConvert2Char_NullReturnsZeroChar() {
        resetSingleton();
        assertEquals((char) 0, Converter.convert2char(null));
    }

    @Test
    public void testConvert2Char_FromString() {
        resetSingleton();
        assertEquals('Z', Converter.convert2char("Z"));
    }

    @Test
    public void testConvertToCharacter_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToCharacter(null));
    }

    @Test
    public void testConvertToCharacter_FromString() {
        resetSingleton();
        assertEquals(Character.valueOf('x'), Converter.convertToCharacter("x"));
    }

    @Test
    public void testConvert2Int_NullReturnsZero() {
        resetSingleton();
        assertEquals(0, Converter.convert2int(null));
    }

    @Test
    public void testConvert2Int_FromString() {
        resetSingleton();
        assertEquals(42, Converter.convert2int("42"));
    }

    @Test
    public void testConvertToInteger_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToInteger(null));
    }

    @Test
    public void testConvertToInteger_FromString() {
        resetSingleton();
        assertEquals(Integer.valueOf(7), Converter.convertToInteger("7"));
    }

    @Test
    public void testConvert2Long_NullReturnsCommonValuesLongZero() {
        resetSingleton();
        assertEquals(CommonValues.LONG_ZERO, Converter.convert2long(null));
    }

    @Test
    public void testConvert2Long_FromString() {
        resetSingleton();
        assertEquals(123456789L, Converter.convert2long("123456789"));
    }

    @Test
    public void testConvertToLong_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToLong(null));
    }

    @Test
    public void testConvertToLong_FromString() {
        resetSingleton();
        assertEquals(Long.valueOf(555L), Converter.convertToLong("555"));
    }

    @Test
    public void testConvert2Float_NullReturnsCommonValuesFloatZero() {
        resetSingleton();
        assertEquals(CommonValues.FLOAT_ZERO, Converter.convert2float(null));
    }

    @Test
    public void testConvert2Float_FromString() {
        resetSingleton();
        assertEquals(3.14f, Converter.convert2float("3.14"), 0.00001f);
    }

    @Test
    public void testConvertToFloat_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToFloat(null));
    }

    @Test
    public void testConvertToFloat_FromString() {
        resetSingleton();
        assertEquals(Float.valueOf(2.71f), Converter.convertToFloat("2.71"));
    }

    @Test
    public void testConvert2Double_NullReturnsCommonValuesDoubleZero() {
        resetSingleton();
        assertEquals(CommonValues.DOUBLE_ZERO, Converter.convert2double(null));
    }

    @Test
    public void testConvert2Double_FromString() {
        resetSingleton();
        assertEquals(6.283185307179586, Converter.convert2double("6.283185307179586"), 1e-12);
    }

    @Test
    public void testConvertToDouble_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToDouble(null));
    }

    @Test
    public void testConvertToDouble_FromString() {
        resetSingleton();
        assertEquals(Double.valueOf(9.81), Converter.convertToDouble("9.81"));
    }

    @Test
    public void testConvert2Boolean_NullReturnsFalse() {
        resetSingleton();
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testConvert2Boolean_FromString() {
        resetSingleton();
        assertTrue(Converter.convert2boolean("true"));
        assertFalse(Converter.convert2boolean("false"));
    }

    @Test
    public void testConvertToBoolean_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToBoolean(null));
    }

    @Test
    public void testConvertToBoolean_FromString() {
        resetSingleton();
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
    }

    @Test
    public void testConvert2AtomicInteger_NullReturnsZeroAtomic() {
        resetSingleton();
        AtomicInteger ai = Converter.convert2AtomicInteger(null);
        assertNotNull(ai);
        assertEquals(0, ai.get());
    }

    @Test
    public void testConvert2AtomicInteger_FromInteger() {
        resetSingleton();
        AtomicInteger ai = Converter.convert2AtomicInteger(77);
        assertEquals(77, ai.get());
    }

    @Test
    public void testConvertToAtomicInteger_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToAtomicInteger(null));
    }

    @Test
    public void testConvertToAtomicInteger_FromString() {
        resetSingleton();
        AtomicInteger ai = Converter.convertToAtomicInteger("123");
        assertEquals(123, ai.get());
    }

    @Test
    public void testConvert2AtomicLong_NullReturnsZeroAtomic() {
        resetSingleton();
        AtomicLong al = Converter.convert2AtomicLong(null);
        assertNotNull(al);
        assertEquals(0L, al.get());
    }

    @Test
    public void testConvert2AtomicLong_FromLong() {
        resetSingleton();
        AtomicLong al = Converter.convert2AtomicLong(999L);
        assertEquals(999L, al.get());
    }

    @Test
    public void testConvertToAtomicLong_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToAtomicLong(null));
    }

    @Test
    public void testConvertToAtomicLong_FromString() {
        resetSingleton();
        AtomicLong al = Converter.convertToAtomicLong("321");
        assertEquals(321L, al.get());
    }

    @Test
    public void testConvert2AtomicBoolean_NullReturnsFalseAtomic() {
        resetSingleton();
        AtomicBoolean ab = Converter.convert2AtomicBoolean(null);
        assertNotNull(ab);
        assertFalse(ab.get());
    }

    @Test
    public void testConvert2AtomicBoolean_FromBoolean() {
        resetSingleton();
        AtomicBoolean ab = Converter.convert2AtomicBoolean(true);
        assertTrue(ab.get());
    }

    @Test
    public void testConvertToAtomicBoolean_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToAtomicBoolean(null));
    }

    @Test
    public void testConvertToAtomicBoolean_FromString() {
        resetSingleton();
        AtomicBoolean ab = Converter.convertToAtomicBoolean("true");
        assertTrue(ab.get());
    }

    /* ----------------------------------------------------------------------
     * 2. Date / Time conversions
     * ---------------------------------------------------------------------- */
    @Test
    public void testConvertToDate_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToDate(null));
    }

    @Test
    public void testConvertToDate_FromLong() {
        resetSingleton();
        long now = System.currentTimeMillis();
        Date d = Converter.convertToDate(now);
        assertEquals(now, d.getTime());
    }

    @Test
    public void testConvertToTimestamp_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToTimestamp(null));
    }

    @Test
    public void testConvertToTimestamp_FromDate() {
        resetSingleton();
        Date now = new Date();
        Timestamp ts = Converter.convertToTimestamp(now);
        assertEquals(now.getTime(), ts.getTime());
    }

    @Test
    public void testConvertToLocalDate_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToLocalDate(null));
    }

    @Test
    public void testConvertToLocalDate_FromString() {
        resetSingleton();
        LocalDate expected = LocalDate.of(2020, Month.JANUARY, 15);
        LocalDate actual = Converter.convertToLocalDate("2020-01-15");
        assertEquals(expected, actual);
    }

    @Test
    public void testConvertToLocalDateTime_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToLocalDateTime(null));
    }

    @Test
    public void testConvertToLocalDateTime_FromString() {
        resetSingleton();
        LocalDateTime expected = LocalDateTime.of(2020, 5, 20, 13, 45, 30);
        LocalDateTime actual = Converter.convertToLocalDateTime("2020-05-20T13:45:30");
        assertEquals(expected, actual);
    }

    @Test
    public void testConvertToZonedDateTime_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToZonedDateTime(null));
    }

    @Test
    public void testConvertToZonedDateTime_FromString() {
        resetSingleton();
        ZonedDateTime expected = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        ZonedDateTime actual = Converter.convertToZonedDateTime("2021-12-31T23:59:59Z");
        assertEquals(expected, actual);
    }

    @Test
    public void testConvertToCalendar_NullReturnsNull() {
        resetSingleton();
        assertNull(Converter.convertToCalendar(null));
    }

    @Test
    public void testConvertToCalendar_FromDate() {
        resetSingleton();
        Date now = new Date();
        Calendar cal = Converter.convertToCalendar(now);
        assertEquals(now.getTime(), cal.getTimeInMillis());
    }

    /* ----------------------------------------------------------------------
     * 3. isConversionSupportedFor, allSupportedConversions, getSupportedConversions
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsConversionSupportedFor_KnownSupported() {
        resetSingleton();
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
    }

    @Test
    public void testIsConversionSupportedFor_KnownUnsupported() {
        resetSingleton();
        assertFalse(Converter.isConversionSupportedFor(String.class, Thread.class));
    }

    @Test
    public void testAllSupportedConversions_NotEmpty() {
        resetSingleton();
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        // At least one known source should be present
        assertTrue(map.containsKey(String.class));
    }

    @Test
    public void testGetSupportedConversions_NotEmpty() {
        resetSingleton();
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("java.lang.String"));
    }

    /* ----------------------------------------------------------------------
     * 4. Custom conversion addition (addConversion)
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddCustomConversion_AndUseIt() {
        resetSingleton();

        // custom conversion: the string "yes" (case‑insensitive) becomes Boolean.TRUE,
        // everything else becomes Boolean.FALSE
        Convert<Boolean> yesNoConverter = new Convert<Boolean>() {
            @Override
            public Boolean convert(Object from, com.cedarsoftware.util.convert.Converter converter) {
                return (from instanceof String) && ((String) from).equalsIgnoreCase("yes");
            }
        };

        // Register the conversion
        Convert<?> prior = new Converter().addConversion(String.class, Boolean.class, yesNoConverter);
        assertNull(prior); // no prior conversion for this exact pair

        // Verify the new behaviour
        assertEquals(Boolean.TRUE, Converter.convert("yes", Boolean.class));
        assertEquals(Boolean.FALSE, Converter.convert("no", Boolean.class));
        assertEquals(Boolean.FALSE, Converter.convert("YESSS", Boolean.class));
    }

    @Test(expected = RuntimeException.class)
    public void testUnsupportedConversion_ThrowsException() {
        resetSingleton();
        // Attempt to convert a Thread instance to Integer – no such conversion exists.
        Converter.convert(new Thread(), Integer.class);
    }

    /* ----------------------------------------------------------------------
     * 5. Deprecated epoch‑millis helpers
     * ---------------------------------------------------------------------- */
    @Test
    public void testLocalDateToMillis_Deprecated() {
        resetSingleton();
        LocalDate ld = LocalDate.of(1970, 1, 1);
        long millis = Converter.localDateToMillis(ld);
        assertEquals(0L, millis);
    }

    @Test
    public void testLocalDateTimeToMillis_Deprecated() {
        resetSingleton();
        LocalDateTime ldt = LocalDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneOffset.UTC);
        long millis = Converter.localDateTimeToMillis(ldt);
        assertEquals(1_600_000_000_000L, millis);
    }

    @Test
    public void testZonedDateTimeToMillis_Deprecated() {
        resetSingleton();
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(2_000_000_000_000L), ZoneId.of("America/New_York"));
        long millis = Converter.zonedDateTimeToMillis(zdt);
        assertEquals(2_000_000_000_000L, millis);
    }
}
