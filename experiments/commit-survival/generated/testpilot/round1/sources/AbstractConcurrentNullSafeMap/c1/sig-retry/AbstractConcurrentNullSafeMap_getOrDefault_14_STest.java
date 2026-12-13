package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;   // concrete implementation
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#getOrDefault(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_getOrDefault_14_STest {

    @Test
    public void testGetOrDefault() {
        // Use a concrete implementation of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeMap<>();

        // Populate the map with a known entry.
        map.put("present", 42);

        // 1. Existing key – should return the associated value, ignoring the supplied default.
        Integer resultPresent = map.getOrDefault("present", 99);
        assertThat("Value for existing key should be returned", resultPresent, is(42));

        // 2. Missing key – should return the supplied default.
        Integer resultMissing = map.getOrDefault("absent", 99);
        assertThat("Default value should be returned for missing key", resultMissing, is(99));

        // 3. Default value is null – should return null when the key is absent.
        Integer resultNullDefault = map.getOrDefault("anotherAbsent", null);
        assertThat("Null default should be returned for missing key", resultNullDefault, nullValue());

        // 4. Null key – the map is null‑safe, so it should behave like a missing key and return the default.
        Integer resultNullKey = map.getOrDefault(null, 123);
        assertThat("Default should be returned for null key", resultNullKey, is(123));
    }
}
