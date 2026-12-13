package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_addConversion_10_SBDTest {

    @Test
    public void testAddConversion() {
        // -----------------------------------------------------------------
        // Ensure a clean state – clear the internal USER_DB cache if possible
        // -----------------------------------------------------------------
        try {
            java.lang.reflect.Field dbField = Converter.class.getDeclaredField("USER_DB");
            dbField.setAccessible(true);
            @SuppressWarnings("unchecked")
            LRUCache<?, ?> cache = (LRUCache<?, ?>) dbField.get(null);
            cache.clear();
        } catch (Exception ignored) {
            // If the field cannot be accessed we simply continue; the test will still
            // verify functional behaviour of addConversion.
        }

        // --------------------------------------------------------------
        // 1. Add a conversion and verify that the previous value is null
        // --------------------------------------------------------------
        Convert<String> first = src -> "first:" + src;
        Convert<?> previous = Converter.addConversion(Integer.class, String.class, first);
        assertNull("The first addition should return null because no prior conversion existed", previous);

        // --------------------------------------------------------------
        // 2. Add another conversion for the same source/target pair
        //    – the method must return the previously stored conversion
        // --------------------------------------------------------------
        Convert<String> second = src -> "second:" + src;
        Convert<?> returned = Converter.addConversion(Integer.class, String.class, second);
        assertNotNull("The second addition should return the previously stored conversion", returned);
        assertSame("The returned conversion must be the first one that was stored", first, returned);

        // --------------------------------------------------------------
        // 3. Verify that the new conversion function is now used
        // --------------------------------------------------------------
        String converted = Converter.convert(5, String.class);
        assertEquals("second:5", converted);

        // --------------------------------------------------------------
        // 4. Verify primitive‑to‑wrapper handling
        //    (int.class should be mapped to Integer.class internally)
        // --------------------------------------------------------------
        Convert<Double> primConv = src -> 3.14;
        Converter.addConversion(int.class, Double.class, primConv);
        Double result = Converter.convert(7, Double.class);
        assertEquals(Double.valueOf(3.14), result);
    }
}
