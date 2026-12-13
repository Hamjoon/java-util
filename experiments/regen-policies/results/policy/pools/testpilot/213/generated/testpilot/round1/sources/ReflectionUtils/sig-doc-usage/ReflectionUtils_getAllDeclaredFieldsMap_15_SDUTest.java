package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_SDUTest {

    // ---------- Test hierarchy ----------
    public static class Parent {
        public int a;
        protected String b;
        private double c;
        static int staticField;
        public int collision = 1;          // field that will be shadowed
    }

    public static class Child extends Parent {
        private int d;
        public String collision = "child"; // shadows Parent.collision
    }

    @Test
    public void testGetAllDeclaredFieldsMap() throws Exception {
        // 1️⃣  Full map – no filtering
        Map<String, Field> allMap = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, f -> true);

        // Child's shadowing field should be reachable by the simple name
        assertTrue("Map should contain simple name for child field 'collision'", allMap.containsKey("collision"));
        assertEquals("Simple name 'collision' must map to Child's field",
                Child.class.getDeclaredField("collision"), allMap.get("collision"));

        // Parent's colliding field must be reachable by its fully‑qualified name
        String parentCollisionKey = Parent.class.getName() + ".collision";
        assertTrue("Map should contain fully‑qualified name for parent field 'collision'", allMap.containsKey(parentCollisionKey));
        assertEquals("Fully‑qualified key must map to Parent's field",
                Parent.class.getDeclaredField("collision"), allMap.get(parentCollisionKey));

        // Other (non‑colliding) fields are mapped by their simple names
        assertEquals(Parent.class.getDeclaredField("a"), allMap.get("a"));
        assertEquals(Parent.class.getDeclaredField("b"), allMap.get("b"));
        assertEquals(Parent.class.getDeclaredField("c"), allMap.get("c"));
        assertEquals(Child.class.getDeclaredField("d"),   allMap.get("d"));

        // Static fields are also present when no filter is applied
        assertTrue("Static field should be present when no filter is used", allMap.containsKey("staticField"));
        assertEquals(Parent.class.getDeclaredField("staticField"), allMap.get("staticField"));

        // 2️⃣  Apply a predicate that excludes static fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        Map<String, Field> nonStaticMap = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, nonStatic);
        assertFalse("Static field must be filtered out", nonStaticMap.containsKey("staticField"));
        // other fields must still be present
        assertTrue(nonStaticMap.containsKey("a"));
        assertTrue(nonStaticMap.containsKey("collision"));
        assertTrue(nonStaticMap.containsKey(parentCollisionKey));

        // 3️⃣  IllegalArgumentException for null class argument
        try {
            ReflectionUtils.getAllDeclaredFieldsMap(null, f -> true);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 4️⃣  IllegalArgumentException for null predicate argument
        try {
            ReflectionUtils.getAllDeclaredFieldsMap(Child.class, null);
            fail("Expected IllegalArgumentException when predicate argument is null");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
