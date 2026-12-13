package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Year;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class YearConversionsTest {

    // -------------------------------------------------------------------------
    // List of static methods in YearConversions (package‑private, but visible here)
    // -------------------------------------------------------------------------
    // static long          toLong(Object from, Converter converter)
    // static short         toShort(Object from, Converter converter)
    // static int           toInt(Object from, Converter converter)
    // static AtomicInteger toAtomicInteger(Object from, Converter converter)
    // static AtomicLong    toAtomicLong(Object from, Converter converter)
    // static double        toDouble(Object from, Converter converter)
    // static float         toFloat(Object from, Converter converter)
    // static AtomicBoolean toAtomicBoolean(Object from, Converter converter)
    // static BigInteger    toBigInteger(Object from, Converter converter)
    // static BigDecimal    toBigDecimal(Object from, Converter converter)
    // static String        toString(Object from, Converter converter)
    // static Map<?,?>      toMap(Object from, Converter converter)

    // -------------------------------------------------------------------------
    // Helper – a dummy Converter instance (the actual implementation is not used)
    // -------------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // -------------------------------------------------------------------------
    // Basic functionality tests – one representative test per method
    // -------------------------------------------------------------------------

    @Test
    public void testToInt() {
        Year y = Year.of(2023);
        int result = YearConversions.toInt(y, DUMMY_CONVERTER);
        assertEquals(2023, result);
    }

    @Test
    public void testToLong() {
        Year y = Year.of(1999);
        long result = YearConversions.toLong(y, DUMMY_CONVERTER);
        assertEquals(1999L, result);
    }

    @Test
    public void testToShort() {
        Year y = Year.of(123);
        short result = YearConversions.toShort(y, DUMMY_CONVERTER);
        assertEquals((short)123, result);
    }

    @Test
    public void testToDouble() {
        Year y = Year.of(2020);
        double result = YearConversions.toDouble(y, DUMMY_CONVERTER);
        assertEquals(2020.0, result, 0.0);
    }

    @Test
    public void testToFloat() {
        Year y = Year.of(2020);
        float result = YearConversions.toFloat(y, DUMMY_CONVERTER);
        assertEquals(2020.0f, result, 0.0f);
    }

    @Test
    public void testToAtomicInteger() {
        Year y = Year.of(42);
        AtomicInteger ai = YearConversions.toAtomicInteger(y, DUMMY_CONVERTER);
        assertEquals(42, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        Year y = Year.of(42);
        AtomicLong al = YearConversions.toAtomicLong(y, DUMMY_CONVERTER);
        assertEquals(42L, al.get());
    }

    @Test
    public void testToAtomicBoolean_NonZero() {
        Year y = Year.of(1);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, DUMMY_CONVERTER);
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBoolean_Zero() {
        Year y = Year.of(0);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, DUMMY_CONVERTER);
        assertFalse(ab.get());
    }

    @Test
    public void testToBigInteger() {
        Year y = Year.of(123456);
        BigInteger bi = YearConversions.toBigInteger(y, DUMMY_CONVERTER);
        assertEquals(BigInteger.valueOf(123456), bi);
    }

    @Test
    public void testToBigDecimal() {
        Year y = Year.of(123456);
        BigDecimal bd = YearConversions.toBigDecimal(y, DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf(123456), bd);
    }

    @Test
    public void testToString() {
        Year y = Year.of(2022);
        String s = YearConversions.toString(y, DUMMY_CONVERTER);
        assertEquals("2022", s);
    }

    @Test
    public void testToMap() {
        Year y = Year.of(1984);
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) YearConversions.toMap(y, DUMMY_CONVERTER);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.YEAR));
        assertEquals(Integer.valueOf(1984), map.get(MapConversions.YEAR));
    }

    // -------------------------------------------------------------------------
    // Edge‑case and exception tests
    // -------------------------------------------------------------------------

    @Test
    public void testYearNegativeValue() {
        Year y = Year.of(-44); // 44 BCE
        assertEquals(-44, YearConversions.toInt(y, DUMMY_CONVERTER));
        assertEquals("-44", YearConversions.toString(y, DUMMY_CONVERTER));
    }

    @Test
    public void testYearMaximumValue() {
        Year y = Year.of(Year.MAX_VALUE); // 999_999_999
        assertEquals(Year.MAX_VALUE, YearConversions.toInt(y, DUMMY_CONVERTER));
    }

    @Test
    public void testYearMinimumValue() {
        Year y = Year.of(Year.MIN_VALUE); // -999_999_999
        assertEquals(Year.MIN_VALUE, YearConversions.toInt(y, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToInt_NullFrom() {
        YearConversions.toInt(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToInt_WrongType() {
        YearConversions.toInt("2020", DUMMY_CONVERTER); // String is not a Year
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom() {
        YearConversions.toMap(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        YearConversions.toMap(Integer.valueOf(2020), DUMMY_CONVERTER);
    }

    @Test
    public void testAllMethodsAcceptNullConverter() {
        Year y = Year.of(2000);
        // The converter argument is ignored; passing null should not cause NPE.
        assertEquals(2000, YearConversions.toInt(y, null));
        assertEquals(2000L, YearConversions.toLong(y, null));
        assertEquals((short)2000, YearConversions.toShort(y, null));
        assertEquals(2000.0, YearConversions.toDouble(y, null), 0.0);
        assertEquals(2000.0f, YearConversions.toFloat(y, null), 0.0f);
        assertEquals(new AtomicInteger(2000), YearConversions.toAtomicInteger(y, null));
        assertEquals(new AtomicLong(2000L), YearConversions.toAtomicLong(y, null));
        assertEquals(new AtomicBoolean(true), YearConversions.toAtomicBoolean(y, null));
        assertEquals(BigInteger.valueOf(2000), YearConversions.toBigInteger(y, null));
        assertEquals(BigDecimal.valueOf(2000), YearConversions.toBigDecimal(y, null));
        assertEquals("2000", YearConversions.toString(y, null));
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) YearConversions.toMap(y, null);
        assertEquals(Integer.valueOf(2000), map.get(MapConversions.YEAR));
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for numeric conversions that could overflow
    // (they are simple casts, so overflow behaviour follows Java's primitive rules)
    // -------------------------------------------------------------------------

    @Test
    public void testToShort_Overflow() {
        Year y = Year.of(40000); // exceeds short max (32767)
        short s = YearConversions.toShort(y, DUMMY_CONVERTER);
        assertEquals((short)40000, s); // wraps according to two’s‑complement
    }

    @Test
    public void testToLong_Overflow_NotApplicable() {
        // toLong delegates to toInt, so the value is always within int range.
        // This test simply confirms the delegation.
        Year y = Year.of(Integer.MAX_VALUE);
        long l = YearConversions.toLong(y, DUMMY_CONVERTER);
        assertEquals((long)Integer.MAX_VALUE, l);
    }
}
