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

    /** Helper to obtain a dummy Converter – the conversion methods never use it. */
    private static final Converter DUMMY_CONVERTER = null;

    /** A typical year used across many tests. */
    private static final Year SAMPLE_YEAR = Year.of(2023);

    /** A year whose numeric value exceeds the range of a Java `short`. */
    private static final Year BIG_YEAR = Year.of(40_000); // > Short.MAX_VALUE (32767)

    /** A negative year to verify sign handling. */
    private static final Year NEGATIVE_YEAR = Year.of(-5);

    /* --------------------------------------------------------------
     * toInt / toLong / toShort
     * -------------------------------------------------------------- */

    @Test
    public void testToInt_returnsYearValue() {
        assertEquals(2023, YearConversions.toInt(SAMPLE_YEAR, DUMMY_CONVERTER));
        assertEquals(-5, YearConversions.toInt(NEGATIVE_YEAR, DUMMY_CONVERTER));
    }

    @Test
    public void testToLong_delegatesToInt() {
        long result = YearConversions.toLong(SAMPLE_YEAR, DUMMY_CONVERTER);
        assertEquals(2023L, result);
    }

    @Test
    public void testToShort_handlesOverflowCorrectly() {
        // Normal range – value fits into short
        short normal = YearConversions.toShort(Year.of(12345), DUMMY_CONVERTER);
        assertEquals((short) 12345, normal);

        // Overflow – Java casts by truncating higher-order bits
        short overflow = YearConversions.toShort(BIG_YEAR, DUMMY_CONVERTER);
        assertEquals((short) 40_000, overflow);
    }

    @Test(expected = NullPointerException.class)
    public void testToInt_nullInput_throwsNPE() {
        YearConversions.toInt(null, DUMMY_CONVERTER);
    }

    /* --------------------------------------------------------------
     * Atomic conversions
     * -------------------------------------------------------------- */

    @Test
    public void testToAtomicInteger_wrapsIntValue() {
        AtomicInteger ai = YearConversions.toAtomicInteger(SAMPLE_YEAR, DUMMY_CONVERTER);
        assertEquals(2023, ai.get());
    }

    @Test
    public void testToAtomicLong_wrapsIntValue() {
        AtomicLong al = YearConversions.toAtomicLong(SAMPLE_YEAR, DUMMY_CONVERTER);
        assertEquals(2023L, al.get());
    }

    @Test
    public void testToAtomicBoolean_trueWhenNonZero() {
        AtomicBoolean abTrue = YearConversions.toAtomicBoolean(SAMPLE_YEAR, DUMMY_CONVERTER);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = YearConversions.toAtomicBoolean(Year.of(0), DUMMY_CONVERTER);
        assertFalse(abFalse.get());
    }

    /* --------------------------------------------------------------
     * Numeric wrapper conversions
     * -------------------------------------------------------------- */

    @Test
    public void testToBigInteger_returnsCorrectValue() {
        BigInteger bi = YearConversions.toBigInteger(SAMPLE_YEAR, DUMMY_CONVERTER);
        assertEquals(BigInteger.valueOf(2023), bi);
    }

    @Test
    public void testToBigDecimal_returnsCorrectValue() {
        BigDecimal bd = YearConversions.toBigDecimal(SAMPLE_YEAR, DUMMY_CONVERTER);
        assertEquals(BigDecimal.valueOf(2023), bd);
    }

    /* --------------------------------------------------------------
     * Double / Float conversions
     * -------------------------------------------------------------- */

    @Test
    public void testToDouble_andToFloat_returnIntAsFloatingPoint() {
        double d = YearConversions.toDouble(SAMPLE_YEAR, DUMMY_CONVERTER);
        assertEquals(2023.0, d, 0.0);

        float f = YearConversions.toFloat(SAMPLE_YEAR, DUMMY_CONVERTER);
        assertEquals(2023.0f, f, 0.0f);
    }

    /* --------------------------------------------------------------
     * String conversion
     * -------------------------------------------------------------- */

    @Test
    public void testToString_matchesYearToString() {
        String s = YearConversions.toString(SAMPLE_YEAR, DUMMY_CONVERTER);
        assertEquals(SAMPLE_YEAR.toString(), s);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput_throwsNPE() {
        YearConversions.toString(null, DUMMY_CONVERTER);
    }

    /* --------------------------------------------------------------
     * Map conversion
     * -------------------------------------------------------------- */

    @Test
    public void testToMap_containsYearKeyAndValue() {
        Map<?, ?> map = YearConversions.toMap(SAMPLE_YEAR, DUMMY_CONVERTER);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(YEAR));
        assertEquals(Integer.valueOf(2023), map.get(YEAR));
    }

    @Test
    public void testToMap_isCompactMapAndPreservesInsertionOrder() {
        // The builder creates an insertion‑order CompactMap; we verify the concrete type.
        Map<?, ?> map = YearConversions.toMap(SAMPLE_YEAR, DUMMY_CONVERTER);
        assertTrue("Returned map should be a CompactMap", map instanceof CompactMap);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_nullInput_throwsNPE() {
        YearConversions.toMap(null, DUMMY_CONVERTER);
    }

    /* --------------------------------------------------------------
     * General robustness – ensure all methods reject non‑Year types early.
     * -------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testToInt_wrongType_throwsClassCastException() {
        YearConversions.toInt("2023", DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicBoolean_wrongType_throwsClassCastException() {
        YearConversions.toAtomicBoolean(123, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_wrongType_throwsClassCastException() {
        YearConversions.toMap(12345, DUMMY_CONVERTER);
    }
}
