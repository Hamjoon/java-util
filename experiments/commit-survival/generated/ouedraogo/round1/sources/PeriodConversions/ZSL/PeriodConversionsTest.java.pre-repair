package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.Period;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PeriodConversionsTest {

    /** Helper to create a dummy Converter – the implementation is irrelevant for the test. */
    private static Converter dummyConverter() {
        // Converter requires a ConverterOptions instance; use the default constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapBasicPeriod() {
        Period period = Period.of(1, 2, 3);
        Map<String, Object> result = PeriodConversions.toMap(period, dummyConverter());

        // Verify the concrete map type
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify map contains exactly three entries
        assertEquals("Map should contain 3 entries", 3, result.size());

        // Verify each key/value pair
        assertThat(result, hasEntry(equalTo(MapConversions.YEARS), (Object) 1));
        assertThat(result, hasEntry(equalTo(MapConversions.MONTHS), (Object) 2));
        assertThat(result, hasEntry(equalTo(MapConversions.DAYS), (Object) 3));

        // Verify insertion order – CompactLinkedMap preserves iteration order
        String[] expectedOrder = {MapConversions.YEARS, MapConversions.MONTHS, MapConversions.DAYS};
        int index = 0;
        for (String key : result.keySet()) {
            assertEquals("Key order should be preserved", expectedOrder[index++], key);
        }
    }

    @Test
    public void testToMapZeroPeriod() {
        Period period = Period.ZERO; // equivalent to of(0,0,0)
        Map<String, Object> result = PeriodConversions.toMap(period, dummyConverter());

        assertEquals("All components of ZERO should be 0", 0, result.get(MapConversions.YEARS));
        assertEquals("All components of ZERO should be 0", 0, result.get(MapConversions.MONTHS));
        assertEquals("All components of ZERO should be 0", 0, result.get(MapConversions.DAYS));
    }

    @Test
    public void testToMapNegativeValues() {
        // Period allows negative components (they are stored as‑is)
        Period period = Period.of(-5, -6, -7);
        Map<String, Object> result = PeriodConversions.toMap(period, dummyConverter());

        assertEquals(-5, result.get(MapConversions.YEARS));
        assertEquals(-6, result.get(MapConversions.MONTHS));
        assertEquals(-7, result.get(MapConversions.DAYS));
    }

    @Test
    public void testConverterParameterIsIgnored() {
        Period period = Period.of(10, 20, 30);

        // Pass null – the method does not dereference the converter, so this must not NPE
        Map<String, Object> result = PeriodConversions.toMap(period, null);

        assertThat(result, hasEntry(equalTo(MapConversions.YEARS), (Object) 10));
        assertThat(result, hasEntry(equalTo(MapConversions.MONTHS), (Object) 20));
        assertThat(result, hasEntry(equalTo(MapConversions.DAYS), (Object) 30));
    }

    @Test
    public void testResultIsIndependentFromOriginalPeriod() {
        Period period = Period.of(4, 5, 6);
        Map<String, Object> result = PeriodConversions.toMap(period, dummyConverter());

        // Change the original period reference (Period is immutable, but we can create a new instance)
        period = Period.of(0, 0, 0);

        // The map must still hold the original values
        assertEquals(4, result.get(MapConversions.YEARS));
        assertEquals(5, result.get(MapConversions.MONTHS));
        assertEquals(6, result.get(MapConversions.DAYS));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidSourceThrowsClassCastException() {
        // Pass an object that is not a Period – the method casts without checking
        String notAPeriod = "I am not a Period";
        PeriodConversions.toMap(notAPeriod, dummyConverter());
    }
}
