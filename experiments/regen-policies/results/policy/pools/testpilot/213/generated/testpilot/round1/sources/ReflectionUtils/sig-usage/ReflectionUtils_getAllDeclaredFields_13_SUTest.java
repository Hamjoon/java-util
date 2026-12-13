package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getAllDeclaredFields_13_SUTest {

    // Simple inheritance hierarchy for testing
    static class Base {
        private int baseField;
        public static String staticBase;
        protected double protectedBase;
    }

    static class Derived extends Base {
        public String derivedField;
        private static final int staticDerived = 5;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // 1️⃣  Retrieve *all* declared fields (including inherited)
        List<Field> allFields = ReflectionUtils.getAllDeclaredFields(Derived.class);
        // Expect 5 fields: baseField, staticBase, protectedBase, derivedField, staticDerived
        assertThat(allFields, hasSize(5));
        assertThat(allFields, containsInAnyOrder(
                hasProperty("name", is("baseField")),
                hasProperty("name", is("staticBase")),
                hasProperty("name", is("protectedBase")),
                hasProperty("name", is("derivedField")),
                hasProperty("name", is("staticDerived"))
        ));

        // 2️⃣  Retrieve only *non‑static* fields using a predicate
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        List<Field> nonStaticFields = ReflectionUtils.getAllDeclaredFields(Derived.class, nonStatic);
        // Expect 3 fields: baseField, protectedBase, derivedField
        assertThat(nonStaticFields, hasSize(3));
        assertThat(nonStaticFields, containsInAnyOrder(
                hasProperty("name", is("baseField")),
                hasProperty("name", is("protectedBase")),
                hasProperty("name", is("derivedField"))
        ));
    }
}
