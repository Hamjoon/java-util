package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConverterTest {

    /* ---------------------------------------------------------------------- */
    /* Helper class for custom conversion tests                               */
    /* ---------------------------------------------------------------------- */
    public static class MyPojo {
        private final String value;

        public MyPojo(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyPojo)) return false;
            MyPojo myPojo = (MyPojo) o;
            return value.equals(myPojo.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Null handling for primitive‑wrapper conversion methods                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNullToPrimitiveWrappers() {
        // primitive defaults
        assertEquals(0, Converter.convert2int(null));
        assertEquals(0L, Converter.convert2long(null));
        assertEquals(0.0d, Converter.convert2double(null), 0.0);
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);
        assertEquals((short)0, Converter.convert2short(null));
        assertEquals((byte)0, Converter.convert2byte(null));
        assertEquals((char)0, Converter.convert2char(null));
        assertFalse(Converter.convert2boolean(null));

        // wrapper defaults (should be null)
        assertNull(Converter.convertToInteger(null));
        assertNull(Converter.convertToLong(null));
        assertNull(Converter.convertToDouble(null));
        assertNull(Converter.convertToFloat(null));
        assertNull(Converter.convertToShort(null));
        assertNull(Converter.convertToByte(null));
        assertNull(Converter.convertToCharacter(null));
        assertNull(Converter.convertToBoolean(null));

        // atomic defaults – special handling (new instance with zero/false)
        assertEquals(new java.util.concurrent.atomic.AtomicInteger(0), Converter.convert2AtomicInteger(null));
        assertEquals(new java.util.concurrent.atomic.AtomicLong(0L), Converter.convert2AtomicLong(null));
        assertEquals(new java.util.concurrent.atomic.AtomicBoolean(false), Converter.convert2AtomicBoolean(null));

        // atomic wrappers – null expected
        assertNull(Converter.convertToAtomicInteger(null));
        assertNull(Converter.convertToAtomicLong(null));
        assertNull(Converter.convertToAtomicBoolean(null));
    }

    /* ---------------------------------------------------------------------- */
    /* String conversion utilities                                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testStringConversions() {
        assertEquals("", Converter.convert2String(null));
        assertNull(Converter.convertToString(null));

        // non‑null conversion delegated to underlying converter – we test a simple case
        String src = "12345";
        Integer i = Converter.convert(src, Integer.class);
        assertEquals(Integer.valueOf(12345), i);
        // convert2String should return the same string representation
        assertEquals("12345", Converter.convert2String(src));
        // convertToString should also return the same string (null handling already tested)
        assertEquals("12345", Converter.convertToString(src));
    }

    /* ---------------------------------------------------------------------- */
    /* BigDecimal / BigInteger conversion helpers                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testBigDecimalAndBigIntegerConversions() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
        assertNull(Converter.convertToBigDecimal(null));

        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
        assertNull(Converter.convertToBigInteger(null));

        // Normal conversion
        String number = "9876.54321";
        BigDecimal bd = Converter.convert(number, BigDecimal.class);
        assertEquals(new BigDecimal(number), bd);
        assertEquals(bd, Converter.convertToBigDecimal(number));

        String intStr = "123456";
        BigInteger bi = Converter.convert(intStr, BigInteger.class);
        assertEquals(new BigInteger(intStr), bi);
        assertEquals(bi, Converter.convertToBigInteger(intStr));
    }

    /* ---------------------------------------------------------------------- */
    /* Date / Time conversion helpers                                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDateAndTimeConversions() {
        // java.sql.Date
        java.util.Date now = new java.util.Date();
        java.sql.Date sqlDate = Converter.convertToSqlDate(now);
        assertNotNull(sqlDate);
        assertEquals(now.getTime(), sqlDate.getTime());

        // Timestamp
        Timestamp ts = Converter.convertToTimestamp(now);
        assertNotNull(ts);
        assertEquals(now.getTime(), ts.getTime());

        // java.util.Date (direct)
        Date utilDate = Converter.convertToDate(now);
        assertNotNull(utilDate);
        assertEquals(now, utilDate);

        // LocalDate
        LocalDate ld = LocalDate.of(2023, 5, 17);
        LocalDate resultLd = Converter.convertToLocalDate(ld);
        assertEquals(ld, resultLd);

        // LocalDateTime
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 12, 34, 56);
        LocalDateTime resultLdt = Converter.convertToLocalDateTime(ldt);
        assertEquals(ldt, resultLdt);

        // ZonedDateTime
        ZonedDateTime zdt = ZonedDateTime.now();
        ZonedDateTime resultZdt = Converter.convertToZonedDateTime(zdt);
        assertEquals(zdt, resultZdt);
    }

    /* ---------------------------------------------------------------------- */
    /* Calendar conversion                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testCalendarConversion() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(1_600_000_000_000L);
        Calendar result = Converter.convertToCalendar(cal);
        assertNotNull(result);
        assertEquals(cal.getTimeInMillis(), result.getTimeInMillis());
    }

    /* ---------------------------------------------------------------------- */
    /* Primitive “convert2X” methods – null handling (already partly tested) */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConvert2PrimitiveDefaults() {
        assertEquals(0, Converter.convert2int(null));
        assertEquals(CommonValues.LONG_ZERO, Converter.convert2long(null));
        assertEquals(CommonValues.FLOAT_ZERO, Converter.convert2float(null));
        assertEquals(CommonValues.DOUBLE_ZERO, Converter.convert2double(null));
        assertEquals((short)0, Converter.convert2short(null));
        assertEquals((byte)0, Converter.convert2byte(null));
        assertEquals((char)0, Converter.convert2char(null));
        assertFalse(Converter.convert2boolean(null));
    }

    /* ---------------------------------------------------------------------- */
    /* Conversion support queries                                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConversionSupportQueries() {
        // Known supported conversion: String -> Integer
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // Known unsupported conversion: String[] -> Integer (array conversion not simple)
        assertFalse(Converter.isSimpleTypeConversionSupported(String[].class, Integer.class));

        // Ensure map returned is non‑empty
        Map<Class<?>, Set<Class<?>>> all = Converter.allSupportedConversions();
        assertNotNull(all);
        assertFalse(all.isEmpty());

        Map<String, Set<String>> named = Converter.getSupportedConversions();
        assertNotNull(named);
        assertFalse(named.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* Custom conversion registration                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddCustomConversion() {
        // Register a conversion from String to MyPojo
        Convert<MyPojo> conversion = (from, conv) -> new MyPojo(String.valueOf(from));
        Convert<?> previous = Converter.addConversion(String.class, MyPojo.class, conversion);
        assertNull(previous); // should be first registration

        // Use the newly registered conversion
        MyPojo result = Converter.convert("custom-value", MyPojo.class);
        assertNotNull(result);
        assertEquals(new MyPojo("custom-value"), result);
    }

    /* ---------------------------------------------------------------------- */
    /* Deprecated epoch‑millis helpers                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDeprecatedEpochMillisMethods() {
        LocalDate ld = LocalDate.of(1970, 1, 2); // one day after epoch
        long expected = Converter.convert(ld, long.class);
        assertEquals(expected, Converter.localDateToMillis(ld));

        LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 0, 0, 1); // one second after epoch
        long expectedLdt = Converter.convert(ldt, long.class);
        assertEquals(expectedLdt, Converter.localDateTimeToMillis(ldt));

        ZonedDateTime zdt = ZonedDateTime.parse("1970-01-01T00:00:00Z[UTC]");
        long expectedZdt = Converter.convert(zdt, long.class);
        assertEquals(expectedZdt, Converter.zonedDateTimeToMillis(zdt));
    }
}
