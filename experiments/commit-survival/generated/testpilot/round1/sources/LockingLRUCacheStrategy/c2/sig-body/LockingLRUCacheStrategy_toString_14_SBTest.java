package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class LockingLRUCacheStrategy_toString_14_SBTest {

    @Test
    public void testToString() {
        // Create an empty cache and verify its string representation
        LockingLRUCacheStrategy<String, Integer> emptyCache = new LockingLRUCacheStrategy<>(5);
        assertEquals("{}", emptyCache.toString());

        // Populate the cache with a few entries
        emptyCache.put("alpha", 1);
        emptyCache.put("beta", 2);
        emptyCache.put("gamma", 3);

        // Obtain the string representation
        String result = emptyCache.toString();

        // Basic structural checks
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));
        // No trailing comma before the closing brace
        assertFalse("Should not contain a trailing comma before the closing brace", result.contains(", }"));

        // Verify that each key/value pair appears exactly once
        assertThat(result, Matchers.containsString("alpha=1"));
        assertThat(result, Matchers.containsString("beta=2"));
        assertThat(result, Matchers.containsString("gamma=3"));

        // Ensure there are exactly three '=' characters (one per entry)
        int equalsCount = result.length() - result.replace("=", "").length();
        assertEquals("There should be exactly three key/value pairs", 3, equalsCount);
    }
}
