package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_16_STest {

    // ----- Test fixture ----------------------------------------------------
    static class SuperClass {
        private int superField;
        protected String protectedField;
        static final double staticField = 3.14;
    }

    static class SubClass extends SuperClass {
        private long subField;
        // hides the protectedField from SuperClass
        protected String protectedField;
    }

    // ----- Test ------------------------------------------------------------
    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Act
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);

        // Assert – map contains exactly the expected field names
        assertThat("Map should contain 4 entries (unique field names)", fieldMap.keySet(),
                containsInAnyOrder("superField", "protectedField", "staticField", "subField"));

        // Assert – each entry refers to the correct declaring class
        Field superField = fieldMap.get("superField");
        assertNotNull(superField);
        assertEquals(SuperClass.class, superField.getDeclaringClass());

        Field staticField = fieldMap.get("staticField");
        assertNotNull(staticField);
        assertEquals(SuperClass.class, staticField.getDeclaringClass());

        Field subField = fieldMap.get("subField");
        assertNotNull(subField);
        assertEquals(SubClass.class, subField.getDeclaringClass());

        // The name "protectedField" is declared in both SuperClass and SubClass.
        // The utility should return the most specific (subclass) declaration.
        Field protectedField = fieldMap.get("protectedField");
        assertNotNull(protectedField);
        assertEquals(SubClass.class, protectedField.getDeclaringClass());

        // Additionally verify that the fields are accessible (ReflectionUtils usually makes them accessible)
        for (Field f : fieldMap.values()) {
            assertTrue("Field '" + f.getName() + "' should be accessible", f.isAccessible());
        }
    }
}
