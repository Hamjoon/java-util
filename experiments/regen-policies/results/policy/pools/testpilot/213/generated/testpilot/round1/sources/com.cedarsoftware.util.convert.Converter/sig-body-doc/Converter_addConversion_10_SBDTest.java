package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests the {@code Converter.addConversion} method.
 */
public class Converter_addConversion_10_SBDTest {

    @Test
    public void testAddConversion() {
        // -----------------------------------------------------------------
        // 1. Add a conversion from Integer -> String and verify it works.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<String> firstConvert = mock(Convert.class);
        when(firstConvert.convert(any())).thenReturn("first");

        // The map should be empty for this pair, so the returned previous conversion is null.
        Convert<?> previous1 = Converter.addConversion(Integer.class, String.class, firstConvert);
        assertNull("No previous conversion should exist for Integer->String", previous1);

        // Verify that the conversion is actually used by the Converter.
        Object result1 = Converter.convert(42, String.class);
        assertEquals("first", result1);

        // -----------------------------------------------------------------
        // 2. Add a second conversion for the same source/target pair.
        //    The method must return the first conversion and overwrite it.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<String> secondConvert = mock(Convert.class);
        when(secondConvert.convert(any())).thenReturn("second");

        Convert<?> previous2 = Converter.addConversion(Integer.class, String.class, secondConvert);
        assertSame("addConversion should return the previously registered conversion", firstConvert, previous2);

        // The new conversion must now be used.
        Object result2 = Converter.convert(99, String.class);
        assertEquals("second", result2);

        // -----------------------------------------------------------------
        // 3. Verify that primitive source types are automatically mapped to
        //    their wrapper equivalents.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<String> intConvert = mock(Convert.class);
        when(intConvert.convert(any())).thenReturn("int");

        // Adding a conversion for the primitive int type.
        Convert<?> previous3 = Converter.addConversion(int.class, String.class, intConvert);
        assertNull("No previous conversion should exist for int->String (wrapper handling)", previous3);

        // Converting an Integer (autoboxed) should hit the primitive‑wrapper conversion.
        Object result3 = Converter.convert(7, String.class);
        assertEquals("int", result3);
    }
}
