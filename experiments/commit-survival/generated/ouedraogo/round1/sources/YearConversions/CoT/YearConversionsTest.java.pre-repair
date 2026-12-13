package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Year;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class YearConversionsTest {

    /** Helper to create a dummy Converter – the implementation is irrelevant for these tests. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /*  Extraction of public (package‑private) static method signatures          */
    /* ---------------------------------------------------------------------- */
    // static long    toLong(Object from, Converter converter)
    // static short   toShort(Object from, Converter converter)
    // static int     toInt(Object from, Converter converter)
    // static AtomicInteger toAtomicInteger(Object from, Converter converter)
    // static AtomicLong    toAtomicLong(Object from, Converter converter)
    // static double  toDouble(Object from, Converter converter)
    // static float   toFloat(Object from, Converter converter)
    // static AtomicBoolean toAtomicBoolean(Object from, Converter converter)
    // static BigInteger toBigInteger(Object from, Converter converter)
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static String  toString(Object from, Converter converter)
    // static Map<?,?> toMap(Object from, Converter converter)

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToInt() {
        Year y = Year.of(2023);
        int result = YearConversions.toInt(y, dummyConverter());
        assertEquals(2023, result);
    }

    @Test
    public void testToLong() {
        Year y = Year.of(1999);
        long result = YearConversions.toLong(y, dummyConverter());
        assertEquals(1999L, result);
    }

    @Test
    public void testToShortWithinRange() {
        Year y = Year.of(12345);
        short result = YearConversions.toShort(y, dummyConverter());
        assertEquals((short)12345, result);
    }

    @Test
    public void testToShortOverflow() {
        // 50000 exceeds Short.MAX_VALUE (32767) – casting yields a wrapped value
        Year y = Year.of(50000);
        short result = YearConversions.toShort(y, dummyConverter());
        assertEquals((short)50000, result); // expected overflowed value
    }

    @Test
    public void testToDouble() {
        Year y = Year.of(2020);
        double result = YearConversions.toDouble(y, dummyConverter());
        assertEquals(2020.0, result, 0.0);
    }

    @Test
    public void testToFloat() {
        Year y = Year.of(2020);
        float result = YearConversions.toFloat(y, dummyConverter());
        assertEquals(2020.0f, result, 0.0f);
    }

    @Test
    public void testToAtomicInteger() {
        Year y = Year.of(42);
        AtomicInteger ai = YearConversions.toAtomicInteger(y, dummyConverter());
        assertEquals(42, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        Year y = Year.of(42);
        AtomicLong al = YearConversions.toAtomicLong(y, dummyConverter());
        assertEquals(42L, al.get());
    }

    @Test
    public void testToAtomicBooleanTrue() {
        Year y = Year.of(1);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, dummyConverter());
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBooleanFalse() {
        Year y = Year.of(0);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, dummyConverter());
        assertFalse(ab.get());
    }

    @Test
    public void testToBigInteger() {
        Year y = Year.of(2025);
        BigInteger bi = YearConversions.toBigInteger(y, dummyConverter());
        assertEquals(BigInteger.valueOf(2025), bi);
    }

    @Test
    public void testToBigDecimal() {
        Year y = Year.of(2025);
        BigDecimal bd = YearConversions.toBigDecimal(y, dummyConverter());
        assertEquals(BigDecimal.valueOf(2025), bd);
    }

    @Test
    public void testToString() {
        Year y = Year.of(2000);
        String s = YearConversions.toString(y, dummyConverter());
        assertEquals("2000", s);
    }

    @Test
    public void testToMap() {
        Year y = Year.of(1995);
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) YearConversions.toMap(y, dummyConverter());

        // The constant YEAR is defined in MapConversions; we assert that the key exists and holds the correct value.
        assertThat(map, hasKey(MapConversions.YEAR));
        assertEquals(Integer.valueOf(1995), map.get(MapConversions.YEAR));
    }

    @Test
    public void testExtremeYearValues() {
        Year min = Year.of(Year.MIN_VALUE);
        Year max = Year.of(Year.MAX_VALUE);

        assertEquals(Year.MIN_VALUE, YearConversions.toInt(min, dummyConverter()));
        assertEquals(Year.MAX_VALUE, YearConversions.toInt(max, dummyConverter()));

        // Verify that toLong also works for extremes
        assertEquals((long) Year.MIN_VALUE, YearConversions.toLong(min, dummyConverter()));
        assertEquals((long) Year.MAX_VALUE, YearConversions.toLong(max, dummyConverter()));
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case / exception tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToInt_NullInput() {
        YearConversions.toInt(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        YearConversions.toLong(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToShort_NullInput() {
        YearConversions.toShort(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        YearConversions.toDouble(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToFloat_NullInput() {
        YearConversions.toFloat(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_NullInput() {
        YearConversions.toAtomicInteger(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput() {
        YearConversions.toAtomicLong(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBoolean_NullInput() {
        YearConversions.toAtomicBoolean(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        YearConversions.toBigInteger(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        YearConversions.toBigDecimal(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        YearConversions.toString(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        YearConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToInt_WrongType() {
        YearConversions.toInt(Integer.valueOf(2022), dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_WrongType() {
        YearConversions.toLong("2022", dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToShort_WrongType() {
        YearConversions.toShort(new Object(), dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        YearConversions.toMap(Boolean.TRUE, dummyConverter());
    }
}
