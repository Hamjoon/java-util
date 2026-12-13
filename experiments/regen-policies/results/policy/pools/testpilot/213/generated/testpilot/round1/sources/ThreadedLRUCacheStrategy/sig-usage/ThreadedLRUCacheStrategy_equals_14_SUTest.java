package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_equals_14_SUTest {

    @Test
    public void testEquals() throws Exception {
        // basic contract checks
        ThreadedLRUCacheStrategy a = new ThreadedLRUCacheStrategy();
        ThreadedLRUCacheStrategy b = new ThreadedLRUCacheStrategy();

        // reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // symmetric / consistent for two default‑constructed instances
        assertTrue("Two default instances should be equal", a.equals(b));
        assertTrue("Symmetry check", b.equals(a));

        // null and different type handling
        assertFalse("Should not be equal to null", a.equals(null));
        assertFalse("Should not be equal to an unrelated type", a.equals("some string"));

        // modify a non‑static field via reflection and verify inequality
        Field[] fields = ThreadedLRUCacheStrategy.class.getDeclaredFields();
        boolean modified = false;
        for (Field f : fields) {
            if (Modifier.isStatic(f.getModifiers())) {
                continue; // skip static fields
            }
            f.setAccessible(true);
            Class<?> type = f.getType();
            Object original = f.get(a);

            // Change the field to a different value
            if (type == int.class) {
                f.setInt(a, ((int) original) + 1);
            } else if (type == long.class) {
                f.setLong(a, ((long) original) + 1L);
            } else if (type == boolean.class) {
                f.setBoolean(a, !((boolean) original));
            } else if (type == double.class) {
                f.setDouble(a, ((double) original) + 1.0);
            } else if (type == float.class) {
                f.setFloat(a, ((float) original) + 1.0f);
            } else if (type == short.class) {
                f.setShort(a, (short) (((short) original) + 1));
            } else if (type == byte.class) {
                f.setByte(a, (byte) (((byte) original) + 1));
            } else if (type == char.class) {
                f.setChar(a, (char) (((char) original) + 1));
            } else {
                // For reference types, toggle between null and a new Object()
                if (original == null) {
                    f.set(a, new Object());
                } else {
                    f.set(a, null);
                }
            }
            modified = true;
            break; // only need to change one field
        }

        assertTrue("Test could not locate a mutable instance field to modify", modified);
        assertFalse("Objects should no longer be equal after a field change", a.equals(b));
    }
}
