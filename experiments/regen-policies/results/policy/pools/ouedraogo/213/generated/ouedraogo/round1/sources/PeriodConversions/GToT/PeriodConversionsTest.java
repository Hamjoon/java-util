package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.time.Period;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PeriodConversionsTest {

    /** 
     * Verify that a normal Period instance is converted to a map containing the ISO‑8601 string. 
     */
    @Test
    public void testToMapBasic() {
        Period period = Period.of(1, 2, 3);                 // P1Y2M3D
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        assertNotNull("Result map must not be null", result);
        assertThat("Result should contain exactly one entry", result.entrySet(), hasSize(1));
        assertTrue("Result must contain the PERIOD key", result.containsKey(MapConversions.PERIOD));
        assertEquals("Map value must be the period's ISO‑8601 string",
                     period.toString(),
                     result.get(MapConversions.PERIOD));
    }

    /** 
     * Period.ZERO is a valid edge case – its string representation is “P0D”. 
     */
    @Test
    public void testToMapZeroPeriod() {
        Period zero = Period.ZERO;                         // P0D
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> map = PeriodConversions.toMap(zero, converter);

        assertEquals("Map should contain the ISO‑8601 representation of Period.ZERO",
                     "P0D",
                     map.get(MapConversions.PERIOD));
    }

    /** 
     * The Converter argument is not used by the implementation; passing {@code null} must not affect the outcome. 
     */
    @Test
    public void testToMapNullConverter() {
        Period period = Period.ofMonths(5);                // P5M
        Map<String, Object> map = PeriodConversions.toMap(period, null);

        assertEquals("Even with a null converter the map must contain the correct value",
                     period.toString(),
                     map.get(MapConversions.PERIOD));
    }

    /** 
     * Passing {@code null} as the source object should result in a {@link NullPointerException}. 
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullPeriodThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        PeriodConversions.toMap(null, converter);           // should NPE when period.toString() is invoked
    }

    /** 
     * Passing an object that is not a {@link Period} must cause a {@link ClassCastException}. 
     */
    @Test
    public void testToMapInvalidFromThrowsClassCastException() {
        String notAPeriod = "I am not a period";
        Converter converter = new Converter(new ConverterOptions());

        try {
            PeriodConversions.toMap(notAPeriod, converter);
            fail("Expected ClassCastException because the source object is not a Period");
        } catch (ClassCastException e) {
            // Expected – verify that the message mentions the source type
            assertThat(e.getMessage(), containsString("java.lang.String"));
        }
    }

    /** 
     * Verify that the returned map is a {@link java.util.LinkedHashMap} preserving insertion order. 
     * With a single entry the order test is trivial but ensures the concrete implementation. 
     */
    @Test
    public void testReturnedMapImplementation() {
        Period period = Period.ofDays(10);
        Map<String, Object> map = PeriodConversions.toMap(period, null);

        assertTrue("Returned map should be an instance of LinkedHashMap",
                   map instanceof java.util.LinkedHashMap);
    }
}
