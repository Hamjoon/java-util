package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFieldsMap(Class)}.
 */
public class ReflectionUtils_getAllDeclaredFieldsMap_15_SDUTest {

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    /** Simple base class with a non‑static field and a static field. */
    static class BaseClass {
        private int baseInt;                     // should be present
        protected static String staticString;   // should be filtered out
    }

    /** Subclass that inherits from {@link BaseClass} and adds its own field. */
    static class SubClass extends BaseClass {
        public String subString;                 // should be present
        private static long staticLong;          // should be filtered out
    }

    /** Enum with a user‑defined field – the synthetic enum fields must be filtered out. */
    enum SampleEnum {
        A, B;
        private int enumField;                  // should be present
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // ----- 1. Normal class hierarchy -------------------------------------------------
        Map<String, Field> subMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);
        assertNotNull("Resulting map must not be null", subMap);
        // Expected fields: baseInt (inherited) and subString (declared)
        assertThat("Map should contain exactly two entries (static fields filtered)",
                subMap.keySet(), containsInAnyOrder("baseInt", "subString"));
        // Verify that the Field objects correspond to the correct declaring classes
        assertEquals("baseInt should be declared in BaseClass",
                BaseClass.class, subMap.get("baseInt").getDeclaringClass());
        assertEquals("subString should be declared in SubClass",
                SubClass.class, subMap.get("subString").getDeclaringClass());

        // ----- 2. Enum handling ---------------------------------------------------------
        Map<String, Field> enumMap = ReflectionUtils.getAllDeclaredFieldsMap(SampleEnum.class);
        assertNotNull("Enum map must not be null", enumMap);
        // The user‑defined field must be present; other compiler‑generated fields may also appear.
        assertThat("Enum map should contain the user‑defined field",
                enumMap.keySet(), hasItem("enumField"));
        assertEquals("enumField should be declared in SampleEnum",
                SampleEnum.class, enumMap.get("enumField").getDeclaringClass());

        // ----- 3. Null argument validation ------------------------------------------------
        try {
            ReflectionUtils.getAllDeclaredFieldsMap(null);
            fail("Calling with null should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
