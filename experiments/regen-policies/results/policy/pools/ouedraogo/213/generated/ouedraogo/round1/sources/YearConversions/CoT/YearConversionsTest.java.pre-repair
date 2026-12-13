package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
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

import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import static org.junit.Assert.*;

public class YearConversionsTest {

    // ----------------------------------------------------------------------
    // Helper – a dummy Converter instance (the conversion methods ignore it)
    // ----------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // ----------------------------------------------------------------------
    // 1. Basic happy‑path tests for each conversion method
    // ----------------------------------------------------------------------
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
        assertEquals((short) 123, result);
    }

    @Test
    public void testToAtomicInteger() {
        Year y = Year.of(2020);
        AtomicInteger ai = YearConversions.toAtomicInteger(y, DUMMY_CONVERTER);
        assertEquals(2020, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        Year y = Year.of(1984);
        AtomicLong al = YearConversions.toAtomicLong(y, DUMMY_CONVERTER);
        assertEquals(1984L, al.get());
    }

    @Test
    public void testToDouble() {
        Year y = Year.of(2005);
        double d = YearConversions.toDouble(y, DUMMY_CONVERTER);
        assertEquals(2005.0, d, 0.0);
    }

    @Test
    public void testToFloat() {
        Year y = Year.of(1977);
        float f = YearConversions.toFloat(y, DUMMY_CONVERTER);
        assertEquals(1977.0f, f, 0.0f);
    }

    @Test
    public void testToAtomicBoolean_NonZero() {
        Year y = Year.of(2021);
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
        Year y = Year.of(654321);
        BigDecimal bd = YearConversions.toBigDecimal(y, DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf(654321), bd);
    }

    @Test
    public void testToString() {
        Year y = Year.of(2022);
        String s = YearConversions.toString(y, DUMMY_CONVERTER);
        assertEquals("2022", s);
    }

    @Test
    public void testToMap() {
        Year y = Year.of(1995);
        Map<?, ?> map = YearConversions.toMap(y, DUMMY_CONVERTER);
        assertTrue(map.containsKey(YEAR));
        assertEquals(Integer.valueOf(1995), map.get(YEAR));
    }

    // ----------------------------------------------------------------------
    // 2. Edge‑case / exception tests
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToInt_NullInput() {
        YearConversions.toInt(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToInt_WrongType() {
        YearConversions.toInt("2020", DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToShort_NullInput() {
        YearConversions.toShort(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToShort_WrongType() {
        YearConversions.toShort(Boolean.TRUE, DUMMY_CONVERTER);
    }

    @Test
    public void testToShort_Overflow() {
        // Year value beyond Short.MAX_VALUE (32767) – casting should truncate as per Java rules
        Year y = Year.of(40000);
        short result = YearConversions.toShort(y, DUMMY_CONVERTER);
        // Expected value: (short)40000 == -25536
        assertEquals((short) 40000, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicBoolean_NullInput() {
        YearConversions.toAtomicBoolean(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicBoolean_WrongType() {
        YearConversions.toAtomicBoolean(123, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        YearConversions.toMap(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        YearConversions.toMap(12345, DUMMY_CONVERTER);
    }

    // ----------------------------------------------------------------------
    // 3. Verify that the Converter argument is truly ignored (no NPE when null)
    // ----------------------------------------------------------------------
    @Test
    public void testMethodsIgnoreConverterArgument() {
        Year y = Year.of(2010);
        // Pass a null converter – all methods should still work because they never dereference it
        assertEquals(2010, YearConversions.toInt(y, null));
        assertEquals(2010L, YearConversions.toLong(y, null));
        assertEquals((short)2010, YearConversions.toShort(y, null));
        assertEquals("2010", YearConversions.toString(y, null));
        // Atomic types
        assertEquals(2010, YearConversions.toAtomicInteger(y, null).get());
        assertEquals(2010L, YearConversions.toAtomicLong(y, null).get());
        assertTrue(YearConversions.toAtomicBoolean(y, null).get());
        // Number types
        assertEquals(BigInteger.valueOf(2010), YearConversions.toBigInteger(y, null));
        assertEquals(BigDecimal.valueOf(2010), YearConversions.toBigDecimal(y, null));
        // Map
        Map<?, ?> map = YearConversions.toMap(y, null);
        assertEquals(Integer.valueOf(2010), map.get(YEAR));
    }
}
