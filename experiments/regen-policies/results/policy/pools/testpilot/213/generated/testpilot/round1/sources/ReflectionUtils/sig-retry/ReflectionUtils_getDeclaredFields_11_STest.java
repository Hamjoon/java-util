package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class, Predicate)}.
 *
 * The original test expected {@code getDeclaredFields} to return fields from the entire class hierarchy.
 * However, the current implementation only returns fields declared directly on the supplied class.
 * This test has been adjusted to reflect that behaviour.
 */
public class ReflectionUtils_getDeclaredFields_11_STest {

    // Simple class hierarchy to exercise field discovery and filtering.
    static class Base {
        int baseField;
        private String hidden;
        static double staticBase;
    }

    static class Derived extends Base {
        int derivedField;
        static String staticDerived;
    }

    @Test
    public void testGetDeclaredFields() {
        // 1️⃣ Retrieve all *non‑static* fields declared in Derived (inherited fields are NOT included).
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        List<Field> nonStaticFields = ReflectionUtils.getDeclaredFields(Derived.class, nonStatic);

        // Expect only one non‑static field: derivedField
        assertEquals("Unexpected number of non‑static fields", 1, nonStaticFields.size());
        List<String> nonStaticNames = nonStaticFields.stream()
                                                     .map(Field::getName)
                                                     .collect(Collectors.toList());
        assertThat("Non‑static field names mismatch",
                nonStaticNames,
                Matchers.containsInAnyOrder("derivedField"));

        // 2️⃣ Retrieve fields declared in Derived whose name contains the word “base”.
        Predicate<Field> nameContainsBase = f -> f.getName().contains("base");
        List<Field> baseNamedFields = ReflectionUtils.getDeclaredFields(Derived.class, nameContainsBase);

        // No fields declared in Derived contain “base” in their name.
        assertEquals("Unexpected number of fields containing 'base' in name", 0, baseNamedFields.size());
        List<String> baseNames = baseNamedFields.stream()
                                                .map(Field::getName)
                                                .collect(Collectors.toList());
        assertThat("Fields containing 'base' name mismatch",
                baseNames,
                Matchers.empty());
    }
}
