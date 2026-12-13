package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Set;
import java.sql.Timestamp;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_6_SBDUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Converter no longer has a no‑arg constructor; it requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct simple conversion that is known to be supported (String → Integer)
        assertTrue("String → Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // 2. Conversions involving collections are not considered simple type conversions
        assertFalse("List → Set should NOT be supported as a simple type conversion",
                converter.isSimpleTypeConversionSupported(List.class, Set.class));

        // 3. Conversions involving arrays are also excluded
        assertFalse("String[] → Integer[] should NOT be supported as a simple type conversion",
                converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));

        // 4. Special handling when source is Number.class (delegates via Long)
        assertTrue("Number → Integer should be supported via the Number special case",
                converter.isSimpleTypeConversionSupported(Number.class, Integer.class));

        // 5. Inheritance‑based lookup: Timestamp extends Date, and Date → Long is supported
        assertTrue("Timestamp → Long should be supported via inheritance lookup",
                converter.isSimpleTypeConversionSupported(Timestamp.class, Long.class));
    }
}
