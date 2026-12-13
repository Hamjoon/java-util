package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getSingleValueKey_21_STest {

    @Test
    public void testGetSingleValueKey() {
        // Empty map should return the internal default key (as per CompactMap implementation)
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertEquals("Empty map should return its internal default key", "key", emptyMap.getSingleValueKey());

        // Map with a single entry should return that key
        CompactMap<String, Integer> singleMap = new CompactMap<>();
        singleMap.put("one", 1);
        assertEquals("Single entry map should return its only key", "one", singleMap.getSingleValueKey());

        // Adding a second entry should make the method return null again
        singleMap.put("two", 2);
        assertNull("Map with more than one entry should return null", singleMap.getSingleValueKey());

        // Remove one entry, leaving a single entry again
        singleMap.remove("one");
        assertEquals("After removal, map should again have a single key", "two", singleMap.getSingleValueKey());

        // Test with a null key as the sole entry
        CompactMap<String, Integer> nullKeyMap = new CompactMap<>();
        nullKeyMap.put(null, 42);
        assertNull("Single entry with null key should return null (the key itself is null)", nullKeyMap.getSingleValueKey());

        // Adding another entry makes it null again
        nullKeyMap.put("nonNull", 99);
        assertNull("Map with null key and another entry should still return null", nullKeyMap.getSingleValueKey());
    }
}
