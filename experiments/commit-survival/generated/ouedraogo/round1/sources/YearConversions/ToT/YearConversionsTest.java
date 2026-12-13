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

    /** A dummy Converter – the implementation is irrelevant for YearConversions because it never uses it. */
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* ------------------------------------------------------------
     *  toInt / toLong / toShort
     * ------------------------------------------------------------ */
    @Test
    public void testToIntTypicalAndBoundary() {
        Year y2023 = Year.of(2023);
        assertEquals(2023, YearConversions.toInt(y2023, DUMMY_CONVERTER));

        Year yMin = Year.of(-999_999_999);
        assertEquals(-999_999_999, YearConversions.toInt(yMin, DUMMY_CONVERTER));

        Year yMax = Year.of(999_999_999);
        assertEquals(999_999_999, YearConversions.toInt(yMax, DUMMY_CONVERTER));
    }

    @Test
    public void testToLongDelegatesToInt() {
        Year y1999 = Year.of(1999);
        assertEquals(1999L, YearConversions.toLong(y1999, DUMMY_CONVERTER));
    }

    @Test
    public void testToShortCastsFromInt() {
        Year y200 = Year.of(200);
        assertEquals((short) 200, YearConversions.toShort(y200, DUMMY_CONVERTER));

        // overflow case – short range is -32768..32767, casting should follow Java semantics
        Year yOverflow = Year.of(40000);
        assertEquals((short) 40000, YearConversions.toShort(yOverflow, DUMMY_CONVERTER));
    }

    @Test(expected = ClassCastException.class)
    public void testToIntWithInvalidSourceThrows() {
        YearConversions.toInt("not a Year", DUMMY_CONVERTER);
    }

    /* ------------------------------------------------------------
     *  Atomic* conversions
     * ------------------------------------------------------------ */
    @Test
    public void testToAtomicInteger() {
        Year y42 = Year.of(42);
        AtomicInteger ai = YearConversions.toAtomicInteger(y42, DUMMY_CONVERTER);
        assertNotNull(ai);
        assertEquals(42, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        Year y-7 = Year.of(-7);
        AtomicLong al = YearConversions.toAtomicLong(y-7, DUMMY_CONVERTER);
        assertNotNull(al);
        assertEquals(-7L, al.get());
    }

    @Test
    public void testToAtomicBooleanTrueWhenNonZero() {
        Year y1 = Year.of(1);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y1, DUMMY_CONVERTER);
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBooleanFalseWhenZero() {
        Year y0 = Year.of(0);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y0, DUMMY_CONVERTER);
        assertFalse(ab.get());
    }

    /* ------------------------------------------------------------
     *  Numeric primitive conversions (double, float)
     * ------------------------------------------------------------ */
    @Test
    public void testToDoubleAndFloat() {
        Year y123 = Year.of(123);
        assertEquals(123.0, YearConversions.toDouble(y123, DUMMY_CONVERTER), 0.0);
        assertEquals(123.0f, YearConversions.toFloat(y123, DUMMY_CONVERTER), 0.0f);
    }

    /* ------------------------------------------------------------
     *  BigInteger / BigDecimal conversions
     * ------------------------------------------------------------ */
    @Test
    public void testToBigInteger() {
        Year y999 = Year.of(999);
        BigInteger bi = YearConversions.toBigInteger(y999, DUMMY_CONVERTER);
        assertEquals(BigInteger.valueOf(999), bi);
    }

    @Test
    public void testToBigDecimal() {
        Year y-555 = Year.of(-555);
        BigDecimal bd = YearConversions.toBigDecimal(y-555, DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf(-555), bd);
    }

    /* ------------------------------------------------------------
     *  toString conversion
     * ------------------------------------------------------------ */
    @Test
    public void testToStringMatchesYearToString() {
        Year y = Year.of(2021);
        String s = YearConversions.toString(y, DUMMY_CONVERTER);
        assertEquals(y.toString(), s);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWithInvalidSourceThrows() {
        YearConversions.toString(12345, DUMMY_CONVERTER);
    }

    /* ------------------------------------------------------------
     *  toMap conversion
     * ------------------------------------------------------------ */
    @Test
    public void testToMapProducesCorrectEntry() {
        Year y = Year.of(2022);
        Map<?, ?> map = YearConversions.toMap(y, DUMMY_CONVERTER);
        assertNotNull(map);
        assertTrue(map instanceof CompactLinkedMap);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.YEAR));
        assertEquals(Integer.valueOf(2022), map.get(MapConversions.YEAR));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidSourceThrows() {
        YearConversions.toMap(new Object(), DUMMY_CONVERTER);
    }

    /* ------------------------------------------------------------
     *  Null handling – all methods should throw NPE or CCE when null is passed
     * ------------------------------------------------------------ */
    @Test(expected = NullPointerException.class)
    public void testToIntNullInput() {
        YearConversions.toInt(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        YearConversions.toMap(null, DUMMY_CONVERTER);
    }
}
