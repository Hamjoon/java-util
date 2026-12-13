package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_6_SDTest {

    // ----- Test fixtures ----------------------------------------------------
    static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public static int superStatic;
        public transient double superTransient;
    }

    static class SubClass extends SuperClass {
        private long subPrivate;
        public static final String SUB_STATIC_FINAL = "CONST";
        public transient float subTransient;

        // non‑static inner class – generates a synthetic this$0 field
        class Inner {
            int innerField;
        }
    }

    // ----- Test ------------------------------------------------------------
    @Test
    public void testGetDeclaredFields() {
        // 1. Verify fields from a subclass + its superclass, excluding static,
        //    transient and synthetic fields.
        Collection<Field> fields = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(SubClass.class, fields);

        // Expected field names (order is not guaranteed)
        List<String> expectedNames = List.of(
                "superPrivate",   // from SuperClass
                "superProtected", // from SuperClass
                "subPrivate"      // from SubClass
        );

        // Extract the actual field names
        List<String> actualNames = new ArrayList<>();
        for (Field f : fields) {
            actualNames.add(f.getName());
        }

        // Assert that we have exactly the expected fields
        assertThat("Collected field count is incorrect", actualNames, hasSize(expectedNames.size()));
        assertThat("Collected field names differ", actualNames, containsInAnyOrder(expectedNames.toArray()));

        // Ensure that static, transient and synthetic fields are not present
        assertThat("Static field should be excluded", actualNames, not(hasItem("superStatic")));
        assertThat("Transient field should be excluded", actualNames, not(hasItem("superTransient")));
        assertThat("Transient field from subclass should be excluded", actualNames, not(hasItem("subTransient")));
        assertThat("Synthetic field should be excluded", actualNames, not(hasItem(startsWith("this$"))));

        // 2. Verify that a non‑static inner class does not expose its synthetic this$0 field.
        Collection<Field> innerFields = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(SubClass.Inner.class, innerFields);

        List<String> innerExpected = List.of("innerField");
        List<String> innerActual = new ArrayList<>();
        for (Field f : innerFields) {
            innerActual.add(f.getName());
        }

        assertThat("Inner class should only expose its declared field", innerActual,
                containsInAnyOrder(innerExpected.toArray()));
        assertThat("Synthetic this$0 field must not be present in inner class fields",
                innerActual, not(hasItem(startsWith("this$"))));
    }
}
