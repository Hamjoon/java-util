package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

/**
 * Tests the {@code MapConversions#toString(Object, Converter)} method.
 *
 * The original test expected the method to render a map as a comma‑separated list of
 * {@code key=value} pairs.  In the current implementation {@code MapConversions.toString}
 * only converts a map to a {@code String} when the map contains a special entry named
 * {@code "value"} (or {@code "_v"}).  If that entry is missing an {@link IllegalArgumentException}
 * is thrown.  This test class validates both behaviours.
 */
public class MapConversions_toString_11_SBTest {

    /**
     * Verify that a map without the required {@code "value"} (or {@code "_v"}) key
     * triggers the expected exception.
     */
    @Test
    public void testToString_requiresValueKey() {
        // Arrange – a map that does NOT contain the required key.
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", null);

        // Mock Converter – simply returns the object's {@code toString()}.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? null : arg.toString();
               });

        // Act & Assert – the conversion must fail with IllegalArgumentException.
        assertThrows(IllegalArgumentException.class,
                     () -> MapConversions.toString(map, converter));
    }

    /**
     * Verify the successful conversion when the map contains the required {@code "value"} key.
     */
    @Test
    public void testToString_withValueKey() {
        // Arrange – a map that contains the special key.
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("value", "expectedString");

        // Mock Converter – returns the object's {@code toString()}.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? null : arg.toString();
               });

        // Act – invoke the method under test.
        String result = MapConversions.toString(map, converter);

        // Assert – the returned string should be the value associated with the "value" key.
        assertEquals("expectedString", result);
    }
}
