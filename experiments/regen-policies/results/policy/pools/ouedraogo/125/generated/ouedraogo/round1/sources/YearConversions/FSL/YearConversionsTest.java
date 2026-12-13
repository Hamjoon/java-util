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

    // Helper to create a minimal Converter instance – the concrete behaviour of Converter
    // is irrelevant for YearConversions because the methods never call any Converter API.
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    @Test
    public void testToIntAndToLong() {
        Year y2023 = Year.of(2023);
        assertEquals(2023, YearConversions.toInt(y2023, DUMMY_CONVERTER));
        assertEquals(2023L, YearConversions.toLong(y2023, DUMMY_CONVERTER));

        Year yMinus5 = Year.of(-5);
        assertEquals(-5, YearConversions.toInt(yMinus5, DUMMY_CONVERTER));
        assertEquals(-5L, YearConversions.toLong(yMinus5, DUMMY_CONVERTER));

        Year yZero = Year.of(0);
        assertEquals(0, YearConversions.toInt(yZero, DUMMY_CONVERTER));
        assertEquals(0L, YearConversions.toLong(yZero, DUMMY_CONVERTER));
    }

    @Test
    public void testToShort() {
        Year y32767 = Year.of(32767); // max value that fits in a short
        assertEquals((short)32767, YearConversions.toShort(y32767, DUMMY_CONVERTER));

        Year y32768 = Year.of(32768); // overflow case
        short expected = (short)32768; // wraps to -32768
        assertEquals(expected, YearConversions.toShort(y32768, DUMMY_CONVERTER));

        Year yMinus32769 = Year.of(-32769); // another overflow case
        short expectedNeg = (short)-32769; // wraps to 32767
        assertEquals(expectedNeg, YearConversions.toShort(yMinus32769, DUMMY_CONVERTER));
    }

    @Test
    public void testAtomicConversions() {
        Year y1999 = Year.of(1999);
        AtomicInteger ai = YearConversions.toAtomicInteger(y1999, DUMMY_CONVERTER);
        assertEquals(1999, ai.get());

        AtomicLong al = YearConversions.toAtomicLong(y1999, DUMMY_CONVERTER);
        assertEquals(1999L, al.get());

        Year y0 = Year.of(0);
        AtomicBoolean abTrue = YearConversions.toAtomicBoolean(y1999, DUMMY_CONVERTER);
        AtomicBoolean abFalse = YearConversions.toAtomicBoolean(y0, DUMMY_CONVERTER);
        assertTrue(abTrue.get());
        assertFalse(abFalse.get());
    }

    @Test
    public void testFloatingPointConversions() {
        Year y2021 = Year.of(2021);
        assertEquals(2021.0, YearConversions.toDouble(y2021, DUMMY_CONVERTER), 0.0);
        assertEquals(2021.0f, YearConversions.toFloat(y2021, DUMMY_CONVERTER), 0.0f);

        Year yMinus12 = Year.of(-12);
        assertEquals(-12.0, YearConversions.toDouble(yMinus12, DUMMY_CONVERTER), 0.0);
        assertEquals(-12.0f, YearConversions.toFloat(yMinus12, DUMMY_CONVERTER), 0.0f);
    }

    @Test
    public void testBigNumberConversions() {
        Year y12345 = Year.of(12345);
        BigInteger bi = YearConversions.toBigInteger(y12345, DUMMY_CONVERTER);
        assertEquals(BigInteger.valueOf(12345), bi);

        BigDecimal bd = YearConversions.toBigDecimal(y12345, DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf(12345), bd);
    }

    @Test
    public void testToString() {
        Year y2022 = Year.of(2022);
        assertEquals("2022", YearConversions.toString(y2022, DUMMY_CONVERTER));

        Year yMinus1 = Year.of(-1);
        assertEquals("-0001", YearConversions.toString(yMinus1, DUMMY_CONVERTER));
    }

    @Test
    public void testToMap() {
        Year y2000 = Year.of(2000);
        Map<?, ?> map = YearConversions.toMap(y2000, DUMMY_CONVERTER);

        // The map should be a CompactMap (or at least implement Map) with a single entry.
        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(YEAR));
        assertEquals(Integer.valueOf(2000), map.get(YEAR));

        // Verify insertion order preservation by checking the iterator order (CompactMap supports it).
        // Since we only have one entry, the iterator should return that entry first.
        Object firstKey = map.keySet().iterator().next();
        assertEquals(YEAR, firstKey);
    }
}
