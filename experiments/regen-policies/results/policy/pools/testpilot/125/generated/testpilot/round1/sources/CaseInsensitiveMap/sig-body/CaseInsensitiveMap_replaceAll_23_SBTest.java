package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;
import java.util.*;

public class CaseInsensitiveMap_replaceAll_23_SBTest {

    @Test
    public void testReplaceAll() {
        // Arrange: create a case‑insensitive map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);
        map.put("bAr", 2);

        // Act: replace all values while capturing the keys the function receives
        List<String> seenKeys = new ArrayList<>();
        BiFunction<String, Integer, Integer> replacer = (k, v) -> {
            seenKeys.add(k);          // record the key supplied to the function
            return v * 10;            // transform the value
        };
        map.replaceAll(replacer);

        // Assert: values have been transformed
        assertEquals(Integer.valueOf(10), map.get("foo")); // case‑insensitive lookup
        assertEquals(Integer.valueOf(20), map.get("BAR"));

        // Assert: the function received the original (preserved‑case) keys
        List<String> expectedKeys = Arrays.asList("Foo", "bAr");
        Collections.sort(seenKeys);
        Collections.sort(expectedKeys);
        assertEquals(expectedKeys, seenKeys);
    }
}
