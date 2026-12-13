package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Date;

/**
 * Tests for {@link Converter#isConversionSupportedFor(Class, Class)}.
 */
public class Converter_isConversionSupportedFor_6_SDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // ----- Positive cases -------------------------------------------------
        // Direct conversion that the default Converter knows about
        assertTrue("String → Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // Number widening conversion (Integer → Long)
        assertTrue("Integer → Long should be supported",
                converter.isConversionSupportedFor(Integer.class, Long.class));

        // Identity conversion (same source and target)
        assertTrue("String → String (identity) should be supported",
                converter.isConversionSupportedFor(String.class, String.class));

        // Assignable conversion via inheritance / interface (ArrayList → List)
        assertTrue("ArrayList → List should be supported via assignability",
                converter.isConversionSupportedFor(ArrayList.class, List.class));

        // ----- Negative cases -------------------------------------------------
        // No built‑in conversion from String to java.util.Date
        assertFalse("String → Date should NOT be supported",
                converter.isConversionSupportedFor(String.class, Date.class));

        // No conversion from a generic Object to a specific type without a registered converter
        assertFalse("Object → String should NOT be supported",
                converter.isConversionSupportedFor(Object.class, String.class));
    }
}
