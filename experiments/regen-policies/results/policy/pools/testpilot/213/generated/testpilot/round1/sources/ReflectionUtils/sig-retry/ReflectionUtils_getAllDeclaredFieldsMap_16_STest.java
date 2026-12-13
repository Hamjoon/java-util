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

        // --------------------------------------------------------------------
        // The utility returns a map whose keys are the *simple* field name,
        // except when a field is hidden in a subclass – in that case the
        // super‑class field is stored under a qualified key
        //   "<declaringClassSimpleName>.<fieldName>"
        // Therefore we expect five entries:
        //   superField, protectedField (subclass), staticField, subField,
        //   SuperClass.protectedField (the hidden field from the super class)
        // --------------------------------------------------------------------
        assertThat("Map should contain the expected keys (including the qualified hidden field)",
                fieldMap.keySet(),
                containsInAnyOrder(
                        "superField",
                        "protectedField",               // declared in SubClass
                        "staticField",
                        "subField",
                        "SuperClass.protectedField"    // hidden field from SuperClass
                ));

        // ---- Verify the declaring class for each simple‑name entry ------------
        Field superField = fieldMap.get("superField");
        assertNotNull("superField should be present", superField);
        assertEquals(SuperClass.class, superField.getDeclaringClass());

        Field staticField = fieldMap.get("staticField");
        assertNotNull("staticField should be present", staticField);
        assertEquals(SuperClass.class, staticField.getDeclaringClass());

        Field subField = fieldMap.get("subField");
        assertNotNull("subField should be present", subField);
        assertEquals(SubClass.class, subField.getDeclaringClass());

        // The name "protectedField" is declared in both SuperClass and SubClass.
        // The map should expose the most specific (subclass) declaration under the
        // simple name.
        Field protectedField = fieldMap.get("protectedField");
        assertNotNull("protectedField (subclass) should be present", protectedField);
        assertEquals(SubClass.class, protectedField.getDeclaringClass());

        // The hidden field from the super class is stored under a qualified key.
        Field superProtectedField = fieldMap.get("SuperClass.protectedField");
        assertNotNull("SuperClass.protectedField (hidden) should be present", superProtectedField);
        assertEquals(SuperClass.class, superProtectedField.getDeclaringClass());

        // ---- Verify that all fields are made accessible -----------------------
        for (Field f : fieldMap.values()) {
            assertTrue("Field '" + f.getName() + "' should be accessible", f.isAccessible());
        }
    }
}
