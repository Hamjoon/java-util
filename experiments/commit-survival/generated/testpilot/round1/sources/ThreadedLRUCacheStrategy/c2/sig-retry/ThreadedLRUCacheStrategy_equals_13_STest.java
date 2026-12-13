package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code equals(Object)} implementation of {@link ThreadedLRUCacheStrategy}.
 * The test verifies the standard contract (reflexive, symmetric, null handling, type checking)
 * and also checks that a change in an internal configuration field breaks equality.
 */
public class ThreadedLRUCacheStrategy_equals_13_STest {

    @Test
    public void testEquals() throws Exception {
        // The concrete class requires two int arguments (initial capacity, max size).
        // The exact values are not important for the equality contract – they just need
        // to be the same for both instances so that the objects start out equal.
        ThreadedLRUCacheStrategy<?, ?> s1 = new ThreadedLRUCacheStrategy<>(16, 100);
        ThreadedLRUCacheStrategy<?, ?> s2 = new ThreadedLRUCacheStrategy<>(16, 100);

        // Reflexive
        assertTrue("Object must be equal to itself", s1.equals(s1));

        // Symmetric and consistent for two default‑constructed objects
        assertTrue("Two default instances should be equal (s1.equals(s2))", s1.equals(s2));
        assertTrue("Two default instances should be equal (s2.equals(s1))", s2.equals(s1));

        // Null handling – must return false
        assertFalse("Object must not be equal to null", s1.equals(null));

        // Different type – must return false
        assertFalse("Object must not be equal to an instance of another class", s1.equals(new Object()));

        // -----------------------------------------------------------------
        // Now mutate an internal field of one instance and verify inequality.
        // The concrete implementation contains a private int field named "maxSize".
        // -----------------------------------------------------------------
        Field maxSizeField = ThreadedLRUCacheStrategy.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        int originalMaxSize = (int) maxSizeField.get(s1);
        // Change the maxSize of s2 to a different value
        maxSizeField.set(s2, originalMaxSize + 1);

        // After the mutation the two objects must no longer be equal.
        assertFalse("Objects with different internal state must not be equal", s1.equals(s2));
        assertFalse("Symmetric check after state change", s2.equals(s1));
    }
}
