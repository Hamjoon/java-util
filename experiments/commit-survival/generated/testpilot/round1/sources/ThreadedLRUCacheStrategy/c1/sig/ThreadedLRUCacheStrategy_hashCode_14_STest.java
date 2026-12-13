package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#hashCode()}.
 */
public class ThreadedLRUCacheStrategy_hashCode_14_STest {

    @Test
    public void testHashCode() throws Exception {
        // Two freshly created instances should have identical hash codes because they share the same default state.
        ThreadedLRUCacheStrategy cache1 = new ThreadedLRUCacheStrategy();
        ThreadedLRUCacheStrategy cache2 = new ThreadedLRUCacheStrategy();

        assertEquals("Hash codes of two default instances must be equal", cache1.hashCode(), cache2.hashCode());

        // Locate the first int‑typed field (e.g., maxSize, concurrencyLevel, etc.) and mutate it in cache2.
        // Changing a field that participates in hashCode calculation should change the resulting hash code.
        Field[] declaredFields = ThreadedLRUCacheStrategy.class.getDeclaredFields();
        Field intField = null;
        for (Field f : declaredFields) {
            if (f.getType() == int.class) {
                intField = f;
                break;
            }
        }

        // If no int field is found, the test cannot meaningfully verify a change; fail fast.
        assertNotNull("ThreadedLRUCacheStrategy must contain at least one int field used in hashCode()", intField);

        intField.setAccessible(true);
        int originalValue = (int) intField.get(cache2);
        intField.set(cache2, originalValue + 1); // mutate the field

        // After mutation the hash codes should diverge.
        assertNotEquals("Hash codes must differ after mutating an internal int field", cache1.hashCode(), cache2.hashCode());
    }
}
