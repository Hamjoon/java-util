package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFields_13_SBDTest {

    // Simple inheritance hierarchy with a mix of static and instance fields
    static class SuperClass {
        private int superInstance;
        public static String superStatic;
    }

    static class SubClass extends SuperClass {
        protected double subInstance;
        private static final int subStaticFinal = 5;
    }

    // Enum with an extra instance field; default filter should keep only that field
    enum MyEnum {
        A, B;
        private int enumField;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // ----- Test with normal class hierarchy -----
        List<Field> classFields = ReflectionUtils.getAllDeclaredFields(SubClass.class);
        Set<String> classFieldNames = classFields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());

        // Expected instance fields from both SuperClass and SubClass
        assertThat(classFieldNames, hasItems("superInstance", "subInstance"));
        // Static fields must be filtered out
        assertThat(classFieldNames, not(hasItem("superStatic")));
        assertThat(classFieldNames, not(hasItem("subStaticFinal")));

        // ----- Test with enum -----
        List<Field> enumFields = ReflectionUtils.getAllDeclaredFields(MyEnum.class);
        Set<String> enumFieldNames = enumFields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());

        // The custom instance field should be present
        assertThat(enumFieldNames, hasItem("enumField"));
        // Default enum fields that the filter removes must not be present
        assertThat(enumFieldNames, not(hasItem("ordinal")));
        assertThat(enumFieldNames, not(hasItem("hash")));
        // Enum constant fields are static and should be filtered out
        assertThat(enumFieldNames, not(hasItem("A")));
        assertThat(enumFieldNames, not(hasItem("B")));
    }
}
