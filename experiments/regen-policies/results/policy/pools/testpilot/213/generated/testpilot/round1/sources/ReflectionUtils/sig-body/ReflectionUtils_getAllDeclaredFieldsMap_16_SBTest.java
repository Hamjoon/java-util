package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFieldsMap(Class)}.
 */
public class ReflectionUtils_getAllDeclaredFieldsMap_16_SBTest {

    // ----- Test classes ----------------------------------------------------
    static class Base {
        public int basePublic;
        protected String baseProtected;
        private double basePrivate;
        static long baseStatic;               // should be filtered out by the default filter
    }

    static class Derived extends Base {
        public boolean derivedPublic;
        private char derivedPrivate;
        static int derivedStatic;             // should be filtered out by the default filter
    }
    // -----------------------------------------------------------------------

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Act
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(Derived.class);

        // Assert that the map is not null
        assertNotNull("The returned map must not be null", fieldMap);

        // The default filter excludes static fields, therefore we expect only the
        // instance fields from both Base and Derived (5 fields total)
        assertEquals("Unexpected number of fields returned", 5, fieldMap.size());

        // Verify that all expected instance field names are present, regardless of order
        assertThat("Field names differ from expected",
                fieldMap.keySet(),
                Matchers.containsInAnyOrder(
                        "basePublic",
                        "baseProtected",
                        "basePrivate",
                        "derivedPublic",
                        "derivedPrivate"
                ));

        // Verify that each Field object belongs to the correct declaring class
        assertEquals(Base.class, fieldMap.get("basePublic").getDeclaringClass());
        assertEquals(Base.class, fieldMap.get("baseProtected").getDeclaringClass());
        assertEquals(Base.class, fieldMap.get("basePrivate").getDeclaringClass());
        assertEquals(Derived.class, fieldMap.get("derivedPublic").getDeclaringClass());
        assertEquals(Derived.class, fieldMap.get("derivedPrivate").getDeclaringClass());

        // Ensure that static fields are not present in the map
        assertFalse("Static field 'baseStatic' should be filtered out", fieldMap.containsKey("baseStatic"));
        assertFalse("Static field 'derivedStatic' should be filtered out", fieldMap.containsKey("derivedStatic"));
    }
}
