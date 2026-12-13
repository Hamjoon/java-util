package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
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

    // a reusable Converter instance – the conversion methods do not use it,
    // but a non‑null instance satisfies the method signatures.
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    @Test
    public void testToInt_PositiveYear() {
        Year y = Year.of(2023);
        assertEquals(2023, YearConversions.toInt(y, CONVERTER));
    }

    @Test
    public void testToInt_ZeroYear() {
        Year y = Year.of(0);
        assertEquals(0, YearConversions.toInt(y, CONVERTER));
    }

    @Test
    public void testToInt_NegativeYear() {
        Year y = Year.of(-500);
        assertEquals(-500, YearConversions.toInt(y, CONVERTER));
    }

    @Test
    public void testToLong_MatchesInt() {
        Year y = Year.of(1999);
        long expected = 1999L;
        assertEquals(expected, YearConversions.toLong(y, CONVERTER));
    }

    @Test
    public void testToShort_NoOverflow() {
        Year y = Year.of(12345);
        short expected = (short) 12345;
        assertEquals(expected, YearConversions.toShort(y, CONVERTER));
    }

    @Test
    public void testToShort_WithOverflow() {
        // Short.MAX_VALUE = 32767; 40000 overflows to -25536
        Year y = Year.of(40000);
        short expected = (short) 40000; // Java casting behaviour
        assertEquals(expected, YearConversions.toShort(y, CONVERTER));
    }

    @Test
    public void testToAtomicInteger() {
        Year y = Year.of(2021);
        AtomicInteger ai = YearConversions.toAtomicInteger(y, CONVERTER);
        assertEquals(2021, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        Year y = Year.of(2021);
        AtomicLong al = YearConversions.toAtomicLong(y, CONVERTER);
        assertEquals(2021L, al.get());
    }

    @Test
    public void testToDouble() {
        Year y = Year.of(2022);
        double d = YearConversions.toDouble(y, CONVERTER);
        assertEquals(2022.0, d, 0.0);
    }

    @Test
    public void testToFloat() {
        Year y = Year.of(2022);
        float f = YearConversions.toFloat(y, CONVERTER);
        assertEquals(2022.0f, f, 0.0f);
    }

    @Test
    public void testToAtomicBoolean_TrueWhenNonZero() {
        Year y = Year.of(1);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, CONVERTER);
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBoolean_FalseWhenZero() {
        Year y = Year.of(0);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, CONVERTER);
        assertFalse(ab.get());
    }

    @Test
    public void testToBigInteger() {
        Year y = Year.of(1995);
        BigInteger bi = YearConversions.toBigInteger(y, CONVERTER);
        assertEquals(BigInteger.valueOf(1995), bi);
    }

    @Test
    public void testToBigDecimal() {
        Year y = Year.of(1995);
        BigDecimal bd = YearConversions.toBigDecimal(y, CONVERTER);
        assertEquals(BigDecimal.valueOf(1995), bd);
    }

    @Test
    public void testToString() {
        Year y = Year.of(2024);
        assertEquals("2024", YearConversions.toString(y, CONVERTER));
    }

    @Test
    public void testToMap_ContainsYearKeyAndValue() {
        Year y = Year.of(2025);
        Map<?, ?> map = YearConversions.toMap(y, CONVERTER);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.YEAR));
        assertEquals(Integer.valueOf(2025), map.get(MapConversions.YEAR));
    }

    @Test(expected = NullPointerException.class)
    public void testToInt_NullInputThrowsNPE() {
        YearConversions.toInt(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInputThrowsNPE() {
        YearConversions.toString(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInputThrowsNPE() {
        YearConversions.toMap(null, CONVERTER);
    }
}
