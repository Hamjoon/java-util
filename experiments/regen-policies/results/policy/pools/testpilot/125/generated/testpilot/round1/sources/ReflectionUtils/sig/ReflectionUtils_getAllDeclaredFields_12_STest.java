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
 * Tests for {@link ReflectionUtils#getAllDeclaredFields(Class, Predicate)}.
 */
public class ReflectionUtils_getAllDeclaredFields_12_STest {

    // Simple inheritance hierarchy with a mix of instance and static fields.
    static class A {
        private int a;
        protected String b;
        static double c;               // static – should be filtered out by a non‑static predicate
    }

    static class B extends A {
        public long d;
        private static final int e = 5; // static – should be filtered out
    }

    static class C extends B {
        boolean f;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // 1️⃣ Retrieve **all non‑static** fields from the hierarchy.
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        List<Field> nonStaticFields = ReflectionUtils.getAllDeclaredFields(C.class, nonStatic);
        List<String> nonStaticNames = nonStaticFields.stream()
                                                     .map(Field::getName)
                                                     .collect(Collectors.toList());

        // Expect the instance fields declared in A, B and C.
        assertThat("Non‑static fields should include a, b, d, f",
                   nonStaticNames,
                   Matchers.containsInAnyOrder("a", "b", "d", "f"));

        // 2️⃣ Retrieve fields whose name starts with 'a' or 'd' (demonstrates predicate flexibility).
        Predicate<Field> nameFilter = f -> f.getName().startsWith("a") || f.getName().startsWith("d");
        List<Field> nameFilteredFields = ReflectionUtils.getAllDeclaredFields(C.class, nameFilter);
        List<String> nameFilteredNames = nameFilteredFields.stream()
                                                            .map(Field::getName)
                                                            .collect(Collectors.toList());

        assertThat("Name filter should return only fields a and d",
                   nameFilteredNames,
                   Matchers.containsInAnyOrder("a", "d"));
    }
}
