package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.TreeSet;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet(int)} method of {@link CompactSet}.
 * The test creates two concrete subclasses of {@code CompactSet}:
 * <ul>
 *   <li>{@code MyCompactSet} – its {@code getNewSet()} returns a custom {@code MySet}
 *       that has a constructor accepting an {@code int}. This verifies that the
 *       reflective path is taken and the size argument is propagated.</li>
 *   <li>{@code NoIntConstructorCompactSet} – its {@code getNewSet()} returns a
 *       {@code TreeSet} which has no {@code (int)} constructor. This forces the
 *       fallback logic and ensures the original set instance is returned.</li>
 * </ul>
 */
public class CompactSet_getNewSet_9_SBTest {

    @Test
    public void testGetNewSet() throws Exception {
        // Access the protected method via reflection
        Method getNewSetMethod = CompactSet.class.getDeclaredMethod("getNewSet", int.class);
        getNewSetMethod.setAccessible(true);

        // -------------------------------------------------
        // 1. Verify that a Set implementation with an (int) constructor is used
        // -------------------------------------------------
        MyCompactSet myCompact = new MyCompactSet();
        Object created = getNewSetMethod.invoke(myCompact, 42);
        assertTrue("Expected instance of MySet", created instanceof MySet);
        MySet mySet = (MySet) created;
        assertEquals("Constructor should receive the size argument", 42, mySet.capacity);

        // -------------------------------------------------
        // 2. Verify fallback when the Set implementation lacks an (int) constructor
        // -------------------------------------------------
        NoIntConstructorCompactSet fallbackCompact = new NoIntConstructorCompactSet();
        Object fallbackCreated = getNewSetMethod.invoke(fallbackCompact, 10);
        assertTrue("Expected instance of TreeSet (fallback)", fallbackCreated instanceof TreeSet);
        assertEquals("Fallback should return a TreeSet", TreeSet.class, fallbackCreated.getClass());
    }

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * Custom Set implementation that records the capacity passed to its
     * (int) constructor. Extends {@link HashSet} for full Set behavior.
     */
    public static class MySet extends HashSet<String> {
        public final int capacity;

        public MySet() {
            this.capacity = -1; // indicates default constructor used
        }

        public MySet(int size) {
            super(size);
            this.capacity = size;
        }
    }

    /**
     * CompactSet subclass that returns {@link MySet} from {@code getNewSet()}.
     */
    private static class MyCompactSet extends CompactSet<String> {
        @Override
        @SuppressWarnings("unchecked")
        protected Set<String> getNewSet() {
            return new MySet();
        }
    }

    /**
     * CompactSet subclass that returns a {@link TreeSet} (which lacks an (int)
     * constructor) from {@code getNewSet()} to trigger the fallback path.
     */
    private static class NoIntConstructorCompactSet extends CompactSet<String> {
        @Override
        @SuppressWarnings("unchecked")
        protected Set<String> getNewSet() {
            return new TreeSet<>();
        }
    }
}
