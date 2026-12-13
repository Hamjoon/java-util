package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_11_SBDUTest {

    // Simple class with a variety of fields for testing
    static class TestClass {
        public int publicField;
        private String privateField;
        protected double protectedField;
        static long staticField;
    }

    @Test
    public void testGetDeclaredFields() {
        // Predicate that filters out static fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        // First invocation – should return the three non‑static fields
        List<Field> fields = ReflectionUtils.getDeclaredFields(TestClass.class, nonStatic);
        assertEquals("Expected three non‑static fields", 3, fields.size());

        // Verify that the correct fields are present (order is not guaranteed)
        assertThat(fields, containsInAnyOrder(
                hasProperty("name", is("publicField")),
                hasProperty("name", is("privateField")),
                hasProperty("name", is("protectedField"))
        ));

        // All returned fields should have been made accessible by ReflectionUtils
        for (Field f : fields) {
            assertTrue("Field '" + f.getName() + "' should be accessible", f.canAccess(null));
        }

        // The list must be unmodifiable
        try {
            fields.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException ignored) { }

        // Second invocation with the same predicate instance should hit the cache and return the same list object
        List<Field> cachedFields = ReflectionUtils.getDeclaredFields(TestClass.class, nonStatic);
        assertSame("Subsequent call should return the cached list instance", fields, cachedFields);

        // Null class argument – should throw IllegalArgumentException
        try {
            ReflectionUtils.getDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException ignored) { }

        // Null predicate argument – should throw IllegalArgumentException
        try {
            ReflectionUtils.getDeclaredFields(TestClass.class, (Predicate<Field>) null);
            fail("Expected IllegalArgumentException for null predicate argument");
        } catch (IllegalArgumentException ignored) { }
    }
}
