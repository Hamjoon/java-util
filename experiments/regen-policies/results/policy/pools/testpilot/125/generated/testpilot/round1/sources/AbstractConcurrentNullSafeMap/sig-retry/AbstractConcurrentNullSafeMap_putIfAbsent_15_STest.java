package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_putIfAbsent_15_STest {

    @Test
    public void testPutIfAbsent() {
        // Create a concrete instance of the abstract map using an anonymous subclass.
        // The AbstractConcurrentNullSafeMap constructor requires a backing ConcurrentMap,
        // so we provide a fresh ConcurrentHashMap instance.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<String, String>()) {};

        // 1. The map is initially empty; putIfAbsent should return null and store the value.
        String firstResult = map.putIfAbsent("key1", "value1");
        assertNull("When the key is absent, putIfAbsent must return null", firstResult);
        assertEquals("value1", map.get("key1"));

        // 2. Calling putIfAbsent again with the same key must return the existing value
        //    and must NOT replace the stored value.
        String secondResult = map.putIfAbsent("key1", "value2");
        assertEquals("When the key is present, putIfAbsent must return the existing value",
                     "value1", secondResult);
        assertEquals("The original value must remain unchanged after a failed putIfAbsent",
                     "value1", map.get("key1"));

        // 3. A different key behaves independently.
        String thirdResult = map.putIfAbsent("key2", "valueA");
        assertNull("A new key should again cause putIfAbsent to return null", thirdResult);
        assertEquals("valueA", map.get("key2"));
    }
}
