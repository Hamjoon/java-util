package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link StringConversions#asString(Object)}.
 */
public class StringConversions_asString_1_STest {

    @Test
    public void testAsString() {
        // null should stay null
        assertNull(StringConversions.asString(null));

        // simple scalar values use their toString()
        assertEquals("42", StringConversions.asString(Integer.valueOf(42)));
        assertEquals("hello", StringConversions.asString("hello"));

        // primitive array – expected format is the same as java.util.Arrays.toString()
        int[] intArray = {1, 2, 3};
        assertEquals("[1, 2, 3]", StringConversions.asString(intArray));

        // object array – also uses the standard array string representation
        String[] strArray = {"a", "b"};
        assertEquals("[a, b]", StringConversions.asString(strArray));

        // collections – should render like the collection's toString()
        List<String> list = Arrays.asList("x", "y");
        assertEquals("[x, y]", StringConversions.asString(list));

        // maps – should render like the map's toString()
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        assertEquals("{a=1, b=2}", StringConversions.asString(map));

        // custom object – falls back to its own toString()
        Object custom = new Object() {
            @Override
            public String toString() {
                return "CustomObj";
            }
        };
        assertEquals("CustomObj", StringConversions.asString(custom));
    }
}
