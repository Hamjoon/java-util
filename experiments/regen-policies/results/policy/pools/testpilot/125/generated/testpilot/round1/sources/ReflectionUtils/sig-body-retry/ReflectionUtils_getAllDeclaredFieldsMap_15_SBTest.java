package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_15_SBTest {

    // Simple inheritance hierarchy to exercise the utility method
    static class Base {
        private int baseField;
        protected String common;
    }

    static class Sub extends Base {
        private double subField;
        public int common; // hides Base.common
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Act
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(Sub.class);

        // Assert map is not null
        assertNotNull("Returned map should not be null", fieldMap);
        // The map should contain at least the three distinct logical fields we care about
        assertTrue("Map should contain at least 3 entries", fieldMap.size() >= 3);

        // Helper to locate a field by its simple name
        Field baseField = findFieldByName(fieldMap.values(), "baseField");
        assertNotNull("Map should contain field 'baseField'", baseField);
        assertEquals(int.class, baseField.getType());
        assertEquals(Base.class, baseField.getDeclaringClass());

        Field subField = findFieldByName(fieldMap.values(), "subField");
        assertNotNull("Map should contain field 'subField'", subField);
        assertEquals(double.class, subField.getType());
        assertEquals(Sub.class, subField.getDeclaringClass());

        // There are two fields named "common": one in Base and one in Sub.
        // Verify that the Sub version is present and has the expected type.
        Field subCommon = findFieldByNameAndDeclaringClass(fieldMap.values(), "common", Sub.class);
        assertNotNull("Map should contain Sub's version of 'common'", subCommon);
        assertEquals(int.class, subCommon.getType());

        // Optionally verify that the Base version also exists (depends on implementation)
        Field baseCommon = findFieldByNameAndDeclaringClass(fieldMap.values(), "common", Base.class);
        assertNotNull("Map should contain Base's version of 'common'", baseCommon);
        assertEquals(String.class, baseCommon.getType());
    }

    /**
     * Finds a field in the collection whose simple name matches the supplied name.
     */
    private static Field findFieldByName(Collection<Field> fields, String name) {
        for (Field f : fields) {
            if (f.getName().equals(name)) {
                return f;
            }
        }
        return null;
    }

    /**
     * Finds a field in the collection whose simple name and declaring class match the supplied values.
     */
    private static Field findFieldByNameAndDeclaringClass(Collection<Field> fields, String name, Class<?> declaringClass) {
        for (Field f : fields) {
            if (f.getName().equals(name) && f.getDeclaringClass() == declaringClass) {
                return f;
            }
        }
        return null;
    }
}
