package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.YearMonth;
import java.util.Map;
import java.util.LinkedHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearMonthConversionsTest {

    /** Basic happy‑path test */
    @Test
    public void testToMapBasic() {
        YearMonth ym = YearMonth.of(2023, 5);
        Converter converter = new Converter(new ConverterOptions());
        Map result = YearMonthConversions.toMap(ym, converter);

        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map implementation should be LinkedHashMap",
                result instanceof LinkedHashMap);
        assertEquals("Key must be the YEAR_MONTH constant",
                YEAR_MONTH, result.keySet().iterator().next());
        assertEquals("Value must be the YearMonth string representation",
                ym.toString(), result.get(YEAR_MONTH));
    }

    /** Converter argument is allowed to be null – it is not used inside the method */
    @Test
    public void testToMapWithNullConverter() {
        YearMonth ym = YearMonth.of(1999, 12);
        Map result = YearMonthConversions.toMap(ym, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ym.toString(), result.get(YEAR_MONTH));
    }

    /** Passing a null YearMonth should raise NPE because the method calls toString() on it */
    @Test(expected = NullPointerException.class)
    public void testToMapNullYearMonth() {
        YearMonthConversions.toMap(null, new Converter(new ConverterOptions()));
    }

    /** Passing an object of the wrong type should raise ClassCastException */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidType() {
        YearMonthConversions.toMap("2023-05", new Converter(new ConverterOptions()));
    }

    /** Verify that the concrete map type is LinkedHashMap (order preservation) */
    @Test
    public void testToMapReturnsLinkedHashMap() {
        YearMonth ym = YearMonth.of(2000, 1);
        Map result = YearMonthConversions.toMap(ym, new Converter(new ConverterOptions()));
        assertTrue("Expected a LinkedHashMap implementation", result instanceof LinkedHashMap);
    }
}
