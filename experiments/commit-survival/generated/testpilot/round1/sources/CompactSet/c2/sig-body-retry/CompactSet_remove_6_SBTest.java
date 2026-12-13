package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactSet_remove_6_SBTest {

    @Test
    public void testRemove() throws Exception {
        // -------------------------------------------------
        // 1. Removing from an empty CompactSet should return false
        // -------------------------------------------------
        CompactSet<Integer> empty = new CompactSet<>();
        assertFalse("remove on empty set must return false", empty.remove(1));
        assertEquals(0, empty.size());

        // -------------------------------------------------
        // 2. Removing when internal representation is an Object[]
        // -------------------------------------------------
        CompactSet<Integer> arrayBacked = new CompactSet<>();
        arrayBacked.add(10);
        arrayBacked.add(20);
        arrayBacked.add(30);

        // remove an existing element
        assertTrue("existing element must be removed", arrayBacked.remove(20));
        assertFalse("removed element must no longer be present", arrayBacked.contains(20));
        assertEquals("size must shrink after removal", 2, arrayBacked.size());

        // remove the last remaining element – should collapse to EMPTY_SET
        CompactSet<String> single = new CompactSet<>();
        single.add("only");
        assertTrue("single element must be removed", single.remove("only"));
        assertEquals("set must be empty after removing the sole element", 0, single.size());
        assertFalse("set must not contain the removed element", single.contains("only"));

        // -------------------------------------------------
        // 3. Removing when internal representation is a Set (size > compactSize)
        // -------------------------------------------------
        CompactSet<Integer> setBacked = new CompactSet<>();

        // Force the internal 'val' field to be a regular Set via reflection
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        Set<Integer> backingSet = new HashSet<>(Arrays.asList(1,2,3,4,5,6,7,8,9,10));
        valField.set(setBacked, backingSet);

        // Obtain the compactSize threshold via reflection
        Method compactSizeMethod = CompactSet.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);
        int compactSize = (int) compactSizeMethod.invoke(setBacked);

        // Capture size before removal
        int sizeBeforeRemoval = backingSet.size(); // should be 10

        // Perform removal
        assertTrue("element present in backing Set must be removed", setBacked.remove(5));
        assertFalse("removed element must no longer be present", setBacked.contains(5));

        int expectedSize = sizeBeforeRemoval - 1; // 9
        assertEquals("size must reflect removal", expectedSize, setBacked.size());

        // Verify internal representation transition (Set → Object[] when size == compactSize)
        Object valAfter = valField.get(setBacked);
        if (expectedSize == compactSize) {
            assertTrue("when size equals compactSize the internal representation must be an array",
                    valAfter != null && valAfter.getClass().isArray());
        } else {
            assertTrue("otherwise the internal representation must remain a Set",
                    valAfter instanceof Set);
        }
    }
}
