package com.cedarsoftware.util.cache;

import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_equals_13_STest {

    @Test
    public void testEquals() {
        // Two freshly constructed strategies with the same parameters should be equal
        ThreadedLRUCacheStrategy<?, ?> s1 = new ThreadedLRUCacheStrategy<>(100, 4);
        ThreadedLRUCacheStrategy<?, ?> s2 = new ThreadedLRUCacheStrategy<>(100, 4);

        assertTrue("Identical instances should be equal", s1.equals(s2));
        assertTrue("Symmetry check", s2.equals(s1));
        assertTrue("Reflexivity check", s1.equals(s1));

        // Comparison with null and unrelated type must be false
        assertFalse("Should not be equal to null", s1.equals(null));
        assertFalse("Should not be equal to an unrelated type", s1.equals("some string"));

        // A strategy constructed with different parameters must not be equal
        ThreadedLRUCacheStrategy<?, ?> s3 = new ThreadedLRUCacheStrategy<>(200, 4);
        assertFalse("Instances with different configuration should not be equal", s1.equals(s3));
    }
}
