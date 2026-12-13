package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_getDeepDeclaredFieldMap_7_SBTest {

    // Simple inheritance hierarchy with a duplicate private field name "dup"
    static class Parent {
        private int dup;               // duplicate name
        protected String parentField; // unique name
    }

    static class Child extends Parent {
        private int dup;               // duplicate name (declared in child)
        public double childField;      // unique name
    }

    @Test
    public void testGetDeepDeclaredFieldMap() {
        // Act: obtain the deep declared field map for the Child class
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(Child.class);

        // The hierarchy defines 4 fields. Because there is a duplicate name,
        // the map will contain the simple name for the first occurrence and a
        // qualified name for the second occurrence, resulting in 4 entries.
        assertEquals("Map should contain 4 entries (including qualified duplicate)",
                4, fieldMap.size());

        // Verify that the unique fields are present with their simple names
        assertTrue("Map should contain parentField", fieldMap.containsKey("parentField"));
        assertTrue("Map should contain childField", fieldMap.containsKey("childField"));

        // Verify that the duplicate field name is present (simple name)
        assertTrue("Map should contain the simple duplicate name 'dup'", fieldMap.containsKey("dup"));

        // Determine which qualified key was added (Parent or Child)
        String parentQualified = Parent.class.getName() + ".dup";
        String childQualified  = Child.class.getName()  + ".dup";

        boolean hasParentQualified = fieldMap.containsKey(parentQualified);
        boolean hasChildQualified  = fieldMap.containsKey(childQualified);

        // Exactly one qualified entry must be present
        assertTrue("Map should contain a qualified duplicate entry for either Parent or Child",
                hasParentQualified ^ hasChildQualified);

        // Retrieve the Field objects
        Field simpleDupField = fieldMap.get("dup");
        Field qualifiedDupField = hasParentQualified ? fieldMap.get(parentQualified)
                                                    : fieldMap.get(childQualified);

        assertNotNull("Simple duplicate field must not be null", simpleDupField);
        assertNotNull("Qualified duplicate field must not be null", qualifiedDupField);

        // The two Field objects must come from different declaring classes
        assertNotEquals("The simple and qualified duplicate fields must be from different classes",
                simpleDupField.getDeclaringClass(), qualifiedDupField.getDeclaringClass());

        // Ensure that the simple name refers to one class and the qualified name to the other
        assertTrue("Simple duplicate field must belong to either Parent or Child",
                simpleDupField.getDeclaringClass() == Parent.class ||
                simpleDupField.getDeclaringClass() == Child.class);
        assertTrue("Qualified duplicate field must belong to the other class",
                qualifiedDupField.getDeclaringClass() == Parent.class ||
                qualifiedDupField.getDeclaringClass() == Child.class);
        assertNotEquals("Both duplicate fields must not belong to the same class",
                simpleDupField.getDeclaringClass(), qualifiedDupField.getDeclaringClass());
    }
}
