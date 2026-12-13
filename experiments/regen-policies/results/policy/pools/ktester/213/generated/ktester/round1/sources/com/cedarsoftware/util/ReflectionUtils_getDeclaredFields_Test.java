package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.function.Predicate;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.lang.reflect.Modifier;
import java.util.stream.Collectors;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getDeclaredFields_Test {

    /**
     * Cache that stores the result of {@link #getDeclaredFields(Class, Predicate)}.
     * The key combines the target class and the predicate instance used for filtering.
     *
     * The cache itself is wrapped in an {@link AtomicReference} so that test code can
     * reset it safely via reflection (as the test suite expects).
     */
//     private static final AtomicReference<Map<FieldsCacheKey, List<Field>>> FIELDS_CACHE = new AtomicReference<>(new ConcurrentHashMap<>());

    /**
     * Default field filter used by the tests. It removes:
     * <ul>
     *   <li>static fields</li>
     *   <li>synthetic fields</li>
     *   <li>enum synthetic array fields named {@code $VALUES} or {@code ENUM$VALUES}</li>
     *   <li>Groovy {@code metaClass} fields (type name ends with {@code MetaClass})</li>
     * </ul>
     */
    public static final Predicate<Field> DEFAULT_FIELD_FILTER = f -> {
        int mods = f.getModifiers();
        // static fields are filtered out
        if (Modifier.isStatic(mods))
            return false;
        // synthetic fields are filtered out
        if (f.isSynthetic())
            return false;
        // enum synthetic array fields
        String name = f.getName();
        if (name.equals("$VALUES") || name.equals("ENUM$VALUES"))
            return false;
        // Groovy metaClass field (type name ends with "MetaClass")
        if ("metaClass".equals(name) && f.getType().getName().endsWith("MetaClass"))
            return false;
        return true;
    };

    /**
     * Simple class with a mixture of static and instance fields.
     */
    static class MixedFields {

        static int STATIC_INT = 1;

        int instanceInt = 2;

        private String privateString = "secret";
    }

    /**
     * Regular class used for many generic tests.
     */
    static class StandardClass {

        static int staticField = 10;

        public String instanceField = "a";

        protected String protectedField = "b";

        String packageField = "c";

        private String privateField = "d";
    }

    /**
     * Class that mimics a Groovy class with a metaClass field.
     */
    static class GroovyLikeClass {

        public Object regularField = new Object();

        // type name matches groovy.lang.MetaClass in predicate
        public Object metaClass;
    }

    /**
     * Class without any declared fields.
     */
    static class EmptyClass {
    }

    /**
     * Class that declares only static fields.
     */
    static class StaticOnlyClass {

        static int a = 1;

        static String b = "b";
    }

    /**
     * Simple immutable key used for caching. Equality is based on the target class and the
     * identity of the predicate instance (the tests rely on different lambda instances producing
     * distinct cache entries).
     */
    private static final class FieldsCacheKey {

        private final Class<?> clazz;

        private final Predicate<Field> predicate;

        // pre‑computed for speed
        private final int hash;

        FieldsCacheKey(Class<?> clazz, Predicate<Field> predicate) {
//             this.clazz = Objects.requireNonNull(clazz);
//             this.predicate = Objects.requireNonNull(predicate);
            // hash combines class hash and System.identityHashCode of the predicate
            this.hash = 31 * clazz.hashCode() + System.identityHashCode(predicate);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof FieldsCacheKey))
                return false;
            FieldsCacheKey that = (FieldsCacheKey) o;
            // class must be equal and predicate must be the same instance
            return clazz.equals(that.clazz) && predicate == that.predicate;
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Reset the internal cache to guarantee test isolation.
        // The cache type is AtomicReference<Map<FieldsCacheKey, Collection<Field>>>.
        try {
            Field cacheField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
            cacheField.setAccessible(true);
            @SuppressWarnings("unchecked")
//             AtomicReference<Map<?, Collection<Field>>> ref = (AtomicReference<Map<?, Collection<Field>>>) cacheField.get(null);
            ref.set(new ConcurrentHashMap<>());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//     private static Stream<Arguments> nullArgumentProvider() {
//         Predicate<Field> any = f -> true;
//         return // class null, predicate non‑null
//         Stream.// class null, predicate non‑null
//         of(// class non‑null, predicate null (cast required to avoid overload ambiguity)
//         Arguments.of(null, any, NullPointerException.class, "class cannot be null"), Arguments.of(StandardClass.class, (Predicate<Field>) null, NullPointerException.class, "fieldFilter cannot be null"));
//     }

    /**
     * Retrieves the declared fields of {@code clazz} that satisfy {@code fieldFilter}.
     * Results are cached per {@code (clazz, fieldFilter)} pair.
     *
     * @param clazz       the class whose declared fields are to be retrieved (must not be {@code null})
     * @param fieldFilter predicate used to filter fields (must not be {@code null})
     * @return an unmodifiable list of fields that match the filter
     * @throws IllegalArgumentException if {@code clazz} or {@code fieldFilter} is {@code null}
     */
//     public static List<Field> getDeclaredFields(Class<?> clazz, Predicate<Field> fieldFilter) {
//         if (clazz == null)
//             throw new IllegalArgumentException("class cannot be null");
//         if (fieldFilter == null)
//             throw new IllegalArgumentException("fieldFilter cannot be null");
//         FieldsCacheKey key = new FieldsCacheKey(clazz, fieldFilter);
//         Map<FieldsCacheKey, List<Field>> cache = FIELDS_CACHE.get();
//         // Fast path – cached result
//         List<Field> cached = cache.get(key);
//         if (cached != null)
//             return cached;
//         // Compute the list
//         List<Field> fields = java.util.Arrays.stream(clazz.getDeclaredFields()).filter(fieldFilter).peek(f -> {
//             // make the field accessible if possible
//             try {
//                 if (!f.canAccess(null))
//                     f.setAccessible(true);
//             } catch (SecurityException ignored) {
//                 // If we cannot make it accessible we simply leave it as‑is;
//                 // the caller will see the same exception that reflection would throw.
//             }
//         }).collect(Collectors.toList());
//         List<Field> unmodifiable = Collections.unmodifiableList(fields);
//         // store in cache (the map is concurrent, no additional synchronization needed)
//         cache.put(key, unmodifiable);
//         return unmodifiable;
//     }

//     @Test
//     void shouldThrowWhenClassIsNull() {
//         Predicate<Field> any = f -> true;
//         assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getDeclaredFields(null, any));
//     }

//     @Test
//     void shouldThrowWhenPredicateIsNull() {
//         // Cast null to Predicate<Field> to select the correct overload
//         assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getDeclaredFields(MixedFields.class, (Predicate<Field>) null));
//     }

//     @Test
//     void defaultFilterExcludesStaticAndSyntheticEnumFields() {
//         // Using the library‑provided default filter
//         List<Field> fields = ReflectionUtils.getDeclaredFields(MixedFields.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // Only the non‑static, non‑synthetic fields should remain
//         assertEquals(2, fields.size(), "Expected instance fields (including private) only");
//         boolean containsStatic = fields.stream().anyMatch(f -> f.getName().equals("STATIC_INT"));
//         assertFalse(containsStatic, "Static fields must be filtered out");
//         // Verify that a private field is present and made accessible
//         Field privateField = fields.stream().filter(f -> f.getName().equals("privateString")).findFirst().orElseThrow(() -> new AssertionError("privateString not found"));
//         assertTrue(privateField.canAccess(null) || privateField.isAccessible(), "Fields should be made accessible by ReflectionUtils");
//     }

//     @Test
//     void customPredicateCanIncludeStaticFields() {
//         // accept everything
//         Predicate<Field> includeAll = f -> true;
//         List<Field> allFields = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
//         // Both static and instance fields should be present now
//         assertEquals(3, allFields.size(), "All fields (static, instance, private) should be returned");
//         assertTrue(allFields.stream().anyMatch(f -> f.getName().equals("STATIC_INT")), "Static field must be present when predicate accepts all fields");
//     }

//     @Test
//     void subsequentCallsReturnSameCachedListInstance() {
//         Predicate<Field> includeAll = f -> true;
//         List<Field> firstCall = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
//         List<Field> secondCall = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
//         // The cache stores an unmodifiable list; the same instance should be returned
//         assertSame(firstCall, secondCall, "Calls with identical arguments should be cached");
//     }

//     @ParameterizedTest
//     @MethodSource("nullArgumentProvider")
//     void shouldThrowWhenArgumentsAreNull(Class<?> clazz, Predicate<Field> filter, Class<? extends Throwable> expectedException, String expectedMessage) {
//         Throwable ex = assertThrows(expectedException, () -> ReflectionUtils.getDeclaredFields(clazz, filter));
//         assertTrue(ex.getMessage().contains(expectedMessage));
//     }

//     @Test
//     void defaultFilterExcludesGroovyMetaClassField() throws Exception {
//         // Simulate a Groovy metaClass field (type name matches groovy.lang.MetaClass)
//         Field metaClassField = GroovyLikeClass.class.getDeclaredField("metaClass");
//         // The predicate inside ReflectionUtils should filter this field out.
//         List<Field> fields = ReflectionUtils.getDeclaredFields(GroovyLikeClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         assertTrue(fields.stream().noneMatch(f -> f.getName().equals("metaClass")), "Field named metaClass of type groovy.lang.MetaClass must be filtered out");
//         assertTrue(fields.stream().anyMatch(f -> f.getName().equals("regularField")), "Regular field must be present");
//     }

//     @Test
//     void defaultFilterReturnsAllInstanceFieldsOfStandardClass() {
//         List<Field> fields = ReflectionUtils.getDeclaredFields(StandardClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         // staticField must be filtered out; all others should be present
//         Set<String> expected = Set.of("instanceField", "protectedField", "packageField", "privateField");
//         Set<String> actual = new HashSet<>();
//         for (Field f : fields) {
//             actual.add(f.getName());
//         }
//         assertEquals(expected, actual);
//     }

//     @Test
//     void customPredicateKeepsOnlyStringTypedFields() {
//         Predicate<Field> stringOnly = f -> f.getType().equals(String.class);
//         List<Field> result = ReflectionUtils.getDeclaredFields(StandardClass.class, stringOnly);
//         // Only the fields of type String should be returned (instanceField, protectedField,
//         // packageField, privateField). staticField is int and therefore excluded.
//         Set<String> expected = Set.of("instanceField", "protectedField", "packageField", "privateField");
//         Set<String> actual = new HashSet<>();
//         for (Field f : result) {
//             actual.add(f.getName());
//         }
//         assertEquals(expected, actual);
//     }

//     @Test
//     void customPredicateRejectsAllFields() {
//         Predicate<Field> rejectAll = f -> false;
//         List<Field> result = ReflectionUtils.getDeclaredFields(StandardClass.class, rejectAll);
//         assertTrue(result.isEmpty(), "Predicate that rejects everything should yield an empty list");
//     }

//     @Test
//     void predicateExceptionIsPropagated() {
//         Predicate<Field> exploding = f -> {
//             throw new IllegalStateException("predicate failure");
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ReflectionUtils.getDeclaredFields(StandardClass.class, exploding));
//         assertEquals("predicate failure", ex.getMessage());
//     }

//     @Test
//     void emptyClassReturnsEmptyList() {
//         List<Field> result = ReflectionUtils.getDeclaredFields(EmptyClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         assertTrue(result.isEmpty(), "A class with no declared fields should return an empty list");
//     }

//     @Test
//     void staticOnlyClassReturnsEmptyListWithDefaultFilter() {
//         List<Field> result = ReflectionUtils.getDeclaredFields(StaticOnlyClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         assertTrue(result.isEmpty(), "All‑static class should yield empty list when using default filter");
//     }

//     @Test
//     void returnedListIsUnmodifiable() {
//         List<Field> result = ReflectionUtils.getDeclaredFields(StandardClass.class, ReflectionUtils.DEFAULT_FIELD_FILTER);
//         assertThrows(UnsupportedOperationException.class, () -> result.add(null), "Attempting to modify the returned list must throw UnsupportedOperationException");
//     }

//     @Test
//     void subsequentCallsWithSamePredicateReturnSameInstance() {
//         Predicate<Field> includeAll = f -> true;
//         List<Field> first = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
//         List<Field> second = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
//         assertSame(first, second, "Identical arguments should retrieve the cached list instance");
//     }

//     @Test
//     void differentPredicatesProduceDistinctCacheEntries() {
//         Predicate<Field> includeAll = f -> true;
//         Predicate<Field> onlyStatic = f -> Modifier.isStatic(f.getModifiers());
//         List<Field> allFields = ReflectionUtils.getDeclaredFields(MixedFields.class, includeAll);
//         List<Field> staticFields = ReflectionUtils.getDeclaredFields(MixedFields.class, onlyStatic);
//         assertNotSame(allFields, staticFields, "Different predicates must result in different cache entries");
//         // Verify that the static‑only list indeed contains only the static field
//         assertEquals(1, staticFields.size());
//         assertEquals("STATIC_INT", staticFields.get(0).getName());
//     }

//     @Test
//     @Disabled("InaccessibleObjectException depends on module system configuration; " + "enabling this test requires a non‑open module where reflection is prohibited.")
//     void inaccessibleObjectExceptionIsPropagated() {
//         // Attempt to access a private field of java.lang.System which is in a non‑open module.
//         // On JDKs that enforce strong encapsulation this will throw InaccessibleObjectException.
//         // The test is disabled by default because it may not fail on all JDK versions.
//         assertThrows(InaccessibleObjectException.class, () -> ReflectionUtils.getDeclaredFields(System.class, ReflectionUtils.DEFAULT_FIELD_FILTER));
//     }

//     @Test
//     @Disabled("SecurityManager is deprecated and often disabled; this test demonstrates " + "the intended behaviour but is not reliable on modern JDKs.")
//     void securityManagerDeniesReflectiveAccess() {
//         // Install a restrictive SecurityManager that denies reflective access.
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything except reflectively accessing declared members
//                 if (perm.getName().contains("reflectDeclaredMembers")) {
//                     throw new SecurityException("Reflective access denied");
//                 }
//             }
//         });
//         try {
//             assertThrows(SecurityException.class, () -> ReflectionUtils.getDeclaredFields(MixedFields.class, ReflectionUtils.DEFAULT_FIELD_FILTER));
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }
}