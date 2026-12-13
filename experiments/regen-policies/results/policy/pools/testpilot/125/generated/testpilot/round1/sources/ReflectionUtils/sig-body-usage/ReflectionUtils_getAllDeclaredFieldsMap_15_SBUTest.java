package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_SBUTest {

    // Base class with a variety of fields
    static class Base {
        public int basePublic;
        protected String baseProtected;
        private double basePrivate;
        static int baseStatic;
    }

    // Subclass that hides one field and adds its own
    static class Derived extends Base {
        private long derivedPrivate;
        // hides Base.basePublic
        public int basePublic;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Act
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(Derived.class);

        // Assert that the map contains all distinct field names from the hierarchy
        assertNotNull("Returned map must not be null", fieldMap);
        assertEquals("Map should contain exactly 5 distinct field names", 5, fieldMap.size());

        // Expected field names
        assertTrue("Map should contain 'derivedPrivate'", fieldMap.containsKey("derivedPrivate"));
        assertTrue("Map should contain 'basePublic'", fieldMap.containsKey("basePublic"));
        assertTrue("Map should contain 'baseProtected'", fieldMap.containsKey("baseProtected"));
        assertTrue("Map should contain 'basePrivate'", fieldMap.containsKey("basePrivate"));
        assertTrue("Map should contain 'baseStatic'", fieldMap.containsKey("baseStatic"));

        // Verify that the 'basePublic' entry refers to the field declared in Derived (hiding the one in Base)
        Field basePublicField = fieldMap.get("basePublic");
        assertEquals("The 'basePublic' field should be declared in Derived",
                Derived.class, basePublicField.getDeclaringClass());

        // Verify that other fields are declared in the correct classes
        assertEquals("The 'derivedPrivate' field should be declared in Derived",
                Derived.class, fieldMap.get("derivedPrivate").getDeclaringClass());
        assertEquals("The 'baseProtected' field should be declared in Base",
                Base.class, fieldMap.get("baseProtected").getDeclaringClass());
        assertEquals("The 'basePrivate' field should be declared in Base",
                Base.class, fieldMap.get("basePrivate").getDeclaringClass());
        assertEquals("The 'baseStatic' field should be declared in Base",
                Base.class, fieldMap.get("baseStatic").getDeclaringClass());
    }
}
