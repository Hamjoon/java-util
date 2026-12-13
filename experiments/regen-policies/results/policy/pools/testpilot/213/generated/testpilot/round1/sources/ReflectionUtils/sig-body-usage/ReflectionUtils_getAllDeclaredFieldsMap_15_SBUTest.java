package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_SBUTest {

    // Superclass with a private field named "a" and a static field
    static class SuperClass {
        private int a;               // duplicate name with subclass
        protected String b;
        public static int staticField;
    }

    // Subclass that also declares a private field named "a"
    static class SubClass extends SuperClass {
        private int a;               // hides SuperClass.a
        public double c;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // ---------- No filter (all fields) ----------
        Map<String, Field> allFields = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class, f -> true);

        // Expected fields:
        // SubClass: a, c
        // SuperClass: a (duplicate), b, staticField
        // Total entries = 5 (duplicate name yields two map entries)
        assertEquals("Map should contain 5 entries (including duplicate field name)", 5, allFields.size());

        // Plain name "a" should refer to the field declared in SubClass
        assertTrue("Map should contain key \"a\"", allFields.containsKey("a"));
        assertEquals("Field \"a\" should be declared in SubClass",
                SubClass.class, allFields.get("a").getDeclaringClass());

        // The duplicate field from SuperClass should be stored with a qualified key
        String qualifiedSuperA = SuperClass.class.getName() + ".a";
        assertTrue("Map should contain qualified key for SuperClass's a", allFields.containsKey(qualifiedSuperA));
        assertEquals("Qualified field should be declared in SuperClass",
                SuperClass.class, allFields.get(qualifiedSuperA).getDeclaringClass());

        // Other fields
        assertTrue("Map should contain field \"b\"", allFields.containsKey("b"));
        assertEquals("Field \"b\" should be declared in SuperClass",
                SuperClass.class, allFields.get("b").getDeclaringClass());

        assertTrue("Map should contain field \"c\"", allFields.containsKey("c"));
        assertEquals("Field \"c\" should be declared in SubClass",
                SubClass.class, allFields.get("c").getDeclaringClass());

        assertTrue("Map should contain static field \"staticField\"", allFields.containsKey("staticField"));
        assertEquals("staticField should be declared in SuperClass",
                SuperClass.class, allFields.get("staticField").getDeclaringClass());

        // ---------- Filter out static fields ----------
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        Map<String, Field> nonStaticFields = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class, nonStatic);

        // Now we expect 4 entries (staticField removed)
        assertEquals("Map should contain 4 entries after filtering static fields", 4, nonStaticFields.size());
        assertFalse("staticField should be filtered out", nonStaticFields.containsKey("staticField"));
        // The rest of the assertions are the same as above (except staticField)
        assertTrue(nonStaticFields.containsKey("a"));
        assertEquals(SubClass.class, nonStaticFields.get("a").getDeclaringClass());

        assertTrue(nonStaticFields.containsKey(qualifiedSuperA));
        assertEquals(SuperClass.class, nonStaticFields.get(qualifiedSuperA).getDeclaringClass());

        assertTrue(nonStaticFields.containsKey("b"));
        assertEquals(SuperClass.class, nonStaticFields.get("b").getDeclaringClass());

        assertTrue(nonStaticFields.containsKey("c"));
        assertEquals(SubClass.class, nonStaticFields.get("c").getDeclaringClass());
    }
}
