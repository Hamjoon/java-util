package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toClass(Object, Converter)}.
 *
 * The original test attempted to pass a {@code Class} and a {@code String}
 * directly to {@code MapConversions.toClass}.  The current implementation
 * expects the first argument to be a {@code Map} (or {@code null}) and
 * therefore casts it to {@code Map} without an {@code instanceof} check.
 * Passing a {@code Class} caused a {@code ClassCastException}.  This
 * revised test supplies a {@code Map} containing the class information,
 * which matches the method’s contract, and also verifies conversion via a
 * mocked {@link Converter}.
 */
public class MapConversions_toClass_32_STest {

    // Simple dummy class used for custom conversion testing
    public static class Dummy {}

    @Test
    public void testToClassFromMap() {
        // 1. Passing a Map with a "class" entry containing a fully‑qualified name
        Map<String, Object> mapWithClassName = new HashMap<>();
        mapWithClassName.put("class", "java.util.ArrayList");
        Class<?> classFromMapName = MapConversions.toClass(mapWithClassName, null);
        assertEquals(java.util.ArrayList.class, classFromMapName);

        // 2. Passing a Map with a "class" entry containing a Class object directly
        Map<String, Object> mapWithClassObject = new HashMap<>();
        mapWithClassObject.put("class", java.util.HashMap.class);
        Class<?> classFromMapObject = MapConversions.toClass(mapWithClassObject, null);
        assertEquals(java.util.HashMap.class, classFromMapObject);
    }

    @Test
    public void testToClassNull() {
        // 3. Passing null should return null (no conversion possible)
        assertNull(MapConversions.toClass(null, null));
    }

    @Test
    public void testToClassWithConverter() {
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
