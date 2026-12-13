package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_STest {

    // Simple inheritance hierarchy to exercise field collection and hiding
    public static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public double superPublic;
    }

    public static class SubClass extends SuperClass {
        private long subPrivate;
        // Hides SuperClass.superPublic with a different type
        public String superPublic;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        Map<String, Field> fields = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);
        assertNotNull("Resulting map should not be null", fields);
        // Expect exactly the four distinct field names declared across the hierarchy
        assertEquals("Map should contain four entries", 4, fields.size());

        assertTrue("Map should contain superPrivate", fields.containsKey("superPrivate"));
        assertTrue("Map should contain superProtected", fields.containsKey("superProtected"));
        assertTrue("Map should contain subPrivate", fields.containsKey("subPrivate"));
        assertTrue("Map should contain superPublic", fields.containsKey("superPublic"));

        // The superPublic entry must refer to the field declared in SubClass (hiding the superclass field)
        Field superPublicField = fields.get("superPublic");
        assertEquals("superPublic field should be declared in SubClass",
                SubClass.class, superPublicField.getDeclaringClass());
        assertEquals("superPublic field type should be String (the SubClass version)",
                String.class, superPublicField.getType());
    }
}
