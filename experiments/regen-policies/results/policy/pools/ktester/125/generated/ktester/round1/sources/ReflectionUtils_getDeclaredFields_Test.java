package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Predicate;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Modifier;
import java.security.Permission;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getDeclaredFields_Test {

    /**
     * a reusable predicate that accepts every field – used for caching tests
     */
    private static final Predicate<Field> ACCEPT_ALL = f -> true;

    /**
     * Simple class used by several tests
     */
    static class Sample {

        public int publicInt;

        private String privateString;

        protected double protectedDouble;

        static long staticLong;
    }

    /**
     * Class with a mixture of fields for predicate‑filtering tests
     */
    static class SampleClass {

        public int publicField;

        protected int protectedField;

        private int privateField;

        // package‑private
        int packageField;
    }

    /**
     * Class that declares no fields
     */
    static class EmptyClass {
    }

    /**
     * Class whose fields are declared in a known order
     */
    static class OrderedFieldsClass {

        public int first;

        protected int second;

        private int third;

        int fourth;
    }

    /**
     * Class used for the SecurityManager test
     */
    static class RestrictedClass {

        public int a;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the cache is clean before each test so that caching behaviour can be verified
        ReflectionUtils.setClassFieldsCache(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any custom SecurityManager that a test may have installed
        System.setSecurityManager(null);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Reset the cache for any other test suites that may run later
        ReflectionUtils.setClassFieldsCache(new HashMap<>());
    }

    static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of("Class argument is null", null, (Predicate<Field>) f -> true), Arguments.of("Predicate argument is null", SampleClass.class, null));
    }

    static Stream<Class<?>> primitiveAndArrayProvider() {
        return Stream.of(int.class, String[].class);
    }

    @Test
    void getDeclaredFields_nullClass_throwsException() {
        Predicate<Field> any = f -> true;
        assertThrows(RuntimeException.class, () -> ReflectionUtils.getDeclaredFields(null, any));
    }

    @Test
    void getDeclaredFields_nullPredicate_throwsException() {
        // Cast null to the Predicate type to avoid ambiguous overload resolution
        assertThrows(RuntimeException.class, () -> ReflectionUtils.getDeclaredFields(Sample.class, (Predicate<Field>) null));
    }

    @Test
    void getDeclaredFields_filtersAccordingToPredicate() {
        // keep only fields whose name starts with "public"
        Predicate<Field> startsWithPublic = f -> f.getName().startsWith("public");
        List<Field> result = ReflectionUtils.getDeclaredFields(Sample.class, startsWithPublic);
        assertEquals(1, result.size(), "Only the publicInt field should survive the filter");
        assertEquals("publicInt", result.get(0).getName());
    }

    @Test
    void getDeclaredFields_makesNonPublicFieldsAccessible() {
        // predicate accepts everything, so the private field will be processed
        List<Field> fields = ReflectionUtils.getDeclaredFields(Sample.class, ACCEPT_ALL);
        Optional<Field> privateFieldOpt = fields.stream().filter(f -> "privateString".equals(f.getName())).findFirst();
        assertTrue(privateFieldOpt.isPresent(), "privateString field must be present");
        Field privateField = privateFieldOpt.get();
        // In Java 9+ setAccessible may be ignored, but the method still attempts it.
        // The deprecated isAccessible() reflects the flag that setAccessible manipulates.
        assertTrue(privateField.isAccessible(), "ReflectionUtils should have called setAccessible(true) on non‑public fields");
    }

    @Test
    void getDeclaredFields_cachesResultForSameKey() {
        // First call – creates and caches the list
        List<Field> firstCall = ReflectionUtils.getDeclaredFields(Sample.class, ACCEPT_ALL);
        // Second call – should retrieve the same (unmodifiable) list instance
        List<Field> secondCall = ReflectionUtils.getDeclaredFields(Sample.class, ACCEPT_ALL);
        assertSame(firstCall, secondCall, "Result should be cached and the same instance returned");
    }

    @Test
    void getDeclaredFields_differentPredicateDoesNotShareCache() {
        Predicate<Field> acceptAll = f -> true;
        Predicate<Field> acceptNone = f -> false;
        List<Field> allFields = ReflectionUtils.getDeclaredFields(Sample.class, acceptAll);
        List<Field> noFields = ReflectionUtils.getDeclaredFields(Sample.class, acceptNone);
        assertNotSame(allFields, noFields, "Different predicates must produce different cache entries");
        assertEquals(0, noFields.size(), "Predicate that rejects everything should yield an empty list");
    }

    /**
     * Null‑argument validation – uses parameterized test for brevity
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullArgumentProvider")
    void nullArgumentValidation(String description, Class<?> clazz, Predicate<Field> predicate) {
        Executable call = () -> ReflectionUtils.getDeclaredFields(clazz, predicate);
        assertThrows(RuntimeException.class, call, description);
    }

    /**
     * Predicate filtering – include all fields
     */
    @Test
    void predicateFiltering_includeAllFields() {
        List<Field> result = ReflectionUtils.getDeclaredFields(SampleClass.class, f -> true);
        List<String> names = result.stream().map(Field::getName).toList();
        assertEquals(Set.of("publicField", "protectedField", "privateField", "packageField"), new HashSet<>(names), "All declared fields must be returned when predicate always true");
    }

    /**
     * Predicate filtering – selective inclusion (name starts with 'p')
     */
    @Test
    void predicateFiltering_selectiveByName() {
        Predicate<Field> startsWithP = f -> f.getName().startsWith("p");
        List<Field> result = ReflectionUtils.getDeclaredFields(SampleClass.class, startsWithP);
        List<String> names = result.stream().map(Field::getName).toList();
        assertEquals(Set.of("protectedField", "privateField"), new HashSet<>(names));
    }

    /**
     * Predicate filtering – only public fields
     */
    @Test
    void predicateFiltering_onlyPublicFields() {
        Predicate<Field> onlyPublic = f -> Modifier.isPublic(f.getModifiers());
        List<Field> result = ReflectionUtils.getDeclaredFields(SampleClass.class, onlyPublic);
        assertEquals(1, result.size());
        assertEquals("publicField", result.get(0).getName());
    }

    /**
     * Accessibility handling for non‑public fields – all must become accessible
     */
    @Test
    void accessibilityHandling_allNonPublicBecomeAccessible() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(SampleClass.class, f -> true);
        fields.forEach(f -> {
            if (!Modifier.isPublic(f.getModifiers())) {
                assertTrue(f.isAccessible(), "Field '" + f.getName() + "' should have been made accessible");
            }
        });
    }

    /**
     * Empty class handling – should return an empty list
     */
    @Test
    void emptyClass_returnsEmptyList() {
        List<Field> result = ReflectionUtils.getDeclaredFields(EmptyClass.class, f -> true);
        assertTrue(result.isEmpty(), "EmptyClass declares no fields");
    }

    /**
     * Primitive and array class handling – both should yield empty lists
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("primitiveAndArrayProvider")
    void primitiveAndArrayClasses_returnEmptyList(Class<?> clazz) {
        List<Field> result = ReflectionUtils.getDeclaredFields(clazz, f -> true);
        assertTrue(result.isEmpty(), clazz.getName() + " should have no declared fields");
    }

    /**
     * Predicate that throws an exception – the exception must propagate
     */
    @Test
    void predicateExceptionPropagation() {
        Predicate<Field> exploding = f -> {
            throw new RuntimeException("boom");
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReflectionUtils.getDeclaredFields(SampleClass.class, exploding));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Predicate invocation count – should be called exactly once per declared field
     */
    @Test
    void predicateInvocationCount() {
        AtomicInteger counter = new AtomicInteger(0);
        Predicate<Field> counting = f -> {
            counter.incrementAndGet();
            return true;
        };
        ReflectionUtils.getDeclaredFields(SampleClass.class, counting);
        int declaredCount = SampleClass.class.getDeclaredFields().length;
        assertEquals(declaredCount, counter.get(), "Predicate must be invoked once per declared field");
    }

    /**
     * Declaration order preservation – the returned list must follow Class#getDeclaredFields order
     */
    @Test
    void declarationOrderPreservation() {
        List<Field> result = ReflectionUtils.getDeclaredFields(OrderedFieldsClass.class, f -> true);
        List<String> names = result.stream().map(Field::getName).toList();
        assertEquals(List.of("first", "second", "third", "fourth"), names, "Field order must match declaration order");
    }

    /**
     * Cache reuse with same predicate instance – should return the same list reference
     */
    @Test
    void cacheReuse_samePredicateInstance() {
        Predicate<Field> shared = f -> true;
        List<Field> first = ReflectionUtils.getDeclaredFields(SampleClass.class, shared);
        List<Field> second = ReflectionUtils.getDeclaredFields(SampleClass.class, shared);
        assertSame(first, second, "Same predicate instance must hit the cache");
    }

    /**
     * All fields filtered out – should return an empty list (not null)
     */
    @Test
    void allFieldsFilteredOut_returnsEmptyList() {
        List<Field> result = ReflectionUtils.getDeclaredFields(SampleClass.class, f -> false);
        assertTrue(result.isEmpty(), "Predicate that rejects everything must yield an empty list");
    }

    /**
     * Security manager restriction – should propagate SecurityException
     */
    @Test
    void securityManagerRestriction_propagatesException() {
        // Install a SecurityManager that denies reflective access to RestrictedClass
        System.setSecurityManager(new SecurityManager() {

            // Removed @Override to avoid compilation issues on newer JDKs where the method signatures may have changed
            public void checkMemberAccess(Class<?> clazz, int which) {
                if (clazz == RestrictedClass.class) {
                    throw new SecurityException("Access denied");
                }
            }

            // Removed @Override for the same reason
            public void checkPermission(Permission perm) {
                // allow everything else
            }
        });
        SecurityException ex = assertThrows(SecurityException.class, () -> ReflectionUtils.getDeclaredFields(RestrictedClass.class, ACCEPT_ALL));
        assertEquals("Access denied", ex.getMessage());
    }

    /**
     * Cache corruption – wrong value type leads to ClassCastException
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void cacheCorruption_wrongValueType_throwsClassCastException() throws Exception {
        // Build the exact key that ReflectionUtils would generate for SampleClass + ACCEPT_ALL
        Class<?> keyClass = Class.forName("com.cedarsoftware.util.ReflectionUtils$FieldsCacheKey");
        java.lang.reflect.Constructor<?> ctor = keyClass.getDeclaredConstructor(Class.class, Predicate.class, boolean.class);
        ctor.setAccessible(true);
        Object key = ctor.newInstance(SampleClass.class, ACCEPT_ALL, false);
        // Insert a wrong‑type value into the cache
        Map<Object, Collection<Field>> corrupted = new HashMap<>();
        corrupted.put(key, (Collection<Field>) (Object) "I am not a collection");
        ReflectionUtils.setClassFieldsCache(corrupted);
        assertThrows(ClassCastException.class, () -> ReflectionUtils.getDeclaredFields(SampleClass.class, ACCEPT_ALL));
    }

    /**
     * Cache corruption – null cached value leads to NullPointerException
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void cacheCorruption_nullValue_throwsNullPointerException() throws Exception {
        Class<?> keyClass = Class.forName("com.cedarsoftware.util.ReflectionUtils$FieldsCacheKey");
        java.lang.reflect.Constructor<?> ctor = keyClass.getDeclaredConstructor(Class.class, Predicate.class, boolean.class);
        ctor.setAccessible(true);
        Object key = ctor.newInstance(SampleClass.class, ACCEPT_ALL, false);
        Map<Object, Collection<Field>> corrupted = new HashMap<>();
        // null value
        corrupted.put(key, null);
        ReflectionUtils.setClassFieldsCache(corrupted);
        assertThrows(NullPointerException.class, () -> ReflectionUtils.getDeclaredFields(SampleClass.class, ACCEPT_ALL));
    }

    /**
     * Cached list is unmodifiable – attempts to modify must throw UnsupportedOperationException
     */
    @Test
    void cachedList_isUnmodifiable() {
        List<Field> cached = ReflectionUtils.getDeclaredFields(SampleClass.class, ACCEPT_ALL);
        assertThrows(UnsupportedOperationException.class, () -> cached.add(SampleClass.class.getDeclaredFields()[0]));
        assertThrows(UnsupportedOperationException.class, () -> cached.remove(0));
    }

    /**
     * Cache behaviour – different predicates produce different list instances
     */
    @Test
    void cacheBehaviour_differentPredicatesProduceDifferentInstances() {
        Predicate<Field> alwaysTrue = f -> true;
        Predicate<Field> nameStartsWithP = f -> f.getName().startsWith("p");
        List<Field> listTrue = ReflectionUtils.getDeclaredFields(SampleClass.class, alwaysTrue);
        List<Field> listP = ReflectionUtils.getDeclaredFields(SampleClass.class, nameStartsWithP);
        assertNotSame(listTrue, listP, "Different predicates must not share the same cached list");
    }

    /**
     * Cache behaviour – modification attempt on cached list throws UnsupportedOperationException
     */
    @Test
    void cacheBehaviour_modificationThrows() {
        List<Field> list = ReflectionUtils.getDeclaredFields(SampleClass.class, ACCEPT_ALL);
        assertThrows(UnsupportedOperationException.class, () -> list.clear());
    }
}
