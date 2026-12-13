package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.function.Predicate;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.annotation.*;
import java.lang.reflect.Modifier;
import java.security.Permission;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllDeclaredFields_Test {

    /* --------------------------------------------------------------------- */
    static class SuperClass {

        private int intField;

        protected String strField;
    }

    static class SubClass extends SuperClass {

        public double doubleField;

        static long staticField;
    }

    // -----------------------------------------------------------------
    static class SimpleClass {

        public int publicField;

        private int privateField;

        protected int protectedField;

        // default (package‑private) visibility
        int packageField;
    }

    // -----------------------------------------------------------------
    static class BaseClass {

        public int basePublic;

        private int basePrivate;
    }

    // -----------------------------------------------------------------
    static class DerivedNoFields extends BaseClass {
        // no fields
    }

    // -----------------------------------------------------------------
    static class StaticFieldsClass {

        static String STATIC_FIELD;

        int instanceField;
    }

    static class AnnotatedFieldsClass {

//         @MyAnno
        int annotatedField;

        int plainField;
    }

    // -----------------------------------------------------------------
    static class EmptyClass {
    }

    // -----------------------------------------------------------------
    static class SecureClass {

        private int secret;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the internal cache is in a clean state before each test.
        ReflectionUtils.setClassFieldsCache(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any custom SecurityManager that a test may have installed.
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
        }
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> simpleClassProvider() {
        return Stream.of(Arguments.of((Predicate<Field>) f -> true, List.of("publicField", "privateField", "protectedField", "packageField")), Arguments.of((Predicate<Field>) f -> Modifier.isPublic(f.getModifiers()), List.of("publicField")), Arguments.of((Predicate<Field>) f -> false, List.of()));
    }

    @Test
    void shouldThrowWhenClassIsNull() {
        Predicate<Field> any = f -> true;
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFields(null, any));
        assertTrue(ex.getMessage().contains("class cannot be null"));
    }

    @Test
    void shouldThrowWhenFilterIsNull() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllDeclaredFields(SubClass.class, null));
        assertTrue(ex.getMessage().contains("fieldFilter cannot be null"));
    }

    @Test
    void shouldCollectAllDeclaredFieldsFromClassHierarchy() {
        Predicate<Field> acceptAll = f -> true;
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class, acceptAll);
        // Expected fields: intField, strField, doubleField, staticField
        assertEquals(4, fields.size(), "All fields from the hierarchy should be present");
        assertTrue(fields.stream().anyMatch(f -> f.getName().equals("intField")), "intField must be present");
        assertTrue(fields.stream().anyMatch(f -> f.getName().equals("strField")), "strField must be present");
        assertTrue(fields.stream().anyMatch(f -> f.getName().equals("doubleField")), "doubleField must be present");
        assertTrue(fields.stream().anyMatch(f -> f.getName().equals("staticField")), "staticField must be present");
    }

    @Test
    void shouldApplyPredicateFilterCorrectly() {
        // Only keep fields whose name starts with "s"
        Predicate<Field> startsWithS = f -> f.getName().startsWith("s");
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class, startsWithS);
        // Expected only "staticField"
        assertEquals(1, fields.size(), "Only staticField should survive the filter");
        assertEquals("staticField", fields.get(0).getName());
    }

    @Test
    void shouldReturnSameInstanceForRepeatedCalls() {
        Predicate<Field> acceptAll = f -> true;
        List<Field> firstCall = ReflectionUtils.getAllDeclaredFields(SubClass.class, acceptAll);
        List<Field> secondCall = ReflectionUtils.getAllDeclaredFields(SubClass.class, acceptAll);
        // The cache stores an unmodifiable list, so the same instance should be returned.
        assertSame(firstCall, secondCall, "Subsequent calls should return the cached list instance");
    }

    @ParameterizedTest(name = "{index}: filter accepts {1}")
    @MethodSource("simpleClassProvider")
    void simpleFieldCollection(Predicate<Field> filter, List<String> expectedNames) {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SimpleClass.class, filter);
        List<String> actualNames = fields.stream().map(Field::getName).sorted().toList();
        List<String> expectedSorted = new ArrayList<>(expectedNames);
        expectedSorted.sort(String::compareTo);
        assertEquals(expectedSorted, actualNames);
    }

    // -----------------------------------------------------------------
    @Test
    void inheritanceCollectsAllFieldsInCorrectOrder() {
        Predicate<Field> acceptAll = f -> true;
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class, acceptAll);
        // Expected order: subclass fields first, then superclass fields
        List<String> expected = List.of(// SubClass
        "doubleField", "staticField", // SuperClass
        "intField", "strField");
        List<String> actual = fields.stream().map(Field::getName).toList();
        assertEquals(expected, actual);
    }

    @Test
    void inheritanceWithNameFilter() {
        Predicate<Field> baseOnly = f -> f.getName().startsWith("base");
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class, baseOnly);
        // No fields start with "base" in this hierarchy, expect empty list
        assertTrue(fields.isEmpty());
    }

    // -----------------------------------------------------------------
    @Test
    void subclassWithoutOwnFieldsReturnsSuperclassFields() {
        Predicate<Field> acceptAll = f -> true;
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(DerivedNoFields.class, acceptAll);
        List<String> names = fields.stream().map(Field::getName).sorted().toList();
        assertEquals(List.of("basePrivate", "basePublic"), names);
    }

    @Test
    void subclassWithoutOwnFieldsWithPrivateFilter() {
        Predicate<Field> privateOnly = f -> Modifier.isPrivate(f.getModifiers());
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(DerivedNoFields.class, privateOnly);
        assertEquals(1, fields.size());
        assertEquals("basePrivate", fields.get(0).getName());
    }

    // -----------------------------------------------------------------
    @Test
    void staticFieldFilterSelectsOnlyStatic() {
        Predicate<Field> staticOnly = f -> Modifier.isStatic(f.getModifiers());
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(StaticFieldsClass.class, staticOnly);
        assertEquals(1, fields.size());
        assertEquals("STATIC_FIELD", fields.get(0).getName());
    }

    @Test
    void instanceFieldFilterSelectsOnlyInstance() {
        Predicate<Field> instanceOnly = f -> !Modifier.isStatic(f.getModifiers());
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(StaticFieldsClass.class, instanceOnly);
        assertEquals(1, fields.size());
        assertEquals("instanceField", fields.get(0).getName());
    }

    // -----------------------------------------------------------------
//     @Test
//     void annotationBasedFilterSelectsAnnotatedFields() {
//         Predicate<Field> annotated = f -> f.isAnnotationPresent(MyAnno.class);
//         List<Field> fields = ReflectionUtils.getAllDeclaredFields(AnnotatedFieldsClass.class, annotated);
//         assertEquals(1, fields.size());
//         assertEquals("annotatedField", fields.get(0).getName());
//     }

    // -----------------------------------------------------------------
    @Test
    void emptyClassReturnsEmptyList() {
        Predicate<Field> any = f -> true;
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(EmptyClass.class, any);
        assertTrue(fields.isEmpty(), "Empty class should yield an empty list");
    }

    // -----------------------------------------------------------------
    @Test
    void returnedListIsUnmodifiable() {
        Predicate<Field> any = f -> true;
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SimpleClass.class, any);
        assertThrows(UnsupportedOperationException.class, () -> fields.add(null));
    }

    @Test
    void differentPredicateCreatesDifferentCacheEntry() {
        Predicate<Field> acceptAll = f -> true;
        Predicate<Field> privateOnly = f -> Modifier.isPrivate(f.getModifiers());
        List<Field> listA = ReflectionUtils.getAllDeclaredFields(SimpleClass.class, acceptAll);
        List<Field> listB = ReflectionUtils.getAllDeclaredFields(SimpleClass.class, privateOnly);
        assertNotSame(listA, listB, "Changing the predicate must result in a distinct cache entry");
    }

    @Test
    void cacheIsolationBetweenDifferentClasses() {
        Predicate<Field> acceptAll = f -> true;
        List<Field> listA = ReflectionUtils.getAllDeclaredFields(SimpleClass.class, acceptAll);
        List<Field> listB = ReflectionUtils.getAllDeclaredFields(StaticFieldsClass.class, acceptAll);
        assertNotSame(listA, listB, "Different classes must have independent cache entries");
    }

    // -----------------------------------------------------------------
    @Test
    void predicateExceptionIsPropagated() {
        Predicate<Field> exploding = f -> {
            throw new IllegalStateException("boom");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ReflectionUtils.getAllDeclaredFields(SimpleClass.class, exploding));
        assertEquals("boom", ex.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void securityManagerExceptionIsPropagated() {
        // Install a SecurityManager that denies reflective access to SecureClass
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            public void checkPermission(Permission perm) {
                // allow everything else
            }

            public void checkMemberAccess(Class<?> clazz, int which) {
                if (clazz == SecureClass.class) {
                    throw new SecurityException("Access denied for SecureClass");
                }
            }
        });
        try {
            Predicate<Field> any = f -> true;
            assertThrows(SecurityException.class, () -> ReflectionUtils.getAllDeclaredFields(SecureClass.class, any));
        } finally {
            // Restore original security manager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }

    // -----------------------------------------------------------------
    @Test
    void malformedCacheEntryCausesClassCastException() throws Exception {
        // Build a malformed cache entry: key -> String (instead of Collection<Field>)
        // The key class is a private static inner class; we obtain it via reflection.
        Class<?> keyClass = Class.forName("com.cedarsoftware.util.ReflectionUtils$FieldsCacheKey");
        // The constructor signature is (Class, Predicate<Field>, boolean)
        java.lang.reflect.Constructor<?> ctor = keyClass.getDeclaredConstructor(Class.class, Predicate.class, boolean.class);
        ctor.setAccessible(true);
        Predicate<Field> acceptAll = f -> true;
        Object malformedKey = ctor.newInstance(SimpleClass.class, acceptAll, true);
        Map<Object, Collection<Field>> corruptedCache = new HashMap<>();
        corruptedCache.put(malformedKey, (Collection<Field>) (Object) "I am not a collection");
        // Install the corrupted cache
        ReflectionUtils.setClassFieldsCache(corruptedCache);
        // The call should now attempt to cast the malformed value to List<Field> and fail.
        assertThrows(ClassCastException.class, () -> ReflectionUtils.getAllDeclaredFields(SimpleClass.class, acceptAll));
    }
}