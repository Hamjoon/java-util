package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReflectionUtils_getDeepDeclaredFieldMap_7_SBTest {

    // -------------------------------------------------------------------------
    // Test fixture classes
    // -------------------------------------------------------------------------
    static class Base {
        private int duplicate;          // same name as in Sub
        protected String baseField;
        public int publicBase;
    }

    static class Sub extends Base {
        private int duplicate;          // hides Base.duplicate
        private double subField;
        public String publicSub;
    }

    // -------------------------------------------------------------------------
    // Test
    // -------------------------------------------------------------------------
    @Test
    public void testGetDeepDeclaredFieldMap() {
        // Act
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(Sub.class);

        // -----------------------------------------------------------------
        // Verify that all expected fields are present
        // -----------------------------------------------------------------
        // Fields that are unique in the hierarchy
        assertTrue("Missing field: baseField", fieldMap.containsKey("baseField"));
        assertTrue("Missing field: publicBase", fieldMap.containsKey("publicBase"));
        assertTrue("Missing field: subField", fieldMap.containsKey("subField"));
        assertTrue("Missing field: publicSub", fieldMap.containsKey("publicSub"));

        // Duplicate field name handling
        // The simple name should map to the field declared in Sub (the most derived class)
        assertTrue("Missing field: duplicate (simple name)", fieldMap.containsKey("duplicate"));
        Field dupSimple = fieldMap.get("duplicate");
        assertEquals("The simple 'duplicate' entry should be the Sub's field",
                Sub.class, dupSimple.getDeclaringClass());

        // The hidden field from Base must be stored with a qualified key
        String qualifiedKey = Base.class.getName() + ".duplicate";
        assertTrue("Missing qualified field: " + qualifiedKey, fieldMap.containsKey(qualifiedKey));
        Field dupQualified = fieldMap.get(qualifiedKey);
        assertEquals("The qualified entry should be the Base's field",
                Base.class, dupQualified.getDeclaringClass());

        // -----------------------------------------------------------------
        // Verify map size (6 distinct fields: 4 unique + 2 duplicates)
        // -----------------------------------------------------------------
        assertEquals("Unexpected number of entries in the field map", 6, fieldMap.size());
    }
}
