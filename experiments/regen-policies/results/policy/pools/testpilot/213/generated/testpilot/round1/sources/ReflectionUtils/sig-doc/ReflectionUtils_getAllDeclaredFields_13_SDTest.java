package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFields_13_SDTest {

    // Simple inheritance hierarchy for testing
    static class SuperClass {
        private int superField;
        protected String superProtected;
        public static final double SUPER_CONST = 1.0;
        transient long superTransient;   // should be filtered out
    }

    static class SubClass extends SuperClass {
        private long subField;
        public String subPublic;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Filter out transient fields
        Predicate<Field> nonTransient = f -> !Modifier.isTransient(f.getModifiers());

        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class, nonTransient);

        // Basic sanity checks
        assertNotNull("Resulting list must not be null", fields);
        assertEquals("Should contain exactly 5 non‑transient fields", 5, fields.size());

        // Verify order: subclass fields first, then superclass fields
        assertEquals("First field should be declared in SubClass",
                SubClass.class, fields.get(0).getDeclaringClass());
        assertEquals("Last field should be declared in SuperClass",
                SuperClass.class, fields.get(fields.size() - 1).getDeclaringClass());

        // Verify that all returned fields are indeed non‑transient
        for (Field f : fields) {
            assertFalse("Field '" + f.getName() + "' must not be transient",
                    Modifier.isTransient(f.getModifiers()));
        }

        // Verify that the list is unmodifiable
        try {
            fields.add(fields.get(0));
            fail("The returned list must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
