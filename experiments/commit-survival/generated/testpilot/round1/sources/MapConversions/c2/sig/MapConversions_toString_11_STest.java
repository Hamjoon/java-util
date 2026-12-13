package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toString(Object, Converter)}.
 */
public class MapConversions_toString_11_STest {

    @Test
    public void testToString() {
        /* -------------------------------------------------
         *  1. Non‑map value – the method must delegate to the
         *     supplied Converter and return whatever the
         *     Converter produces.
         * ------------------------------------------------- */
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(String.class, 42)).thenReturn("converted‑42");

        String nonMapResult = MapConversions.toString(42, mockConverter);
        assertEquals("converted‑42", nonMapResult);
        Mockito.verify(mockConverter).convert(String.class, 42);

        /* -------------------------------------------------
         *  2. Map value – the method must produce a String
         *     representation of the map itself (it does **not**
         *     call the Converter for the map).  The format used
         *     by MapConversions is the same as
         *     StringUtilities.mapToString, i.e. "{k1=v1, k2=v2}".
         * ------------------------------------------------- */
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("alpha", "A");
        map.put("beta", 2);

        // a fresh mock to ensure no interaction occurs for the map case
        Converter mapConverter = Mockito.mock(Converter.class);

        String mapResult = MapConversions.toString(map, mapConverter);
        // Expected format – order is the insertion order of CompactLinkedMap
        assertEquals("{alpha=A, beta=2}", mapResult);
        // No conversion should have been attempted for a Map
        Mockito.verifyZeroInteractions(mapConverter);
    }
}
