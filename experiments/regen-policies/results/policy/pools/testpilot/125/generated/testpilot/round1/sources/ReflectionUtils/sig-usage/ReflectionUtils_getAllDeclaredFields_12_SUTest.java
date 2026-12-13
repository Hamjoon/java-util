package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFields(Class, java.util.function.Predicate)}.
 */
public class ReflectionUtils_getAllDeclaredFields_12_SUTest {

    // ----- Test hierarchy -------------------------------------------------
    static class SuperClass {
        private int superField;
        public static String staticSuper;
        protected double protectedSuper;
    }

    static class SubClass extends SuperClass {
        private String subField;
        public static final int staticSub = 42;
    }
    // ---------------------------------------------------------------------

    @Test
    public void testGetAllDeclaredFields() {
        // 1️⃣  Retrieve **all** declared fields (including inherited ones)
        List<Field> allFields = ReflectionUtils.getAllDeclaredFields(SubClass.class, f -> true);
        Set<String> allNames = allFields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toSet());

        // Expected field names from both SubClass and SuperClass
        Set<String> expectedAll = Set.of(
                "subField",          // declared in SubClass
                "staticSub",        // declared in SubClass (static)
                "superField",       // declared in SuperClass (private)
                "staticSuper",      // declared in SuperClass (static)
                "protectedSuper"    // declared in SuperClass (protected)
        );
        assertEquals("All declared fields (including static) should be returned", expectedAll, allNames);

        // 2️⃣  Retrieve only **non‑static** fields using a predicate filter
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        List<Field> nonStaticFields = ReflectionUtils.getAllDeclaredFields(SubClass.class, nonStatic);
        Set<String> nonStaticNames = nonStaticFields.stream()
                                                    .map(Field::getName)
                                                    .collect(Collectors.toSet());

        Set<String> expectedNonStatic = Set.of(
                "subField",
                "superField",
                "protectedSuper"
        );
        assertEquals("Only non‑static fields should be returned when filtered", expectedNonStatic, nonStaticNames);
    }
}
