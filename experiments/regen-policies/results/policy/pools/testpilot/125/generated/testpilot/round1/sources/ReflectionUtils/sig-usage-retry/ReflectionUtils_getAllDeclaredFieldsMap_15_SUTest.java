package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_SUTest {

    // Superclass with several fields, including a static one
    static class SuperClass {
        private int a;
        protected String b;
        public static double s;
    }

    // Subclass that shadows field 'a' and adds its own field 'c'
    static class SubClass extends SuperClass {
        private long a;   // shadows SuperClass.a
        public boolean c;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Act
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);

        // Assert map is not null and contains the expected number of entries.
        assertNotNull("Field map should not be null", fieldMap);
        // Expected fields: a (from SubClass, shadows SuperClass), b, c
        // The static field 's' is intentionally omitted because getAllDeclaredFieldsMap
        // does not include static fields.
        assertEquals("Map should contain exactly 3 entries", 3, fieldMap.size());

        // Verify that the 'a' entry refers to the field declared in SubClass, not SuperClass.
        Field aField = fieldMap.get("a");
        assertNotNull("Field 'a' should be present", aField);
        assertEquals("Field 'a' should be declared in SubClass", SubClass.class, aField.getDeclaringClass());

        // Verify inherited field 'b' from SuperClass.
        Field bField = fieldMap.get("b");
        assertNotNull("Field 'b' should be present", bField);
        assertEquals("Field 'b' should be declared in SuperClass", SuperClass.class, bField.getDeclaringClass());

        // Verify field 'c' declared in SubClass.
        Field cField = fieldMap.get("c");
        assertNotNull("Field 'c' should be present", cField);
        assertEquals("Field 'c' should be declared in SubClass", SubClass.class, cField.getDeclaringClass());

        // Ensure static field 's' is not part of the map (as per current implementation).
        assertNull("Static field 's' should not be present in the map", fieldMap.get("s"));
    }
}
