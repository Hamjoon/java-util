package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Converter_isCollectionConversionSupported_5_SDTest {

    private enum MyEnum { A, B, C }

    @Test
    public void testIsCollectionConversionSupported() {
        // -----------------------------------------------------------------
        // Positive cases – conversions that should be reported as supported
        // -----------------------------------------------------------------
        // Array -> Collection
        assertTrue("String[] to List should be supported",
                Converter.isCollectionConversionSupported(String[].class, List.class));

        // Collection -> Array
        assertTrue("List to Integer[] should be supported",
                Converter.isCollectionConversionSupported(List.class, Integer[].class));

        // Array -> Array (different component types)
        assertTrue("Integer[] to Double[] should be supported",
                Converter.isCollectionConversionSupported(Integer[].class, Double[].class));

        // EnumSet -> Array
        assertTrue("EnumSet to MyEnum[] should be supported",
                Converter.isCollectionConversionSupported(EnumSet.class, MyEnum[].class));

        // EnumSet -> Collection
        assertTrue("EnumSet to Set should be supported",
                Converter.isCollectionConversionSupported(EnumSet.class, Set.class));

        // -----------------------------------------------------------------
        // Negative cases – conversions that should NOT be supported
        // -----------------------------------------------------------------
        // Simple type -> Collection (no array/enum involvement)
        assertFalse("String to List should NOT be supported",
                Converter.isCollectionConversionSupported(String.class, List.class));

        // Collection -> Collection (no array/enum involvement)
        assertFalse("List to Set should NOT be supported",
                Converter.isCollectionConversionSupported(List.class, Set.class));

        // Array -> non‑collection type
        assertFalse("String[] to Integer should NOT be supported",
                Converter.isCollectionConversionSupported(String[].class, Integer.class));

        // -----------------------------------------------------------------
        // IllegalArgumentException case – target is raw EnumSet.class
        // -----------------------------------------------------------------
        try {
            Converter.isCollectionConversionSupported(MyEnum[].class, EnumSet.class);
            fail("Calling with target EnumSet.class should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
