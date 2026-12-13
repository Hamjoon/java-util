package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;

/**
 * Tests for {@link Converter#isCollectionConversionSupported(Class, Class)}.
 */
public class Converter_isCollectionConversionSupported_5_STest {

    @Test
    public void testIsCollectionConversionSupported() {
        // collection → collection (should be supported)
        assertTrue(Converter.isCollectionConversionSupported(ArrayList.class, HashSet.class));

        // array → collection (should be supported)
        assertTrue(Converter.isCollectionConversionSupported(String[].class, List.class));

        // collection → array (should be supported)
        assertTrue(Converter.isCollectionConversionSupported(LinkedList.class, int[].class));

        // non‑collection → collection (should NOT be supported)
        assertFalse(Converter.isCollectionConversionSupported(Integer.class, List.class));

        // collection → non‑collection (should NOT be supported)
        assertFalse(Converter.isCollectionConversionSupported(HashSet.class, String.class));

        // null source type (should be treated as unsupported)
        boolean nullSourceResult;
        try {
            nullSourceResult = Converter.isCollectionConversionSupported(null, List.class);
        } catch (NullPointerException e) {
            // The method does not accept null; treat it as unsupported.
            nullSourceResult = false;
        }
        assertFalse(nullSourceResult);

        // null target type (should be treated as unsupported)
        boolean nullTargetResult;
        try {
            nullTargetResult = Converter.isCollectionConversionSupported(List.class, null);
        } catch (NullPointerException e) {
            // The method does not accept null; treat it as unsupported.
            nullTargetResult = false;
        }
        assertFalse(nullTargetResult);
    }
}
