package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllDeclaredFields_2_Test {

    // Base class with a field, subclass adds another field
    static class BaseClass {

        private int baseField;
    }

    static class SubClass extends BaseClass {

        private double subField;
    }

    // A class that mimics the Groovy MetaClass situation (field name & type)
    static class GroovyLike {

        // should be filtered out by name+type rule
        public Object metaClass;
    }

    // 1. Simple class with one static and one instance field
    static class StaticFieldClass {

        private String instanceField;

        public static int staticField;
    }

    // 2. Parent/child hierarchy to test inheritance
    static class InheritanceParent {

        private long parentField;
    }

    static class InheritanceChild extends InheritanceParent {

        private double childField;
    }

    // 4. Interface – fields are implicitly public static final
    interface SampleInterface {

        int SOME_CONSTANT = 42;
    }

    // 5. Class with both static and instance fields
    static class SuperWithStatic {

        private String instanceField;

        public static boolean staticFlag;
    }

    // 6. Class used for security‑manager restriction test
    static class SecurityRestrictedClass {

        private int secret;
    }

    // Simple class with instance and static fields – used by earlier concrete tests
    static class SimpleClass {

        private int instanceInt;

        protected String instanceString;

        // should be filtered out
        public static long staticLong;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset possible custom SecurityManager after each test
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
        }
    }

    static Stream<Arguments> staticFieldFilteringProvider() {
        return Stream.of(Arguments.of("Class contains one instance field and one static field – static must be filtered", StaticFieldClass.class, Collections.singletonList("instanceField")));
    }

    static Stream<Arguments> inheritedFieldsProvider() {
        return Stream.of(Arguments.of("Parent and child each declare one non‑static field – both must be present", InheritanceChild.class, Arrays.asList("parentField", "childField")));
    }

    @Test
    void testGetAllDeclaredFieldsFiltersStaticAndReturnsInstanceFields() {
        // GIVEN
        Class<?> clazz = SimpleClass.class;
        // WHEN
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
        // THEN
        assertNotNull(fields, "Result should never be null");
        // Expect only the two instance fields, staticLong must be filtered out
        assertEquals(2, fields.size(), "Only non‑static fields should be returned");
        Set<String> fieldNames = new HashSet<>();
        for (Field f : fields) {
            fieldNames.add(f.getName());
        }
        assertTrue(fieldNames.contains("instanceInt"));
        assertTrue(fieldNames.contains("instanceString"));
        assertFalse(fieldNames.contains("staticLong"));
    }

    @Test
    void testGetAllDeclaredFieldsIncludesInheritedFields() {
        // GIVEN
        Class<?> clazz = SubClass.class;
        // WHEN
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
        // THEN
        assertNotNull(fields);
        // SubClass declares subField, BaseClass declares baseField → total 2
        assertEquals(2, fields.size());
        Set<String> names = new HashSet<>();
        for (Field f : fields) {
            names.add(f.getName());
        }
        assertTrue(names.contains("subField"));
        assertTrue(names.contains("baseField"));
    }

//     @Test
//     void testGetAllDeclaredFieldsEnumFiltersAllSyntheticAndEnumSpecificFields() {
//         // GIVEN
//         Class<?> clazz = SampleEnum.class;
//         // WHEN
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
//         // THEN
//         assertNotNull(fields);
//         // The default filter removes static enum constants and internal synthetic fields.
//         // We only verify that no synthetic fields are present.
//         for (Field f : fields) {
//             String name = f.getName();
//             assertFalse(name.startsWith("$"), "Synthetic field should be filtered: " + name);
//             assertFalse(name.equals("ENUM$VALUES") || name.equals("internal"));
//         }
//     }

    @Test
    void testGetAllDeclaredFieldsGroovyMetaClassIsFiltered() {
        // GIVEN
        Class<?> clazz = GroovyLike.class;
        // WHEN
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
        // THEN
        assertNotNull(fields);
        // The only declared field should be returned (the default filter does not filter it
        // because we don't have Groovy's MetaClass type on the classpath).
        assertEquals(1, fields.size());
        assertEquals("metaClass", fields.get(0).getName());
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("staticFieldFilteringProvider")
    void testStaticFieldFiltering(String description, Class<?> inputClass, List<String> expectedFieldNames) {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(inputClass);
        assertNotNull(fields);
        List<String> actual = new ArrayList<>();
        for (Field f : fields) actual.add(f.getName());
        assertEquals(expectedFieldNames, actual, description);
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("inheritedFieldsProvider")
    void testInheritedFieldsInclusion(String description, Class<?> inputClass, List<String> expectedFieldNames) {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(inputClass);
        assertNotNull(fields);
        List<String> actual = new ArrayList<>();
        for (Field f : fields) actual.add(f.getName());
        assertEquals(expectedFieldNames, actual, description);
    }

    // -------------------------------------------------------------------------
//     @Test
//     void testEnumInternalFieldFilteringReturnsEmptyList() {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(SampleEnum.class);
//         assertNotNull(fields);
//         assertTrue(fields.isEmpty(), "Enum without user fields should yield an empty list");
//     }

    // -------------------------------------------------------------------------
    @Test
    void testNullClassArgumentThrowsException() {
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFields(null), "Passing null should result in NullPointerException");
    }

    // -------------------------------------------------------------------------
    @Test
    void testPrimitiveClassReturnsEmptyList() {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(int.class);
        assertNotNull(fields);
        assertTrue(fields.isEmpty(), "Primitive types have no fields");
    }

    // -------------------------------------------------------------------------
    @Test
    void testInterfaceStaticFieldsAreFiltered() {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SampleInterface.class);
        assertNotNull(fields);
        assertTrue(fields.isEmpty(), "Interface fields are static and must be filtered");
    }

    // -------------------------------------------------------------------------
    @Test
    void testSuperclassStaticFieldIsIgnored() {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SuperWithStatic.class);
        assertNotNull(fields);
        assertEquals(1, fields.size());
        assertEquals("instanceField", fields.get(0).getName());
    }

    // -------------------------------------------------------------------------
    @Test
    void testNullFieldFilterThrowsException() {
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFields(Object.class, null), "Null predicate must cause NullPointerException");
    }

    // -------------------------------------------------------------------------
    @Test
    void testFieldFilterExceptionPropagation() {
        Predicate<Field> explodingPredicate = field -> {
            throw new IllegalStateException("boom");
        };
        assertThrows(IllegalStateException.class, () -> ReflectionUtils.getAllDeclaredFields(StaticFieldClass.class, explodingPredicate), "Exception from predicate must propagate");
    }

    // -------------------------------------------------------------------------
    @Test
    void testSecurityManagerRestrictionBubblesUp() {
        // Install a SecurityManager that denies any ReflectPermission
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof ReflectPermission) {
                    throw new SecurityException("Reflective access denied");
                }
            }
        });
        // The call should now fail with SecurityException regardless of the filter used
        assertThrows(SecurityException.class, () -> ReflectionUtils.getAllDeclaredFields(SecurityRestrictedClass.class), "SecurityException must bubble up when reflective access is denied");
    }
}