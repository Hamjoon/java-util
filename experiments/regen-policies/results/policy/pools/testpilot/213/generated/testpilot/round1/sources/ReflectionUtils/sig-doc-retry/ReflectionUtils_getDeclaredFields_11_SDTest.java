package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getDeclaredFields_11_SDTest {

    // Sample class with a mix of field modifiers
    static class TestClass {
        public int a;
        private String b;
        static double c;
        protected boolean d;
    }

    @Test
    public void testGetDeclaredFields() {
        // Filter: exclude static fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        // First retrieval
        List<Field> fields = ReflectionUtils.getDeclaredFields(TestClass.class, nonStatic);
        assertEquals("Should return three non‑static fields", 3, fields.size());

        // Verify that the expected fields are present (order is not guaranteed)
        assertThat(fields, Matchers.containsInAnyOrder(
                Matchers.hasProperty("name", Matchers.is("a")),
                Matchers.hasProperty("name", Matchers.is("b")),
                Matchers.hasProperty("name", Matchers.is("d"))
        ));

        // The returned list must be unmodifiable
        try {
            fields.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Caching: a second call with the same arguments should return the same list instance
        List<Field> fieldsAgain = ReflectionUtils.getDeclaredFields(TestClass.class, nonStatic);
        assertSame("Result should be cached and identical", fields, fieldsAgain);

        // Null class argument should throw IllegalArgumentException
        try {
            ReflectionUtils.getDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Null predicate argument should throw IllegalArgumentException
        try {
            ReflectionUtils.getDeclaredFields(TestClass.class, (Predicate<Field>) null);
            fail("Expected IllegalArgumentException for null predicate argument");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
