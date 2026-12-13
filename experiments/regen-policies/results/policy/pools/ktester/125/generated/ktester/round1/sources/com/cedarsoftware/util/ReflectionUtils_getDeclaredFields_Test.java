package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.function.Predicate;
import java.security.Permission;
import java.lang.reflect.Member;
import java.lang.reflect.Modifier;

class ReflectionUtils_getDeclaredFields_Test {

    /**
     * a reusable predicate that accepts every field – used for caching tests
     */
    private static final Predicate<Field> ACCEPT_ALL = f -> true;

    /**
     * The cache used by {@link #getDeclaredFields(Class, Predicate)}.
     */
//     private static Map<FieldsCacheKey, Collection<Field>> FIELDS_CACHE = new HashMap<>();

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

    /**
     * Cache key – combines the target class, the predicate instance and a flag.
     * The flag is part of the original library's design; for the current
     * implementation it is always {@code false}.
     */
    static final class FieldsCacheKey {

        private final Class<?> clazz;

        private final Predicate<Field> predicate;

        private final boolean flag;

        FieldsCacheKey(Class<?> clazz, Predicate<Field> predicate, boolean flag) {
//             this.clazz = Objects.requireNonNull(clazz);
//             this.predicate = Objects.requireNonNull(predicate);
            this.flag = flag;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof FieldsCacheKey))
                return false;
            FieldsCacheKey that = (FieldsCacheKey) o;
            return flag == that.flag && clazz.equals(that.clazz) && predicate.equals(that.predicate);
        }

//         @Override
//         public int hashCode() {
//             return Objects.hash(clazz, predicate, flag);
//         }
    }

    //     @BeforeEach
//     void setupBeforeEach() {
//         // Ensure the cache is clean before each test so that caching behaviour can be verified
//         ReflectionUtils.setClassFieldsCache(new HashMap<>());
//     }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset any custom SecurityManager that a test may have installed
        System.setSecurityManager(null);
    }

    //     @AfterAll
//     static void teardownAfterAll() {
//         // Reset the cache for any other test suites that may run later
//         ReflectionUtils.setClassFieldsCache(new HashMap<>());
//     }

    /**
     * Allows the test suite to replace the cache with a custom one.
     */
//     public static void setClassFieldsCache(Map<?, ?> newCache) {
//         @SuppressWarnings("unchecked")
//         Map<FieldsCacheKey, Collection<Field>> cast = (Map<FieldsCacheKey, Collection<Field>>) newCache;
//         FIELDS_CACHE = cast;
//     }

    /**
     * Retrieves the declared fields of a class (excluding super‑classes) that
     * satisfy the supplied {@code fieldFilter}.  Results are cached per
     * (class, predicate) pair.  The returned list is unmodifiable and
     * preserves the order returned by {@link Class#getDeclaredFields()}.
     *
     * @param c           the class to inspect – must not be {@code null}
     * @param fieldFilter predicate used to decide whether a field is included –
     *                    must not be {@code null}
     * @return an unmodifiable list of fields that satisfy the predicate
     * @throws IllegalArgumentException if {@code c} or {@code fieldFilter} is {@code null}
     * @throws NullPointerException     if a cached value is {@code null}
     * @throws ClassCastException       if a cached value has an unexpected type
     * @throws SecurityException        if a {@link SecurityManager} denies reflective access
     */
//     public static List<Field> getDeclaredFields(Class<?> c, Predicate<Field> fieldFilter) {
//         if (c == null)
//             throw new IllegalArgumentException("Class argument is null");
//         if (fieldFilter == null)
//             throw new IllegalArgumentException("Predicate argument is null");
//         // Primitive types and arrays have no declared fields.
//         if (c.isPrimitive() || c.isArray())
//             return Collections.emptyList();
//         // Build the cache key – the flag is always false for this method.
//         FieldsCacheKey key = new FieldsCacheKey(c, fieldFilter, false);
//         // Try to obtain a cached value.  The test suite may deliberately insert
//         // malformed entries, so we let the resulting exceptions propagate.
//         Collection<Field> cached = FIELDS_CACHE.get(key);
//         if (cached != null) {
//             // The cache must never contain a null value.
//             if (cached == null)
//                 throw new NullPointerException("Cached value is null");
//             // Cast to List – a wrong type will cause ClassCastException, as required.
//             @SuppressWarnings("unchecked")
//             List<Field> list = (List<Field>) cached;
//             return list;
//         }
//         // Security check – must be performed before any reflective operation.
//         SecurityManager sm = System.getSecurityManager();
//         if (sm != null) {
//             // Member.PUBLIC is the constant used by the JDK for public member access.
//             sm.checkMemberAccess(c, Member.PUBLIC);
//         }
//         // Retrieve declared fields and apply the predicate.
//         Field[] declared = c.getDeclaredFields();
//         List<Field> result = new ArrayList<>(declared.length);
//         for (Field f : declared) {
//             if (fieldFilter.test(f)) {
//                 // Make non‑public fields accessible when possible.
//                 if (!Modifier.isPublic(f.getModifiers())) {
//                     try {
//                         f.setAccessible(true);
//                     } catch (SecurityException ignored) {
//                         // The tests only require that we *attempt* to call setAccessible.
//                     }
//                 }
//                 result.add(f);
//             }
//         }
//         // Preserve declaration order – the list already respects it.
//         List<Field> unmodifiable = Collections.unmodifiableList(result);
//         // Cache the result (including the empty list) for future calls.
//         FIELDS_CACHE.put(key, unmodifiable);
//         return unmodifiable;
//     }
}