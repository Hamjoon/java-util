package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_7_SDTest {

    @Test
    public void testAddConversion() {
        // --------------------------------------------------------------------
        // 1. Register a first conversion from String -> Integer
        // --------------------------------------------------------------------
        Convert firstConversion = new Convert() {
            @Override
            public Object convert(Object source, Converter converter) {
                // simple parsing conversion
                return Integer.valueOf((String) source);
            }
        };

        // The map is initially empty for this pair, so the returned previous conversion must be null
        Convert previous = Converter.addConversion(String.class, Integer.class, firstConversion);
        assertNull("No previous conversion should exist for String->Integer", previous);

        // Verify that the newly added conversion is used by the public convert API
        Object result = Converter.convert("42", Integer.class);
        assertEquals("The conversion should parse the string to an Integer", Integer.valueOf(42), result);

        // --------------------------------------------------------------------
        // 2. Register a second conversion for the same source/target pair
        // --------------------------------------------------------------------
        Convert secondConversion = new Convert() {
            @Override
            public Object convert(Object source, Converter converter) {
                // ignore the input and always return 999
                return Integer.valueOf(999);
            }
        };

        // Adding a conversion for an already‑registered pair should return the previous one
        Convert previous2 = Converter.addConversion(String.class, Integer.class, secondConversion);
        assertNotNull("A previous conversion should be returned when overwriting", previous2);
        assertSame("The previous conversion returned must be the first conversion we added", firstConversion, previous2);

        // The new conversion should now be in effect
        Object result2 = Converter.convert("42", Integer.class);
        assertEquals("The second conversion should override the first one", Integer.valueOf(999), result2);

        // The conversion object we received as the previous value must still work as originally defined
        // The Converter instance passed here is not used by our simple conversion, so we can supply a new one.
        Object previousResult = previous2.convert("123", new Converter());
        assertEquals("The previous conversion should still parse the string correctly", Integer.valueOf(123), previousResult);
    }
}
