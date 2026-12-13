package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

public class ReflectionUtils_getDeclaredFields_11_SBUTest {

    /** Simple class with a mix of field modifiers for testing. */
    static class Sample {
        public int publicField;
        private String privateField;
        static double staticField;
        final long finalField = 0L;
    }

    @Test
    public void testGetDeclaredFields() throws IllegalAccessException {
        // Predicate that excludes static fields.
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        // First invocation – should collect the three non‑static fields.
        List<Field> fields1 = ReflectionUtils.getDeclaredFields(Sample.class, nonStatic);
        assertNotNull("Result list must not be null", fields1);
        assertEquals("Should contain exactly three non‑static fields", 3, fields1.size());

        // Verify that the expected field names are present.
        assertTrue(fields1.stream().anyMatch(f -> f.getName().equals("publicField")));
        assertTrue(fields1.stream().anyMatch(f -> f.getName().equals("privateField")));
        assertTrue(fields1.stream().anyMatch(f -> f.getName().equals("finalField")));

        // All returned fields must be made accessible by ReflectionUtils.
        Sample instance = new Sample();
        instance.publicField = 123; // set a value to later read via reflection
        for (Field f : fields1) {
            assertTrue("Field '" + f.getName() + "' should be accessible", f.isAccessible());
            if (f.getName().equals("privateField")) {
                f.set(instance, "hidden");
                assertEquals("hidden", f.get(instance));
            }
        }

        // Second invocation with the *same* predicate instance should hit the cache
        // and therefore return the exact same List object.
        List<Field> fields2 = ReflectionUtils.getDeclaredFields(Sample.class, nonStatic);
        assertSame("Subsequent call with identical predicate should return cached list", fields1, fields2);

        // A predicate that matches no fields must yield an empty (but non‑null) list.
        Predicate<Field> none = f -> false;
        List<Field> empty = ReflectionUtils.getDeclaredFields(Sample.class, none);
        assertNotNull("Empty result list must not be null", empty);
        assertTrue("Result list should be empty when predicate matches nothing", empty.isEmpty());
    }
}
