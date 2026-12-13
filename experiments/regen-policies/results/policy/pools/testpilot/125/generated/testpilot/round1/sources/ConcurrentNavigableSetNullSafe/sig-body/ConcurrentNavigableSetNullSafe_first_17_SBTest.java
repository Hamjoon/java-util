package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentSkipListSet;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_first_17_SBTest {

    @Test
    public void testFirst() {
        // Create a real underlying concurrent navigable set (does not allow nulls)
        ConcurrentSkipListSet<String> underlying = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(underlying);

        // 1. Verify that calling first() on an empty set throws NoSuchElementException
        try {
            set.first();
            fail("Expected NoSuchElementException for empty set");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // 2. Add a non‑null element and verify first() returns it
        set.add("beta");
        assertEquals("beta", set.first());

        // 3. Add a null element (the wrapper masks it internally)
        set.add(null);
        // According to natural ordering, null is considered the lowest element,
        // so first() should now return null.
        assertNull(set.first());

        // 4. Add another element that would be lower than "beta" if null were absent
        set.add("alpha");
        // Null should still be the first element
        assertNull(set.first());

        // 5. Remove the null element and verify first() now returns the smallest non‑null value
        set.remove(null);
        assertEquals("alpha", set.first());
    }
}
