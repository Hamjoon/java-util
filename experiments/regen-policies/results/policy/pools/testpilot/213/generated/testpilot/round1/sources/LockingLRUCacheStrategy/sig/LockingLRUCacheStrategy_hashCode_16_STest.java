package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Objects;

/**
 * Tests for {@link LockingLRUCacheStrategy#hashCode()}.
 */
public class LockingLRUCacheStrategy_hashCode_16_STest {

    @Test
    public void testHashCode() throws Exception {
        // Create two fresh instances
        LockingLRUCacheStrategy cache1 = new LockingLRUCacheStrategy();
        LockingLRUCacheStrategy cache2 = new LockingLRUCacheStrategy();

        // Verify that hashCode is deterministic for a single instance
        int hash1First = cache1.hashCode();
        int hash1Second = cache1.hashCode();
        assertEquals("hashCode should be deterministic", hash1First, hash1Second);

        // Verify that two default‑constructed instances are equal in hashCode
        // (most implementations base hashCode on the same default state)
        int hash2 = cache2.hashCode();
        assertEquals("Two default instances should have the same hashCode", hash1First, hash2);

        // Change a non‑static, non‑final field in the second instance via reflection
        Field[] fields = LockingLRUCacheStrategy.class.getDeclaredFields();
        Field targetField = null;
        for (Field f : fields) {
            if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())
                && !java.lang.reflect.Modifier.isFinal(f.getModifiers())) {
                targetField = f;
                break;
            }
        }
        assertNotNull("There should be at least one mutable instance field to test with", targetField);
        targetField.setAccessible(true);
        Object originalValue = targetField.get(cache2);

        // Mutate the field to a different value (handle primitive types specially)
        Class<?> type = targetField.getType();
        if (type == int.class) {
            int newVal = ((Integer) Objects.requireNonNull(originalValue)) + 1;
            targetField.setInt(cache2, newVal);
        } else if (type == long.class) {
            long newVal = ((Long) Objects.requireNonNull(originalValue)) + 1L;
            targetField.setLong(cache2, newVal);
        } else if (type == boolean.class) {
            boolean newVal = !((Boolean) Objects.requireNonNull(originalValue));
            targetField.setBoolean(cache2, newVal);
        } else if (type == short.class) {
            short newVal = (short) (((Short) Objects.requireNonNull(originalValue)) + 1);
            targetField.setShort(cache2, newVal);
        } else if (type == byte.class) {
            byte newVal = (byte) (((Byte) Objects.requireNonNull(originalValue)) + 1);
            targetField.setByte(cache2, newVal);
        } else if (type == char.class) {
            char newVal = (char) (((Character) Objects.requireNonNull(originalValue)) + 1);
            targetField.setChar(cache2, newVal);
        } else if (type == float.class) {
            float newVal = ((Float) Objects.requireNonNull(originalValue)) + 1.0f;
            targetField.setFloat(cache2, newVal);
        } else if (type == double.class) {
            double newVal = ((Double) Objects.requireNonNull(originalValue)) + 1.0d;
            targetField.setDouble(cache2, newVal);
        } else {
            // For object references, just set a new distinct object
            targetField.set(cache2, new Object());
        }

        // After mutation, hashCode should differ from the original default instance
        int mutatedHash = cache2.hashCode();
        assertNotEquals("hashCode should change when internal state changes", hash1First, mutatedHash);
    }
}
