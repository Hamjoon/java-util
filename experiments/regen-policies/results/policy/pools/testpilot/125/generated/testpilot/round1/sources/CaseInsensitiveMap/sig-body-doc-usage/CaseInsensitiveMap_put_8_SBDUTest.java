package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveMap_put_8_SBDUTest {

    @Test
    public void testPut() {
        // --- String keys are case‑insensitive ---
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // first insertion returns null (no previous value)
        String previous = map.put("Key", "Value1");
        assertNull("First put should return null", previous);
        assertEquals("Value1", map.get("key"));
        assertEquals("Value1", map.get("KEY"));

        // second insertion with a different case overwrites the previous entry
        previous = map.put("kEy", "Value2");
        assertEquals("Previous value should be 'Value1'", "Value1", previous);
        assertEquals("Value2", map.get("key"));
        assertEquals("Value2", map.get("KEY"));

        // --- Non‑String keys are compared normally ---
        CaseInsensitiveMap<Object, String> mixed = new CaseInsensitiveMap<>();

        // Integer key behaves like a normal map entry
        mixed.put(123, "Number");
        assertEquals("Number", mixed.get(123));
        assertNull("String '123' should not match integer key 123", mixed.get("123"));

        // String keys remain case‑insensitive even in a mixed‑type map
        mixed.put("Name", "John");
        assertEquals("John", mixed.get("name"));
        mixed.put("NAME", "Jane");
        assertEquals("Jane", mixed.get("NaMe"));
    }
}
