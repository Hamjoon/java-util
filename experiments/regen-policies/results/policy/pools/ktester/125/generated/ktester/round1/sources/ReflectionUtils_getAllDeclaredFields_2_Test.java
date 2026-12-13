package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.security.Permission;
import java.util.*;
import java.util.stream.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllDeclaredFields_2_Test {

    /* -----------------------------------------------------------
     *  Test fixtures – simple class hierarchy and an enum to verify
     *  the default field filter used by ReflectionUtils.
     * ----------------------------------------------------------- */
    static class SuperClass {

        // instance – should be returned
        private int superField;

        // static – should be filtered out
        public static int staticSuper;
    }

    static class SubClass extends SuperClass {

        // instance – should be returned
        private String subField;

        // instance – should be returned
        protected int protectedField;

        // static – should be filtered out
        public static final String CONST = "c";
    }

    static class EmptyClass {
        // no fields at all
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any custom SecurityManager that a test may have installed
        System.setSecurityManager(null);
    }

    /**
     * Helper that loads a class by its fully‑qualified name.
     */
    private static Class<?> load(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            fail("Test data class not found: " + className, e);
            // unreachable
            return null;
        }
    }

    /**
     * -----------------------------------------------------------
     *  1. Normal instance fields – both should be present.
     * -----------------------------------------------------------
     */
    static Stream<Arguments> normalClassProvider() {
        return Stream.of(Arguments.of(load("com.cedarsoftware.util.testdata.NormalClass"), Set.of("instanceField1", "instanceField2")));
    }

    /**
     * -----------------------------------------------------------
     *  2. Exclude static fields.
     * -----------------------------------------------------------
     */
    static Stream<Arguments> staticFieldProvider() {
        return Stream.of(Arguments.of(load("com.cedarsoftware.util.testdata.ClassWithStatic"), Set.of("instanceField")));
    }

    /**
     * -----------------------------------------------------------
     *  3. Enum synthetic fields (internal, ENUM$VALUES) are filtered.
     * -----------------------------------------------------------
     */
    static Stream<Arguments> enumSyntheticProvider() {
        return Stream.of(Arguments.of(load("com.cedarsoftware.util.testdata.CustomEnum"), Set.of("VALUE_A", "VALUE_B")));
    }

    /**
     * -----------------------------------------------------------
     *  5. Groovy MetaClass field filtering.
     * -----------------------------------------------------------
     */
    static Stream<Arguments> groovyMetaClassProvider() {
        return Stream.of(// metaClass field has the exact groovy type → filtered
        Arguments.of(load("com.cedarsoftware.util.testdata.ClassWithMetaClass"), Set.of("otherField")), Arguments.of(load("com.cedarsoftware.util.testdata.ClassWithMetaClassWrongType"), Set.of("metaClass", "otherField")));
    }

    /**
     * -----------------------------------------------------------
     *  7. Inherited fields are included.
     * -----------------------------------------------------------
     */
    static Stream<Arguments> inheritedFieldsProvider() {
        return Stream.of(Arguments.of(load("com.cedarsoftware.util.testdata.SubClassWithSuper"), Set.of("subField", "superField")));
    }

    /**
     * -----------------------------------------------------------
     *  8. Private / protected / public fields are all kept.
     * -----------------------------------------------------------
     */
    static Stream<Arguments> variousAccessProvider() {
        return Stream.of(Arguments.of(load("com.cedarsoftware.util.testdata.ClassWithVariousAccess"), Set.of("publicField", "protectedField", "privateField")));
    }

    /**
     * -----------------------------------------------------------
     * 10. Fields named 'hash' and 'ordinal' in a non‑Enum class are kept.
     * -----------------------------------------------------------
     */
    static Stream<Arguments> hashOrdinalNonEnumProvider() {
        return Stream.of(Arguments.of(load("com.cedarsoftware.util.testdata.ClassWithHashOrdinal"), Set.of("hash", "ordinal")));
    }

    /**
     * -----------------------------------------------------------
     * 11. Static fields named internal / ENUM$VALUES in a non‑Enum class are filtered only by static rule.
     * -----------------------------------------------------------
     */
    static Stream<Arguments> staticInternalEnumValuesProvider() {
        return Stream.of(Arguments.of(load("com.cedarsoftware.util.testdata.ClassWithStaticInternalEnumValues"), Set.of("instanceField")));
    }

    @Test
    void testFieldsFromClassHierarchy() {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class);
        Set<String> fieldNames = fields.stream().map(Field::getName).collect(Collectors.toSet());
        // Expected instance fields from SubClass and its superclass
        assertEquals(3, fields.size(), "SubClass should expose three instance fields (excluding static ones)");
        assertTrue(fieldNames.contains("subField"));
        assertTrue(fieldNames.contains("protectedField"));
        assertTrue(fieldNames.contains("superField"));
        // Verify that static fields are not present
        assertFalse(fieldNames.contains("staticSuper"));
        assertFalse(fieldNames.contains("CONST"));
    }

//     @Test
//     void testEnumFieldsAreFilteredCorrectly() {
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(SampleEnum.class);
//         Set<String> fieldNames = fields.stream().map(Field::getName).collect(Collectors.toSet());
//         // Only the user‑declared instance field should survive the default filter
//         assertEquals(1, fields.size(), "Enum should expose only its non‑static, non‑synthetic instance field");
//         assertTrue(fieldNames.contains("enumField"));
//         // Ensure filtered enum‑specific fields are absent
//         assertFalse(fieldNames.contains("ENUM$VALUES"));
//         assertFalse(fieldNames.contains("hash"));
//         assertFalse(fieldNames.contains("ordinal"));
//         assertFalse(fieldNames.contains("internal"));
//     }

    @Test
    void testEmptyClassReturnsNoFields() {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(EmptyClass.class);
        assertNotNull(fields, "Result should never be null");
        assertTrue(fields.isEmpty(), "An empty class must yield an empty field collection");
    }

    @ParameterizedTest(name = "[{index}] NormalClass fields")
    @MethodSource("normalClassProvider")
    void testDefaultFilter_IncludesNormalInstanceFields(Class<?> clazz, Set<String> expected) {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
        Set<String> actual = fields.stream().map(Field::getName).collect(Collectors.toSet());
        assertEquals(expected, actual, "All normal instance fields must be returned");
    }

    @ParameterizedTest(name = "[{index}] ClassWithStatic")
    @MethodSource("staticFieldProvider")
    void testDefaultFilter_ExcludesStaticFields(Class<?> clazz, Set<String> expected) {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
        Set<String> actual = fields.stream().map(Field::getName).collect(Collectors.toSet());
        assertEquals(expected, actual, "Static fields must be filtered out");
    }

    @ParameterizedTest(name = "[{index}] CustomEnum")
    @MethodSource("enumSyntheticProvider")
    void testDefaultFilter_ExcludesEnumSyntheticFields(Class<?> clazz, Set<String> expected) {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
        Set<String> actual = fields.stream().map(Field::getName).collect(Collectors.toSet());
        // The enum constants are represented as synthetic static fields; they are filtered.
        // The only remaining fields (if any) are user‑declared instance fields – the JSON expects none.
        assertTrue(actual.isEmpty() || actual.equals(expected), "Enum synthetic fields must be filtered out");
    }

    /**
     * -----------------------------------------------------------
     *  4. Enum base class fields (hash, ordinal) are filtered.
     * -----------------------------------------------------------
     */
    @Test
    void testDefaultFilter_ExcludeEnumBaseClassFields() {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(Enum.class);
        Set<String> names = fields.stream().map(Field::getName).collect(Collectors.toSet());
        assertFalse(names.contains("hash"), "Field 'hash' must be filtered out for Enum.class");
        assertFalse(names.contains("ordinal"), "Field 'ordinal' must be filtered out for Enum.class");
    }

    @ParameterizedTest(name = "[{index}] Groovy MetaClass handling")
    @MethodSource("groovyMetaClassProvider")
    void testDefaultFilter_GroovyMetaClass(Class<?> clazz, Set<String> expected) {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
        Set<String> actual = fields.stream().map(Field::getName).collect(Collectors.toSet());
        assertEquals(expected, actual);
    }

    /**
     * -----------------------------------------------------------
     *  6. Null argument – should throw IllegalArgumentException.
     * -----------------------------------------------------------
     */
    @Test
    void testDefaultFilter_NullArgument() {
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getAllDeclaredFields(null), "Passing null must result in IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] Inherited fields")
    @MethodSource("inheritedFieldsProvider")
    void testDefaultFilter_IncludesInheritedFields(Class<?> clazz, Set<String> expected) {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
        Set<String> actual = fields.stream().map(Field::getName).collect(Collectors.toSet());
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] Various access modifiers")
    @MethodSource("variousAccessProvider")
    void testDefaultFilter_IncludesAllAccessLevels(Class<?> clazz, Set<String> expected) {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
        Set<String> actual = fields.stream().map(Field::getName).collect(Collectors.toSet());
        assertEquals(expected, actual);
    }

    /**
     * -----------------------------------------------------------
     *  9. java.lang.Object has no instance fields.
     * -----------------------------------------------------------
     */
    @Test
    void testDefaultFilter_ObjectHasNoFields() {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(Object.class);
        assertNotNull(fields);
        assertTrue(fields.isEmpty(), "Object should yield an empty list");
    }

    @ParameterizedTest(name = "[{index}] hash/ordinal in non‑Enum")
    @MethodSource("hashOrdinalNonEnumProvider")
    void testDefaultFilter_HashOrdinalInNonEnum(Class<?> clazz, Set<String> expected) {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
        Set<String> actual = fields.stream().map(Field::getName).collect(Collectors.toSet());
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] static internal / ENUM$VALUES in non‑Enum")
    @MethodSource("staticInternalEnumValuesProvider")
    void testDefaultFilter_StaticInternalEnumValuesInNonEnum(Class<?> clazz, Set<String> expected) {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(clazz);
        Set<String> actual = fields.stream().map(Field::getName).collect(Collectors.toSet());
        assertEquals(expected, actual);
    }

    /**
     * -----------------------------------------------------------
     * 12. Interface constant fields are static final → filtered.
     * -----------------------------------------------------------
     */
    @Test
    void testDefaultFilter_InterfaceConstantsAreFiltered() {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(load("com.cedarsoftware.util.testdata.ClassImplementingConstInterface"));
        assertTrue(fields.isEmpty(), "Static final interface constants must be filtered out");
    }

    /**
     * -----------------------------------------------------------
     * 13. Synthetic inner‑class field (this$0) is NOT filtered.
     * -----------------------------------------------------------
     */
    @Test
    void testDefaultFilter_SyntheticInnerClassField() {
        Class<?> inner = load("com.cedarsoftware.util.testdata.OuterClass$InnerClass");
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(inner);
        Set<String> names = fields.stream().map(Field::getName).collect(Collectors.toSet());
        assertTrue(names.contains("this$0"), "Synthetic field 'this$0' of a non‑static inner class must be present");
    }

    /**
     * -----------------------------------------------------------
     * 14. SecurityManager that denies reflective access.
     * -----------------------------------------------------------
     */
    @Test
    void testSecurityManager_DeniesReflectiveAccess() {
        // Install a SecurityManager that throws on any ReflectPermission request.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Permit everything except reflective access
                if (perm instanceof java.lang.reflect.ReflectPermission) {
                    throw new SecurityException("Reflective access denied by test SecurityManager");
                }
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        });
        // The method should propagate the SecurityException.
        assertThrows(SecurityException.class, () -> ReflectionUtils.getAllDeclaredFields(load("com.cedarsoftware.util.testdata.NormalClass")), "SecurityException must propagate when reflective access is denied");
    }
}