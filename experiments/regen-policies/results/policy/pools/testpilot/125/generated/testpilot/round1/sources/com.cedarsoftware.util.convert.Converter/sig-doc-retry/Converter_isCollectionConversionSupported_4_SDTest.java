package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Converter_isCollectionConversionSupported_4_SDTest {

    // Sample enum for EnumSet related tests
    private enum TestEnum { ONE, TWO }

    @Test
    public void testIsCollectionConversionSupported() {
        // The Converter now requires a ConverterOptions instance.
        Converter conv = new Converter(new ConverterOptions());

        // 1. Array -> Collection (List)
        assertTrue("int[] to List should be supported",
                conv.isCollectionConversionSupported(int[].class, List.class));

        // 2. Collection (List) -> Array
        assertTrue("List to String[] should be supported",
                conv.isCollectionConversionSupported(List.class, String[].class));

        // 3. Array -> Array with different component types
        assertTrue("String[] to Integer[] should be supported",
                conv.isCollectionConversionSupported(String[].class, Integer[].class));

        // 4. Collection -> EnumSet (target is specific enum type, not raw EnumSet)
        // The method expects the target to be the enum class itself for EnumSet conversion.
        // Therefore we test that passing the enum class works (conversion to EnumSet of that enum).
        assertTrue("List to TestEnum should be supported (as EnumSet conversion)",
                conv.isCollectionConversionSupported(List.class, TestEnum.class));

        // 5. EnumSet -> Collection (List)
        assertTrue("EnumSet<TestEnum> to List should be supported",
                conv.isCollectionConversionSupported(EnumSet.class, List.class));

        // 6. Unsupported conversion: primitive to non‑collection
        assertFalse("Integer to String should NOT be supported",
                conv.isCollectionConversionSupported(Integer.class, String.class));

        // 7. Unsupported conversion: Collection to unrelated class (Map)
        assertFalse("List to Map should NOT be supported",
                conv.isCollectionConversionSupported(List.class, Map.class));

        // 8. IllegalArgumentException when target is raw EnumSet.class
        try {
            conv.isCollectionConversionSupported(String[].class, EnumSet.class);
            fail("Expected IllegalArgumentException when target is raw EnumSet.class");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 9. Null source or target should be treated as unsupported (no NPE)
        assertFalse("null source type should be unsupported",
                conv.isCollectionConversionSupported(null, List.class));
        assertFalse("null target type should be unsupported",
                conv.isCollectionConversionSupported(List.class, null));
    }
}
