package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getField_Test {

    /* --------------------------------------------------------------------- */
    static class SuperClass {

        protected double superField;

        // not used directly, just to ensure it is present
        private String hiddenSuper;
    }

    static class SubClass extends SuperClass {

        private int subField;

        public String publicField;
    }

    /* --------------------------------------------------------------------- */
    static class SimpleClass {

        public String publicField;

        private int privateField;
    }

    static class BaseClass {

        protected String protectedBaseField;

        private int baseField;
    }

    static class SubClassWithShadow extends BaseClass {

        // Shadow the field from BaseClass
        private String duplicateField;
    }

    interface InterfaceWithStaticField {

        String CONST_VALUE = "CONST";
    }

    static class SecureClass {

        public int anyField;
    }

    /* --------------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the internal field cache is clean before the suite runs.
        // ReflectionUtils provides a setter for the generic field cache; we replace it
        // with a fresh map so that previous test runs (if any) cannot affect this run.
        ReflectionUtils.setFieldCache(new HashMap<>());
        // Replace the internal cache with a fresh map so previous runs cannot affect this suite.
        ReflectionUtils.setFieldCache(new HashMap<>());
    }

    @BeforeEach
    void beforeEach() {
        // Reset the cache before each test to guarantee isolation (especially for cache‑reuse tests).
        ReflectionUtils.setFieldCache(new HashMap<>());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore a clean cache for any subsequent test classes.
        ReflectionUtils.setFieldCache(new HashMap<>());
        // Restore a clean cache for any subsequent test classes.
        ReflectionUtils.setFieldCache(new HashMap<>());
    }

    /* --------------------------------------------------------------------- */
    static Stream<Arguments> successfulRetrievalProvider() {
        return Stream.of(Arguments.of(SimpleClass.class, "publicField", SimpleClass.class), Arguments.of(SubClass.class, "protectedBaseField", BaseClass.class), Arguments.of(InterfaceWithStaticField.class, "CONST_VALUE", InterfaceWithStaticField.class));
    }

    @Test
    void getField_returnsFieldDeclaredInClass() throws Exception {
        Field f = ReflectionUtils.getField(SubClass.class, "subField");
        assertNotNull(f, "Field should be found");
        assertEquals("subField", f.getName());
        assertEquals(SubClass.class, f.getDeclaringClass());
        // Verify we can read the value via reflection
        SubClass instance = new SubClass();
        f.setAccessible(true);
        f.setInt(instance, 42);
        assertEquals(42, f.getInt(instance));
    }

    @Test
    void getField_returnsFieldDeclaredInSuperclass() throws Exception {
        Field f = ReflectionUtils.getField(SubClass.class, "superField");
        assertNotNull(f, "Superclass field should be found");
        assertEquals("superField", f.getName());
        assertEquals(SuperClass.class, f.getDeclaringClass());
        // Verify reflective access works
        SubClass instance = new SubClass();
        f.setAccessible(true);
        f.setDouble(instance, 3.14);
        assertEquals(3.14, f.getDouble(instance));
    }

    @Test
    void getField_returnsNullWhenFieldDoesNotExist() {
        Field f = ReflectionUtils.getField(SubClass.class, "nonExistent");
        assertNull(f, "Should return null for a missing field");
    }

    @Test
    void getField_throwsWhenClassIsNull() {
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getField(null, "anyName"), "Null class argument should cause IllegalArgumentException");
    }

    @Test
    void getField_throwsWhenFieldNameIsNull() {
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getField(SubClass.class, null), "Null fieldName argument should cause IllegalArgumentException");
    }

    @Test
    void getField_cachesResult() {
        // First call – cache miss, field is computed
        Field first = ReflectionUtils.getField(SubClass.class, "publicField");
        assertNotNull(first);
        // Second call – should hit the cache and return the exact same Field instance
        Field second = ReflectionUtils.getField(SubClass.class, "publicField");
        assertSame(first, second, "Subsequent calls should return the cached Field instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getField_returnsPublicFieldDeclaredInClass() {
        Field f = ReflectionUtils.getField(SimpleClass.class, "publicField");
        assertNotNull(f);
        assertEquals("publicField", f.getName());
        assertEquals(SimpleClass.class, f.getDeclaringClass());
    }

    @Test
    void getField_returnsPrivateFieldFromSuperclass() {
        Field f = ReflectionUtils.getField(SubClass.class, "baseField");
        assertNotNull(f);
        assertEquals("baseField", f.getName());
        assertEquals(BaseClass.class, f.getDeclaringClass());
    }

    @Test
    void getField_returnsStaticFieldFromInterface() {
        Field f = ReflectionUtils.getField(InterfaceWithStaticField.class, "CONST_VALUE");
        assertNotNull(f);
        assertEquals("CONST_VALUE", f.getName());
        assertEquals(InterfaceWithStaticField.class, f.getDeclaringClass());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getField_findsProtectedFieldInSuperclass() {
        Field f = ReflectionUtils.getField(SubClass.class, "protectedBaseField");
        assertNotNull(f);
        assertEquals("protectedBaseField", f.getName());
        assertEquals(BaseClass.class, f.getDeclaringClass());
    }

    @Test
    void getField_returnsNullForObjectClass() {
        Field f = ReflectionUtils.getField(Object.class, "anyField");
        assertNull(f);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getField_returnsSubclassShadowedField() {
        Field f = ReflectionUtils.getField(SubClassWithShadow.class, "duplicateField");
        assertNotNull(f);
        assertEquals("duplicateField", f.getName());
        assertEquals(SubClassWithShadow.class, f.getDeclaringClass(), "Shadowed field should be the one declared in the subclass");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getField_returnsNullForEmptyFieldName() {
        Field f = ReflectionUtils.getField(SimpleClass.class, "");
        assertNull(f, "Empty field name should result in a null return value");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getField_primitiveClassThrows() {
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getField(int.class, "VALUE"), "Primitive types do not have fields and should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getField_arrayClassThrows() {
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getField(String[].class, "length"), "Array classes do not expose declared fields via reflection");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getField_propagatesSecurityExceptionFromGetAllDeclaredFields() {
        // Install a custom SecurityManager that denies reflective access to SecureClass
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            // Allow everything else
            public void checkPermission(Permission perm) {
                // No action – default permissive behavior
            }

            // Deny member access for SecureClass
            public void checkMemberAccess(Class<?> clazz, int which) {
                if (clazz == SecureClass.class) {
                    throw new SecurityException("Access denied to SecureClass");
                }
            }
        });
        try {
            assertThrows(SecurityException.class, () -> ReflectionUtils.getField(SecureClass.class, "anyField"), "SecurityException should be propagated when access is denied");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}.{1}")
    @MethodSource("successfulRetrievalProvider")
    void getField_successfulRetrievalParameterized(Class<?> clazz, String fieldName, Class<?> expectedDeclaringClass) {
        Field f = ReflectionUtils.getField(clazz, fieldName);
        assertNotNull(f);
        assertEquals(fieldName, f.getName());
        assertEquals(expectedDeclaringClass, f.getDeclaringClass());
    }
}
