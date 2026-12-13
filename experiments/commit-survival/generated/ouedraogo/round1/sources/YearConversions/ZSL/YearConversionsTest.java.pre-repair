package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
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

    /** Helper method to create a dummy Converter – the YearConversions methods do not use it. */
    private Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToInt_andToLong() {
        Year y = Year.of(2023);
        Converter conv = dummyConverter();

        int i = YearConversions.toInt(y, conv);
        long l = YearConversions.toLong(y, conv);

        assertEquals(2023, i);
        assertEquals(2023L, l);
    }

    @Test
    public void testToShortWithNormalAndOverflowValues() {
        Converter conv = dummyConverter();

        // Normal short range
        Year y1 = Year.of(12345);
        short s1 = YearConversions.toShort(y1, conv);
        assertEquals((short) 12345, s1);

        // Value that overflows short (e.g., 40000)
        Year y2 = Year.of(40000);
        short s2 = YearConversions.toShort(y2, conv);
        // Expected overflow behaviour: (short)40000 == -25536
        assertEquals((short) 40000, s2);
        assertEquals(-25536, s2);
    }

    @Test
    public void testAtomicConversions() {
        Converter conv = dummyConverter();
        Year y = Year.of(1999);

        AtomicInteger ai = YearConversions.toAtomicInteger(y, conv);
        AtomicLong al = YearConversions.toAtomicLong(y, conv);
        AtomicBoolean abTrue = YearConversions.toAtomicBoolean(y, conv);

        assertEquals(1999, ai.get());
        assertEquals(1999L, al.get());
        assertTrue(abTrue.get());

        // Zero year should give false boolean
        Year zeroYear = Year.of(0);
        AtomicBoolean abFalse = YearConversions.toAtomicBoolean(zeroYear, conv);
        assertFalse(abFalse.get());
    }

    @Test
    public void testFloatingPointConversions() {
        Converter conv = dummyConverter();
        Year y = Year.of(2020);

        double d = YearConversions.toDouble(y, conv);
        float f = YearConversions.toFloat(y, conv);

        assertEquals(2020.0, d, 0.0);
        assertEquals(2020.0f, f, 0.0f);
    }

    @Test
    public void testBigIntegerAndBigDecimalConversions() {
        Converter conv = dummyConverter();
        Year y = Year.of(1975);

        BigInteger bi = YearConversions.toBigInteger(y, conv);
        BigDecimal bd = YearConversions.toBigDecimal(y, conv);

        assertEquals(BigInteger.valueOf(1975), bi);
        assertEquals(BigDecimal.valueOf(1975), bd);
    }

    @Test
    public void testToString() {
        Converter conv = dummyConverter();
        Year y = Year.of(2001);

        String s = YearConversions.toString(y, conv);
        assertEquals(y.toString(), s);
        assertEquals("2001", s);
    }

    @Test
    public void testToMapContainsYearKeyAndValue() {
        Converter conv = dummyConverter();
        Year y = Year.of(2015);

        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) YearConversions.toMap(y, conv);

        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.YEAR));
        assertEquals(Integer.valueOf(2015), map.get(MapConversions.YEAR));
    }

    @Test
    public void testNegativeYearConversions() {
        Converter conv = dummyConverter();
        Year y = Year.of(-42); // a negative year

        int i = YearConversions.toInt(y, conv);
        assertEquals(-42, i);

        short s = YearConversions.toShort(y, conv);
        assertEquals((short) -42, s);

        double d = YearConversions.toDouble(y, conv);
        assertEquals(-42.0, d, 0.0);

        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, conv);
        // -42 != 0, so should be true
        assertTrue(ab.get());

        BigInteger bi = YearConversions.toBigInteger(y, conv);
        assertEquals(BigInteger.valueOf(-42), bi);
    }

    @Test
    public void testYearBoundaryValues() {
        Converter conv = dummyConverter();

        // Minimum allowed year per java.time.Year
        Year minYear = Year.of(-999_999_999);
        assertEquals(-999_999_999, YearConversions.toInt(minYear, conv));

        // Maximum allowed year
        Year maxYear = Year.of(999_999_999);
        assertEquals(999_999_999, YearConversions.toInt(maxYear, conv));
    }
}
