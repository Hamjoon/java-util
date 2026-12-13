package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collection;
import java.lang.reflect.Method;

/**
 * Tests for {@link SealableList#addAll(Collection)}.
 */
public class SealableList_addAll_19_STest {

    @Test
    public void testAddAll() throws Exception {
        // ----- Normal (unsealed) behavior -----
        SealableList<Integer> list = new SealableList<Integer>();
        // start with one element to verify that addAll appends correctly
        assertTrue(list.add(1));

        Collection<Integer> toAdd = Arrays.asList(2, 3);
        boolean changed = list.addAll(toAdd);

        // addAll should report that the list changed
        assertTrue("addAll should return true when elements are added", changed);
        // the list should now contain the original element plus the new ones, in order
        assertEquals("List size after addAll", 3, list.size());
        assertThat("List contents after addAll", list, Matchers.contains(1, 2, 3));

        // ----- Sealed behavior -----
        SealableList<Integer> sealed = new SealableList<Integer>();

        // Seal the list via reflection – this works even if the concrete
        // implementation does not expose a public `seal()` method.
        try {
            Method sealMethod = sealed.getClass().getMethod("seal");
            sealMethod.invoke(sealed);
        } catch (NoSuchMethodException e) {
            // If the implementation uses a different method name (e.g., `lock`),
            // try that as a fallback.
            Method lockMethod = sealed.getClass().getMethod("lock");
            lockMethod.invoke(sealed);
        }

        try {
            sealed.addAll(toAdd);
            fail("addAll should throw IllegalStateException when the list is sealed");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }

        // Ensure the sealed list remains empty (no side‑effects from the failed call)
        assertEquals("Sealed list should remain empty after failed addAll", 0, sealed.size());
    }
}
