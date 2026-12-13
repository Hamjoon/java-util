package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.junit.Before;
import java.time.Year;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class YearConversionsTest {

    private Converter mockConverter;

    @Before
    public void setUp() {
        // The conversion methods do not use the Converter instance, but a non‑null mock satisfies the signature.
        mockConverter = mock(Converter.class);
    }

    // ------------------------------------------------------------------------
    //  List of public (package‑private static) methods in YearConversions
    // ------------------------------------------------------------------------
    // long   toLong(Object from, Converter converter)
    // short  toShort(Object from, Converter converter)
    // int    toInt(Object from, Converter converter)
    // AtomicInteger toAtomicInteger(Object from, Converter converter)
    // AtomicLong    toAtomicLong(Object from, Converter converter)
    // double  toDouble(Object from, Converter converter)
    // float   toFloat(Object from, Converter converter)
    // AtomicBoolean toAtomicBoolean(Object from, Converter converter)
    // BigInteger    toBigInteger(Object from, Converter converter)
    // BigDecimal    toBigDecimal(Object from, Converter converter)
    // String        toString(Object from, Converter converter)
    // Map<?, ?>    toMap(Object from, Converter converter)

    // ------------------------------------------------------------------------
    //  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testToInt() {
        Year y = Year.of(2023);
        int result = YearConversions.toInt(y, mockConverter);
        assertEquals(2023, result);
    }

    @Test
    public void testToLong() {
        Year y = Year.of(1999);
        long result = YearConversions.toLong(y, mockConverter);
        assertEquals(1999L, result);
    }

    @Test
    public void testToShort() {
        Year y = Year.of(123);
        short result = YearConversions.toShort(y, mockConverter);
        assertEquals((short)123, result);
    }

    @Test
    public void testToAtomicInteger() {
        Year y = Year.of(2020);
        AtomicInteger ai = YearConversions.toAtomicInteger(y, mockConverter);
        assertEquals(2020, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        Year y = Year.of(2020);
        AtomicLong al = YearConversions.toAtomicLong(y, mockConverter);
        assertEquals(2020L, al.get());
    }

    @Test
    public void testToDouble() {
        Year y = Year.of(2021);
        double d = YearConversions.toDouble(y, mockConverter);
        assertEquals(2021.0, d, 0.0);
    }

    @Test
    public void testToFloat() {
        Year y = Year.of(2021);
        float f = YearConversions.toFloat(y, mockConverter);
        assertEquals(2021.0f, f, 0.0f);
    }

    @Test
    public void testToAtomicBoolean_NonZero() {
        Year y = Year.of(1);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, mockConverter);
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBoolean_Zero() {
        Year y = Year.of(0);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, mockConverter);
        assertFalse(ab.get());
    }

    @Test
    public void testToBigInteger() {
        Year y = Year.of(2022);
        BigInteger bi = YearConversions.toBigInteger(y, mockConverter);
        assertEquals(BigInteger.valueOf(2022), bi);
    }

    @Test
    public void testToBigDecimal() {
        Year y = Year.of(2022);
        BigDecimal bd = YearConversions.toBigDecimal(y, mockConverter);
        assertEquals(BigDecimal.valueOf(2022), bd);
    }

    @Test
    public void testToString() {
        Year y = Year.of(2024);
        String s = YearConversions.toString(y, mockConverter);
        assertEquals("2024", s);
    }

    @Test
    public void testToMap() {
        Year y = Year.of(2025);
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) YearConversions.toMap(y, mockConverter);
        assertThat(map, hasKey(MapConversions.YEAR));
        assertEquals(Integer.valueOf(2025), map.get(MapConversions.YEAR));
    }

    // ------------------------------------------------------------------------
    //  Edge‑case and exception tests
    // ------------------------------------------------------------------------

    @Test
    public void testNegativeYear() {
        Year y = Year.of(-500);
        assertEquals(-500, YearConversions.toInt(y, mockConverter));
        assertEquals("-500", YearConversions.toString(y, mockConverter));
    }

    @Test
    public void testMinimumYear() {
        Year y = Year.of(Year.MIN_VALUE);
        assertEquals(Year.MIN_VALUE, YearConversions.toInt(y, mockConverter));
        assertEquals(BigInteger.valueOf(Year.MIN_VALUE), YearConversions.toBigInteger(y, mockConverter));
    }

    @Test
    public void testMaximumYear() {
        Year y = Year.of(Year.MAX_VALUE);
        assertEquals(Year.MAX_VALUE, YearConversions.toInt(y, mockConverter));
        assertEquals(BigDecimal.valueOf(Year.MAX_VALUE), YearConversions.toBigDecimal(y, mockConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testNullInput_NullPointer() {
        YearConversions.toInt(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidType_ClassCast() {
        // Passing an object that is not a java.time.Year should cause a ClassCastException
        YearConversions.toInt("2020", mockConverter);
    }

    @Test
    public void testAtomicBooleanWithNegativeYear() {
        Year y = Year.of(-1);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, mockConverter);
        // Any non‑zero value (positive or negative) maps to true
        assertTrue(ab.get());
    }

    @Test
    public void testMapIsInsertionOrderPreserved() {
        // CompactMap.builder().insertionOrder() should keep the insertion order.
        Year y = Year.of(1984);
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) YearConversions.toMap(y, mockConverter);
        // Since only one entry is added, order testing is trivial, but we assert the map type.
        assertTrue(map instanceof CompactMap);
    }

    // ------------------------------------------------------------------------
    //  Additional sanity checks for numeric conversions
    // ------------------------------------------------------------------------

    @Test
    public void testToLongDoesNotOverflowForTypicalYear() {
        Year y = Year.of(3000);
        long l = YearConversions.toLong(y, mockConverter);
        assertEquals(3000L, l);
    }

    @Test
    public void testToShortTruncatesHigherBits() {
        Year y = Year.of(32768); // 2^15, out of short range
        short s = YearConversions.toShort(y, mockConverter);
        // Expected Java casting behavior: lower 16 bits of 32768 == -32768
        assertEquals((short) -32768, s);
    }
}
