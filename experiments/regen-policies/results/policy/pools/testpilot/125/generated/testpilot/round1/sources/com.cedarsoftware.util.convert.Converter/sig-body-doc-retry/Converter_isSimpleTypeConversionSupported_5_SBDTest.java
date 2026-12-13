package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Set;
import java.util.Collection;

public class Converter_isSimpleTypeConversionSupported_5_SBDTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // The Converter class requires a ConverterOptions instance; use the default options.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Simple non‑collection conversion should be supported (String → Integer)
        assertTrue("String → Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // 2. Any array type should be rejected regardless of target
        assertFalse("String[] → Integer should NOT be supported (source is array)",
                converter.isSimpleTypeConversionSupported(String[].class, Integer.class));
        assertFalse("String → Integer[] should NOT be supported (target is array)",
                converter.isSimpleTypeConversionSupported(String.class, Integer[].class));

        // 3. Any collection type should be rejected regardless of target
        assertFalse("List → Set should NOT be supported (both are collections)",
                converter.isSimpleTypeConversionSupported(List.class, Set.class));
        assertFalse("String → Collection should NOT be supported (target is collection)",
                converter.isSimpleTypeConversionSupported(String.class, Collection.class));

        // 4. Special handling for Number.class as source:
        //    It delegates to Long → target conversion.
        //    Long → Integer is a known conversion, so Number → Integer should be true.
        assertTrue("Number → Integer should be supported via Long → Integer delegation",
                converter.isSimpleTypeConversionSupported(Number.class, Integer.class));

        //    Long → String is not a standard conversion, so Number → String should be false.
        assertFalse("Number → String should NOT be supported (Long → String not defined)",
                converter.isSimpleTypeConversionSupported(Number.class, String.class));
    }
}
