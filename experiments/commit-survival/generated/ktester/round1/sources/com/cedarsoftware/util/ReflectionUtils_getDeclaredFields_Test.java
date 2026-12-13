package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.security.AccessControlException;
import java.security.Permission;
// import java.security.ReflectPermission;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getDeclaredFields_Test {

    /**
     * Cache that stores, for each class, the immutable list of its declared fields.
     */
    static final ConcurrentMap<Class<?>, List<Field>> FIELD_META_CACHE = new ConcurrentHashMap<>();

    /* --------------------------------------------------------------------- */
    private static class SampleClassA {

        private int privateInt;

        protected String protectedString;

        public double publicDouble;

        static long staticLong;
    }

    private static class SampleClassB {

        private boolean flag;

        public char character;
    }

    /**
     * Empty class – no declared fields
     */
    private static class EmptyClass {
    }

    /**
     * Class with fields of every visibility / modifier combination
     */
    private static class ModifierClass {

        public int publicField;

        protected int protectedField;

        // package‑private
        int packageField;

        private int privateField;

        static int staticField;

        final int finalField = 0;
    }

    /**
     * Super‑class for inheritance test
     */
    private static class SuperClass {

        private int superField;
    }

    /**
     * Sub‑class that adds its own field
     */
    private static class SubClass extends SuperClass {

        private int subField;
    }

    /**
     * Class used to verify caching – identical to SampleClassB but separate
     */
    private static class CachedClass {

        private long id;
    }

    /**
     * Class used for concurrent access test
     */
    private static class ConcurrentClass {

        private int a;

        private int b;

        private int c;
    }

    /**
     * Class for security‑manager test – any class works; we just trigger the check
     */
    private static class SecurityRestrictedClass {

        private int secret;
    }

    private static class ArgumentsHolder {

        final Class<?> clazz;

        final int expectedSize;

        final String description;

        ArgumentsHolder(Class<?> clazz, int expectedSize, String description) {
            this.clazz = clazz;
            this.expectedSize = expectedSize;
            this.description = description;
        }
    }

    /**
     * SecurityManager that denies all reflective operations
     */
    private static class DenyAllSecurityManager extends SecurityManager {

//         @Override
//         public void checkPermission(Permission perm) {
//             // Allow everything except reflective access
//             if (perm instanceof ReflectPermission ||
//                 (perm instanceof RuntimePermission && "accessDeclaredMembers".equals(perm.getName()))) {
//                 throw new SecurityException("Reflective access denied by test SecurityManager");
//             }
//         }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ensure each test starts with an empty cache
        clearCache();
    }

    /* --------------------------------------------------------------------- */
    private static void clearCache() {
        try {
            Field cacheField = ReflectionUtils.class.getDeclaredField("FIELD_META_CACHE");
            cacheField.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentMap<Class<?>, List<Field>> cache = (ConcurrentMap<Class<?>, List<Field>>) cacheField.get(null);
            cache.clear();
        } catch (Exception e) {
            throw new RuntimeException("Unable to clear ReflectionUtils cache", e);
        }
    }

    /* --------------------------------------------------------------------- */
    static Stream<ArgumentsHolder> basicClassProvider() {
        return Stream.of(
                new ArgumentsHolder(EmptyClass.class, 0, "EmptyClass"),
                new ArgumentsHolder(int.class, 0, "primitive int"),
                new ArgumentsHolder(String[].class, 0, "String[] array"));
    }

    /**
     * Retrieves all declared fields of the supplied class, caching the result.
     *
     * @param clazz the class whose fields should be returned; must not be {@code null}
     * @return an immutable list containing every declared {@link Field} of {@code clazz}
     * @throws NullPointerException   if {@code clazz} is {@code null}
     * @throws SecurityException      if a security manager denies reflective access
     */
    public static List<Field> getDeclaredFields(Class<?> clazz) {
        if (clazz == null) {
            throw new NullPointerException("Class argument cannot be null");
        }
        // computeIfAbsent guarantees that the list is created only once per class
        return FIELD_META_CACHE.computeIfAbsent(clazz, c -> {
            // The call to getDeclaredFields may throw a SecurityException; we let it propagate.
            Field[] fields = c.getDeclaredFields();
            // Defensive copy and make it immutable – the cache must never be modified.
            return Collections.unmodifiableList(Arrays.asList(fields));
        });
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDeclaredFields_returnsAllDeclaredFieldsOfSampleClassA() {
        // given
        Class<?> clazz = SampleClassA.class;
        // when
        List<Field> fields = ReflectionUtils.getDeclaredFields(clazz);
        // then
        Set<String> fieldNames = fields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());
        assertEquals(4, fieldNames.size(), "SampleClassA should have exactly four declared fields");
        assertTrue(fieldNames.contains("privateInt"));
        assertTrue(fieldNames.contains("protectedString"));
        assertTrue(fieldNames.contains("publicDouble"));
        assertTrue(fieldNames.contains("staticLong"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDeclaredFields_cachesResultForSameClass() {
        // given
        Class<?> clazz = SampleClassB.class;
        // when
        List<Field> firstCall = ReflectionUtils.getDeclaredFields(clazz);
        List<Field> secondCall = ReflectionUtils.getDeclaredFields(clazz);
        // then
        assertSame(firstCall, secondCall, "Subsequent calls for the same class should return the cached List instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDeclaredFields_returnsIndependentListsForDifferentClasses() {
        // given
        Class<?> classA = SampleClassA.class;
        Class<?> classB = SampleClassB.class;
        // when
        List<Field> fieldsA = ReflectionUtils.getDeclaredFields(classA);
        List<Field> fieldsB = ReflectionUtils.getDeclaredFields(classB);
        // then
        assertNotSame(fieldsA, fieldsB, "Different classes must have different cached lists");
        // sanity check: ensure each list contains only fields of its own class
        Set<String> namesA = fieldsA.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());
        Set<String> namesB = fieldsB.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());
        assertTrue(namesA.contains("privateInt"));
        assertFalse(namesA.contains("flag"));
        assertTrue(namesB.contains("flag"));
        assertFalse(namesB.contains("privateInt"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDeclaredFields_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> ReflectionUtils.getDeclaredFields(null),
                "Calling getDeclaredFields with a null Class argument should throw NPE");
    }

    @ParameterizedTest(name = "{2} – expected size {1}")
    @MethodSource("basicClassProvider")
    void getDeclaredFields_basicClasses_returnExpectedSize(ArgumentsHolder holder) {
        List<Field> fields = ReflectionUtils.getDeclaredFields(holder.clazz);
        assertEquals(holder.expectedSize, fields.size(),
                "Class " + holder.description + " should return " + holder.expectedSize + " fields");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDeclaredFields_allModifiers_present() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(ModifierClass.class);
        Set<String> names = fields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());
        List<String> expected = Arrays.asList(
                "publicField", "protectedField", "packageField",
                "privateField", "staticField", "finalField");
        assertEquals(expected.size(), names.size(),
                "ModifierClass should contain exactly six declared fields");
        expected.forEach(name -> assertTrue(names.contains(name),
                "Expected field '" + name + "' not found"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDeclaredFields_subclassDoesNotIncludeSuperFields() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(SubClass.class);
        Set<String> names = fields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());
        assertTrue(names.contains("subField"), "subField must be present");
        assertFalse(names.contains("superField"), "superField must NOT be present");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDeclaredFields_cachedClassReturnsSameInstance() {
        List<Field> first = ReflectionUtils.getDeclaredFields(CachedClass.class);
        List<Field> second = ReflectionUtils.getDeclaredFields(CachedClass.class);
        assertSame(first, second, "Two successive calls must return the same List instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDeclaredFields_concurrentInvocationsReturnConsistentResult() throws Exception {
        final int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<List<Field>> task = () -> ReflectionUtils.getDeclaredFields(ConcurrentClass.class);
            List<Future<List<Field>>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(task));
            }
            // Collect results
            List<List<Field>> results = new ArrayList<>();
            for (Future<List<Field>> f : futures) {
                results.add(f.get(5, TimeUnit.SECONDS));
            }
            // All lists must be the same instance (cache) and contain the same field names
            List<Field> first = results.get(0);
            Set<String> expectedNames = first.stream()
                    .map(Field::getName)
                    .collect(Collectors.toSet());
            for (List<Field> list : results) {
                assertSame(first, list, "All threads should receive the same cached List instance");
                Set<String> names = list.stream()
                        .map(Field::getName)
                        .collect(Collectors.toSet());
                assertEquals(expectedNames, names, "Field names must be identical across threads");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDeclaredFields_securityManagerDeniesAccess_throwsSecurityException() {
        // Save the original SecurityManager so we can restore it later
        SecurityManager original = System.getSecurityManager();
        // Install a restrictive SecurityManager that throws on any reflective access
        System.setSecurityManager(new DenyAllSecurityManager());
        try {
            assertThrows(SecurityException.class,
                    () -> ReflectionUtils.getDeclaredFields(SecurityRestrictedClass.class),
                    "Expected SecurityException when SecurityManager denies reflective access");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }
}