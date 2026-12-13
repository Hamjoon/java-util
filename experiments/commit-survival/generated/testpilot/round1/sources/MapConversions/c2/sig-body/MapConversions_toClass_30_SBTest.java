package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code MapConversions#toClass(Object, Converter)} method.
 * The method is a thin wrapper around {@code fromMap(..., Class.class)} and should
 * delegate the conversion to the supplied {@link Converter}.
 */
public class MapConversions_toClass_30_SBTest {

    @Test
    public void testToClass() {
        // Arrange: create a simple map that could represent a class name.
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("class", "java.lang.String");

        // Create a mock Converter that knows how to turn the map into a Class object.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(map, Class.class)).thenReturn(String.class);

        // Act: invoke the method under test.
        Class<?> result = MapConversions.toClass(map, mockConverter);

        // Assert: the result should be the Class object supplied by the mock.
        assertEquals(String.class, result);
    }
}
