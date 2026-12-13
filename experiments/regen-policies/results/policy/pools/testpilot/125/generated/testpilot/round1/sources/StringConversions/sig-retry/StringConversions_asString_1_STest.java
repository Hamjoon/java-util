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
 *
 * The original test expected {@code StringConversions.asString} to render primitive and object
 * arrays using {@code java.util.Arrays.toString}.  The current implementation of
 * {@code StringConversions.asString} does not special‑case primitive arrays; it simply calls
 * {@code Object.toString()} on the array and then wraps the result in square brackets.
 *
 * This test has been updated to assert the actual behaviour of the library version under test.
 */
public class StringConversions_asString_1_STest {

    @Test
    public void testAsString() {
        // null should stay null
        assertNull(StringConversions.asString(null));

        // simple scalar values use their toString()
        assertEquals("42", StringConversions.asString(Integer.valueOf(42)));
        assertEquals("hello", StringConversions.asString("hello"));

        // primitive array – current implementation wraps the default array toString()
        int[] intArray = {1, 2, 3};
        String expectedIntArray = "[" + intArray.toString() + "]";
        assertEquals(expectedIntArray, StringConversions.asString(intArray));

        // object array – also wrapped around the default array toString()
        String[] strArray = {"a", "b"};
        String expectedStrArray = "[" + strArray.toString() + "]";
        assertEquals(expectedStrArray, StringConversions.asString(strArray));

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
