package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toClass(Object, Converter)}.
 */
public class MapConversions_toClass_32_STest {

    // Simple dummy class used for custom conversion testing
    public static class Dummy {}

    @Test
    public void testToClass() {
        // 1. Passing a Class instance should return the same Class
        Class<?> classFromClass = MapConversions.toClass(java.util.ArrayList.class, null);
        assertEquals(java.util.ArrayList.class, classFromClass);

        // 2. Passing a fully‑qualified class name as a String should resolve to the Class object
        Class<?> classFromString = MapConversions.toClass("java.util.HashMap", null);
        assertEquals(java.util.HashMap.class, classFromString);

        // 3. Passing null should return null (no conversion possible)
        assertNull(MapConversions.toClass(null, null));

        // 4. Passing an arbitrary object with a Converter that knows how to turn it into a Class
        Dummy dummyInstance = new Dummy();
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dummyInstance, Class.class)).thenReturn(Dummy.class);

        Class<?> classFromObject = MapConversions.toClass(dummyInstance, mockConverter);
        assertEquals(Dummy.class, classFromObject);

        // Verify that the mock Converter was actually invoked
        Mockito.verify(mockConverter).convert(dummyInstance, Class.class);
    }
}
