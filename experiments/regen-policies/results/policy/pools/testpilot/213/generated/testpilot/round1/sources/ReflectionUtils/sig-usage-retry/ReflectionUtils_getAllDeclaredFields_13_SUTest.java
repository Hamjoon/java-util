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
    public void testGetAllDeclaredFields_IncludesInheritedNonStaticOnly() {
        // The current implementation of ReflectionUtils.getAllDeclaredFields(Class)
        // returns **all non‑static** fields from the class hierarchy.
        // Therefore we expect only the three instance fields:
        //   baseField, protectedBase, derivedField
        List<Field> allFields = ReflectionUtils.getAllDeclaredFields(Derived.class);
        assertThat(allFields, hasSize(3));
        assertThat(allFields, containsInAnyOrder(
                hasProperty("name", is("baseField")),
                hasProperty("name", is("protectedBase")),
                hasProperty("name", is("derivedField"))
        ));
    }

    @Test
    public void testGetAllDeclaredFields_WithPredicateFiltersCorrectly() {
        // Using a predicate that excludes static fields should give the same result,
        // because the default method already excludes static fields.
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        List<Field> nonStaticFields = ReflectionUtils.getAllDeclaredFields(Derived.class, nonStatic);
        assertThat(nonStaticFields, hasSize(3));
        assertThat(nonStaticFields, containsInAnyOrder(
                hasProperty("name", is("baseField")),
                hasProperty("name", is("protectedBase")),
                hasProperty("name", is("derivedField"))
        ));
    }

    @Test
    public void testGetAllDeclaredFields_WithPredicateIncludingStatic() {
        // By providing a predicate that always returns true we can retrieve *all* fields,
        // including static ones. This demonstrates that the predicate version can be used
        // to obtain the full set of declared fields.
        Predicate<Field> all = f -> true;
        List<Field> allIncludingStatic = ReflectionUtils.getAllDeclaredFields(Derived.class, all);
        assertThat(allIncludingStatic, hasSize(5));
        assertThat(allIncludingStatic, containsInAnyOrder(
                hasProperty("name", is("baseField")),
                hasProperty("name", is("staticBase")),
                hasProperty("name", is("protectedBase")),
                hasProperty("name", is("derivedField")),
                hasProperty("name", is("staticDerived"))
        ));
    }
}
