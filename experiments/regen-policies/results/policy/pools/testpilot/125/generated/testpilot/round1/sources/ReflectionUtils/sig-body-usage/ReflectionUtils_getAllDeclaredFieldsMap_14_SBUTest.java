package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.function.Predicate;

public class ReflectionUtils_getAllDeclaredFieldsMap_14_SBUTest {

    // Simple inheritance hierarchy with a duplicate field name
    static class Parent {
        private int duplicate;          // same name as in Child
        protected String parentField;
        public static final int STATIC_FIELD = 42;
    }

    static class Child extends Parent {
        private String duplicate;       // hides Parent.duplicate
        public double childField;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // 1️⃣ Retrieve the complete map (no filtering)
        Map<String, Field> fullMap = ReflectionUtils.getAllDeclaredFieldsMap(Child.class, f -> true);

        // Expected fields:
        // Child.duplicate  -> key "duplicate"
        // Child.childField  -> key "childField"
        // Parent.parentField-> key "parentField"
        // Parent.STATIC_FIELD -> key "STATIC_FIELD"
        // Parent.duplicate (name clash) -> key "com.cedarsoftware.util.ReflectionUtils_getAllDeclaredFieldsMap_14_SBUTest$Parent.duplicate"
        assertEquals("Map should contain 5 entries", 5, fullMap.size());

        // Verify the unqualified duplicate refers to the Child's field
        Field childDup = fullMap.get("duplicate");
        assertNotNull("Unqualified 'duplicate' should be present", childDup);
        assertEquals("Unqualified 'duplicate' should be declared in Child", Child.class, childDup.getDeclaringClass());

        // Verify the qualified duplicate refers to the Parent's field
        String parentDupKey = Parent.class.getName() + ".duplicate";
        Field parentDup = fullMap.get(parentDupKey);
        assertNotNull("Qualified duplicate key should be present", parentDup);
        assertEquals("Qualified duplicate should be declared in Parent", Parent.class, parentDup.getDeclaringClass());

        // 2️⃣ Retrieve a map that excludes static fields
        Map<String, Field> nonStaticMap = ReflectionUtils.getAllDeclaredFieldsMap(
                Child.class,
                f -> !Modifier.isStatic(f.getModifiers())
        );

        assertFalse("Static field should be filtered out", nonStaticMap.containsKey("STATIC_FIELD"));
        assertTrue("Child duplicate should be present", nonStaticMap.containsKey("duplicate"));
        assertTrue("Child childField should be present", nonStaticMap.containsKey("childField"));
        assertTrue("Parent parentField should be present", nonStaticMap.containsKey("parentField"));
        // The qualified parent duplicate is still present because it is non‑static
        assertTrue("Qualified parent duplicate should be present", nonStaticMap.containsKey(parentDupKey));
        assertEquals("Map should contain 4 non‑static entries", 4, nonStaticMap.size());

        // 3️⃣ Verify null arguments are rejected (Convention.throwIfNull throws an exception)
        try {
            ReflectionUtils.getAllDeclaredFieldsMap(null, f -> true);
            fail("Expected an exception when class argument is null");
        } catch (Exception ignored) {
            // Expected path
        }

        try {
            ReflectionUtils.getAllDeclaredFieldsMap(Child.class, null);
            fail("Expected an exception when predicate argument is null");
        } catch (Exception ignored) {
            // Expected path
        }
    }
}
