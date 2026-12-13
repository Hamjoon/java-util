package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerKey_11_SBTest {

    @Test
    public void testLowerKey() {
        // Create a null‑safe concurrent navigable map and populate it.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        // Insert a null key (allowed by the wrapper) and a few regular keys.
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // lowerKey for the smallest non‑null key should be the null key (unmasked back to null).
        assertNull("lowerKey(\"a\") should return null because the null key is the immediate predecessor",
                map.lowerKey("a"));

        // lowerKey for a middle key should return the previous key.
        assertEquals("lowerKey(\"b\") should return \"a\"",
                "a", map.lowerKey("b"));

        // lowerKey for the highest key should return the next lower key.
        assertEquals("lowerKey(\"c\") should return \"b\"",
                "b", map.lowerKey("c"));

        // lowerKey for the exact null key should return the greatest existing key,
        // because the null sentinel is treated as the highest key in the ordering.
        assertEquals("lowerKey(null) should return \"c\" because the null sentinel is the highest key",
                "c", map.lowerKey(null));

        // lowerKey for a key that does not exist but falls between existing keys.
        assertEquals("lowerKey(\"bb\") should return \"b\" (the greatest key less than \"bb\")",
                "b", map.lowerKey("bb"));

        // lowerKey for a key smaller than any existing non‑null key (but greater than null) should be null.
        // Since the null sentinel is the highest key, there is no key lower than "0" other than the null sentinel,
        // which is unmasked back to null.
        assertNull("lowerKey(\"0\") should return null because the only lower key is the null sentinel, which is unmasked to null",
                map.lowerKey("0"));
    }
}
