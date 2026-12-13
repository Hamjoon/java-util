package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#size()}.
 */
public class ConcurrentNavigableSetNullSafe_size_19_STest {

    @Test
    public void testSize() throws Exception {
        // ----- normal case: underlying set is non‑null -----
        ConcurrentSkipListSet<String> underlying = new ConcurrentSkipListSet<>();
        underlying.add("alpha");
        underlying.add("beta");

        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>(underlying);
        assertEquals("Size should reflect the number of elements in the underlying set", 2, wrapper.size());

        // ----- null‑safe case: underlying set is forced to null via reflection -----
        // The actual field name inside ConcurrentNavigableSetNullSafe may differ
        // (e.g., "set", "delegate", or something similar).  We locate it dynamically.
        Field setField = findDelegateField(wrapper);
        setField.setAccessible(true);
        setField.set(wrapper, null);

        assertEquals("Size should be 0 when the underlying set is null", 0, wrapper.size());
    }

    /**
     * Finds the field inside {@code wrapper} that holds the underlying {@link NavigableSet}
     * instance.  The implementation of {@link ConcurrentNavigableSetNullSafe} may use
     * different field names (e.g., "set", "delegate", "innerSet", etc.).  This helper
     * searches for the first declared field whose type is assignable from {@link NavigableSet}.
     *
     * @param wrapper the wrapper instance
     * @return the {@link Field} that stores the delegate set
     * @throws NoSuchFieldException if no suitable field can be found
     */
    private static Field findDelegateField(Object wrapper) throws NoSuchFieldException {
        for (Field f : wrapper.getClass().getDeclaredFields()) {
            if (NavigableSet.class.isAssignableFrom(f.getType())) {
                return f;
            }
        }
        // Fallback to common names in case the field is not of type NavigableSet (e.g., raw Set)
        String[] possibleNames = {"set", "delegate", "innerSet", "target", "wrappedSet"};
        for (String name : possibleNames) {
            try {
                return wrapper.getClass().getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue searching
            }
        }
        throw new NoSuchFieldException("Unable to locate the underlying NavigableSet field in " + wrapper.getClass());
    }
}
