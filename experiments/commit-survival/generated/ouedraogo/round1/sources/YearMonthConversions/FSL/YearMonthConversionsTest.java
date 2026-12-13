package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.YearMonth;
import java.util.Map;

import static org.junit.Assert.*;

public class YearMonthConversionsTest {

    /** Helper to create a minimal, functional Converter instance. */
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapCreatesCorrectEntries() {
        YearMonth ym = YearMonth.of(2023, 5); // May 2023
        Map<String, Object> result = YearMonthConversions.toMap(ym, newConverter());

        // Verify map type
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify contents
        assertEquals("Year entry is incorrect", Integer.valueOf(2023), result.get("year"));
        assertEquals("Month entry is incorrect", Integer.valueOf(5), result.get("month"));
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
    }

    @Test
    public void testMapIsMutableAndIndependent() {
        YearMonth ym = YearMonth.of(1999, 12);
        Map<String, Object> map = YearMonthConversions.toMap(ym, newConverter());

        // Modify the map – it should accept new entries without affecting the original YearMonth
        map.put("extra", "value");
        assertEquals("Extra entry should be present", "value", map.get("extra"));

        // Ensure original keys are still correct
        assertEquals(Integer.valueOf(1999), map.get("year"));
        assertEquals(Integer.valueOf(12), map.get("month"));
    }

    @Test
    public void testNegativeYearIsHandled() {
        YearMonth ym = YearMonth.of(-44, 3); // March, 44 BCE (ISO year -44)
        Map<String, Object> map = YearMonthConversions.toMap(ym, newConverter());

        assertEquals(Integer.valueOf(-44), map.get("year"));
        assertEquals(Integer.valueOf(3), map.get("month"));
    }

    @Test
    public void testBoundaryMonthValues() {
        // January (1)
        Map<String, Object> jan = YearMonthConversions.toMap(YearMonth.of(2020, 1), newConverter());
        assertEquals(Integer.valueOf(1), jan.get("month"));

        // December (12)
        Map<String, Object> dec = YearMonthConversions.toMap(YearMonth.of(2020, 12), newConverter());
        assertEquals(Integer.valueOf(12), dec.get("month"));
    }

    @Test(expected = NullPointerException.class)
    public void testNullYearMonthThrowsNPE() {
        // The method does not guard against null, so a NPE is expected
        YearMonthConversions.toMap(null, newConverter());
    }

    @Test
    public void testConverterParameterIsIgnored() {
        YearMonth ym = YearMonth.of(2001, 7);
        // Pass a Converter that would throw if used – it should never be consulted
        Converter badConverter = new Converter(new ConverterOptions()) {
            @Override
            public <T> T convert(Object from, Class<T> toType) {
                throw new IllegalStateException("Converter should not be invoked");
            }
        };
        Map<String, Object> map = YearMonthConversions.toMap(ym, badConverter);
        assertEquals(Integer.valueOf(2001), map.get("year"));
        assertEquals(Integer.valueOf(7), map.get("month"));
    }
}
