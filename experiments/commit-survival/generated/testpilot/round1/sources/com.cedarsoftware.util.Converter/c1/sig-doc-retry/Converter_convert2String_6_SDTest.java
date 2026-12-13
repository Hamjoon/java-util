package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class Converter_convert2String_6_SDTest {

    @Test
    public void testConvert2String() {
        // null should become an empty string
        assertEquals("", Converter.convert2String(null));

        // primitive wrapper types
        assertEquals("123", Converter.convert2String(123));
        assertEquals("true", Converter.convert2String(Boolean.TRUE));

        // array conversion – use an Object array (Converter supports Object[] but not primitive arrays)
        Integer[] intArray = new Integer[]{1, 2, 3};
        assertEquals("[1, 2, 3]", Converter.convert2String(intArray));

        // collection conversion – should use collection's toString()
        List<String> list = Arrays.asList("a", "b", "c");
        assertEquals("[a, b, c]", Converter.convert2String(list));

        // map conversion – should use map's toString()
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("{one=1, two=2}", Converter.convert2String(map));

        // custom object with overridden toString()
        class Custom {
            @Override
            public String toString() {
                return "CustomObject";
            }
        }
        Custom custom = new Custom();
        assertEquals("CustomObject", Converter.convert2String(custom));
    }
}
