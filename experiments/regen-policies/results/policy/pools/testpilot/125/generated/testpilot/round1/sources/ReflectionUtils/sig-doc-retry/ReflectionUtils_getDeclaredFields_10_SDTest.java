package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class, java.util.function.Predicate)}.
 */
public class ReflectionUtils_getDeclaredFields_10_SDTest {

    // Sample class with a mix of static, public, protected and private fields.
    static class Sample {
        public int a;
        private String b;
        static double c;
        protected boolean d;
    }

    @Test
    public void testGetDeclaredFields() {
        // --------------------------------------------------------------------
        // 1. Basic filtering – exclude static fields.
        // --------------------------------------------------------------------
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        List<Field> first = ReflectionUtils.getDeclaredFields(Sample.class, nonStatic);
        assertNotNull(first);
        assertEquals("Expected three non‑static fields", 3, first.size());

        // Verify declared order (a, b, d) – static field c is filtered out.
        assertEquals("a", first.get(0).getName());
        assertEquals("b", first.get(1).getName());
        assertEquals("d", first.get(2).getName());

        // All returned fields should be made accessible.
        assertTrue(first.get(0).isAccessible());
        assertTrue(first.get(1).isAccessible());
        assertTrue(first.get(2).isAccessible());

        // --------------------------------------------------------------------
        // 2. Caching – the same request should return the same (cached) list.
        // --------------------------------------------------------------------
        List<Field> second = ReflectionUtils.getDeclaredFields(Sample.class, nonStatic);
        assertSame("Result should be cached and identical", first, second);

        // --------------------------------------------------------------------
        // 3. Filtering by name – only field "b" should be returned.
        // --------------------------------------------------------------------
        Predicate<Field> nameFilter = f -> "b".equals(f.getName());
        List<Field> nameOnly = ReflectionUtils.getDeclaredFields(Sample.class, nameFilter);
        assertEquals("Only one field should match the name filter", 1, nameOnly.size());
        assertEquals("b", nameOnly.get(0).getName());

        // --------------------------------------------------------------------
        // 4. Defensive checks – null arguments must throw IllegalArgumentException.
        // --------------------------------------------------------------------
        try {
            ReflectionUtils.getDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException ignored) { }

        try {
            // Cast null to Predicate<Field> to disambiguate the overloaded method.
            ReflectionUtils.getDeclaredFields(Sample.class, (Predicate<Field>) null);
            fail("Expected IllegalArgumentException for null predicate");
        } catch (IllegalArgumentException ignored) { }

        // --------------------------------------------------------------------
        // 5. Returned list must be unmodifiable.
        // --------------------------------------------------------------------
        assertThat(first, Matchers.instanceOf(List.class));
        try {
            first.add(first.get(0));
            fail("Expected UnsupportedOperationException when modifying the result list");
        } catch (UnsupportedOperationException ignored) { }
    }
}
