package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.lang.reflect.Method;

/**
 * Tests the {@code retainAll} method of {@link SealableSet}.
 * The test verifies that:
 * <ul>
 *   <li>The underlying set is correctly reduced to the intersection of the supplied collection.</li>
 *   <li>The method returns {@code true} when the set is modified and {@code false} when it is not.</li>
 *   <li>An attempt to call {@code retainAll} on a sealed set results in an {@link IllegalStateException}.</li>
 * </ul>
 */
public class SealableSet_retainAll_14_SBTest {

    @Test
    public void testRetainAll() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal (un‑sealed) operation
        // -----------------------------------------------------------------
        SealableSet<String> set = new SealableSet<String>(new HashSet<String>());
        set.addAll(Arrays.asList("a", "b", "c"));

        // retain only "b" and "c" (plus a value not present in the set)
        Collection<String> toRetain = Arrays.asList("b", "c", "d");
        boolean changed = set.retainAll(toRetain);

        // The set should have been changed and now contain exactly "b" and "c"
        assertTrue("retainAll should report a change", changed);
        assertEquals("Set should contain only the retained elements",
                new HashSet<>(Arrays.asList("b", "c")), new HashSet<>(set));

        // Calling retainAll with the same collection again must return false
        boolean unchanged = set.retainAll(toRetain);
        assertFalse("retainAll should report no change when the set is already a subset", unchanged);
        assertEquals("Set content must stay the same after a no‑op retainAll",
                new HashSet<>(Arrays.asList("b", "c")), new HashSet<>(set));

        // -----------------------------------------------------------------
        // 2. Sealed operation – should throw IllegalStateException
        // -----------------------------------------------------------------
        // Seal the set via reflection (the signature‑only version used in the
        // compilation environment may not expose the seal() method directly).
        Method sealMethod = set.getClass().getMethod("seal");
        sealMethod.invoke(set);   // now the set is immutable

        try {
            set.retainAll(Arrays.asList("b"));
            fail("Calling retainAll on a sealed SealableSet must throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected path – nothing to do
        }
    }
}
