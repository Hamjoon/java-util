package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NoSuchElementException;

/**
 * Tests for {@link SealableNavigableSet#last()}.
 */
public class SealableNavigableSet_last_10_STest {

    @Test
    public void testLast() {
        // Create an empty SealableNavigableSet
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>();

        // 1. Verify that calling last() on an empty set throws NoSuchElementException
        try {
            set.last();
            fail("Expected NoSuchElementException when calling last() on an empty set");
        } catch (NoSuchElementException expected) {
            // expected behavior
        }

        // 2. Populate the set with a few values
        set.add(10);
        set.add(5);
        set.add(20);

        // 3. The greatest element should be returned
        assertEquals("The last element should be the greatest value in the set", Integer.valueOf(20), set.last());

        // 4. Seal the set and ensure last() still works correctly
        set.seal();
        assertEquals("After sealing, last() should still return the greatest element", Integer.valueOf(20), set.last());
    }
}
