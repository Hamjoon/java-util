package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link Converter#convert2String(Object)}.
 */
public class Converter_convert2String_7_STest {

    @Test
    public void testConvert2String() {
        // null should become an empty string (as per current Converter implementation)
        assertEquals("", Converter.convert2String(null));

        // primitive wrapper – should be the plain number as a string
        assertEquals("123", Converter.convert2String(Integer.valueOf(123)));

        // String – JSON representation includes surrounding quotes and escaped characters
        assertEquals("\"abc\"", Converter.convert2String("abc"));
        assertEquals("\"a\\\"b\"", Converter.convert2String("a\"b")); // quote escaping

        // int array – JSON array representation
        int[] intArray = new int[]{1, 2, 3};
        assertEquals("[1,2,3]", Converter.convert2String(intArray));

        // Map – JSON object representation (order of entries is not guaranteed)
        Map<String, Object> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", "two");
        String json = Converter.convert2String(map);
        // The result must contain both key/value pairs and be a valid JSON object
        assertThat(json, allOf(
                startsWith("{"),
                endsWith("}"),
                containsString("\"a\":1"),
                containsString("\"b\":\"two\"")
        ));
    }
}
