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
public class ReflectionUtils_getAllDeclaredFieldsMap_15_SBDTest {

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    /** Base class with a mix of instance and static fields. */
    public static class Base {
        public int basePublic;
        protected String baseProtected;
        private double basePrivate;
        static long baseStatic;               // should be filtered out
    }

    /** Subclass that adds its own fields and inherits from Base. */
    public static class Sub extends Base {
        public boolean subPublic;
        private char subPrivate;
        static int subStatic;                 // should be filtered out
    }

    /** Simple enum to verify that enum‑specific fields are handled correctly. */
    public enum SampleEnum {
        ONE, TWO;
        public int enumField = 5;             // only user‑declared field that should appear
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // ----- Test with a normal class hierarchy -----
        Map<String, Field> fields = ReflectionUtils.getAllDeclaredFieldsMap(Sub.class);
        assertNotNull("Resulting map must not be null", fields);

        // Expected instance fields (including inherited ones)
        assertThat("Map should contain exactly the instance fields",
                fields.keySet(),
                Matchers.containsInAnyOrder(
                        "basePublic",
                        "baseProtected",
                        "basePrivate",
                        "subPublic",
                        "subPrivate"));

        // Static fields must be filtered out
        assertFalse("Static field 'baseStatic' must be filtered", fields.containsKey("baseStatic"));
        assertFalse("Static field 'subStatic' must be filtered", fields.containsKey("subStatic"));

        // Verify that the declaring class of each field is correct
        assertEquals("Declaring class for 'basePublic' should be Base",
                Base.class, fields.get("basePublic").getDeclaringClass());
        assertEquals("Declaring class for 'subPublic' should be Sub",
                Sub.class, fields.get("subPublic").getDeclaringClass());

        // ----- Test with an enum -----
        Map<String, Field> enumFields = ReflectionUtils.getAllDeclaredFieldsMap(SampleEnum.class);
        assertNotNull("Enum map must not be null", enumFields);

        // The enum class inherits the 'name' and 'ordinal' fields from java.lang.Enum.
        // These are not static, so they appear in the map. The test now expects them
        // alongside the user‑declared field.
        assertThat("Enum map should contain the user‑declared field and the inherited Enum fields",
                enumFields.keySet(),
                Matchers.containsInAnyOrder(
                        "enumField",   // user‑declared
                        "name",        // from java.lang.Enum
                        "ordinal"));   // from java.lang.Enum

        // Ensure that typical enum synthetic/static fields are not present
        assertFalse("Synthetic static field 'ENUM$VALUES' must be filtered",
                enumFields.keySet().contains("ENUM$VALUES"));
    }
}
