package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_getDeepDeclaredFieldMap_7_SBDTest {

    // Superclass with a private field that collides with a subclass field
    static class SuperClass {
        private int duplicate;               // collides with SubClass.duplicate
        protected String protectedField;
        public double superPublic;
    }

    // Subclass that extends SuperClass and also defines a private field with the same name
    static class SubClass extends SuperClass {
        private int duplicate;               // collides with SuperClass.duplicate
        private long subOnly;
        public int subPublic;
    }

    @Test
    public void testGetDeepDeclaredFieldMap() {
        // Exercise the method under test
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(SubClass.class);

        // Verify the total number of distinct entries (6 expected)
        assertEquals("Unexpected number of fields returned", 6, fieldMap.size());

        // ---- Collision handling -------------------------------------------------
        // The subclass's private field should win the simple name key "duplicate"
        assertTrue("Map should contain key 'duplicate'", fieldMap.containsKey("duplicate"));
        Field dupSub = fieldMap.get("duplicate");
        assertEquals("Field 'duplicate' should be declared in SubClass",
                SubClass.class, dupSub.getDeclaringClass());

        // The superclass's private field should be stored under a qualified key
        String qualifiedSuperKey = SuperClass.class.getName() + ".duplicate";
        assertTrue("Map should contain qualified key for superclass duplicate", fieldMap.containsKey(qualifiedSuperKey));
        Field dupSuper = fieldMap.get(qualifiedSuperKey);
        assertEquals("Qualified field should be declared in SuperClass",
                SuperClass.class, dupSuper.getDeclaringClass());

        // ---- Non‑colliding fields ------------------------------------------------
        // protected field from SuperClass
        assertTrue("Map should contain key 'protectedField'", fieldMap.containsKey("protectedField"));
        assertEquals("protectedField should be declared in SuperClass",
                SuperClass.class, fieldMap.get("protectedField").getDeclaringClass());

        // public field from SuperClass
        assertTrue("Map should contain key 'superPublic'", fieldMap.containsKey("superPublic"));
        assertEquals("superPublic should be declared in SuperClass",
                SuperClass.class, fieldMap.get("superPublic").getDeclaringClass());

        // private field unique to SubClass
        assertTrue("Map should contain key 'subOnly'", fieldMap.containsKey("subOnly"));
        assertEquals("subOnly should be declared in SubClass",
                SubClass.class, fieldMap.get("subOnly").getDeclaringClass());

        // public field unique to SubClass
        assertTrue("Map should contain key 'subPublic'", fieldMap.containsKey("subPublic"));
        assertEquals("subPublic should be declared in SubClass",
                SubClass.class, fieldMap.get("subPublic").getDeclaringClass());
    }
}
