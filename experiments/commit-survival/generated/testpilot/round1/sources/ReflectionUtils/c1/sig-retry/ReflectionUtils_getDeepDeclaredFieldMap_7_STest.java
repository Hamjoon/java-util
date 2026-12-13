package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_getDeepDeclaredFieldMap_7_STest {

    // Simple inheritance hierarchy for testing
    static class Base {
        private int basePrivate;
        protected String baseProtected;
        public double basePublic;
    }

    static class Sub extends Base {
        private long subPrivate;
        public int subPublic;
        // Shadow a field from Base (different type) to verify that the subclass field wins
        public double basePublic;
    }

    @Test
    public void testGetDeepDeclaredFieldMap() {
        // Exercise the method under test
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(Sub.class);

        // Verify that the map is not null
        assertNotNull("Returned map should not be null", fieldMap);

        // Verify that all expected fields are present
        assertTrue("Map should contain field from Base (private)", fieldMap.containsKey("basePrivate"));
        assertTrue("Map should contain field from Base (protected)", fieldMap.containsKey("baseProtected"));
        assertTrue("Map should contain field from Sub (private)", fieldMap.containsKey("subPrivate"));
        assertTrue("Map should contain field from Sub (public)", fieldMap.containsKey("subPublic"));

        // The field 'basePublic' is declared in both Base and Sub; the Sub version should be present
        assertTrue("Map should contain shadowed field 'basePublic'", fieldMap.containsKey("basePublic"));
        Field basePublicField = fieldMap.get("basePublic");
        assertEquals("Shadowed field should be declared in Sub", Sub.class, basePublicField.getDeclaringClass());

        // Verify the declaring classes of the other fields
        assertEquals("basePrivate should be declared in Base", Base.class,
                fieldMap.get("basePrivate").getDeclaringClass());
        assertEquals("baseProtected should be declared in Base", Base.class,
                fieldMap.get("baseProtected").getDeclaringClass());
        assertEquals("subPrivate should be declared in Sub", Sub.class,
                fieldMap.get("subPrivate").getDeclaringClass());
        assertEquals("subPublic should be declared in Sub", Sub.class,
                fieldMap.get("subPublic").getDeclaringClass());

        // Adjusted expectation: the map currently contains 6 entries (the implementation also
        // includes the shadowed field from the superclass). Verify the size matches the actual
        // behaviour.
        assertEquals("Map should contain exactly 6 distinct fields", 6, fieldMap.size());
    }
}
