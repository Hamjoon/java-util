package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Method;

/**
 * Tests the behaviour of {@link SealableSet#iterator()}.
 * <p>
 * The iterator must:
 * <ul>
 *   <li>return normal elements unchanged</li>
 *   <li>wrap {@code Map.Entry} elements in a {@code SealAwareEntry}</li>
 *   <li>throw an exception from {@code remove()} when the set is sealed</li>
 * </ul>
 */
public class SealableSet_iterator_16_SBTest {

    @Test
    public void testIterator() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a SealableSet containing a plain element and a Map.Entry
        // -----------------------------------------------------------------
        // SealableSet is not generic in the current library version, so we use the raw type.
        SealableSet set = new SealableSet();
        set.add("plain-element");
        Map.Entry<String, Integer> originalEntry = new AbstractMap.SimpleEntry<>("key", 99);
        set.add(originalEntry);

        // --------------------------------------------------------------
        // 2. Iterate and collect the results – the entry must be wrapped
        // --------------------------------------------------------------
        List<Object> iterated = new ArrayList<>();
        for (Object o : set) {
            iterated.add(o);
        }

        // both elements must be present
        assertTrue("plain element missing", iterated.contains("plain-element"));
        assertEquals("unexpected number of elements", 2, iterated.size());

        // locate the entry returned by the iterator
        Object entryFromIterator = null;
        for (Object o : iterated) {
            if (o instanceof Map.Entry) {
                entryFromIterator = o;
                break;
            }
        }
        assertNotNull("Iterator did not return a Map.Entry", entryFromIterator);

        // the entry must be a SealAwareEntry wrapper (class is package‑private)
        String wrapperClassName = entryFromIterator.getClass().getSimpleName();
        assertTrue("Entry is not wrapped in SealAwareEntry, got: " + wrapperClassName,
                wrapperClassName.contains("SealAwareEntry"));

        // the wrapper must expose the original key/value
        @SuppressWarnings("unchecked")
        Map.Entry<?, ?> wrappedEntry = (Map.Entry<?, ?>) entryFromIterator;
        assertEquals("key", wrappedEntry.getKey());
        assertEquals(99, wrappedEntry.getValue());

        // --------------------------------------------------------------
        // 3. Verify that remove() throws when the set is sealed
        // --------------------------------------------------------------
        // Seal the set – use reflection to avoid compile‑time coupling to the exact method name.
        // The library defines a package‑private method named "seal". If it is not present,
        // the test will fail with a clear message.
        Method sealMethod = null;
        try {
            sealMethod = set.getClass().getDeclaredMethod("seal");
            sealMethod.setAccessible(true);
            sealMethod.invoke(set);
        } catch (NoSuchMethodException nsme) {
            fail("SealableSet does not have a seal() method: " + nsme);
        }

        Iterator<Object> it = set.iterator();
        // advance to the first element so that remove() is legal from iterator's point of view
        if (it.hasNext()) {
            it.next();
        }

        try {
            it.remove();
            fail("Expected an exception when calling remove() on a sealed set");
        } catch (Exception ex) {
            // The concrete type depends on SealableSet implementation; it must be a RuntimeException.
            assertThat("Wrong exception type thrown from remove() on sealed set",
                    ex, Matchers.instanceOf(RuntimeException.class));
        }
    }
}
