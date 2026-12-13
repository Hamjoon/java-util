package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Fixed test for {@link SealableSet} iterator behavior.
 *
 * <p>The original test failed to compile because:
 * <ul>
 *   <li>{@code SealableSet} does not have a generic constructor that can be
 *       inferred with the diamond operator.</li>
 *   <li>The {@code seal()} method is defined on the {@link Sealable} interface,
 *       not directly on {@code SealableSet} (in the version of the library used
 *       for the tests).</li>
 * </ul>
 *
 * <p>This version:
 * <ol>
 *   <li>Instantiates {@code SealableSet} using the raw type constructor and
 *       suppresses the unchecked warning.</li>
 *   <li>Invokes {@code seal()} via a cast to {@link Sealable}.</li>
 *   <li>Retains all original assertions about iterator wrapping and removal
 *       semantics.</li>
 * </ol>
 */
public class SealableSet_iterator_16_SBTest {

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Test
    public void testIterator() {
        // --------------------------------------------------------------------
        // 1. Build a SealableSet that contains a Map.Entry instance.
        // --------------------------------------------------------------------
        Map.Entry<String, Integer> originalEntry = new AbstractMap.SimpleEntry<>("key", 42);
        // SealableSet is not generic in this library version, so we use the raw type.
        SealableSet sealableSet = new SealableSet();
        sealableSet.add(originalEntry);

        // --------------------------------------------------------------------
        // 2. Verify that the iterator wraps the entry in a SealAwareEntry.
        // --------------------------------------------------------------------
        Iterator<Map.Entry<String, Integer>> iterator = sealableSet.iterator();
        assertTrue("Iterator should have a next element", iterator.hasNext());

        Object next = iterator.next();
        assertTrue("Returned object must be a SealAwareEntry",
                next instanceof SealableSet.SealAwareEntry);

        @SuppressWarnings("unchecked")
        SealableSet.SealAwareEntry<String, Integer> sealAwareEntry =
                (SealableSet.SealAwareEntry<String, Integer>) next;

        assertEquals("Key must be preserved", "key", sealAwareEntry.getKey());
        assertEquals("Value must be preserved", Integer.valueOf(42), sealAwareEntry.getValue());

        // --------------------------------------------------------------------
        // 3. Verify that remove works while the set is not sealed.
        // --------------------------------------------------------------------
        iterator.remove(); // should succeed
        assertFalse("Entry should have been removed", sealableSet.contains(originalEntry));

        // --------------------------------------------------------------------
        // 4. Verify that remove throws when the set is sealed.
        // --------------------------------------------------------------------
        sealableSet.add(originalEntry);   // re‑add for the sealed test

        // Seal the set via the Sealable interface (public API)
        ((Sealable) sealableSet).seal();

        Iterator<Map.Entry<String, Integer>> sealedIterator = sealableSet.iterator();
        assertTrue("Sealed iterator should still have a next element", sealedIterator.hasNext());
        sealedIterator.next(); // advance to the element

        try {
            sealedIterator.remove();
            fail("Expected IllegalStateException when calling remove() on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}
