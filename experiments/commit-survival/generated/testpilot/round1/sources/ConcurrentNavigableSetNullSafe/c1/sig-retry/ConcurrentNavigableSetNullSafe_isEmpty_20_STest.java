package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.NavigableSet;
import java.util.TreeSet;

import static org.junit.Assert.*;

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
        // --------------------------------------------------------------------
        // 1. Create an instance of ConcurrentNavigableSetNullSafe.
        //    The class may have a no‑arg constructor or a constructor that
        //    accepts a NavigableSet.  We try the no‑arg first and fall back to
        //    the single‑arg constructor passing null.
        // --------------------------------------------------------------------
        ConcurrentNavigableSetNullSafe<?> setNullSafe;
        try {
            setNullSafe = ConcurrentNavigableSetNullSafe.class
                    .getDeclaredConstructor()
                    .newInstance();
        } catch (NoSuchMethodException e) {
            setNullSafe = (ConcurrentNavigableSetNullSafe<?>)
                    ConcurrentNavigableSetNullSafe.class
                            .getDeclaredConstructor(NavigableSet.class)
                            .newInstance((NavigableSet<?>) null);
        }

        // --------------------------------------------------------------------
        // 2. Locate the private field that holds the wrapped NavigableSet.
        //    The field name may differ between library versions (e.g. "set",
        //    "delegate", "innerSet", …).  Instead of hard‑coding the name we
        //    search for the first field whose type is assignable from
        //    NavigableSet.
        // --------------------------------------------------------------------
        Field wrappedField = null;
        for (Field f : ConcurrentNavigableSetNullSafe.class.getDeclaredFields()) {
            if (NavigableSet.class.isAssignableFrom(f.getType())) {
                wrappedField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the wrapped NavigableSet field in ConcurrentNavigableSetNullSafe", wrappedField);
        wrappedField.setAccessible(true);

        // --------------------------------------------------------------------
        // 3. Scenario 1 – wrapped set is null → isEmpty() must return true.
        // --------------------------------------------------------------------
        wrappedField.set(setNullSafe, null);
        assertTrue("isEmpty() should return true when the wrapped set is null",
                setNullSafe.isEmpty());

        // --------------------------------------------------------------------
        // 4. Scenario 2 – wrapped set is an empty NavigableSet → isEmpty() must return true.
        // --------------------------------------------------------------------
        NavigableSet<String> emptySet = new TreeSet<>();
        wrappedField.set(setNullSafe, emptySet);
        assertTrue("isEmpty() should return true for an empty wrapped set",
                setNullSafe.isEmpty());

        // --------------------------------------------------------------------
        // 5. Scenario 3 – wrapped set contains an element → isEmpty() must return false.
        // --------------------------------------------------------------------
        NavigableSet<String> nonEmptySet = new TreeSet<>();
        nonEmptySet.add("element");
        wrappedField.set(setNullSafe, nonEmptySet);
        assertFalse("isEmpty() should return false for a non‑empty wrapped set",
                setNullSafe.isEmpty());
    }
}
