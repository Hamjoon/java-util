package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests the {@code remove(Object)} method of {@link CompactSet}.
 * The test verifies behaviour when the internal storage is an array,
 * when it is a {@link Set}, and the transition back to an array when the
 * size drops to the compact threshold.
 */
public class CompactSet_remove_6_SBTest {

    @Test
    public void testRemove() throws Exception {
        // -----------------------------------------------------------------
        // 1. Removal when the internal representation is an Object[]
        // -----------------------------------------------------------------
        CompactSet<String> arraySet = new CompactSet<>();
        assertTrue(arraySet.add("only"));

        // internal storage should be an Object[]
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        Object internal = valField.get(arraySet);
        assertTrue("Expected internal storage to be an array", internal.getClass().isArray());

        // remove the sole element
        assertTrue("remove should return true for existing element", arraySet.remove("only"));
        assertTrue("Set should be empty after removal", arraySet.isEmpty());

        // after removal the internal storage should be the EMPTY_SET constant
        Field emptySetField = CompactSet.class.getDeclaredField("EMPTY_SET");
        emptySetField.setAccessible(true);
        Object emptySet = emptySetField.get(null);
        internal = valField.get(arraySet);
        assertSame("Internal storage should be EMPTY_SET after removing the last element", emptySet, internal);

        // -----------------------------------------------------------------
        // 2. Removal when the internal representation is a Set (size > compactSize)
        // -----------------------------------------------------------------
        // Determine the compact threshold via the private method compactSize()
        Method compactSizeMethod = CompactSet.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);
        int compactSize = (Integer) compactSizeMethod.invoke(new CompactSet<>());

        // add enough elements to force a Set representation (compactSize + 2 is safe)
        CompactSet<String> bigSet = new CompactSet<>();
        int targetSize = compactSize + 2;
        for (int i = 0; i < targetSize; i++) {
            assertTrue(bigSet.add("e" + i));
        }

        // verify internal storage is a Set
        internal = valField.get(bigSet);
        assertTrue("Expected internal storage to be a Set", internal instanceof Set);

        // attempt to remove a non‑existent element
        assertFalse("remove should return false for missing element", bigSet.remove("missing"));
        assertEquals("Size must stay unchanged after failed removal", targetSize, bigSet.size());

        // remove an existing element
        assertTrue("remove should return true for existing element", bigSet.remove("e0"));
        assertEquals("Size must decrease after successful removal", targetSize - 1, bigSet.size());
        assertFalse("Set must no longer contain the removed element", bigSet.contains("e0"));

        // -----------------------------------------------------------------
        // 3. Transition back to array representation when size drops to compactSize
        // -----------------------------------------------------------------
        // Remove elements until the size equals compactSize
        while (bigSet.size() > compactSize) {
            Iterator<String> it = bigSet.iterator();
            assertTrue("Iterator should have next element", it.hasNext());
            String toRemove = it.next();
            assertTrue("Removal during shrink should succeed", bigSet.remove(toRemove));
        }
        assertEquals("Set size should now equal compactSize", compactSize, bigSet.size());

        // After reaching compactSize the internal storage must have switched back to an array
        internal = valField.get(bigSet);
        assertTrue("Internal storage should have switched back to an array", internal.getClass().isArray());

        // Finally, remove one more element to go below compactSize and ensure removal still works
        String remaining = bigSet.iterator().next();
        assertTrue(bigSet.remove(remaining));
        assertEquals(compactSize - 1, bigSet.size());
    }
}
