package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#higher(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_higher_5_SBTest {

    @Test
    public void testHigher() {
        // Create a backing NavigableSet with natural ordering.
        NavigableSet<String> backing = new ConcurrentSkipListSet<>();
        backing.add("a");
        backing.add("b");
        backing.add("c");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // 1. higher(null) should return null (the null‑safe wrapper does not treat null as the lowest element).
        assertNull("higher(null) should return null", set.higher(null));

        // 2. higher("a") should return the next element ("b").
        assertEquals("higher(\"a\") should return \"b\"", "b", set.higher("a"));

        // 3. higher("b") should return the next element ("c").
        assertEquals("higher(\"b\") should return \"c\"", "c", set.higher("b"));

        // 4. higher("c") should return null because there is no greater element.
        assertNull("higher(\"c\") should return null", set.higher("c"));

        // 5. higher element not present in the set ("aa") should return the next greater element ("b").
        assertEquals("higher(\"aa\") should return \"b\"", "b", set.higher("aa"));
    }
}
