package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;
import java.util.Collection;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getDeepDeclaredFieldMap_Test {

    /**
     * Simple class with a few fields of different modifiers.
     */
    static class SimpleClass {

        public int publicInt;

        protected String protectedString;

        private double privateDouble;
    }

    /**
     * Superclass with a private field named "value".
     */
    static class SuperClass {

        // <-- same name as in SubClass
        private int value;

        public long superLong;
    }

    /**
     * Subclass that also defines a private field named "value".
     */
    static class SubClass extends SuperClass {

        // <-- hides SuperClass.value
        private String value;

        private boolean flag;
    }

    /**
     * Class with a single public field.
     */
    static class SingleField {

        public int publicField;
    }

    /**
     * Parent class used for inheritance tests.
     */
    static class Parent {

        public String parentPublic;

        // private field with name "hidden"
        private String hidden;
    }

    /**
     * Child class that hides a private field from its parent.
     */
    static class Child extends Parent {

        public int childPublic;

        // hides Parent.hidden
        private String hidden;
    }

    /**
     * Class containing static, final and instance fields.
     */
    static class StaticFinalFields {

        static int staticField;

        final String finalField = "final";

        int instanceField;
    }

    /**
     * Class with mixed visibility fields (protected, package‑private, public).
     */
    static class MixedVisibility {

        protected int protectedField;

        // default (package‑private) visibility
        int packageField;

        public String publicField;
    }

    /**
     * Class used to trigger a SecurityException via a custom SecurityManager.
     */
    static class SecureClass {

        private int secret;
    }

    /**
     * Custom SecurityManager that throws SecurityException on any ReflectPermission.
     */
    static class DenyReflectPermissionSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if (perm instanceof ReflectPermission) {
                throw new SecurityException("Reflective access denied by test SecurityManager");
            }
            // Allow all other permissions.
        }
    }

    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// Object has no declared fields
        Arguments.of("Empty class (java.lang.Object) should yield an empty map", Object.class, (java.util.function.Consumer<Map<String, Field>>) map -> {
            assertNotNull(map);
            assertTrue(map.isEmpty(), "Map must be empty for java.lang.Object");
        }), // SingleField has exactly one public field
        Arguments.of("Single‑field class should contain exactly one entry", SingleField.class, (java.util.function.Consumer<Map<String, Field>>) map -> {
            assertNotNull(map);
            assertEquals(1, map.size(), "Map should contain exactly one entry");
            Field f = map.get("publicField");
            assertNotNull(f, "publicField should be present");
            assertEquals(int.class, f.getType());
            assertEquals(SingleField.class, f.getDeclaringClass());
        }));
    }

    @Test
    void getDeepDeclaredFieldMap_returnsAllDeclaredFields() {
        // GIVEN
        Class<?> target = SimpleClass.class;
        // WHEN
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(target);
        // THEN
        assertNotNull(fieldMap, "The returned map must not be null");
        // SimpleClass declares exactly three fields.
        assertEquals(3, fieldMap.size(), "Map should contain exactly three entries");
        // Verify each expected field is present and maps to the correct Field object.
        Field publicInt = fieldMap.get("publicInt");
        assertNotNull(publicInt, "publicInt field should be present");
        assertEquals(int.class, publicInt.getType());
        Field protectedString = fieldMap.get("protectedString");
        assertNotNull(protectedString, "protectedString field should be present");
        assertEquals(String.class, protectedString.getType());
        Field privateDouble = fieldMap.get("privateDouble");
        assertNotNull(privateDouble, "privateDouble field should be present");
        assertEquals(double.class, privateDouble.getType());
    }

    @Test
    void getDeepDeclaredFieldMap_handlesDuplicatePrivateFieldNames() {
        // GIVEN
        Class<?> target = SubClass.class;
        // WHEN
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(target);
        // THEN
        assertNotNull(fieldMap, "The returned map must not be null");
        /*
         * SubClass declares three fields (value, flag, superLong inherited as public)
         * SuperClass declares two fields (value, superLong). Because both SubClass
         * and SuperClass have a private field named "value", the map will contain
         * the subclass field under the simple name "value" and the superclass field
         * under the fully‑qualified key "com.cedarsoftware.util.ReflectionUtils_getDeepDeclaredFieldMap_Test$SuperClass.value".
         */
        assertEquals(4, fieldMap.size(), "Map should contain four entries: value (sub), flag, superLong, and qualified super value");
        // Subclass private field "value" should be stored under the simple name.
        Field subValue = fieldMap.get("value");
        assertNotNull(subValue, "SubClass's private field 'value' should be present with simple key");
        assertEquals(String.class, subValue.getType());
        assertEquals(SubClass.class, subValue.getDeclaringClass());
        // Superclass private field "value" should be stored with a qualified key.
        String qualifiedSuperKey = SuperClass.class.getName() + ".value";
        Field superValue = fieldMap.get(qualifiedSuperKey);
        assertNotNull(superValue, "SuperClass's private field 'value' should be present with qualified key");
        assertEquals(int.class, superValue.getType());
        assertEquals(SuperClass.class, superValue.getDeclaringClass());
        // Other fields
        Field flag = fieldMap.get("flag");
        assertNotNull(flag, "SubClass's private field 'flag' should be present");
        assertEquals(boolean.class, flag.getType());
        Field superLong = fieldMap.get("superLong");
        assertNotNull(superLong, "Inherited public field 'superLong' should be present");
        assertEquals(long.class, superLong.getType());
        assertEquals(SuperClass.class, superLong.getDeclaringClass());
    }

    /**
     * Basic functionality – empty class (java.lang.Object) and single‑field class.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void getDeepDeclaredFieldMap_basicFunctionality(String description, Class<?> clazz, java.util.function.Consumer<Map<String, Field>> assertions) {
        // WHEN
        Map<String, Field> result = ReflectionUtils.getDeepDeclaredFieldMap(clazz);
        // THEN
        assertions.accept(result);
    }

    /**
     * Inheritance – fields from superclass, including duplicate private names.
     */
    @Test
    void getDeepDeclaredFieldMap_inheritanceFields() {
        // GIVEN
        Class<?> target = Child.class;
        // WHEN
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(target);
        // THEN
        assertNotNull(fieldMap);
        /*
         * Expected entries:
         *  - parentPublic (from Parent)
         *  - childPublic  (from Child)
         *  - hidden       (Parent.hidden, simple name)
         *  - com.cedarsoftware.util.ReflectionUtils_getDeepDeclaredFieldMap_Test$Child.hidden (qualified)
         */
        assertEquals(4, fieldMap.size(), "Map should contain four entries due to duplicate private 'hidden' fields");
        // Parent public field
        Field parentPublic = fieldMap.get("parentPublic");
        assertNotNull(parentPublic);
        assertEquals(String.class, parentPublic.getType());
        assertEquals(Parent.class, parentPublic.getDeclaringClass());
        // Child public field
        Field childPublic = fieldMap.get("childPublic");
        assertNotNull(childPublic);
        assertEquals(int.class, childPublic.getType());
        assertEquals(Child.class, childPublic.getDeclaringClass());
        // Parent private field 'hidden' under simple name
        Field parentHidden = fieldMap.get("hidden");
        assertNotNull(parentHidden);
        assertEquals(String.class, parentHidden.getType());
        assertEquals(Parent.class, parentHidden.getDeclaringClass());
        // Child private field 'hidden' under qualified key
        String qualifiedChildKey = Child.class.getName() + ".hidden";
        Field childHidden = fieldMap.get(qualifiedChildKey);
        assertNotNull(childHidden);
        assertEquals(String.class, childHidden.getType());
        assertEquals(Child.class, childHidden.getDeclaringClass());
    }

    /**
     * Static and final fields handling – they should appear just like instance fields.
     */
    @Test
    void getDeepDeclaredFieldMap_staticAndFinalFields() {
        // GIVEN
        Class<?> target = StaticFinalFields.class;
        // WHEN
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(target);
        // THEN
        assertNotNull(fieldMap);
        assertEquals(3, fieldMap.size(), "Map should contain three entries for static, final and instance fields");
        Field staticField = fieldMap.get("staticField");
        assertNotNull(staticField);
        assertTrue(java.lang.reflect.Modifier.isStatic(staticField.getModifiers()));
        assertEquals(int.class, staticField.getType());
        Field finalField = fieldMap.get("finalField");
        assertNotNull(finalField);
        assertTrue(java.lang.reflect.Modifier.isFinal(finalField.getModifiers()));
        assertEquals(String.class, finalField.getType());
        Field instanceField = fieldMap.get("instanceField");
        assertNotNull(instanceField);
        assertFalse(java.lang.reflect.Modifier.isStatic(instanceField.getModifiers()));
        assertEquals(int.class, instanceField.getType());
    }

    /**
     * Package‑private and protected fields – they must be present.
     */
    @Test
    void getDeepDeclaredFieldMap_mixedVisibility() {
        // GIVEN
        Class<?> target = MixedVisibility.class;
        // WHEN
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(target);
        // THEN
        assertNotNull(fieldMap);
        assertEquals(3, fieldMap.size(), "Map should contain three entries for protected, package‑private and public fields");
        Field protectedField = fieldMap.get("protectedField");
        assertNotNull(protectedField);
        assertTrue(java.lang.reflect.Modifier.isProtected(protectedField.getModifiers()));
        assertEquals(int.class, protectedField.getType());
        Field packageField = fieldMap.get("packageField");
        assertNotNull(packageField);
        assertFalse(java.lang.reflect.Modifier.isPublic(packageField.getModifiers()));
        assertFalse(java.lang.reflect.Modifier.isProtected(packageField.getModifiers()));
        assertFalse(java.lang.reflect.Modifier.isPrivate(packageField.getModifiers()));
        assertEquals(int.class, packageField.getType());
        Field publicField = fieldMap.get("publicField");
        assertNotNull(publicField);
        assertTrue(java.lang.reflect.Modifier.isPublic(publicField.getModifiers()));
        assertEquals(String.class, publicField.getType());
    }

    /**
     * Null argument handling – should throw NullPointerException.
     */
    @Test
    void getDeepDeclaredFieldMap_nullArgument() {
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getDeepDeclaredFieldMap(null), "Passing null should result in NullPointerException");
    }

    /**
     * Security manager restrictions – expect SecurityException to propagate.
     */
    @Test
    void getDeepDeclaredFieldMap_securityManagerRestrictions() {
        // Install a restrictive SecurityManager that denies reflective access.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new DenyReflectPermissionSecurityManager());
        try {
            assertThrows(SecurityException.class, () -> ReflectionUtils.getDeepDeclaredFieldMap(SecureClass.class), "A SecurityException should be thrown when reflective access is denied");
        } finally {
            // Restore original security manager to avoid side effects on other tests.
            System.setSecurityManager(original);
        }
    }
}
