package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_16_SBUTest {

    // Base class with a variety of fields
    static class Base {
        public int basePublic;
        protected String baseProtected;
        private double basePrivate;
        static long baseStatic;
    }

    // Subclass that adds its own fields and hides one from Base
    static class Sub extends Base {
        public int subPublic;
        // hides Base.basePublic
        public int basePublic;
        // adds a static field with a new name
        static boolean subStatic;
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Act: obtain the map of all declared fields (including inherited) for Sub
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(Sub.class);

        // Basic sanity checks
        assertNotNull("Field map should not be null", fieldMap);
        // Expected distinct field names: basePublic (hidden), baseProtected, basePrivate,
        // baseStatic, subPublic, subStatic
        assertEquals("Unexpected number of distinct field names", 6, fieldMap.size());

        // Verify that each expected field name is present
        assertTrue("Missing field: basePublic", fieldMap.containsKey("basePublic"));
        assertTrue("Missing field: baseProtected", fieldMap.containsKey("baseProtected"));
        assertTrue("Missing field: basePrivate", fieldMap.containsKey("basePrivate"));
        assertTrue("Missing field: baseStatic", fieldMap.containsKey("baseStatic"));
        assertTrue("Missing field: subPublic", fieldMap.containsKey("subPublic"));
        assertTrue("Missing field: subStatic", fieldMap.containsKey("subStatic"));

        // The 'basePublic' entry should refer to the field declared in Sub (hiding the one in Base)
        Field basePublicField = fieldMap.get("basePublic");
        assertEquals("basePublic field should be declared in Sub class",
                Sub.class, basePublicField.getDeclaringClass());

        // The other fields should be declared in their respective classes
        assertEquals(Base.class, fieldMap.get("baseProtected").getDeclaringClass());
        assertEquals(Base.class, fieldMap.get("basePrivate").getDeclaringClass());
        assertEquals(Base.class, fieldMap.get("baseStatic").getDeclaringClass());
        assertEquals(Sub.class, fieldMap.get("subPublic").getDeclaringClass());
        assertEquals(Sub.class, fieldMap.get("subStatic").getDeclaringClass());
    }
}
