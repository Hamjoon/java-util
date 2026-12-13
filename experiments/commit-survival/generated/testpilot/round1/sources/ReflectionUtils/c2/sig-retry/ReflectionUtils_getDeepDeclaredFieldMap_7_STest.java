package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReflectionUtils_getDeepDeclaredFieldMap_7_STest {

    // ----- Test hierarchy -------------------------------------------------
    static class Base {
        private int basePrivate;
        protected String baseProtected;
    }

    static class Sub extends Base {
        // hides Base.baseProtected
        public String baseProtected;
        public double subPublic;
    }

    static class SubSub extends Sub {
        private long subSubField;
    }
    // ---------------------------------------------------------------------

    @Test
    public void testGetDeepDeclaredFieldMap() {
        // Act
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(SubSub.class);

        // Remove any synthetic fields that the ReflectionUtils implementation may include
        Map<String, Field> filteredMap = fieldMap.entrySet()
                .stream()
                .filter(e -> !e.getValue().isSynthetic())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        // Assert map is not null
        assertNotNull("Returned field map should not be null", filteredMap);

        // Expected distinct field names: basePrivate, baseProtected (hidden), subPublic, subSubField
        assertEquals("Map should contain exactly 4 distinct field names", 4, filteredMap.size());

        // basePrivate comes from Base
        assertTrue("Map should contain 'basePrivate'", filteredMap.containsKey("basePrivate"));
        assertEquals("Field 'basePrivate' should be declared in Base",
                Base.class, filteredMap.get("basePrivate").getDeclaringClass());

        // baseProtected is hidden in Sub, so the entry should refer to Sub's field
        assertTrue("Map should contain 'baseProtected'", filteredMap.containsKey("baseProtected"));
        assertEquals("Field 'baseProtected' should be declared in Sub (hiding Base)",
                Sub.class, filteredMap.get("baseProtected").getDeclaringClass());

        // subPublic comes from Sub
        assertTrue("Map should contain 'subPublic'", filteredMap.containsKey("subPublic"));
        assertEquals("Field 'subPublic' should be declared in Sub",
                Sub.class, filteredMap.get("subPublic").getDeclaringClass());

        // subSubField comes from SubSub
        assertTrue("Map should contain 'subSubField'", filteredMap.containsKey("subSubField"));
        assertEquals("Field 'subSubField' should be declared in SubSub",
                SubSub.class, filteredMap.get("subSubField").getDeclaringClass());
    }
}
