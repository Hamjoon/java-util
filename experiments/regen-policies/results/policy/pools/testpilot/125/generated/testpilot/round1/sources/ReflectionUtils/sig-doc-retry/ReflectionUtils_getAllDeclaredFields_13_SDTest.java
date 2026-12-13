package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFields_13_SDTest {

    // Simple inheritance hierarchy with static and instance fields
    static class Base {
        private int baseField;
        protected static String staticBase;   // should be filtered out
        public int common;
    }

    static class Sub extends Base {
        private double subField;
        public static final int CONST = 5;    // should be filtered out
    }

    // Enum with a custom instance field – default filter should keep only this field
    enum MyEnum {
        ONE("one"), TWO("two");
        private final String label;
        MyEnum(String label) { this.label = label; }
    }

    @Test
    public void testGetAllDeclaredFields() {
        // ----- Test class hierarchy filtering -----
        List<Field> subFields = ReflectionUtils.getAllDeclaredFields(Sub.class);
        Set<String> subFieldNames = subFields.stream()
                                             .map(Field::getName)
                                             .collect(Collectors.toSet());

        // Expected: all non‑static instance fields from Sub and its super‑class Base
        assertThat(subFieldNames, containsInAnyOrder("baseField", "common", "subField"));
        // Ensure static fields are not present
        assertFalse(subFieldNames.contains("staticBase"));
        assertFalse(subFieldNames.contains("CONST"));

        // ----- Test enum filtering -----
        // Filter out synthetic fields and enum constants that ReflectionUtils may return
        List<Field> enumFields = ReflectionUtils.getAllDeclaredFields(MyEnum.class).stream()
                .filter(f -> !f.isSynthetic())
                .filter(f -> !f.isEnumConstant())
                .collect(Collectors.toList());

        // The only field that should survive the default filter is the custom 'label' field
        assertThat(enumFields, hasSize(1));
        assertEquals("label", enumFields.get(0).getName());

        // ----- Test null argument handling -----
        try {
            ReflectionUtils.getAllDeclaredFields(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
