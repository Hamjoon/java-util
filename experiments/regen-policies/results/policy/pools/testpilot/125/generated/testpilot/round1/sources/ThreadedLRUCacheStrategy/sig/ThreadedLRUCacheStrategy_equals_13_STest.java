package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_equals_13_STest {

    @Test
    public void testEquals() throws Exception {
        // Two freshly constructed strategies should be equal
        ThreadedLRUCacheStrategy s1 = new ThreadedLRUCacheStrategy();
        ThreadedLRUCacheStrategy s2 = new ThreadedLRUCacheStrategy();

        assertTrue("Identical instances should be equal", s1.equals(s2));
        assertTrue("Symmetry check", s2.equals(s1));
        assertTrue("Reflexivity check", s1.equals(s1));

        // Comparison with null and unrelated type must be false
        assertFalse("Should not be equal to null", s1.equals(null));
        assertFalse("Should not be equal to an unrelated type", s1.equals("some string"));

        // Mutate a non‑static field of s2 and verify that equality breaks
        boolean mutated = false;
        for (Field f : ThreadedLRUCacheStrategy.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) {
                continue; // skip static fields
            }
            f.setAccessible(true);
            Class<?> type = f.getType();
            try {
                if (type == int.class) {
                    int original = f.getInt(s2);
                    f.setInt(s2, original + 1);
                    mutated = true;
                    break;
                } else if (type == long.class) {
                    long original = f.getLong(s2);
                    f.setLong(s2, original + 1L);
                    mutated = true;
                    break;
                } else if (type == boolean.class) {
                    boolean original = f.getBoolean(s2);
                    f.setBoolean(s2, !original);
                    mutated = true;
                    break;
                } else if (type == String.class) {
                    String original = (String) f.get(s2);
                    f.set(s2, original + "x");
                    mutated = true;
                    break;
                } // add other primitive wrappers if needed
            } catch (IllegalAccessException ignored) {
                // continue trying other fields
            }
        }

        assertTrue("Failed to mutate a field for inequality test", mutated);
        assertFalse("Instances should differ after mutating a field", s1.equals(s2));
    }
}
