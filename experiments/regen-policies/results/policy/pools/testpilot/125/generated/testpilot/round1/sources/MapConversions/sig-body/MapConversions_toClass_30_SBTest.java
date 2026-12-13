package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toClass(Object, Converter)}.
 */
public class MapConversions_toClass_30_SBTest {

    /**
     * Simple {@link Converter} implementation that knows how to turn a
     * fully‑qualified class name (String) into a {@link Class} object.
     */
    private static class SimpleConverter implements Converter {
        @Override
        public Object convert(Object from, Class<?> toClass) {
            if (toClass == Class.class && from instanceof String) {
                try {
                    return Class.forName((String) from);
                } catch (ClassNotFoundException e) {
                    throw new IllegalArgumentException(e);
                }
            }
            // fallback – return the source unchanged (covers the case where
            // the source is already a Class instance)
            return from;
        }
    }

    @Test
    public void testToClass() {
        Converter converter = new SimpleConverter();

        // 1. Convert a map that contains a class name string.
        Map<String, Object> map = new CompactMap<>();
        map.put("class", "java.lang.Integer");
        Class<?> resultFromMap = MapConversions.toClass(map, converter);
        assertEquals("Map with key \"class\" should be converted to Integer.class",
                     Integer.class, resultFromMap);

        // 2. Pass a Class object directly – it should be returned unchanged.
        Class<?> resultFromClass = MapConversions.toClass(Double.class, converter);
        assertEquals("Passing a Class directly should return the same Class object",
                     Double.class, resultFromClass);
    }
}
