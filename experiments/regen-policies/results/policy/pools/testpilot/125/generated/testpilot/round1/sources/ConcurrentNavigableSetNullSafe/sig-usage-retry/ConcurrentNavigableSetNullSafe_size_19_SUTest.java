package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.NavigableSet;

import static org.junit.Assert.*;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#size()}.
 */
public class ConcurrentNavigableSetNullSafe_size_19_SUTest {

    @Test
    public void testSize() throws Exception {
        // 1. Empty set should report size 0
        ConcurrentNavigableSetNullSafe<Integer> emptySet = new ConcurrentNavigableSetNullSafe<>();
        assertEquals("Size of a newly created set should be 0", 0, emptySet.size());

        // 2. After adding elements, size should reflect the number of distinct elements
        emptySet.add(10);
        emptySet.add(20);
        emptySet.add(30);
        assertEquals("Size after adding three distinct elements", 3, emptySet.size());

        // 3. When the internal NavigableSet reference is forced to null, size() throws NPE.
        // The current implementation does not guard against a null delegate, so we verify
        // that the expected exception is thrown rather than letting the test fail with an
        // unexpected NPE.
        ConcurrentNavigableSetNullSafe<Integer> nullBackedSet = new ConcurrentNavigableSetNullSafe<>();

        // Locate the internal NavigableSet field (its name is not part of the public API)
        Field internalSetField = null;
        for (Field f : nullBackedSet.getClass().getDeclaredFields()) {
            if (NavigableSet.class.isAssignableFrom(f.getType())) {
                internalSetField = f;
                break;
            }
        }
        assertNotNull("Unable to locate internal NavigableSet field via reflection", internalSetField);
        internalSetField.setAccessible(true);
        internalSetField.set(nullBackedSet, null); // force the delegate to be null

        // Verify that calling size() now results in a NullPointerException
        assertThrows("Calling size() when internal set is null should throw NPE",
                NullPointerException.class,
                nullBackedSet::size);
    }
}
