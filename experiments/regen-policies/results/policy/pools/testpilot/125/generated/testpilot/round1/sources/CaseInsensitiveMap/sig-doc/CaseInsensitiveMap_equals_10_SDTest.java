package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#equals(Object)}.
 */
public class CaseInsensitiveMap_equals_10_SDTest {

    @Test
    public void testEquals() {
        // 1. Equality with another CaseInsensitiveMap having keys that differ only by case
        CaseInsensitiveMap<String, Integer> mapA = new CaseInsensitiveMap<>();
        mapA.put("Foo", 1);
        mapA.put("Bar", 2);

        CaseInsensitiveMap<String, Integer> mapB = new CaseInsensitiveMap<>();
        mapB.put("foo", 1);   // different case
        mapB.put("BAR", 2);   // different case

        assertTrue("Maps with case‑insensitive matching keys should be equal", mapA.equals(mapB));
        assertTrue("Equality should be symmetric", mapB.equals(mapA));

        // 2. Inequality when a value differs
        CaseInsensitiveMap<String, Integer> mapC = new CaseInsensitiveMap<>();
        mapC.put("foo", 99); // different value
        mapC.put("bar", 2);
        assertFalse("Maps with different values should not be equal", mapA.equals(mapC));

        // 3. Inequality when an extra key is present
        CaseInsensitiveMap<String, Integer> mapD = new CaseInsensitiveMap<>();
        mapD.putAll(mapA);
        mapD.put("baz", 3);
        assertFalse("Maps with different key sets should not be equal", mapA.equals(mapD));

        // 4. Equality with a plain HashMap that uses the same logical keys (case‑insensitive)
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("FOO", 1);
        hashMap.put("bar", 2);
        assertTrue("CaseInsensitiveMap should be equal to a regular Map with matching keys ignoring case",
                mapA.equals(hashMap));
        assertTrue("Equality should be symmetric with a regular Map", hashMap.equals(mapA));

        // 5. Comparison with null and unrelated types
        assertFalse("Map should not be equal to null", mapA.equals(null));
        assertFalse("Map should not be equal to an object of a different class", mapA.equals("some string"));

        // 6. Reflexivity
        assertTrue("Map should be equal to itself (reflexivity)", mapA.equals(mapA));
    }
}
