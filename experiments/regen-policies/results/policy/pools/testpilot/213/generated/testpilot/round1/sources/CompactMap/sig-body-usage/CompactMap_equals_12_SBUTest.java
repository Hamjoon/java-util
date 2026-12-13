package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_equals_12_SBUTest {

    @Test
    public void testEquals() {
        // 1. Reflexive – a map must equal itself
        CompactMap<String, Integer> self = new CompactMap<>();
        self.put("one", 1);
        assertTrue("CompactMap should be equal to itself", self.equals(self));

        // 2. Non‑Map argument – must return false
        assertFalse("CompactMap should not be equal to a non‑Map object",
                self.equals("not a map"));

        // 3. Different size – must return false
        Map<String, Integer> smaller = new HashMap<>();
        smaller.put("one", 1);               // same entry as self
        smaller.put("two", 2);               // extra entry
        assertFalse("CompactMap with size 1 must not equal a map with size 2",
                self.equals(smaller));

        // 4. Size == 1 – entrySet comparison path
        Map<String, Integer> singleton = Collections.singletonMap("one", 1);
        assertTrue("CompactMap with a single entry should equal an equivalent singleton map",
                self.equals(singleton));
        assertTrue("Equality must be symmetric", singleton.equals(self));

        // 5. Empty map – EMPTY_MAP branch
        CompactMap<String, Integer> emptyCompact = new CompactMap<>();
        Map<String, Integer> emptyHash = new HashMap<>();
        assertTrue("Empty CompactMap must equal an empty HashMap", emptyCompact.equals(emptyHash));
        assertTrue("Equality must be symmetric for empty maps", emptyHash.equals(emptyCompact));

        // 6. Larger map – triggers the internal Map (val instanceof Map) branch
        CompactMap<String, Integer> largeCompact = new CompactMap<>();
        Map<String, Integer> largeHash = new HashMap<>();
        for (int i = 0```java
package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_equals_12_SBUTest {

    @Test
    public void testEquals() {
        // 1. Reflexive – a map must equal itself
        CompactMap<String, Integer> self = new CompactMap<>();
        self.put("one", 1);
        assertTrue("CompactMap should be equal to itself", self.equals(self));

        // 2. Non‑Map argument – must return false
        assertFalse("CompactMap should not be equal to a non‑Map object",
                self.equals("not a map"));

        // 3. Different size – must return false
        Map<String, Integer> smaller = new HashMap<>();
        smaller.put("one", 1);               // same entry as self
        smaller.put("two", 2);               // extra entry
        assertFalse("CompactMap with size 1 must not equal a map with size 2",
                self.equals(smaller));

        // 4. Size == 1 – entrySet comparison path
        Map<String, Integer> singleton = Collections.singletonMap("one", 1);
        assertTrue("CompactMap with a single entry should equal an equivalent singleton map",
                self.equals(singleton));
        assertTrue("Equality must be symmetric", singleton.equals(self));

        // 5. Empty map – EMPTY_MAP branch
        CompactMap<String, Integer> emptyCompact = new CompactMap<>();
        Map<String, Integer> emptyHash = new HashMap<>();
        assertTrue("Empty CompactMap must equal an empty HashMap", emptyCompact.equals(emptyHash));
        assertTrue("Equality must be symmetric for empty maps", emptyHash.equals(emptyCompact));

        // 6. Larger map – triggers the internal Map (val instanceof Map) branch
        CompactMap<String, Integer> largeCompact = new CompactMap<>();
        Map<String, Integer> largeHash = new HashMap<>();
        for (int i = 0; i < 20; i++) {
            String key = "k" + i;
            Integer value = i;
            largeCompact.put(key, value);
            largeHash.put(key, value);
        }
        assertTrue("CompactMap that has switched to internal Map should equal an equivalent HashMap",
                largeCompact.equals(largeHash));
        assertTrue("Equality must be symmetric for large maps", largeHash.equals(largeCompact));

        // 7. Null values handling – both maps contain a null value for the same key
        CompactMap<String, String> nullCompact = new CompactMap<>();
        nullCompact.put("nullKey", null);
        Map<String, String> nullHash = new HashMap<>();
        nullHash.put("nullKey", null);
        assertTrue("CompactMap with a null value should equal a map with the same null value",
                nullCompact.equals(nullHash));
        assertTrue("Equality must be symmetric when null values are present",
                nullHash.equals(nullCompact));
    }
}
