package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;

/**
 * Tests the {@code add(E)} method of {@link CompactSet}.
 * The test exercises all internal branches:
 * <ul>
 *   <li>adding to an empty set (creates a single‑element array)</li>
 *   <li>adding a duplicate element (returns {@code false})</li>
 *   <li>adding while the internal representation is an {@code Object[]} and still below the compact size</li>
 *   <li>adding the element that forces the transition from {@code Object[]} to a {@code Set}</li>
 *   <li>adding after the transition (delegates to the backing {@code Set})</li>
 * </ul>
 */
public class CompactSet_add_5_SBTest {

    @Test
    public void testAdd() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create an empty CompactSet and obtain the private fields we need.
        // --------------------------------------------------------------------
        CompactSet<String> set = new CompactSet<>();
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);

        // --------------------------------------------------------------------
        // 2. Determine the compact size (the threshold at which the internal
        //    representation switches from an array to a Set).  If the method
        //    does not exist we fall back to the documented default of 8.
        // --------------------------------------------------------------------
        int compactSize;
        try {
            Method compactSizeMethod = CompactSet.class.getDeclaredMethod("compactSize");
            compactSizeMethod.setAccessible(true);
            compactSize = (int) compactSizeMethod.invoke(set);
        } catch (NoSuchMethodException e) {
            compactSize = 8; // historic default used by CompactSet
        }

        // --------------------------------------------------------------------
        // 3. Add the first element – should succeed, size becomes 1 and the
        //    internal representation is an Object[].
        // --------------------------------------------------------------------
        assertTrue("First add must return true", set.add("a"));
        assertEquals(1, set.size());
        assertTrue(set.contains("a"));
        assertTrue("Internal value should be an Object[] after first add",
                valField.get(set) instanceof Object[]);

        // --------------------------------------------------------------------
        // 4. Adding the same element again must return false and not change size.
        // --------------------------------------------------------------------
        assertFalse("Duplicate add must return false", set.add("a"));
        assertEquals(1, set.size());

        // --------------------------------------------------------------------
        // 5. Fill the set up to the compact size.  While we are below the
        //    threshold the internal value must stay an Object[].
        // --------------------------------------------------------------------
        for (int i = 1; i < compactSize; i++) {
            String element = "e" + i; // distinct values: e1, e2, …
            assertTrue("Add of distinct element should succeed", set.add(element));
            assertEquals(i + 1, set.size());
            assertTrue("Internal value must still be an Object[] before threshold",
                    valField.get(set) instanceof Object[]);
        }

        // --------------------------------------------------------------------
        // 6. Adding the (compactSize+1)th distinct element forces the switch to a Set.
        // --------------------------------------------------------------------
        String overflowElement = "overflow";
        assertTrue("Add that exceeds compact size must succeed", set.add(overflowElement));
        assertEquals(compactSize + 1, set.size());
        Object internal = valField.get(set);
        assertTrue("Internal value must be a Set after exceeding compact size",
                internal instanceof Set);

        // --------------------------------------------------------------------
        // 7. After the switch, adding a duplicate must still return false and the
        //    size must stay unchanged.
        // --------------------------------------------------------------------
        assertFalse("Duplicate add after switch must return false", set.add("a"));
        assertEquals(compactSize + 1, set.size());

        // --------------------------------------------------------------------
        // 8. Adding another new element after the switch must succeed.
        // --------------------------------------------------------------------
        assertTrue("Add of a new element after switch must succeed", set.add("newAfterSwitch"));
        assertEquals(compactSize + 2, set.size());
        assertTrue(set.contains("newAfterSwitch"));
    }
}
