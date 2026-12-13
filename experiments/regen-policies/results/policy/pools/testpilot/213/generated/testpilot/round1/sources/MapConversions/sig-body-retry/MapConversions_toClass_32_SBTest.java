package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toClass(Object, Converter)}.
 */
public class MapConversions_toClass_32_SBTest {

    @Test
    public void testToClass() {
        // Arrange – a mock Converter that knows how to turn a class name (String) into a Class object.
        Converter converter = Mockito.mock(Converter.class);

        // The mock converts a fully‑qualified class name (String) to the corresponding Class.
        Mockito.when(converter.convert(Mockito.eq("java.lang.Integer"), Mockito.eq(Class.class)))
               .thenReturn(Integer.class);
        Mockito.when(converter.convert(Mockito.eq("java.lang.Double"), Mockito.eq(Class.class)))
               .thenReturn(Double.class);

        // The mock also returns the same Class when the source is already a Class.
        Mockito.when(converter.convert(Mockito.eq(String.class), Mockito.eq(Class.class)))
               .thenReturn(String.class);
        Mockito.when(converter.convert(Mockito.eq(Integer.class), Mockito.eq(Class.class)))
               .thenReturn(Integer.class);
        Mockito.when(converter.convert(Mockito.eq(Double.class), Mockito.eq(Class.class)))
               .thenReturn(Double.class);

        // 1. Source is already a Class instance.
        Class<?> resultFromClass = MapConversions.toClass(String.class, converter);
        assertEquals("When the source is a Class, the same Class should be returned.", String.class, resultFromClass);

        // 2. Source is a fully‑qualified class name (String).
        Class<?> resultFromString = MapConversions.toClass("java.lang.Integer", converter);
        assertEquals("String class name should be converted to the corresponding Class.", Integer.class, resultFromString);

        // 3. Source is a Map containing a class name under the expected key.
        Map<String, Object> map = new HashMap<>();
        map.put("class", "java.lang.Double");   // the key used by MapConversions (CLASS_KEYS) includes "class"
        Class<?> resultFromMap = MapConversions.toClass(map, converter);
        assertEquals("Map with a 'class' entry should be converted to the corresponding Class.", Double.class, resultFromMap);

        // 4. Source is a Map without a class entry – should return null.
        Map<String, Object> emptyMap = new HashMap<>();
        Class<?> resultFromEmptyMap = MapConversions.toClass(emptyMap, converter);
        assertNull("Map without a class key should result in null.", resultFromEmptyMap);
    }
}
