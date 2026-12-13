package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactLinkedSet_getNewSet_1_SDTest {

    /**
     * Subclass that makes the protected {@code getNewSet()} method visible for testing.
     */
    private static class TestCompactLinkedSet<E> extends CompactLinkedSet<E> {
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() throws Exception {
        // Create an instance of the test subclass.
        TestCompactLinkedSet<String> set = new TestCompactLinkedSet<>();

        // 1. Verify that the exposed method returns a non‑null, empty Set each time.
        Set<String> first = set.exposeGetNewSet();
        assertNotNull("getNewSet() must not return null", first);
        assertTrue("The Set returned by getNewSet() must be empty", first.isEmpty());

        Set<String> second = set.exposeGetNewSet();
        assertNotNull("Second call to getNewSet() must not return null", second);
        assertTrue("Second Set must also be empty", second.isEmpty());
        assertNotSame("Each call to getNewSet() must return a new instance", first, second);

        // 2. Verify that after the CompactLinkedSet grows beyond its compact size,
        //    an internal Set instance is created (the one returned by getNewSet()).
        //    The internal Set field name may vary between library versions, so we locate it
        //    dynamically by searching for the first non‑static field whose type is assignable
        //    to java.util.Set.
        Field internalSetField = null;
        for (Field f : CompactLinkedSet.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType()) && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                internalSetField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal Set field in CompactLinkedSet", internalSetField);
        internalSetField.setAccessible(true);

        // Before adding many elements the internal Set should be null (compact mode).
        Object before = internalSetField.get(set);
        assertNull("Before exceeding compact size the internal Set should be null", before);

        // Add enough elements to force the CompactLinkedSet to switch to the backing Set.
        // The default compact size is 8; adding 20 elements is safely beyond that.
        for (int i = 0; i < 20; i++) {
            set.add("value-" + i);
        }

        // After the expansion the internal Set must be non‑null and must be a Set.
        Object after = internalSetField.get(set);
        assertNotNull("After exceeding compact size the internal Set must be instantiated", after);
        assertTrue("The internal field must be a Set after expansion", after instanceof Set);

        // The internal Set should contain all added elements.
        @SuppressWarnings("unchecked")
        Set<String> internalSet = (Set<String>) after;
        assertEquals("Internal Set must contain all added elements", 20, internalSet.size());
        for (int i = 0; i < 20; i++) {
            assertTrue("Internal Set must contain element value-" + i, internalSet.contains("value-" + i));
        }
    }
}
