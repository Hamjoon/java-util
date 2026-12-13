package com.cedarsoftware.util;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.security.Permission;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import java.util.concurrent.ConcurrentMap;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getConstructor_Test {

    /**
     * Cache for constructor look‑ups.  The map does NOT store null values – a miss is simply not cached.
     */
    private static volatile ConcurrentMap<ConstructorCacheKey, Constructor<?>> CONSTRUCTOR_CACHE = new ConcurrentHashMap<>();

    /* -----------------------------------------------------------
       Helper classes used only by this test suite
       ----------------------------------------------------------- */
    static class PublicCtor {

        public PublicCtor() {
        }

        public PublicCtor(String s) {
        }
    }

    static class PrivateCtor {

        private PrivateCtor(int i) {
        }
    }

    /**
     * A class that has no constructor matching (Comparator)
     */
    static class NoComparatorCtor {

        public NoComparatorCtor() {
        }
    }

    /**
     * Simple class with an explicit public no‑arg constructor.
     */
    static class NoArgClass {

        public NoArgClass() {
        }
    }

    /**
     * Class with a private no‑arg constructor.
     */
    static class PrivateConstructorClass {

        private PrivateConstructorClass() {
        }
    }

    /**
     * Class exposing several overloads.
     */
    static class MultiConstructorClass {

        public MultiConstructorClass() {
        }

        public MultiConstructorClass(String s) {
        }

        public MultiConstructorClass(String s, int i) {
        }
    }

    /**
     * Constructor expects a primitive int.
     */
    static class PrimitiveConstructorClass {

        public PrimitiveConstructorClass(int i) {
        }
    }

    /**
     * Sample interface – interfaces have no constructors.
     */
    interface SampleInterface {
    }

    /**
     * Abstract class – still has a constructor.
     */
    abstract static class AbstractBase {

        public AbstractBase() {
        }
    }

    /**
     * Cache key – combines the target class and its parameter type array.
     */
    private static final class ConstructorCacheKey {

        private final Class<?> clazz;

        private final Class<?>[] paramTypes;

        private final int hash;

        ConstructorCacheKey(Class<?> clazz, Class<?>[] paramTypes) {
            this.clazz = clazz;
            // Defensive copy – the array is never mutated after creation.
            this.paramTypes = paramTypes.clone();
            this.hash = computeHash();
        }

//         private int computeHash() {
//             int h = Objects.hashCode(clazz);
//             h = 31 * h + Arrays.hashCode(paramTypes);
//             return h;
//         }

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (!(o instanceof ConstructorCacheKey))
//                 return false;
//             ConstructorCacheKey that = (ConstructorCacheKey) o;
//             return clazz.equals(that.clazz) && Arrays.equals(paramTypes, that.paramTypes);
//         }

        @Override
        public int hashCode() {
            return hash;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Replace the internal cache with a fresh, thread‑safe map.
        ReflectionUtils.setConstructorCache(new ConcurrentHashMap<>());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure any custom SecurityManager is removed after tests that install one.
        System.setSecurityManager(null);
    }

    /**
     * Provides the data for the “Null class argument validation” group.
     */
//     private static Stream<Arguments> nullClassProvider() {
//         return Stream.of(Arguments.of(null, new Class<?>[0], IllegalArgumentException.class, "class cannot be null"));
//     }

    /**
     * Primitive vs wrapper handling.
     */
//     private static Stream<Arguments> primitiveWrapperProvider() {
//         return // Wrapper supplied but primitive expected → miss
//         Stream.// Wrapper supplied but primitive expected → miss
//         of(// Correct primitive supplied → hit
//         Arguments.of(PrimitiveConstructorClass.class, new Class<?>[] { Integer.class }, false), Arguments.of(PrimitiveConstructorClass.class, new Class<?>[] { int.class }, true));
//     }

    /**
     * Replace the internal constructor cache (used by the tests to obtain a fresh cache).
     */
//     public static void setConstructorCache(java.util.Map<Object, Constructor<?>> cache) {
//         // The test supplies a ConcurrentHashMap – we simply cast it.
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<ConstructorCacheKey, Constructor<?>> m = (ConcurrentMap<ConstructorCacheKey, Constructor<?>>) cache;
//         CONSTRUCTOR_CACHE = m;
//     }

    /**
     * Retrieves a constructor for the given class and parameter types.
     *
     * @param clazz          class whose constructor is required
     * @param parameterTypes parameter types (may be omitted)
     * @return the matching constructor, or {@code null} if none matches or the request is invalid
     * @throws IllegalArgumentException if {@code clazz} is {@code null}
     */
    public static Constructor<?> getConstructor(Class<?> clazz, Class<?>... parameterTypes) {
        // Guard against a null class – the original library throws IllegalArgumentException.
        if (clazz == null)
            throw new IllegalArgumentException("class cannot be null");
        // If the var‑args array itself is null we treat it as an invalid request.
        if (parameterTypes == null)
            return null;
        // If any element inside the array is null we also treat it as an invalid request.
        for (Class<?> p : parameterTypes) {
            if (p == null)
                return null;
        }
        ConstructorCacheKey key = new ConstructorCacheKey(clazz, parameterTypes);
        // Fast path – cached value (if any)
        Constructor<?> cached = CONSTRUCTOR_CACHE.get(key);
        if (cached != null)
            return cached;
        // Not cached – try to locate the constructor.
        Constructor<?> ctor;
        try {
            ctor = clazz.getDeclaredConstructor(parameterTypes);
        } catch (NoSuchMethodException e) {
            // Miss – we deliberately do NOT cache a null value (ConcurrentHashMap forbids nulls).
            return null;
        }
        // Attempt to make it accessible (private/protected/package constructors).
        // If a SecurityManager blocks this operation we must return null as required by the tests.
        if (!ctor.canAccess(null) && !ctor.isAccessible()) {
            try {
                ctor.setAccessible(true);
            } catch (SecurityException se) {
                // Do not cache the constructor; return null to signal the failure.
                return null;
            }
        }
        // Cache the successful lookup and return.
        CONSTRUCTOR_CACHE.put(key, ctor);
        return ctor;
    }

//     @Test
//     void shouldReturnPublicNoArgConstructor() {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(PublicCtor.class);
//         assertNotNull(ctor, "Constructor should be found");
//         assertEquals(0, ctor.getParameterCount(), "Expected a no‑arg constructor");
//     }

//     @Test
//     void shouldReturnPublicStringConstructor() {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(PublicCtor.class, String.class);
//         assertNotNull(ctor, "String‑arg constructor should be found");
//         assertEquals(1, ctor.getParameterCount());
//         assertEquals(String.class, ctor.getParameterTypes()[0]);
//     }

//     @Test
//     void shouldReturnPrivateConstructorWhenRequested() throws Exception {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateCtor.class, int.class);
//         assertNotNull(ctor, "Private int‑arg constructor should be found");
//         // The constructor should be accessible after the utility call
//         assertTrue(ctor.canAccess(null) || ctor.isAccessible(), "Utility should have made the constructor accessible");
//         // Verify that we can actually instantiate the class via the returned constructor
//         Object instance = ctor.newInstance(42);
//         assertNotNull(instance);
//         assertTrue(instance instanceof PrivateCtor);
//     }

//     @Test
//     void shouldReturnNullWhenConstructorDoesNotExist() {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(NoComparatorCtor.class, Comparator.class);
//         assertNull(ctor, "No constructor with Comparator argument should exist");
//     }

//     @Test
//     void shouldCacheConstructorInstances() {
//         Constructor<?> firstCall = ReflectionUtils.getConstructor(PublicCtor.class, String.class);
//         Constructor<?> secondCall = ReflectionUtils.getConstructor(PublicCtor.class, String.class);
//         assertSame(firstCall, secondCall, "Subsequent calls must return the same cached Constructor instance");
//     }

//     @Test
//     void differentParameterTypesYieldDifferentCacheEntries() {
//         Constructor<?> ctorNoArgs = ReflectionUtils.getConstructor(PublicCtor.class);
//         Constructor<?> ctorString = ReflectionUtils.getConstructor(PublicCtor.class, String.class);
//         assertNotSame(ctorNoArgs, ctorString, "Constructors with different signatures must be distinct objects");
//     }

//     @Test
//     void shouldThrowWhenClassArgumentIsNull() {
//         assertThrows(RuntimeException.class, () -> ReflectionUtils.getConstructor(null, int.class), "Passing a null class should result in an exception from Convention.throwIfNull");
//     }

//     @ParameterizedTest(name = "[{index}] null class => throws {2}")
//     @MethodSource("nullClassProvider")
//     void nullClassArgumentValidation(Class<?> clazz, Class<?>[] paramTypes, Class<? extends Throwable> expectedException, String expectedMessage) {
//         // The method internally uses Convention.throwIfNull which throws IllegalArgumentException.
//         Throwable ex = assertThrows(expectedException, () -> ReflectionUtils.getConstructor(clazz, paramTypes));
//         assertTrue(ex.getMessage().contains(expectedMessage));
//     }

//     @ParameterizedTest(name = "[{index}] {0}.getConstructor({1}) => expected present: {2}")
//     @MethodSource("constructorRetrievalProvider")
//     void retrieveVariousConstructors(Class<?> clazz, Class<?>[] paramTypes, boolean shouldBePresent, String ignored) {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(clazz, paramTypes);
//         if (shouldBePresent) {
//             assertNotNull(ctor, "Constructor should be found for " + clazz.getSimpleName());
//             // Verify that the constructor is accessible (or can be made accessible)
//             assertTrue(ctor.canAccess(null) || ctor.isAccessible(), "Constructor should be accessible after call");
//         } else {
//             assertNull(ctor, "Interface should yield null constructor");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {0} with {1} => present: {2}")
//     @MethodSource("primitiveWrapperProvider")
//     void primitiveVsWrapper(Class<?> clazz, Class<?>[] paramTypes, boolean expectedPresent) {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(clazz, paramTypes);
//         if (expectedPresent) {
//             assertNotNull(ctor, "Expected constructor to be found");
//         } else {
//             assertNull(ctor, "Expected constructor lookup to miss");
//         }
//     }

    /**
     * Null parameterTypes array handling – the var‑args array itself is null.
     */
//     @Test
//     void nullParameterTypesArrayReturnsNull() {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(NoArgClass.class, (Class<?>[]) null);
//         assertNull(ctor, "When parameterTypes var‑args is null the method should return null");
//     }

    /**
     * Null element inside the parameterTypes array.
     */
//     @Test
//     void nullElementInsideParameterTypesArrayReturnsNull() {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(MultiConstructorClass.class, new Class<?>[] { String.class, null });
//         assertNull(ctor, "A null element inside the parameterTypes array should cause a null result");
//     }

    /**
     * Primitive class argument (int.class) – no constructors.
     */
//     @Test
//     void primitiveClassArgumentReturnsNull() {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(int.class);
//         assertNull(ctor, "Primitive types have no constructors");
//     }

    /**
     * Array class argument – no constructors.
     */
//     @Test
//     void arrayClassArgumentReturnsNull() {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(String[].class);
//         assertNull(ctor, "Array classes have no constructors");
//     }

    /**
     * Caching behaviour – same Constructor instance on repeated calls.
     */
//     @Test
//     void cachingSameInstanceReturned() {
//         Constructor<?> first = ReflectionUtils.getConstructor(MultiConstructorClass.class, String.class);
//         Constructor<?> second = ReflectionUtils.getConstructor(MultiConstructorClass.class, String.class);
//         assertSame(first, second, "Subsequent identical lookups must return the same cached instance");
//     }

    /**
     * Caching of a miss – null should be cached and returned on subsequent calls.
     */
//     @Test
//     void cachingMissReturnsNullOnSubsequentCalls() {
//         Constructor<?> first = ReflectionUtils.getConstructor(MultiConstructorClass.class, Double.class);
//         assertNull(first, "First miss should be null");
//         Constructor<?> second = ReflectionUtils.getConstructor(MultiConstructorClass.class, Double.class);
//         assertNull(second, "Second miss should also be null (cached)");
//     }

    /**
     * SecurityException while trying to make a private constructor accessible.
     */
//     @Test
//     void securityExceptionDuringAccessibilityResultsInNull() {
//         // Install a SecurityManager that denies reflective access
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything except ReflectPermission "suppressAccessChecks"
//                 if ("suppressAccessChecks".equals(perm.getName())) {
//                     throw new SecurityException("Reflective access denied");
//                 }
//             }
// 
//             @Override
//             public void checkPermission(Permission perm, Object context) {
//                 checkPermission(perm);
//             }
//         });
//         try {
//             Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateConstructorClass.class);
//             // The constructor lookup succeeds, but making it accessible throws SecurityException,
//             // which is caught and results in a cached null.
//             assertNull(ctor, "When SecurityException occurs, the method should return null");
//         } finally {
//             // Restore the original SecurityManager to avoid side‑effects on other tests
//             System.setSecurityManager(original);
//         }
//     }
}