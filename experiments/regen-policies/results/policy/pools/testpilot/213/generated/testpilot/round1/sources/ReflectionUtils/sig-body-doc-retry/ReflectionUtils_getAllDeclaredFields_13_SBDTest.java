package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;
import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFields_13_SBDTest {

    // Superclass with a mix of instance, static and transient fields
    static class SuperClass {
        private int superField;
        protected String superProtected;
        public static final int SUPER_CONST = 10;
        private transient long superTransient;
    }

    // Subclass that adds its own fields
    static class SubClass extends SuperClass {
        private double subField;
        public String subPublic;
        static int subStatic;
        private transient boolean subTransient;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Predicate that excludes static and transient fields
        Predicate<Field> nonStatic = f ->
                !Modifier.isStatic(f.getModifiers()) && !Modifier.isTransient(f.getModifiers());

        // Retrieve fields from SubClass hierarchy using the predicate
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class, nonStatic);

        // Expected instance fields (subclass fields first, then superclass fields)
        assertEquals("Unexpected number of fields returned", 4, fields.size());
        assertEquals("subField", fields.get(0).getName());
        assertEquals("subPublic", fields.get(1).getName());
        assertEquals("superField", fields.get(2).getName());
        assertEquals("superProtected", fields.get(3).getName());

        // Verify that each returned field is indeed non‑static and non‑transient
        for (Field f : fields) {
            assertFalse("Field should not be static: " + f.getName(),
                    Modifier.isStatic(f.getModifiers()));
            assertFalse("Field should not be transient: " + f.getName(),
                    Modifier.isTransient(f.getModifiers()));
        }

        // ---- Verify argument validation ----
        // Null predicate should cause IllegalArgumentException
        try {
            ReflectionUtils.getAllDeclaredFields(SubClass.class, null);
            fail("Expected IllegalArgumentException for null predicate");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Null class should cause IllegalArgumentException
        try {
            ReflectionUtils.getAllDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
