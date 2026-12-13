package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CaseInsensitiveMap_get_6_SDUTest {

    @Test
    public void testGet() {
        // ----- Basic case‑insensitive look‑ups -----
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // exact case
        assertEquals(Integer.valueOf(1), map.get("One"));
        assertEquals(Integer.valueOf(2), map.get("TWO"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // different case variations
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(1), map.get("ONE"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(2), map.get("TwO"));
        assertEquals(Integer.valueOf(3), map.get("THREE"));
        assertEquals(Integer.valueOf(3), map.get("ThReE"));

        // ----- Missing and null keys -----
        assertNull("Missing key should return null", map.get("four"));
        assertNull("Null key should return null (no NPE)", map.get(null));

        // ----- Construction from an existing map -----
        Map<String, String> source = Map.of("Name", "John", "AGE", "30");
        CaseInsensitiveMap<String, String> copy = new CaseInsensitiveMap<>(source);

        assertEquals("John", copy.get("name"));
        assertEquals("John", copy.get("NAME"));
        assertEquals("30", copy.get("age"));
        assertEquals("30", copy.get("AgE"));
    }
}
