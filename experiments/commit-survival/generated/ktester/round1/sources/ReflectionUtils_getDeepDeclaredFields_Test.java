package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import java.security.Permission;
import java.util.concurrent.ConcurrentMap;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getDeepDeclaredFields_Test {

    /**
     * Base class with fields of different visibility.
     */
    static class Base {

        private int basePrivate;

        protected String baseProtected;

        public double basePublic;
    }

    /**
     * Sub‑class that adds its own fields.
     */
    static class Sub extends Base {

        private long subPrivate;

        protected char subProtected;

        public boolean subPublic;
    }

    /**
     * Base class with fields of different visibility.
     */
    static class BaseClass {

        private int basePrivate;

        protected String baseProtected;

        public double basePublic;
    }

    /**
     * Sub‑class that adds its own fields.
     */
    static class SubClass extends BaseClass {

        private long subPrivate;

        protected char subProtected;

        public boolean subPublic;
    }

    /**
     * Class with a mix of static and instance fields.
     */
    static class MixedFields {

        public static final String CONST = "CONST";

        private int id;

        protected String name;
    }

    /**
     * Class that declares no fields.
     */
    static class NoFields {
        // intentionally empty
    }

    /**
     * Super‑class used for inheritance‑only tests.
     */
    static class BaseOnly {

        public int baseField;
    }

    /**
     * Sub‑class that declares no fields of its own.
     */
    static class OnlyInherited extends BaseOnly {
        // no fields
    }

    /**
     * Simple interface with a field.
     */
    interface MyInterface {

        String INTERFACE_FIELD = "value";
    }

    /**
     * Concrete class that implements an interface but declares no fields.
     */
    static class ImplementsInterface implements MyInterface {
        // no fields
    }

    /**
     * Class used to provoke a SecurityException via a custom SecurityManager.
     */
    static class RestrictedClass {

        private int secret;
    }

    /**
     * Clears the internal {@code FIELD_MAP} cache via reflection.
     * This ensures that each test starts with a clean cache state.
     */
    @BeforeEach
    void clearCache() throws Exception {
        java.lang.reflect.Field mapField = ReflectionUtils.class.getDeclaredField("FIELD_MAP");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<String, Collection<Field>> map = (ConcurrentMap<String, Collection<Field>>) mapField.get(null);
        map.clear();
    }

    @Test
    @DisplayName("All fields from class hierarchy are returned")
    void testFieldsFromSuperclassAndSubclass() {
        // Act
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(Sub.class);
        // Build a set of field names for easy assertions
        Set<String> fieldNames = new HashSet<>();
        for (Field f : fields) {
            fieldNames.add(f.getName());
        }
        // Expected field names (both from Sub and Base)
        assertTrue(fieldNames.contains("subPrivate"));
        assertTrue(fieldNames.contains("subProtected"));
        assertTrue(fieldNames.contains("subPublic"));
        assertTrue(fieldNames.contains("basePrivate"));
        assertTrue(fieldNames.contains("baseProtected"));
        assertTrue(fieldNames.contains("basePublic"));
        // No extra fields should be present
        assertEquals(6, fieldNames.size(), "Exactly the declared fields of Sub and Base should be returned");
    }

    @Test
    @DisplayName("Result is cached – subsequent calls return the same collection instance")
    void testCachingReturnsSameInstance() {
        // First call – populates the internal cache
        Collection<Field> firstCall = ReflectionUtils.getDeepDeclaredFields(Base.class);
        // Second call – should hit the cache
        Collection<Field> secondCall = ReflectionUtils.getDeepDeclaredFields(Base.class);
        // The same object reference must be returned (cache contract)
        assertSame(firstCall, secondCall, "ReflectionUtils should return the cached collection instance for the same class");
    }

    @Test
    @DisplayName("Calling with null throws NullPointerException")
    void testNullClassThrowsException() {
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getDeepDeclaredFields(null), "A null argument should result in NullPointerException");
    }

    @Test
    @DisplayName("First invocation for MixedFields – cache is empty")
    void testMixedFieldsFirstInvocation() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(MixedFields.class);
        Set<String> names = new HashSet<>();
        for (Field f : fields) names.add(f.getName());
        assertEquals(3, names.size(), "MixedFields should have three declared fields");
        assertTrue(names.containsAll(Set.of("CONST", "id", "name")), "All declared fields (static and instance) must be returned");
    }

    @Test
    @DisplayName("Second invocation for MixedFields – same instance from cache")
    void testMixedFieldsSecondInvocation() {
        Collection<Field> first = ReflectionUtils.getDeepDeclaredFields(MixedFields.class);
        Collection<Field> second = ReflectionUtils.getDeepDeclaredFields(MixedFields.class);
        assertSame(first, second, "Cached collection instance must be returned on second call");
    }

    @Test
    @DisplayName("Class with no declared fields returns an empty collection")
    void testEmptyClassReturnsEmptyCollection() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(NoFields.class);
        assertTrue(fields.isEmpty(), "NoFields declares no fields, so the result must be empty");
    }

    @Test
    @DisplayName("Subclass with no own fields returns only inherited fields")
    void testOnlyInheritedFields() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(OnlyInherited.class);
        Set<String> names = new HashSet<>();
        for (Field f : fields) names.add(f.getName());
        assertEquals(1, names.size(), "Only one field (from superclass) should be present");
        assertTrue(names.contains("baseField"));
    }

    @Test
    @DisplayName("Interface class returns its declared fields")
    void testInterfaceFields() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(MyInterface.class);
        Set<String> names = new HashSet<>();
        for (Field f : fields) names.add(f.getName());
        assertEquals(1, names.size(), "Interface should expose its single field");
        assertTrue(names.contains("INTERFACE_FIELD"));
    }

    @Test
    @DisplayName("Class implementing an interface does NOT expose interface fields")
    void testImplementingClassDoesNotExposeInterfaceFields() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(ImplementsInterface.class);
        assertTrue(fields.isEmpty(), "ImplementingInterface declares no fields; interface fields are not inherited");
    }

    @Test
    @DisplayName("Primitive class (int) returns an empty collection")
    void testPrimitiveClassArgument() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(int.class);
        assertTrue(fields.isEmpty(), "Primitive types have no declared fields");
    }

    @Test
    @DisplayName("Object.class (bootstrap class) throws NullPointerException due to null class loader")
    void testBootstrapClassThrowsException() {
        // According to the specification, getClassLoaderName(null) will cause NPE for Object.class
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getDeepDeclaredFields(Object.class), "Object.class should trigger NullPointerException because its class loader is null");
    }

    @Test
    @DisplayName("SecurityManager denying reflective access throws SecurityException")
    void testSecurityManagerRestriction() {
        SecurityManager original = System.getSecurityManager();
        // Install a restrictive SecurityManager that denies access to RestrictedClass
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            // No @Override here because the method signature may differ across JDK versions
            public void checkMemberAccess(Class<?> clazz, int which) {
                if (clazz == RestrictedClass.class) {
                    throw new SecurityException("Access to RestrictedClass is denied");
                }
            }
        });
        try {
            assertThrows(SecurityException.class, () -> ReflectionUtils.getDeepDeclaredFields(RestrictedClass.class), "A SecurityException should be thrown when reflective access is denied");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }
}
