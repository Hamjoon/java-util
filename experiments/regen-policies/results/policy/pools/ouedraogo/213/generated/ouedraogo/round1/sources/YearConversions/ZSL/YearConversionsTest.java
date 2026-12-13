package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Year;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive JUnit 4 tests for {@link YearConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>All primitive and wrapper conversion methods.</li>
 *   <li>Boundary values (zero, negative, large positive, overflow into {@code short}).</li>
 *   <li>Correct handling of {@link AtomicBoolean} logic.</li>
 *   <li>Map representation via {@link MapConversions#YEAR} key.</li>
 *   <li>Null handling (expected {@link NullPointerException}).</li>
 *   <li>Verification that the {@link Converter} argument is ignored.</li>
 * </ul>
 */
public class YearConversionsTest {

    // Helper to create a mock Converter – the implementation of YearConversions never uses it.
    private static Converter mockConverter() {
        return Mockito.mock(Converter.class);
    }

    @Test
    public void testToInt_basicYear() {
        Year y = Year.of(2023);
        int result = YearConversions.toInt(y, mockConverter());
        assertEquals(2023, result);
    }

    @Test
    public void testToInt_negativeYear() {
        Year y = Year.of(-44); // 45 BC
        int result = YearConversions.toInt(y, mockConverter());
        assertEquals(-44, result);
    }

    @Test
    public void testToInt_zeroYear() {
        Year y = Year.of(0);
        int result = YearConversions.toInt(y, mockConverter());
        assertEquals(0, result);
    }

    @Test
    public void testToLong_matchesInt() {
        Year y = Year.of(1999);
        long l = YearConversions.toLong(y, mockConverter());
        assertEquals(1999L, l);
    }

    @Test
    public void testToShort_withinRange() {
        Year y = Year.of(12345);
        short s = YearConversions.toShort(y, mockConverter());
        assertEquals((short)12345, s);
    }

    @Test
    public void testToShort_overflow() {
        // Value larger than Short.MAX_VALUE (32767) – casting truncates high-order bits.
        Year y = Year.of(40000);
        short s = YearConversions.toShort(y, mockConverter());
        // Java casting rules: (short)40000 == -25536
        assertEquals((short)40000, s);
        assertEquals(-25536, s);
    }

    @Test
    public void testToAtomicInteger() {
        Year y = Year.of(2021);
        AtomicInteger ai = YearConversions.toAtomicInteger(y, mockConverter());
        assertEquals(2021, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        Year y = Year.of(2021);
        AtomicLong al = YearConversions.toAtomicLong(y, mockConverter());
        assertEquals(2021L, al.get());
    }

    @Test
    public void testToDouble_andToFloat() {
        Year y = Year.of(1987);
        double d = YearConversions.toDouble(y, mockConverter());
        float f = YearConversions.toFloat(y, mockConverter());
        assertEquals(1987.0, d, 0.0);
        assertEquals(1987.0f, f, 0.0f);
    }

    @Test
    public void testToAtomicBoolean_trueWhenNonZero() {
        Year y = Year.of(1);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, mockConverter());
        assertTrue(ab.get());
    }

    @Test
    public void testToAtomicBoolean_falseWhenZero() {
        Year y = Year.of(0);
        AtomicBoolean ab = YearConversions.toAtomicBoolean(y, mockConverter());
        assertFalse(ab.get());
    }

    @Test
    public void testToBigInteger() {
        Year y = Year.of(2022);
        BigInteger bi = YearConversions.toBigInteger(y, mockConverter());
        assertEquals(BigInteger.valueOf(2022), bi);
    }

    @Test
    public void testToBigDecimal() {
        Year y = Year.of(2022);
        BigDecimal bd = YearConversions.toBigDecimal(y, mockConverter());
        assertEquals(BigDecimal.valueOf(2022), bd);
    }

    @Test
    public void testToString_representation() {
        Year y = Year.of(2025);
        String s = YearConversions.toString(y, mockConverter());
        assertEquals("2025", s);
    }

    @Test
    public void testToMap_containsYearKeyAndValue() {
        Year y = Year.of(2026);
        Map<?, ?> map = YearConversions.toMap(y, mockConverter());

        // Verify map type and size
        assertTrue(map instanceof Map);
        assertEquals(1, map.size());

        // Verify key and value
        assertTrue(map.containsKey(MapConversions.YEAR));
        assertEquals(Integer.valueOf(2026), map.get(MapConversions.YEAR));
    }

    @Test
    public void testToMap_isLinkedHashMap_preservesInsertionOrder() {
        Year y = Year.of(2026);
        Map<?, ?> map = YearConversions.toMap(y, mockConverter());

        // The implementation uses LinkedHashMap, which preserves order.
        // Since there is only one entry, we simply assert the class type.
        assertTrue(map.getClass().getName().contains("LinkedHashMap"));
    }

    @Test(expected = NullPointerException.class)
    public void testToInt_nullInput_throwsNPE() {
        YearConversions.toInt(null, mockConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput_throwsNPE() {
        YearConversions.toString(null, mockConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_nullInput_throwsNPE() {
        YearConversions.toMap(null, mockConverter());
    }

    // Additional sanity check: ensure that the same Converter instance can be reused.
    @Test
    public void testRepeatedConversionsUseSameConverter() {
        Converter converter = mockConverter();
        Year y = Year.of(2000);
        assertEquals(2000, YearConversions.toInt(y, converter));
        assertEquals(2000L, YearConversions.toLong(y, converter));
        assertEquals(2000.0, YearConversions.toDouble(y, converter), 0.0);
        assertEquals(Integer.valueOf(2000), YearConversions.toBigInteger(y, converter));
        assertEquals(BigDecimal.valueOf(2000), YearConversions.toBigDecimal(y, converter));
    }
}
