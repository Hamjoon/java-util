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

    /** Helper that creates a dummy Converter – the implementation is irrelevant because
     *  YearConversions never uses the Converter argument. */
    private static Converter dummyConverter() {
        // Converter has a constructor that accepts ConverterOptions.
        // Passing null is safe for our tests because the argument is never touched.
        return new Converter((ConverterOptions) null);
    }

    @Test
    public void testToIntTypicalAndEdgeValues() {
        Converter conv = dummyConverter();

        Year yearZero = Year.of(0);
        assertEquals(0, YearConversions.toInt(yearZero, conv));

        Year yearPositive = Year.of(2023);
        assertEquals(2023, YearConversions.toInt(yearPositive, conv));

        Year yearNegative = Year.of(-44); // 44 BC
        assertEquals(-44, YearConversions.toInt(yearNegative, conv));

        Year yearMax = Year.of(999_999_999);
        assertEquals(999_999_999, YearConversions.toInt(yearMax, conv));

        Year yearMin = Year.of(-999_999_999);
        assertEquals(-999_999_999, YearConversions.toInt(yearMin, conv));
    }

    @Test(expected = NullPointerException.class)
    public void testToIntNullYearThrowsNPE() {
        YearConversions.toInt(null, dummyConverter());
    }

    @Test
    public void testToLongDelegatesToInt() {
        Converter conv = dummyConverter();
        Year year = Year.of(1999);
        long expected = 1999L;
        assertEquals(expected, YearConversions.toLong(year, conv));
    }

    @Test
    public void testToShortCastsCorrectly() {
        Converter conv = dummyConverter();
        Year year = Year.of(32767); // max short value
        assertEquals((short)32767, YearConversions.toShort(year, conv));

        Year yearNeg = Year.of(-32768); // min short value
        assertEquals((short)-32768, YearConversions.toShort(yearNeg, conv));
    }

    @Test
    public void testToAtomicInteger() {
        Converter conv = dummyConverter();
        Year year = Year.of(2025);
        AtomicInteger ai = YearConversions.toAtomicInteger(year, conv);
        assertEquals(2025, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = dummyConverter();
        Year year = Year.of(-123);
        AtomicLong al = YearConversions.toAtomicLong(year, conv);
        assertEquals(-123L, al.get());
    }

    @Test
    public void testToDoubleAndFloat() {
        Converter conv = dummyConverter();
        Year year = Year.of(42);
        assertEquals(42.0, YearConversions.toDouble(year, conv), 0.0);
        assertEquals(42.0f, YearConversions.toFloat(year, conv), 0.0f);
    }

    @Test
    public void testToAtomicBoolean() {
        Converter conv = dummyConverter();

        Year yearZero = Year.of(0);
        AtomicBoolean abZero = YearConversions.toAtomicBoolean(yearZero, conv);
        assertFalse(abZero.get());

        Year yearOne = Year.of(1);
        AtomicBoolean abOne = YearConversions.toAtomicBoolean(yearOne, conv);
        assertTrue(abOne.get());

        Year yearNeg = Year.of(-5);
        AtomicBoolean abNeg = YearConversions.toAtomicBoolean(yearNeg, conv);
        assertTrue(abNeg.get());
    }

    @Test
    public void testToBigInteger() {
        Converter conv = dummyConverter();
        Year year = Year.of(123456);
        BigInteger bi = YearConversions.toBigInteger(year, conv);
        assertEquals(BigInteger.valueOf(123456), bi);
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = dummyConverter();
        Year year = Year.of(-789);
        BigDecimal bd = YearConversions.toBigDecimal(year, conv);
        assertEquals(BigDecimal.valueOf(-789), bd);
    }

    @Test
    public void testToStringFormatsCorrectly() {
        Converter conv = dummyConverter();

        Year year = Year.of(2022);
        assertEquals("2022", YearConversions.toString(year, conv));

        Year yearNeg = Year.of(-44);
        assertEquals("-44", YearConversions.toString(yearNeg, conv));
    }

    @Test
    public void testToMapContainsYearKeyAndValue() {
        Converter conv = dummyConverter();

        Year year = Year.of(1995);
        Map<?, ?> map = YearConversions.toMap(year, conv);

        // The key is defined in MapConversions.YEAR (expected to be a String constant)
        String expectedKey = MapConversions.YEAR;
        assertTrue("Map should contain the YEAR key", map.containsKey(expectedKey));
        assertEquals(Integer.valueOf(1995), map.get(expectedKey));
        assertEquals(1, map.size());
    }
}
