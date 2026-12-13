package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFields(Class, Predicate)}.
 */
public class ReflectionUtils_getAllDeclaredFields_13_SBDUTest {

    // ----- Test hierarchy -------------------------------------------------
    static class SuperClass {
        public int superPublic;
        private String superPrivate;
        static int superStatic;
        transient long superTransient;
    }

    static class SubClass extends SuperClass {
        public double subPublic;
        private boolean subPrivate;
        static final String subStaticFinal = "CONST";
    }

    @Test
    public void testGetAllDeclaredFields() {
        // 1. filter out static fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class, nonStatic);

        // 2. verify order: subclass fields first, then superclass fields
        assertEquals("Expected 5 non‑static fields (2 from SubClass, 3 from SuperClass)",
                5, fields.size());

        // expected names in order
        String[] expected = {"subPublic", "subPrivate", "superPublic", "superPrivate", "superTransient"};
        for (int i = 0; i < expected.length; i++) {
            assertEquals("Field order mismatch at index " + i,
                    expected[i], fields.get(i).getName());
        }

        // 3. ensure the list is unmodifiable
        try {
            fields.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 4. null class argument should throw IllegalArgumentException
        try {
            ReflectionUtils.getAllDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // 5. null predicate argument should throw IllegalArgumentException
        try {
            ReflectionUtils.getAllDeclaredFields(SubClass.class, null);
            fail("Expected IllegalArgumentException for null predicate argument");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
