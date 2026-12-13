package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_14_SDUTest {

    // ----- test hierarchy -------------------------------------------------
    public static class Parent {
        public int a;                 // will be shadowed
        protected String b;
        private double c;
        static int staticField;
    }

    public static class Child extends Parent {
        public int a;                 // shadows Parent.a
        int d;
    }

    // ----------------------------------------------------------------------
    @Test
    public void testGetAllDeclaredFieldsMap() throws Exception {
        // 1️⃣  Unfiltered map – all fields, including static ones
        Map<String, Field> allMap = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, f -> true);
        assertNotNull(allMap);

        // Expected total entries: Parent (a,b,c,staticField) + Child (a,d) = 6
        assertEquals(6, allMap.size());

        // Child's shadowing field should be reachable by the simple name "a"
        Field childA = Child.class.getDeclaredField("a");
        assertTrue(allMap.containsKey("a"));
        assertEquals(childA, allMap.get("a"));

        // Parent's shadowed field must be reachable by its fully‑qualified name
        Field parentA = Parent.class.getDeclaredField("a");
        String parentAKey = Parent.class.getName() + ".a";
        assertTrue(allMap.containsKey(parentAKey));
        assertEquals(parentA, allMap.get(parentAKey));

        // Non‑shadowed fields should be reachable by their simple names
        Field parentB = Parent.class.getDeclaredField("b");
        assertTrue(allMap.containsKey("b"));
        assertEquals(parentB, allMap.get("b"));

        Field parentC = Parent.class.getDeclaredField("c");
        assertTrue(allMap.containsKey("c"));
        assertEquals(parentC, allMap.get("c"));

        Field childD = Child.class.getDeclaredField("d");
        assertTrue(allMap.containsKey("d"));
        assertEquals(childD, allMap.get("d"));

        Field staticFld = Parent.class.getDeclaredField("staticField");
        assertTrue(allMap.containsKey("staticField"));
        assertEquals(staticFld, allMap.get("staticField"));

        // 2️⃣  Filtered map – exclude static fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        Map<String, Field> filteredMap = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, nonStatic);
        assertNotNull(filteredMap);

        // Now we should have 5 entries (staticField removed)
        assertEquals(5, filteredMap.size());
        assertFalse(filteredMap.containsKey("staticField"));
        // Ensure the rest of the entries are still present
        assertTrue(filteredMap.containsKey("a"));
        assertTrue(filteredMap.containsKey(parentAKey));
        assertTrue(filteredMap.containsKey("b"));
        assertTrue(filteredMap.containsKey("c"));
        assertTrue(filteredMap.containsKey("d"));
    }
}
