package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link Converter#convertToString(Object)}.
 */
public class Converter_convertToString_7_SDTest {

    @Test
    public void testConvertToString() {
        // null should stay null
        assertNull("null input must return null", Converter.convertToString(null));

        // Simple scalar types
        assertEquals("String should be unchanged",
                "hello world",
                Converter.convertToString("hello world"));

        assertEquals("Integer should be converted via toString",
                "123",
                Converter.convertToString(Integer.valueOf(123)));

        assertEquals("Boolean should be converted via toString",
                "true",
                Converter.convertToString(Boolean.TRUE));

        // Array handling – use an Object array (Integer[]) because primitive arrays are not supported
        Integer[] intArray = new Integer[]{1, 2, 3};
        assertEquals("Integer[] should be rendered like Arrays.toString",
                Arrays.toString(intArray),
                Converter.convertToString(intArray));

        // Collection handling – expect the collection's own toString representation
        List<String> list = Arrays.asList("alpha", "beta");
        assertEquals("List should be rendered using its toString",
                list.toString(),
                Converter.convertToString(list));

        // Map handling – expect the map's own toString representation
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should be rendered using its toString",
                map.toString(),
                Converter.convertToString(map));

        // Custom object with overridden toString
        class Custom {
            @Override
            public String toString() {
                return "CustomObjectRepresentation";
            }
        }
        Custom custom = new Custom();
        assertEquals("Custom object's toString should be used",
                custom.toString(),
                Converter.convertToString(custom));
    }
}
