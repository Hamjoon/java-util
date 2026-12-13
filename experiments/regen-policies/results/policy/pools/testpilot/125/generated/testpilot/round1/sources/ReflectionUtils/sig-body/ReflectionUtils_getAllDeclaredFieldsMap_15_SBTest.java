package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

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

        // Assert map is not null and contains the expected number of distinct field names
        assertNotNull(fieldMap);
        // baseField, subField, and common (the Sub version) → 3 entries
        assertThat(fieldMap.keySet(), containsInAnyOrder("baseField", "subField", "common"));
        assertEquals(3, fieldMap.size());

        // Verify each entry points to the correct Field instance
        Field baseField = fieldMap.get("baseField");
        assertNotNull(baseField);
        assertEquals(int.class, baseField.getType());
        assertEquals(Base.class, baseField.getDeclaringClass());

        Field subField = fieldMap.get("subField");
        assertNotNull(subField);
        assertEquals(double.class, subField.getType());
        assertEquals(Sub.class, subField.getDeclaringClass());

        Field commonField = fieldMap.get("common");
        assertNotNull(commonField);
        // The map should contain the Sub's version of "common", not Base's
        assertEquals(int.class, commonField.getType());
        assertEquals(Sub.class, commonField.getDeclaringClass());
    }
}
