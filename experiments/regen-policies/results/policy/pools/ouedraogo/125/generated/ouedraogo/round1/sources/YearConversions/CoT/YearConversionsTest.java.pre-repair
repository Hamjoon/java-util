package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Year;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import static org.junit.Assert.*;

public class YearConversionsTest {

    /** Helper to create a dummy Converter – the implementation is not used by YearConversions. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * ------------------------------------------------- */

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
    public void testToShort() {
        Year y = Year.of(123);
        short result = YearConversions.toShort(y, dummyConverter());
        assertEquals((short) 123, result);
    }

    @Test
    public void testToDouble() {
        Year y = Year.of(1984);
        double result = YearConversions.toDouble(y, dummyConverter());
        assertEquals(1984.0, result, 0.0);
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
        Year y = Year.of(2025);
        AtomicLong al = YearConversions.toAtomicLong(y, dummyConverter());
        assertEquals(2025L, al.get());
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
        Year y = Year.of(777);
        BigInteger bi = YearConversions.toBigInteger(y, dummyConverter());
        assertEquals(BigInteger.valueOf(777), bi);
    }

    @Test
    public void testToBigDecimal() {
        Year y = Year.of(888);
        BigDecimal bd = YearConversions.toBigDecimal(y, dummyConverter());
        assertEquals(BigDecimal.valueOf(888), bd);
    }

    @Test
    public void testToString() {
        Year y = Year.of(2022);
        String s = YearConversions.toString(y, dummyConverter());
        assertEquals("2022", s);
    }

    @Test
    public void testToMap() {
        Year y = Year.of(2000);
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) YearConversions.toMap(y, dummyConverter());

        assertNotNull(map);
        assertTrue(map.containsKey(YEAR));
        assertEquals(Integer.valueOf(2000), map.get(YEAR));
        // Ensure map preserves insertion order (CompactMap builder was asked for insertionOrder)
        // Since there is only one entry, order check is trivial but we verify size.
        assertEquals(1, map.size());
    }

    /* -------------------------------------------------
     *  EDGE CASES & EXCEPTION TESTS
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToInt_NullFrom() {
        YearConversions.toInt(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullFrom() {
        YearConversions.toLong(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToShort_NullFrom() {
        YearConversions.toShort(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullFrom() {
        YearConversions.toDouble(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToFloat_NullFrom() {
        YearConversions.toFloat(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_NullFrom() {
        YearConversions.toAtomicInteger(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullFrom() {
        YearConversions.toAtomicLong(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBoolean_NullFrom() {
        YearConversions.toAtomicBoolean(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullFrom() {
        YearConversions.toBigInteger(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullFrom() {
        YearConversions.toBigDecimal(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullFrom() {
        YearConversions.toString(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom() {
        YearConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToInt_WrongType() {
        YearConversions.toInt("not a Year", dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_WrongType() {
        YearConversions.toLong(12345, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        YearConversions.toMap(new Object(), dummyConverter());
    }

    /* -------------------------------------------------
     *  BOUNDARY YEAR VALUES
     * ------------------------------------------------- */

    @Test
    public void testMinYear() {
        Year min = Year.of(Year.MIN_VALUE);
        int val = YearConversions.toInt(min, dummyConverter());
        assertEquals(Year.MIN_VALUE, val);
    }

    @Test
    public void testMaxYear() {
        Year max = Year.of(Year.MAX_VALUE);
        int val = YearConversions.toInt(max, dummyConverter());
        assertEquals(Year.MAX_VALUE, val);
    }
}
