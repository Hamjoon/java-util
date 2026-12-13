package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#isEmpty()}.
 *
 * The test verifies three scenarios in a single @Test method:
 * <ul>
 *   <li>The wrapped set reference is {@code null} – should be reported as empty.</li>
 *   <li>The wrapped set is an empty {@link NavigableSet} – should be reported as empty.</li>
 *   <li>The wrapped set contains at least one element – should be reported as non‑empty.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_isEmpty_20_STest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create an instance using the no‑arg constructor (if present). If the class only has a
        // constructor that takes a NavigableSet we fall back to that.
        ConcurrentNavigableSetNullSafe<?> setNullSafe;
        try {
            setNullSafe = ConcurrentNavigableSetNullSafe.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // Assume there is a constructor that accepts a NavigableSet; pass null for now.
            setNullSafe = (ConcurrentNavigableSetNullSafe<?>) ConcurrentNavigableSetNullSafe.class
                    .getDeclaredConstructor(NavigableSet.class).newInstance((NavigableSet<?>) null);
        }

        // Access the private field that holds the wrapped set. The field name in the
        // implementation is "set". Adjust if the actual implementation uses a different name.
        Field wrappedField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("set");
        wrappedField.setAccessible(true);

        // 1. Wrapped set is null → isEmpty() must return true.
        wrappedField.set(setNullSafe, null);
        assertTrue("isEmpty() should return true when the wrapped set is null", setNullSafe.isEmpty());

        // 2. Wrapped set is an empty NavigableSet → isEmpty() must return true.
        NavigableSet<String> emptySet = new TreeSet<>();
        wrappedField.set(setNullSafe, emptySet);
        assertTrue("isEmpty() should return true for an empty wrapped set", setNullSafe.isEmpty());

        // 3. Wrapped set contains an element → isEmpty() must return false.
        NavigableSet<String> nonEmptySet = new TreeSet<>();
        nonEmptySet.add("element");
        wrappedField.set(setNullSafe, nonEmptySet);
        assertFalse("isEmpty() should return false for a non‑empty wrapped set", setNullSafe.isEmpty());
    }
}
