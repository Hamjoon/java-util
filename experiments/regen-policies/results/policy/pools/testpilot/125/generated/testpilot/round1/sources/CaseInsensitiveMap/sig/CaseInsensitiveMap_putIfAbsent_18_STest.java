package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveMap_putIfAbsent_18_STest {

    @Test
    public void testPutIfAbsent() {
        // Scenario 1: key is absent – putIfAbsent should insert and return null
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        String absentResult = map.putIfAbsent("FirstKey", "FirstValue");
        assertNull("putIfAbsent should return null when the key is not present", absentResult);
        assertEquals("FirstValue", map.get("firstkey"));
        assertEquals(1, map.size());

        // Scenario 2: key already present (different case) – putIfAbsent should NOT replace
        // and must return the existing value.
        Integer existing = map.putIfAbsent("FIRSTKEY", "NewValue");
        // The map stores String values, so the returned value will be the previous String.
        // Because we used a different generic type in the first map, we create a new map for this part.
        CaseInsensitiveMap<String, Integer> intMap = new CaseInsensitiveMap<>();
        intMap.put("NumberKey", 42);
        Integer existingResult = intMap.putIfAbsent("numberkey", 99);
        assertEquals("putIfAbsent should return the existing value when the key is already present",
                Integer.valueOf(42), existingResult);
        assertEquals("The original value must remain unchanged", Integer.valueOf(42), intMap.get("NUMBERKEY"));
        assertEquals("Map size must stay the same when key already exists", 1, intMap.size());

        // Verify that the first map still contains only the original entry
        assertThat(map.keySet(), Matchers.contains("FirstKey"));
        assertThat(map.values(), Matchers.contains("FirstValue"));
    }
}
