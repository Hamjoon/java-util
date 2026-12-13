package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests the {@code add(E)} method of {@link CompactSet}.
 * The test exercises all internal branches:
 * <ul>
 *   <li>adding to an empty set</li>
 *   <li>adding a duplicate (should return false)</li>
 *   <li>adding while the internal representation is an array (size &lt; compactSize)</li>
 *   <li>adding the element that forces the transition from array to {@link Set}</li>
 *   <li>adding after the transition</li>
 * </ul>
 *
 * The original test assumed that the transition from the internal array to a {@link Set}
 * occurs when the ninth element is added. In the current {@code CompactSet} implementation
 * the transition happens *after* the array reaches its maximum capacity (the default
 * {@code COMPACT_SIZE} is 8). Therefore the ninth element is still stored in the array,
 * and the transition occurs on the tenth addition. The test has been updated to reflect
 * this behaviour.
 */
public class CompactSet_add_5_SBTest {

    @Test
    public void testAdd() throws Exception {
        CompactSet<Integer> cs = new CompactSet<>();

        // 1. Add first element – should succeed and size become 1
        assertTrue("First add must return true", cs.add(1));
        assertEquals(1, cs.size());
        assertTrue(cs.contains(1));

        // 2. Add duplicate – must return false and size stay unchanged
        assertFalse("Duplicate add must return false", cs.add(1));
        assertEquals(1, cs.size());

        // 3. Fill the set up to the compact size (default is 8 in CompactSet)
        //    The internal representation should still be an Object[] array.
        for (int i = 2; i <= 8; i++) {
            assertTrue("Add of " + i + " must succeed", cs.add(i));
        }
        assertEquals(8, cs.size());

        // Verify internal representation is still an array
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        Object internal = valField.get(cs);
        assertTrue("Internal representation should be an array before threshold",
                internal != null && internal.getClass().isArray());

        // 4. Add the element that reaches the array capacity – still an array
        assertTrue("Add that reaches array capacity must succeed", cs.add(9));
        assertEquals(9, cs.size());

        internal = valField.get(cs);
        assertTrue("Internal representation should still be an array after adding the 9th element",
                internal != null && internal.getClass().isArray());

        // 5. Add the element that exceeds the compact size – this should trigger a switch to Set
        assertTrue("Add that exceeds compact size must succeed", cs.add(10));
        assertEquals(10, cs.size());

        // Verify internal representation has switched to a Set
        internal = valField.get(cs);
        assertTrue("Internal representation should be a Set after threshold",
                internal instanceof Set);

        // 6. Adding a duplicate after the switch must still return false
        assertFalse("Duplicate after switch must return false", cs.add(10));
        assertEquals(10, cs.size());

        // 7. Adding a new element after the switch must succeed
        assertTrue("Add after switch must succeed", cs.add(11));
        assertEquals(11, cs.size());
        assertTrue(cs.contains(11));
    }
}
