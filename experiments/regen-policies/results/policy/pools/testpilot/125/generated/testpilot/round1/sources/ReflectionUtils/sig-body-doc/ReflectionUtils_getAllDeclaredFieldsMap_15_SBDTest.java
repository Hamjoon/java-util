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

    /** Simple enum to verify that enum‑specific synthetic fields are filtered. */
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

        // Only the user‑declared field should be present
        assertThat("Enum map should contain only the user‑declared field",
                enumFields.keySet(),
                Matchers.contains("enumField"));

        // Ensure that typical enum synthetic fields are not present
        assertFalse("Synthetic field 'ENUM$VALUES' must be filtered",
                enumFields.keySet().contains("ENUM$VALUES"));
        assertFalse("Synthetic field 'hash' must be filtered",
                enumFields.keySet().contains("hash"));
        assertFalse("Synthetic field 'ordinal' must be filtered",
                enumFields.keySet().contains("ordinal"));
    }
}
