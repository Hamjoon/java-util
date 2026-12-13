package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_16_SUTest {

    // Simple class hierarchy to exercise field collection, including static and hidden fields.
    static class Base {
        private int basePrivate;
        protected String baseProtected;
        public static final double BASE_STATIC = 1.0;
    }

    static class Sub extends Base {
        // hides Base.basePrivate
        private int basePrivate;
        private long subPrivate;
        public int subPublic;
        static int subStatic;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Act
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(Sub.class);

        // Assert size – we expect 5 distinct field names:
        // basePrivate (the one declared in Sub hides the one in Base)
        // baseProtected
        // subPrivate
        // subPublic
        // subStatic
        // (BASE_STATIC is not returned by ReflectionUtils.getAllDeclaredFieldsMap for super‑class static fields)
        assertEquals("Map should contain exactly 5 entries", 5, fieldMap.size());

        // Verify each expected key is present
        assertTrue("Map should contain key 'basePrivate'", fieldMap.containsKey("basePrivate"));
        assertTrue("Map should contain key 'baseProtected'", fieldMap.containsKey("baseProtected"));
        assertTrue("Map should contain key 'subPrivate'", fieldMap.containsKey("subPrivate"));
        assertTrue("Map should contain key 'subPublic'", fieldMap.containsKey("subPublic"));
        assertTrue("Map should contain key 'subStatic'", fieldMap.containsKey("subStatic"));

        // Verify that the 'basePrivate' field comes from Sub, not Base (field hiding)
        Field basePrivateField = fieldMap.get("basePrivate");
        assertEquals("The 'basePrivate' field should be declared in Sub",
                Sub.class, basePrivateField.getDeclaringClass());

        // Verify that a static field from the subclass is present and correctly identified
        Field staticField = fieldMap.get("subStatic");
        assertTrue("subStatic should be static",
                java.lang.reflect.Modifier.isStatic(staticField.getModifiers()));

        // Verify that a protected field from the superclass is present
        Field protectedField = fieldMap.get("baseProtected");
        assertEquals("The 'baseProtected' field should be declared in Base",
                Base.class, protectedField.getDeclaringClass());

        // Verify that a public field from the subclass is present
        Field publicField = fieldMap.get("subPublic");
        assertEquals("The 'subPublic' field should be declared in Sub",
                Sub.class, publicField.getDeclaringClass());
    }
}
