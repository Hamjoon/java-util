package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_14_SBDUTest {

    // ----- Test hierarchy -------------------------------------------------
    static class Parent {
        private int a;                     // collides with Child.a
        protected String b;
        public static int staticField;
        private long collision;            // collides with Child.collision
    }

    static class Child extends Parent {
        private double a;                  // hides Parent.a
        private int collision;             // hides Parent.collision
        private char c;
    }

    // ----- Test -----------------------------------------------------------
    @Test
    public void testGetAllDeclaredFieldsMap() {
        // 1️⃣  No filter – everything should be present
        Map<String, Field> allMap = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, f -> true);

        // Expected simple‑name keys (child fields win on collisions)
        assertTrue(allMap.containsKey("a"));
        assertTrue(allMap.containsKey("b"));
        assertTrue(allMap.containsKey("c"));
        assertTrue(allMap.containsKey("staticField"));
        assertTrue(allMap.containsKey("collision"));

        // Expected fully‑qualified keys for the parent fields that were shadowed
        String parentAKey = Parent.class.getName() + ".a";
        String parentCollisionKey = Parent.class.getName() + ".collision";
        assertTrue("Parent field 'a' should be stored under its qualified name", allMap.containsKey(parentAKey));
        assertTrue("Parent field 'collision' should be stored under its qualified name", allMap.containsKey(parentCollisionKey));

        // Verify that the simple‑name entries refer to the Child's declarations
        assertEquals("Child should own the simple name 'a'", Child.class, allMap.get("a").getDeclaringClass());
        assertEquals("Child should own the simple name 'collision'", Child.class, allMap.get("collision").getDeclaringClass());

        // Verify that the qualified entries refer to the Parent's declarations
        assertEquals("Parent should own the qualified name for 'a'", Parent.class, allMap.get(parentAKey).getDeclaringClass());
        assertEquals("Parent should own the qualified name for 'collision'", Parent.class, allMap.get(parentCollisionKey).getDeclaringClass());

        // Total number of entries: 5 simple names + 2 qualified names = 7
        assertEquals(7, allMap.size());

        // 2️⃣  Filter out static fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        Map<String, Field> filteredMap = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, nonStatic);

        // The static field must be absent
        assertFalse("Static field should be filtered out", filteredMap.containsKey("staticField"));
        // All other keys must still be present
        assertTrue(filteredMap.containsKey("a"));
        assertTrue(filteredMap.containsKey("b"));
        assertTrue(filteredMap.containsKey("c"));
        assertTrue(filteredMap.containsKey("collision"));
        assertTrue(filteredMap.containsKey(parentAKey));
        assertTrue(filteredMap.containsKey(parentCollisionKey));

        // Size should be one less than the unfiltered map
        assertEquals(6, filteredMap.size());
    }
}
