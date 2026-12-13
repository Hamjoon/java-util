package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

/**
 * Tests for {@link LockingLRUCacheStrategy#hashCode()}.
 */
public class LockingLRUCacheStrategy_hashCode_15_STest {

    @Test
    public void testHashCode() throws Exception {
        // The strategy requires an initial capacity (the constructor takes an int).
        // Use a small, deterministic value.
        LockingLRUCacheStrategy<Object, Object> a = new LockingLRUCacheStrategy<>(16);
        LockingLRUCacheStrategy<Object, Object> b = new LockingLRUCacheStrategy<>(16);

        // Initialise all (non‑static) fields to deterministic values so that the two objects are
        // logically equal from the perspective of hashCode().
        Field[] fields = LockingLRUCacheStrategy.class.getDeclaredFields();
        for (Field f : fields) {
            if (Modifier.isStatic(f.getModifiers())) {
                continue;               // ignore static fields – they are not part of the instance state
            }
            f.setAccessible(true);
            Class<?> type = f.getType();
            if (type == int.class) {
                f.setInt(a, 42);
                f.setInt(b, 42);
            } else if (type == long.class) {
                f.setLong(a, 123L);
                f.setLong(b, 123L);
            } else if (type == boolean.class) {
                f.setBoolean(a, true);
                f.setBoolean(b, true);
            } else if (type == short.class) {
                f.setShort(a, (short) 7);
                f.setShort(b, (short) 7);
            } else if (type == byte.class) {
                f.setByte(a, (byte) 3);
                f.setByte(b, (byte) 3);
            } else if (type == char.class) {
                f.setChar(a, 'x');
                f.setChar(b, 'x');
            } else if (type == float.class) {
                f.setFloat(a, 1.23f);
                f.setFloat(b, 1.23f);
            } else if (type == double.class) {
                f.setDouble(a, 4.56);
                f.setDouble(b, 4.56);
            } else {
                // reference types – set to null (or a simple constant if you prefer)
                f.set(a, null);
                f.set(b, null);
            }
        }

        // 1. Consistency – repeated calls return the same value
        int firstHash = a.hashCode();
        assertEquals("hashCode should be consistent across invocations", firstHash, a.hashCode());

        // 2. Equality – two objects with identical internal state must have equal hash codes
        assertEquals("Objects with identical state should have equal hashCodes", a.hashCode(), b.hashCode());

        // 3. Inequality – change a single field and verify hash codes diverge
        boolean changed = false;
        for (Field f : fields) {
            if (Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            if (f.getType() == int.class) {
                f.setInt(a, 99);
                changed = true;
                break;
            } else if (f.getType() == long.class) {
                f.setLong(a, 999L);
                changed = true;
                break;
            } else if (f.getType() == boolean.class) {
                f.setBoolean(a, false);
                changed = true;
                break;
            } else if (f.getType() == short.class) {
                f.setShort(a, (short) 8);
                changed = true;
                break;
            } else if (f.getType() == byte.class) {
                f.setByte(a, (byte) 4);
                changed = true;
                break;
            } else if (f.getType() == char.class) {
                f.setChar(a, 'y');
                changed = true;
                break;
            } else if (f.getType() == float.class) {
                f.setFloat(a, 9.87f);
                changed = true;
                break;
            } else if (f.getType() == double.class) {
                f.setDouble(a, 7.89);
                changed = true;
                break;
            }
        }

        // If the class has no primitive fields we still want to assert that the hash codes differ
        // after we have altered something (e.g., a reference field). In that case we set a reference
        // field to a new object.
        if (!changed) {
            for (Field f : fields) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                if (!f.getType().isPrimitive()) {
                    f.set(a, new Object());
                    break;
                }
            }
        }

        assertNotEquals("Objects with different state should have different hashCodes",
                a.hashCode(), b.hashCode());
    }
}
