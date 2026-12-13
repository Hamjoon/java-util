package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_4_SBDTest {

    // A simple base class with a mixture of field modifiers
    static class Base {
        public int basePublic;
        private String basePrivate;
        protected static double baseStatic; // static fields are ignored by ReflectionUtils
    }

    // A derived class that adds its own fields – it should NOT see the fields from Base
    static class Derived extends Base {
        boolean derivedPackage;
        private long derivedPrivate;
    }

    @Test
    public void testGetDeclaredFields() {
        // ----- Test Base class -----
        List<Field> baseFields = ReflectionUtils.getDeclaredFields(Base.class);
        // The list should contain exactly the two *non‑static* fields declared in Base
        assertThat(baseFields, hasSize(2));
        assertThat(baseFields, containsInAnyOrder(
                hasProperty("name", is("basePublic")),
                hasProperty("name", is("basePrivate"))
        ));

        // Re‑invoke to ensure the cached list instance is returned
        List<Field> baseFieldsAgain = ReflectionUtils.getDeclaredFields(Base.class);
        assertSame("ReflectionUtils should cache the field list", baseFields, baseFieldsAgain);

        // ----- Test Derived class -----
        List<Field> derivedFields = ReflectionUtils.getDeclaredFields(Derived.class);
        // Only the fields declared in Derived should be present
        assertThat(derivedFields, hasSize(2));
        assertThat(derivedFields, containsInAnyOrder(
                hasProperty("name", is("derivedPackage")),
                hasProperty("name", is("derivedPrivate"))
        ));

        // Ensure that Base fields are NOT present in the Derived list
        for (Field f : derivedFields) {
            assertFalse("Derived list must not contain Base fields",
                    f.getName().equals("basePublic") ||
                    f.getName().equals("basePrivate") ||
                    f.getName().equals("baseStatic"));
        }

        // Verify caching for Derived as well
        List<Field> derivedFieldsAgain = ReflectionUtils.getDeclaredFields(Derived.class);
        assertSame("ReflectionUtils should cache the field list for Derived", derivedFields, derivedFieldsAgain);
    }
}
