package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Year;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper – a Converter instance required by the static conversion methods.
     * The conversion methods ignore the Converter parameter, therefore a minimal
     * instance created with default options is sufficient.
     * ---------------------------------------------------------------------- */
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* ----------------------------------------------------------------------
     * 1. toInt
     * ---------------------------------------------------------------------- */
    @Test
    public void testToInt_NormalYear() {
        Year y = Year.of(2023);
        assertEquals(2023, YearConversions.toInt(y, DUMMY_CONVERTER));
    }

    @Test
    public void testToInt_NegativeYear() {
        Year y = Year.of(-44);               // 44 BCE
        assertEquals(-44, YearConversions.toInt(y, DUMMY_CONVERTER));
    }

    @Test
    public void testToInt_MinimumYear() {
        Year y = Year.of(Year.MIN_VALUE);    // -999_999_999
        assertEquals(Year.MIN_VALUE, YearConversions.toInt(y, DUMMY_CONVERTER));
    }

    @Test
    public void testToInt_MaximumYear() {
        Year y = Year.of(Year.MAX_VALUE);    // 999_999_999
        assertEquals(Year.MAX_VALUE, YearConversions.toInt(y, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToInt_NullInput() {
        YearConversions.toInt(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToInt_WrongType() {
        YearConversions.toInt("2023", DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 2. toLong (delegates to toInt)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLong_DelegatesToInt() {
        Year y = Year.of(1999);
        assertEquals(1999L, YearConversions.toLong(y, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        YearConversions.toLong(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 3. toShort (casts result of toInt)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToShort_WithinRange() {
        Year y = Year.of(12345);
        assertEquals((short)12345, YearConversions.toShort(y, DUMMY_CONVERTER));
    }

    @Test
    public void testToShort_Overflow() {
        Year y = Year.of(70_000); // exceeds Short.MAX_VALUE (32767)
        short expected = (short)70_000; // overflow behaviour defined by Java casting
        assertEquals(expected, YearConversions.toShort(y, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToShort_NullInput() {
        YearConversions.toShort(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 4. toAtomicInteger
     * ---------------------------------------------------------------------- */
    @Test
    public void testToAtomicInteger() {
        Year y = Year.of(2020);
        AtomicInteger ai = YearConversions.toAtomicInteger(y, DUMMY_CONVERTER);
        assertEquals(2020, ai.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_NullInput() {
        YearConversions.toAtomicInteger(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 5. toAtomicLong
     * ---------------------------------------------------------------------- */
    @Test
    public void testToAtomicLong() {
        Year y = Year.of(-500);
        AtomicLong al = YearConversions.toAtomicLong(y, DUMMY_CONVERTER);
        assertEquals(-500L, al.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput() {
        YearConversions.toAtomicLong(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 6. toDouble (delegates to toInt)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDouble() {
        Year y = Year.of(1984);
        assertEquals(1984.0, YearConversions.toDouble(y, DUMMY_CONVERTER), 0.0);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        YearConversions.toDouble(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 7. toFloat (delegates to toInt)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToFloat() {
        Year y = Year.of(1975);
        assertEquals(1975.0f, YearConversions.toFloat(y, DUMMY_CONVERTER), 0.0f);
    }

    @Test(expected = NullPointerException.class)
    public void testToFloat_NullInput() {
        YearConversions.toFloat(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 8. toAtomicBoolean (true if int != 0)
     * ---------------------------------------------------------------------- */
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

    @Test(expected = NullPointerException.class)
    public void testToAtomicBoolean_NullInput() {
        YearConversions.toAtomicBoolean(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 9. toBigInteger
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigInteger() {
        Year y = Year.of(123456);
        BigInteger bi = YearConversions.toBigInteger(y, DUMMY_CONVERTER);
        assertEquals(BigInteger.valueOf(123456), bi);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        YearConversions.toBigInteger(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 10. toBigDecimal
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigDecimal() {
        Year y = Year.of(-9876);
        BigDecimal bd = YearConversions.toBigDecimal(y, DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf(-9876), bd);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        YearConversions.toBigDecimal(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 11. toString
     * ---------------------------------------------------------------------- */
    @Test
    public void testToString_NormalYear() {
        Year y = Year.of(2022);
        assertEquals("2022", YearConversions.toString(y, DUMMY_CONVERTER));
    }

    @Test
    public void testToString_NegativeYear() {
        Year y = Year.of(-44);
        assertEquals("-44", YearConversions.toString(y, DUMMY_CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        YearConversions.toString(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 12. toMap
     * ---------------------------------------------------------------------- */
    @Test
    public void testToMap_ContainsYearKeyAndValue() {
        Year y = Year.of(2025);
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) YearConversions.toMap(y, DUMMY_CONVERTER);
        assertTrue("Map must contain the YEAR key", map.containsKey(MapConversions.YEAR));
        assertEquals(Integer.valueOf(2025), map.get(MapConversions.YEAR));
    }

    @Test
    public void testToMap_ImmutableBehaviour() {
        Year y = Year.of(2000);
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) YearConversions.toMap(y, DUMMY_CONVERTER);
        // The returned map is a CompactLinkedMap which is mutable; we only verify that
        // modifications do not affect the original Year object.
        map.put("extra", 999);
        assertEquals(2000, ((Year) y).getValue()); // original Year unchanged
        assertEquals(Integer.valueOf(999), map.get("extra"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        YearConversions.toMap(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * Additional edge‑case: conversion of the extreme Year values into all
     * numeric types to ensure no overflow/underflow surprises.
     * ---------------------------------------------------------------------- */
    @Test
    public void testExtremeYears_AllNumericConversions() {
        Year min = Year.of(Year.MIN_VALUE);
        Year max = Year.of(Year.MAX_VALUE);

        // min
        assertEquals(Year.MIN_VALUE, YearConversions.toInt(min, DUMMY_CONVERTER));
        assertEquals((long) Year.MIN_VALUE, YearConversions.toLong(min, DUMMY_CONVERTER));
        assertEquals((short) Year.MIN_VALUE, YearConversions.toShort(min, DUMMY_CONVERTER));
        assertEquals(BigInteger.valueOf(Year.MIN_VALUE), YearConversions.toBigInteger(min, DUMMY_CONVERTER));
        assertEquals(BigDecimal.valueOf(Year.MIN_VALUE), YearConversions.toBigDecimal(min, DUMMY_CONVERTER));

        // max
        assertEquals(Year.MAX_VALUE, YearConversions.toInt(max, DUMMY_CONVERTER));
        assertEquals((long) Year.MAX_VALUE, YearConversions.toLong(max, DUMMY_CONVERTER));
        assertEquals((short) Year.MAX_VALUE, YearConversions.toShort(max, DUMMY_CONVERTER));
        assertEquals(BigInteger.valueOf(Year.MAX_VALUE), YearConversions.toBigInteger(max, DUMMY_CONVERTER));
        assertEquals(BigDecimal.valueOf(Year.MAX_VALUE), YearConversions.toBigDecimal(max, DUMMY_CONVERTER));
    }
}
