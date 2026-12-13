package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.YearMonth;
import java.util.Map;

import static org.junit.Assert.*;

public class YearMonthConversionsTest {

    /* ----------------------------------------------------------------------
     * Basic functional tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToMapBasic() {
        YearMonth ym = YearMonth.of(2023, 5);               // 2023‑05
        Converter dummy = new Converter(new ConverterOptions());

        Map result = YearMonthConversions.toMap(ym, dummy);

        assertNotNull("Result map must not be null", result);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the YEAR_MONTH key",
                result.containsKey(MapConversions.YEAR_MONTH));
        assertEquals("String representation must match YearMonth.toString()",
                "2023-05", result.get(MapConversions.YEAR_MONTH));
    }

    @Test
    public void testToMapWithZeroYear() {
        YearMonth ym = YearMonth.of(0, 1);                 // 0000‑01
        Map result = YearMonthConversions.toMap(ym, null);

        assertEquals("0000-01", result.get(MapConversions.YEAR_MONTH));
    }

    @Test
    public void testToMapWithNegativeYear() {
        YearMonth ym = YearMonth.of(-5, 12);               // -0005‑12
        Map result = YearMonthConversions.toMap(ym, null);

        assertEquals("-0005-12", result.get(MapConversions.YEAR_MONTH));
    }

    @Test
    public void testToMapWithMaxYear() {
        YearMonth ym = YearMonth.of(999_999_999, 12);      // 999999999‑12
        Map result = YearMonthConversions.toMap(ym, null);

        assertEquals("999999999-12", result.get(MapConversions.YEAR_MONTH));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToMapNullFrom() {
        // The method casts `null` to YearMonth and then calls toString(),
        // which results in a NullPointerException.
        YearMonthConversions.toMap(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapInvalidFromType() {
        // Passing a String (or any non‑YearMonth) should cause a ClassCastException.
        YearMonthConversions.toMap("2023-05", null);
    }

    @Test
    public void testToMapIgnoresConverterArgument() {
        // The `converter` argument is not used; passing null or a real instance
        // must not affect the result.
        YearMonth ym = YearMonth.of(2021, 12);
        Map resultWithNull = YearMonthConversions.toMap(ym, null);
        Map resultWithReal = YearMonthConversions.toMap(ym, new Converter(new ConverterOptions()));

        assertEquals(resultWithNull, resultWithReal);
    }
}
