package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code MapConversions#toClass(Object, Converter)} method.
 * The method is a thin wrapper around {@code fromMap(..., Class.class)} and should
 * delegate the conversion to the supplied {@link Converter}.
 *
 * The {@link MapConversions} implementation expects the map to contain either a
 * {@code "value"} or {@code "_v"} key when converting to {@code Class}.  The test
 * therefore supplies a map with the required {@code "value"} key.
 */
public class MapConversions_toClass_30_SBTest {

    @Test
    public void testToClass() {
        // Arrange: create a map that contains the required key for class conversion.
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("value", "java.lang.String");   // the key expected by MapConversions

        // Use a real Converter instance – the conversion logic is exercised,
        // not a mocked one.
        Converter converter = new Converter();

        // Act: invoke the method under test.
        Class<?> result = MapConversions.toClass(map, converter);

        // Assert: the result should be the Class object for java.lang.String.
        assertEquals(String.class, result);
    }
}
