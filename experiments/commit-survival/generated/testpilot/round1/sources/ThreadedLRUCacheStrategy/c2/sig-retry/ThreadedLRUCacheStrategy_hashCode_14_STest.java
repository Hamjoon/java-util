package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#hashCode()}.
 */
public class ThreadedLRUCacheStrategy_hashCode_14_STest {

    @Test
    public void testHashCode() throws Exception {
        // Create two independent strategy instances with the same constructor arguments
        ThreadedLRUCacheStrategy<Object, Object> s1 = new ThreadedLRUCacheStrategy<>(10, 4);
        ThreadedLRUCacheStrategy<Object, Object> s2 = new ThreadedLRUCacheStrategy<>(10, 4);

        // Force both instances to have identical internal state (in case defaults differ)
        setPrivateField(s1, "maxSize", 10);
        setPrivateField(s2, "maxSize", 10);
        setPrivateField(s1, "concurrencyLevel", 4);
        setPrivateField(s2, "concurrencyLevel", 4);

        // Verify that hashCode is consistent for each instance
        int hash1First = s1.hashCode();
        int hash1Second = s1.hashCode();
        assertEquals("hashCode should be consistent on repeated calls", hash1First, hash1Second);

        int hash2First = s2.hashCode();
        int hash2Second = s2.hashCode();
        assertEquals("hashCode should be consistent on repeated calls", hash2First, hash2Second);

        // Identical state → identical hash codes
        assertEquals("Instances with identical state must have identical hashCode", hash1First, hash2First);

        // Change a single field in s2 and ensure the hash code changes
        setPrivateField(s2, "maxSize", 20);
        int hash2Modified = s2.hashCode();
        assertThat("Changing internal state must affect hashCode",
                hash2Modified, Matchers.not(Matchers.equalTo(hash1First)));
    }

    /**
     * Utility to set a private (or otherwise inaccessible) field via reflection.
     *
     * @param target the object whose field should be modified
     * @param name   the name of the field
     * @param value  the new value for the field
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
