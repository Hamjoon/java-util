package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFieldsMap(Class, Predicate)}.
 */
public class ReflectionUtils_getAllDeclaredFieldsMap_15_SDTest {

    // ----- Test hierarchy -------------------------------------------------
    static class Parent {
        public int a;
        protected String b;
        private double c;
        // field that will be shadowed in the child class
        public String shadow;
    }

    static class Child extends Parent {
        private int d;
        // shadows Parent.shadow
        public String shadow;
    }

    // ---------------------------------------------------------------------

    @Test
    public void testGetAllDeclaredFieldsMap() throws Exception {
        // 1️⃣  Retrieve **all** fields (no filtering)
        Map<String, Field> allFields = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, f -> true);

        // Simple‑name mappings for non‑colliding fields
        assertEquals(Parent.class.getDeclaredField("a"), allFields.get("a"));
        assertEquals(Parent.class.getDeclaredField("b"), allFields.get("b"));
        assertEquals(Parent.class.getDeclaredField("c"), allFields.get("c"));
        assertEquals(Child.class.getDeclaredField("d"),  allFields.get("d"));

        // Child's shadow field must win the simple‑name entry
        assertEquals(Child.class.getDeclaredField("shadow"), allFields.get("shadow"));

        // Parent's shadow field must still be accessible via a fully‑qualified key
        String parentShadowKey = Parent.class.getName() + ".shadow";
        assertTrue("Parent's shadow field should be present with a qualified key",
                allFields.containsKey(parentShadowKey));
        assertEquals(Parent.class.getDeclaredField("shadow"), allFields.get(parentShadowKey));

        // No stray simple‑name entry for the parent shadow field
        assertFalse("Parent's shadow field must not appear under the simple name",
                allFields.containsKey("shadowParent"));

        // 2️⃣  Apply a filter predicate (exclude fields whose name starts with 'a')
        Predicate<Field> noA = f -> !f.getName().startsWith("a");
        Map<String, Field> filtered = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, noA);

        // The field "a" must be omitted
        assertFalse("Filtered map must not contain field 'a'", filtered.containsKey("a"));

        // All other fields (including the shadow handling) must still be present
        assertTrue(filtered.containsKey("b"));
        assertTrue(filtered.containsKey("c"));
        assertTrue(filtered.containsKey("d"));
        assertTrue(filtered.containsKey("shadow"));
        assertEquals(Child.class.getDeclaredField("shadow"), filtered.get("shadow"));
        assertTrue(filtered.containsKey(parentShadowKey));
        assertEquals(Parent.class.getDeclaredField("shadow"), filtered.get(parentShadowKey));

        // Verify map size expectations (optional sanity check)
        int expectedSize = 7; // a,b,c,d,shadow(simple),Parent.shadow(qualified), plus any other inherited fields
        assertThat("Map size should match expected number of entries", filtered.size(), Matchers.is(expectedSize));
    }
}
