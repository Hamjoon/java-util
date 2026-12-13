package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Converter_convertToString_7_STest {

    @Test
    public void testConvertToString() {
        // null should stay null
        assertNull(Converter.convertToString(null));

        // primitive wrappers and String
        assertEquals("123", Converter.convertToString(Integer.valueOf(123)));
        assertEquals("true", Converter.convertToString(Boolean.TRUE));
        assertEquals("hello", Converter.convertToString("hello"));

        // array conversion – use an Object array because Converter does not support primitive arrays
        Integer[] intArray = new Integer[]{1, 2, 3};
        String intArrayStr = Converter.convertToString(intArray);
        assertThat(intArrayStr, Matchers.allOf(
                Matchers.startsWith("["),
                Matchers.containsString("1"),
                Matchers.containsString("2"),
                Matchers.containsString("3")
        ));

        // collection conversion – similar loose checks
        List<String> list = Arrays.asList("a", "b", "c");
        String listStr = Converter.convertToString(list);
        assertThat(listStr, Matchers.allOf(
                Matchers.startsWith("["),
                Matchers.containsString("a"),
                Matchers.containsString("b"),
                Matchers.containsString("c")
        ));

        // map conversion – ensure keys and values appear in the string
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 1);
        map.put("y", 2);
        String mapStr = Converter.convertToString(map);
        assertThat(mapStr, Matchers.allOf(
                Matchers.containsString("x"),
                Matchers.containsString("y"),
                Matchers.containsString("1"),
                Matchers.containsString("2")
        ));

        // custom object – should use its toString()
        class Foo {
            @Override
            public String toString() {
                return "FooBar";
            }
        }
        Foo foo = new Foo();
        assertEquals("FooBar", Converter.convertToString(foo));
    }
}
