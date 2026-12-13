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

    // A reusable Converter instance – the implementation does not matter for these tests
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------
    private static Year year(int value) {
        return Year.of(value);
    }

    // -------------------------------------------------------------------------
    // toInt / toLong / toShort
    // -------------------------------------------------------------------------
    @Test
    public void testToIntAndRelatedNumericConversions() {
        Year y2023 = year(2023);
        assertEquals(2023, YearConversions.toInt(y2023, CONVERTER));

        // toLong should delegate to toInt and preserve the value
        assertEquals(2023L, YearConversions.toLong(y2023, CONVERTER));

        // toShort should cast the int value to short without data loss for this range
        assertEquals((short) 2023, YearConversions.toShort(y2023, CONVERTER));

        // Negative year handling
        Year yMinus5 = year(-5);
        assertEquals(-5, YearConversions.toInt(yMinus5, CONVERTER));
        assertEquals(-5L, YearConversions.toLong(yMinus5, CONVERTER));
        assertEquals((short) -5, YearConversions.toShort(yMinus5, CONVERTER));
    }

    @Test(expected = NullPointerException.class)
    public void testToIntWithNull() {
        YearConversions.toInt(null, CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToIntWithInvalidType() {
        YearConversions.toInt("2023", CONVERTER);
    }

    // -------------------------------------------------------------------------
    // toAtomicInteger / toAtomicLong
    // -------------------------------------------------------------------------
    @Test
    public void testToAtomicIntegerAndLong() {
        Year y1999 = year(1999);
        AtomicInteger ai = YearConversions.toAtomicInteger(y1999, CONVERTER);
        assertNotNull(ai);
        assertEquals(1999, ai.get());

        AtomicLong al = YearConversions.toAtomicLong(y1999, CONVERTER);
        assertNotNull(al);
        assertEquals(1999L, al.get());

        // Verify that the returned atomic objects are independent copies
        ai.incrementAndGet();
        assertEquals(1999, YearConversions.toInt(y1999, CONVERTER));
        assertEquals(2000, ai.get());
    }

    // -------------------------------------------------------------------------
    // toDouble / toFloat
    // -------------------------------------------------------------------------
    @Test
    public void testToDoubleAndFloat() {
        Year y2020 = year(2020);
        assertEquals(2020.0, YearConversions.toDouble(y2020, CONVERTER), 0.0);
        assertEquals(2020.0f, YearConversions.toFloat(y2020, CONVERTER), 0.0f);
    }

    // -------------------------------------------------------------------------
    // toAtomicBoolean
    // -------------------------------------------------------------------------
    @Test
    public void testToAtomicBoolean() {
        Year yZero = year(0);
        Year yNonZero = year(1);

        AtomicBoolean abZero = YearConversions.toAtomicBoolean(yZero, CONVERTER);
        AtomicBoolean abNonZero = YearConversions.toAtomicBoolean(yNonZero, CONVERTER);

        assertFalse(abZero.get());
        assertTrue(abNonZero.get());

        // Change the underlying Year does not affect the AtomicBoolean (it is a snapshot)
        Year yChanged = year(0);
        AtomicBoolean abChanged = YearConversions.toAtomicBoolean(yChanged, CONVERTER);
        assertFalse(abChanged.get());
    }

    // -------------------------------------------------------------------------
    // toBigInteger / toBigDecimal
    // -------------------------------------------------------------------------
    @Test
    public void testToBigIntegerAndBigDecimal() {
        Year y2025 = year(2025);
        BigInteger bi = YearConversions.toBigInteger(y2025, CONVERTER);
        BigDecimal bd = YearConversions.toBigDecimal(y2025, CONVERTER);

        assertEquals(BigInteger.valueOf(2025), bi);
        assertEquals(BigDecimal.valueOf(2025), bd);
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------
    @Test
    public void testToString() {
        Year y = year(1984);
        assertEquals(y.toString(), YearConversions.toString(y, CONVERTER));
    }

    // -------------------------------------------------------------------------
    // toMap
    // -------------------------------------------------------------------------
    @Test
    public void testToMap() {
        Year y = year(2001);
        Map<?, ?> result = YearConversions.toMap(y, CONVERTER);

        // The map implementation must be CompactLinkedMap (or a subclass thereof)
        assertTrue(result instanceof CompactLinkedMap);

        // Verify key and value
        Object key = MapConversions.YEAR; // static constant imported from MapConversions
        assertTrue(result.containsKey(key));
        assertEquals(Integer.valueOf(2001), result.get(key));

        // Ensure the map is mutable – we can put another entry without exception
        @SuppressWarnings("unchecked")
        Map<String, Integer> mutable = (Map<String, Integer>) result;
        mutable.put("extra", 42);
        assertEquals(Integer.valueOf(42), mutable.get("extra"));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidObject() {
        YearConversions.toMap("not a Year", CONVERTER);
    }

    // -------------------------------------------------------------------------
    // Edge Cases: Very large positive and negative years
    // -------------------------------------------------------------------------
    @Test
    public void testLargeYearValues() {
        // The maximum value for int (and thus for Year) is 2_147_483_647
        Year maxYear = year(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, YearConversions.toInt(maxYear, CONVERTER));
        assertEquals(Integer.MAX_VALUE, YearConversions.toLong(maxYear, CONVERTER));
        assertEquals(BigInteger.valueOf(Integer.MAX_VALUE), YearConversions.toBigInteger(maxYear, CONVERTER));
        assertEquals(BigDecimal.valueOf(Integer.MAX_VALUE), YearConversions.toBigDecimal(maxYear, CONVERTER));

        // A large negative year
        Year minYear = year(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, YearConversions.toInt(minYear, CONVERTER));
        assertEquals(Integer.MIN_VALUE, YearConversions.toLong(minYear, CONVERTER));
        assertEquals(BigInteger.valueOf(Integer.MIN_VALUE), YearConversions.toBigInteger(minYear, CONVERTER));
        assertEquals(BigDecimal.valueOf(Integer.MIN_VALUE), YearConversions.toBigDecimal(minYear, CONVERTER));
    }
}
