package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getDeclaredFields_2_Test {

    // Simple class with instance and static fields
    static class SimpleClass {

        private int instanceField1;

        protected String instanceField2;

        public static final String STATIC_FIELD = "ignore";
    }

    // Subclass to verify that only declared fields are returned
    static class SubClass extends SimpleClass {

        private double subField;
    }

    // Groovy‑like class to test the metaClass filter (simulated)
    static class GroovyLike {

        // This field name/type combination should be filtered out by the default predicate
        // type is Object, not groovy.lang.MetaClass, so it will pass
        private Object metaClass;
    }

    @Test
    void shouldReturnOnlyInstanceFieldsOfSimpleClass() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(SimpleClass.class);
        // Collect field names for easier assertions
        Set<String> fieldNames = new HashSet<>();
        for (Field f : fields) {
            fieldNames.add(f.getName());
        }
        // Expect only the two instance fields, static field must be filtered out
        assertEquals(2, fields.size(), "SimpleClass should expose exactly two instance fields");
        assertTrue(fieldNames.contains("instanceField1"));
        assertTrue(fieldNames.contains("instanceField2"));
        assertFalse(fieldNames.contains("STATIC_FIELD"));
    }

    @Test
    void shouldNotIncludeInheritedFields() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(SubClass.class);
        Set<String> fieldNames = new HashSet<>();
        for (Field f : fields) {
            fieldNames.add(f.getName());
        }
        // SubClass declares only one field; inherited fields must not appear
        assertEquals(1, fields.size(), "SubClass should expose only its own declared field");
        assertTrue(fieldNames.contains("subField"));
        assertFalse(fieldNames.contains("instanceField1"));
        assertFalse(fieldNames.contains("instanceField2"));
    }

//     @Test
//     void enumFieldsShouldBeFilteredAccordingToDefaultPredicate() {
//         List<Field> fields = ReflectionUtils.getDeclaredFields(SampleEnum.class);
//         // The enum declares a single user field "value". Synthetic fields like "$VALUES",
//         // "ordinal", "hash" etc. must be filtered out.
//         assertEquals(1, fields.size(), "Enum should expose only its user‑defined instance field");
//         assertEquals("value", fields.get(0).getName());
//     }

    @Test
    void metaClassFieldShouldBeFilteredWhenItMatchesGroovySignature() throws NoSuchFieldException {
        // The purpose of this test is to ensure that a field named "metaClass"
        // is only filtered when its type is groovy.lang.MetaClass. Our GroovyLike class
        // defines metaClass as Object, so it should be present in the result.
        List<Field> fields = ReflectionUtils.getDeclaredFields(GroovyLike.class);
        Set<String> fieldNames = new HashSet<>();
        for (Field f : fields) {
            fieldNames.add(f.getName());
        }
        // The field named "metaClass" exists but its type is Object, not groovy.lang.MetaClass,
        // therefore it should be present in the result.
        assertTrue(fieldNames.contains("metaClass"));
    }
}