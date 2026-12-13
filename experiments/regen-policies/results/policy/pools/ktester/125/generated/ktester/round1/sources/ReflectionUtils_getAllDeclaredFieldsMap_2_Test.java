package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.lang.reflect.Modifier;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllDeclaredFieldsMap_2_Test {

    /* -----------------------------------------------------------
       Test fixtures – simple classes used to verify the behaviour
       of ReflectionUtils.getAllDeclaredFieldsMap(...)
       ----------------------------------------------------------- */
    static class SimpleClass {

        int instanceField;

        String otherField;

        static int staticField;
    }

    static class SuperClass {

        public double superField;
    }

    static class SubClass extends SuperClass {

        private long subField;
    }

    static class WithStatic {

        int instanceField;

        static int staticField;
    }

    // -----------------------------------------------------------------
    static class StaticFieldClass {

        static int staticField;

        int instanceField;
    }

    // trick: compiler will name it groovy.lang.MetaClass
    static class groovy$lang$MetaClass {
    }

    static class GroovyMetaClassHolder {

        // The field type's binary name must be "groovy.lang.MetaClass".
        // We achieve this by using the dummy class defined above.
        groovy$lang$MetaClass metaClass;

        int regularField;
    }

    static class EmptyClass {
        // No fields declared
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any SecurityManager that might have been installed by a test
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
        }
    }

    /* -----------------------------------------------------------
       Parameterized test for the default filter on a collection of classes
       ----------------------------------------------------------- */
//     private static Stream<Class<?>> classesForDefaultFilter() {
//         return Stream.of(SimpleClass.class, SubClass.class, WithStatic.class, SampleEnum.class);
//     }

    @Test
    void testSimpleClassFieldsAreReturned() {
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class);
        assertEquals(2, fieldMap.size(), "SimpleClass should expose exactly two instance fields");
        assertTrue(fieldMap.containsKey("instanceField"));
        assertTrue(!fieldMap.containsKey("staticField"), "Static fields must be filtered out by the default predicate");
    }

    @Test
    void testInheritedFieldsAreIncluded() {
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);
        // SubClass defines subField, SuperClass defines superField
        assertEquals(2, fieldMap.size(), "SubClass should expose its own field and the inherited field");
        assertTrue(fieldMap.containsKey("subField"));
        assertTrue(fieldMap.containsKey("superField"));
    }

    @Test
    void testStaticFieldsAreFilteredOut() {
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(WithStatic.class);
        // Only the instance field should survive the default filter
        assertEquals(1, fieldMap.size(), "Static fields must be filtered out");
        assertTrue(fieldMap.containsKey("instanceField"));
        assertFalse(fieldMap.containsKey("staticField"));
    }

//     @Test
//     void testEnumSpecificFieldsAreFilteredOut() {
//         Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SampleEnum.class);
//         // Enum constants themselves are not fields; the only declared field is enumSpecific,
//         // which the default filter removes (because the declaring class is an enum).
//         assertEquals(0, fieldMap.size(), "Fields declared inside an enum (including synthetic ones) should be filtered out");
//         assertFalse(fieldMap.containsKey("enumSpecific"));
//     }

    @Test
    void defaultFilter_staticFieldsAreExcluded() {
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(StaticFieldClass.class);
        assertEquals(1, map.size(), "Only the non‑static instance field should be present; the static field must be filtered out.");
        assertTrue(map.containsKey("instanceField"));
        assertFalse(map.containsKey("staticField"));
    }

//     @Test
//     void enumFieldFilter_internalAndEnumValuesExcluded() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ExampleEnum.class);
//         // The synthetic fields "internal" and "ENUM$VALUES" are filtered out automatically.
//         // The only user‑declared field is 'customField'.
//         assertEquals(1, map.size(), "Only the user‑declared field should be present; the synthetic enum fields 'internal' and 'ENUM$VALUES' are filtered out.");
//         assertTrue(map.containsKey("customField"));
//     }

//     @Test
//     void enumFieldFilter_hashAndOrdinalExcluded() {
//         Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(OrdinalEnum.class);
//         // 'hash' and 'ordinal' are filtered out; only 'description' should remain.
//         assertEquals(1, map.size(), "Only the explicitly declared field should be present; the enum‑specific fields 'hash' and 'ordinal' are filtered out.");
//         assertTrue(map.containsKey("description"));
//     }

    @Test
    void groovyMetaClassFieldExcluded() {
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(GroovyMetaClassHolder.class);
        // The field named 'metaClass' of type groovy.lang.MetaClass must be filtered out.
        assertEquals(1, map.size(), "The field named 'metaClass' of type groovy.lang.MetaClass is filtered out; only other fields remain.");
        assertTrue(map.containsKey("regularField"));
        assertFalse(map.containsKey("metaClass"));
    }

    @Test
    void classWithNoDeclaredFieldsReturnsEmptyMap() {
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(EmptyClass.class);
        assertTrue(map.isEmpty(), "Map is empty because the class declares no instance fields.");
    }

    @Test
    void nullClassArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(null), "Passing null as the class argument should result in a NullPointerException.");
    }

    @Test
    void customFieldFilter_includesStaticFieldsWhenFilterAllows() {
        // accept every field
        Predicate<Field> includeAll = field -> true;
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(StaticFieldClass.class, includeAll);
        assertEquals(2, map.size(), "Both static and instance fields are present because the custom filter does not exclude static fields.");
        assertTrue(map.containsKey("staticField"));
        assertTrue(map.containsKey("instanceField"));
    }

    @Test
    void nullFieldFilterThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, null), "Passing a null Predicate to the overload should result in a NullPointerException because the method validates its arguments.");
    }

    @Test
    void fieldFilterRuntimeExceptionPropagates() {
        Predicate<Field> badPredicate = field -> {
            if ("instanceField".equals(field.getName())) {
                throw new IllegalArgumentException("bad field");
            }
            return true;
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(SimpleClass.class, badPredicate), "A custom Predicate that throws an IllegalArgumentException for a specific field should cause the method to propagate that exception.");
        assertEquals("bad field", ex.getMessage());
    }

    @Test
    void securityExceptionWhenReflectionIsDisallowed() {
        // Install a SecurityManager that forbids reflective access to java.lang.System
        System.setSecurityManager(new SecurityManager() {

            protected void checkMemberAccess(Class<?> clazz, int which) {
                if (clazz == System.class) {
                    throw new SecurityException("Access to System fields is denied");
                }
            }

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else
            }
        });
        assertThrows(SecurityException.class, () -> ReflectionUtils.getAllDeclaredFieldsMap(System.class, field -> true), "When a SecurityManager denies reflective access to a core JDK class, getAllDeclaredFieldsMap should throw a SecurityException.");
    }

    @ParameterizedTest
    @MethodSource("classesForDefaultFilter")
    void defaultFilter_behaviourVariesByClass(Class<?> clazz) {
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(clazz);
        // Basic sanity: the map should never be null
        assertNotNull(map);
        // No static fields should be present
        map.values().forEach(f -> assertFalse(Modifier.isStatic(f.getModifiers()), "Static fields must be filtered out for class " + clazz.getSimpleName()));
    }
}