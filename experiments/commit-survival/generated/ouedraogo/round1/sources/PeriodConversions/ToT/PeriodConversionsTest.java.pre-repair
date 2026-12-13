package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.Period;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class PeriodConversionsTest {

    // Helper to obtain a dummy Converter instance – the toMap method does not use it.
    private Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapNormalValues() {
        Period period = Period.of(5, 3, 12); // 5 years, 3 months, 12 days
        Map<String, Object> result = PeriodConversions.toMap(period, dummyConverter());

        // Verify the returned map is a CompactLinkedMap (preserves insertion order)
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify each entry matches the Period fields
        assertEquals("Years entry mismatch", Integer.valueOf(5), result.get(MapConversions.YEARS));
        assertEquals("Months entry mismatch", Integer.valueOf(3), result.get(MapConversions.MONTHS));
        assertEquals("Days entry mismatch", Integer.valueOf(12), result.get(MapConversions.DAYS));

        // The map should contain exactly three entries
        assertEquals("Unexpected number of entries in map", 3, result.size());
    }

    @Test
    public void testToMapNegativeAndZeroValues() {
        // Period can hold negative components; also test zero values
        Period period = Period.of(-2, 0, -15);
        Map<String, Object> result = PeriodConversions.toMap(period, dummyConverter());

        assertEquals("Negative years not stored correctly", Integer.valueOf(-2), result.get(MapConversions.YEARS));
        assertEquals("Zero months not stored correctly", Integer.valueOf(0), result.get(MapConversions.MONTHS));
        assertEquals("Negative days not stored correctly", Integer.valueOf(-15), result.get(MapConversions.DAYS));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullPeriodThrowsNPE() {
        // Passing null should cause a NullPointerException when the method dereferences the Period.
        PeriodConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMapInvalidObjectTypeThrowsClassCastException() {
        // Any object that is not a java.time.Period will cause a ClassCastException on the cast.
        String notAPeriod = "I am not a Period";
        PeriodConversions.toMap(notAPeriod, dummyConverter());
    }
}
