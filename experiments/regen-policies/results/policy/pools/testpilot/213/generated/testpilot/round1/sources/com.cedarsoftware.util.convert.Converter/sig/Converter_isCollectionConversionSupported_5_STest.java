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
        assertFalse(Converter.isCollectionConversionSupported(null, List.class));

        // null target type (should be treated as unsupported)
        assertFalse(Converter.isCollectionConversionSupported(List.class, null));
    }
}
