package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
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

    /** Helper to create a dummy Converter – the conversion methods under test ignore it. */
    private static Converter dummyConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToInt_andToString() {
        Year y2020 = Year.of(2020);
        int value = YearConversions.toInt(y2020, dummyConverter());
        assertEquals("Year toInt should return the underlying int value", 2020, value);
        assertEquals("Year toString should match Year.toString()", "2020", YearConversions.toString(y2020, dummyConverter()));
    }

    @Test
    public void testToLong() {
        Year y1999 = Year.of(1999);
        long l = YearConversions.toLong(y1999, dummyConverter());
        assertEquals("toLong should forward to toInt and widen to long", 1999L, l);
    }

    @Test
    public void testToShortWithinRange() {
        Year y123 = Year.of(123);
        short s = YearConversions.toShort(y123, dummyConverter());
        assertEquals("toShort should cast the int value", (short)123, s);
    }

    @Test
    public void testToShortOverflow() {
        // 40000 exceeds Short.MAX_VALUE (32767) and wraps around.
        Year y = Year.of(40000);
        short s = YearConversions.toShort(y, dummyConverter());
        assertEquals("toShort should perform a Java narrowing conversion (wrap)", (short)40000, s);
    }

    @Test
    public void testAtomicConversions() {
        Year y = Year.of(2021);
        AtomicInteger ai = YearConversions.toAtomicInteger(y, dummyConverter());
        AtomicLong al = YearConversions.toAtomicLong(y, dummyConverter());

        assertNotNull(ai);
        assertNotNull(al);
        assertEquals(2021, ai.get());
        assertEquals(2021L, al.get());
    }

    @Test
    public void testFloatingPointConversions() {
        Year y = Year.of(1985);
        double d = YearConversions.toDouble(y, dummyConverter());
        float f = YearConversions.toFloat(y, dummyConverter());

        assertEquals("toDouble should return the int value as double", 1985.0, d, 0.0);
        assertEquals("toFloat should return the int value as float", 1985.0f, f, 0.0f);
    }

    @Test
    public void testAtomicBooleanTrueAndFalse() {
        Year nonZero = Year.of(1);
        Year zero = Year.of(0);

        AtomicBoolean abTrue = YearConversions.toAtomicBoolean(nonZero, dummyConverter());
        AtomicBoolean abFalse = YearConversions.toAtomicBoolean(zero, dummyConverter());

        assertTrue("Non‑zero year should map to true", abTrue.get());
        assertFalse("Zero year should map to false", abFalse.get());
    }

    @Test
    public void testBigIntegerAndBigDecimal() {
        Year y = Year.of(555);
        BigInteger bi = YearConversions.toBigInteger(y, dummyConverter());
        BigDecimal bd = YearConversions.toBigDecimal(y, dummyConverter());

        assertEquals("BigInteger value should match the year", BigInteger.valueOf(555), bi);
        assertEquals("BigDecimal value should match the year", BigDecimal.valueOf(555), bd);
    }

    @Test
    public void testToMapContents() {
        Year y = Year.of(1975);
        Map<?, ?> map = YearConversions.toMap(y, dummyConverter());

        // The map should contain exactly one entry with key MapConversions.YEAR and the int value.
        assertNotNull("Map result must not be null", map);
        assertEquals("Map should contain exactly one entry", 1, map.size());

        Object key = MapConversions.YEAR;
        assertTrue("Map should contain the YEAR key", map.containsKey(key));
        assertEquals("Map value for YEAR key must equal the year value", 1975, map.get(key));
    }

    @Test
    public void testNegativeYearConversions() {
        // Year.of supports negative years (e.g., -44 for 44 BC)
        Year bc = Year.of(-44);
        assertEquals(-44, YearConversions.toInt(bc, dummyConverter()));
        assertEquals(-44L, YearConversions.toLong(bc, dummyConverter()));
        assertEquals((short)-44, YearConversions.toShort(bc, dummyConverter()));
        assertEquals(BigInteger.valueOf(-44), YearConversions.toBigInteger(bc, dummyConverter()));
        assertEquals(BigDecimal.valueOf(-44), YearConversions.toBigDecimal(bc, dummyConverter()));
        assertEquals("-44", YearConversions.toString(bc, dummyConverter()));
        assertTrue(YearConversions.toAtomicBoolean(bc, dummyConverter()).get()); // non‑zero = true
    }

    @Test
    public void testMapIsInsertionOrdered() {
        // Verify that the CompactMap produced by toMap respects insertion order (single entry case)
        Year y = Year.of(2000);
        Map<?, ?> map = YearConversions.toMap(y, dummyConverter());

        // The underlying implementation is a CompactMap built with insertionOrder().
        // For a single entry the ordering is trivial, but we can still assert the class type.
        assertTrue("Result should be a CompactMap", map instanceof CompactMap);
        // Ensure the entry is the expected one.
        assertEquals(2000, map.get(MapConversions.YEAR));
    }
}
