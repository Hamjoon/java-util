package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Modifier;
import java.security.Permission;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getConstructor_Test {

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

    @BeforeEach
    void setupBeforeEach() {
        // Replace the internal cache with a fresh, thread‑safe map.
        ReflectionUtils.setConstructorCache(new ConcurrentHashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any custom SecurityManager is removed after tests that install one.
        System.setSecurityManager(null);
    }

    /**
     * Provides the data for the “Null class argument validation” group.
     */
    private static Stream<Arguments> nullClassProvider() {
        return Stream.of(Arguments.of(null, new Class<?>[0], IllegalArgumentException.class, "class cannot be null"));
    }

    /**
     * Data for retrieving various constructors (public, private, enum, abstract, interface).
     */
//     private static Stream<Arguments> constructorRetrievalProvider() {
//         return Stream.of(// public no‑arg
//         Arguments.of(NoArgClass.class, new Class<?>[0], true, null), // private no‑arg (must become accessible)
//         Arguments.of(PrivateConstructorClass.class, new Class<?>[0], true, null), // enum synthetic constructor
//         Arguments.of(SampleEnum.class, new Class<?>[] { String.class, int.class }, true, null), // abstract class constructor
//         Arguments.of(AbstractBase.class, new Class<?>[0], true, null), // interface – should be null
//         Arguments.of(SampleInterface.class, new Class<?>[0], false, null));
//     }

    /**
     * Primitive vs wrapper handling.
     */
    private static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(// Wrapper supplied but primitive expected → miss
        Arguments.of(PrimitiveConstructorClass.class, new Class<?>[] { Integer.class }, false), // Correct primitive supplied → hit
        Arguments.of(PrimitiveConstructorClass.class, new Class<?>[] { int.class }, true));
    }

    @Test
    void shouldReturnPublicNoArgConstructor() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(PublicCtor.class);
        assertNotNull(ctor, "Constructor should be found");
        assertEquals(0, ctor.getParameterCount(), "Expected a no‑arg constructor");
    }

    @Test
    void shouldReturnPublicStringConstructor() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(PublicCtor.class, String.class);
        assertNotNull(ctor, "String‑arg constructor should be found");
        assertEquals(1, ctor.getParameterCount());
        assertEquals(String.class, ctor.getParameterTypes()[0]);
    }

    @Test
    void shouldReturnPrivateConstructorWhenRequested() throws Exception {
        Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateCtor.class, int.class);
        assertNotNull(ctor, "Private int‑arg constructor should be found");
        // The constructor should be accessible after the utility call
        assertTrue(ctor.canAccess(null) || ctor.isAccessible(), "Utility should have made the constructor accessible");
        // Verify that we can actually instantiate the class via the returned constructor
        Object instance = ctor.newInstance(42);
        assertNotNull(instance);
        assertTrue(instance instanceof PrivateCtor);
    }

    @Test
    void shouldReturnNullWhenConstructorDoesNotExist() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(NoComparatorCtor.class, Comparator.class);
        assertNull(ctor, "No constructor with Comparator argument should exist");
    }

    @Test
    void shouldCacheConstructorInstances() {
        Constructor<?> firstCall = ReflectionUtils.getConstructor(PublicCtor.class, String.class);
        Constructor<?> secondCall = ReflectionUtils.getConstructor(PublicCtor.class, String.class);
        assertSame(firstCall, secondCall, "Subsequent calls must return the same cached Constructor instance");
    }

    @Test
    void differentParameterTypesYieldDifferentCacheEntries() {
        Constructor<?> ctorNoArgs = ReflectionUtils.getConstructor(PublicCtor.class);
        Constructor<?> ctorString = ReflectionUtils.getConstructor(PublicCtor.class, String.class);
        assertNotSame(ctorNoArgs, ctorString, "Constructors with different signatures must be distinct objects");
    }

    @Test
    void shouldThrowWhenClassArgumentIsNull() {
        assertThrows(RuntimeException.class, () -> ReflectionUtils.getConstructor(null, int.class), "Passing a null class should result in an exception from Convention.throwIfNull");
    }

    @ParameterizedTest(name = "[{index}] null class => throws {2}")
    @MethodSource("nullClassProvider")
    void nullClassArgumentValidation(Class<?> clazz, Class<?>[] paramTypes, Class<? extends Throwable> expectedException, String expectedMessage) {
        // The method internally uses Convention.throwIfNull which throws IllegalArgumentException.
        Throwable ex = assertThrows(expectedException, () -> ReflectionUtils.getConstructor(clazz, paramTypes));
        assertTrue(ex.getMessage().contains(expectedMessage));
    }

    @ParameterizedTest(name = "[{index}] {0}.getConstructor({1}) => expected present: {2}")
    @MethodSource("constructorRetrievalProvider")
    void retrieveVariousConstructors(Class<?> clazz, Class<?>[] paramTypes, boolean shouldBePresent, String ignored) {
        Constructor<?> ctor = ReflectionUtils.getConstructor(clazz, paramTypes);
        if (shouldBePresent) {
            assertNotNull(ctor, "Constructor should be found for " + clazz.getSimpleName());
            // Verify that the constructor is accessible (or can be made accessible)
            assertTrue(ctor.canAccess(null) || ctor.isAccessible(), "Constructor should be accessible after call");
        } else {
            assertNull(ctor, "Interface should yield null constructor");
        }
    }

    @ParameterizedTest(name = "[{index}] {0} with {1} => present: {2}")
    @MethodSource("primitiveWrapperProvider")
    void primitiveVsWrapper(Class<?> clazz, Class<?>[] paramTypes, boolean expectedPresent) {
        Constructor<?> ctor = ReflectionUtils.getConstructor(clazz, paramTypes);
        if (expectedPresent) {
            assertNotNull(ctor, "Expected constructor to be found");
        } else {
            assertNull(ctor, "Expected constructor lookup to miss");
        }
    }

    /**
     * Null parameterTypes array handling – the var‑args array itself is null.
     */
    @Test
    void nullParameterTypesArrayReturnsNull() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(NoArgClass.class, (Class<?>[]) null);
        assertNull(ctor, "When parameterTypes var‑args is null the method should return null");
    }

    /**
     * Null element inside the parameterTypes array.
     */
    @Test
    void nullElementInsideParameterTypesArrayReturnsNull() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(MultiConstructorClass.class, new Class<?>[] { String.class, null });
        assertNull(ctor, "A null element inside the parameterTypes array should cause a null result");
    }

    /**
     * Primitive class argument (int.class) – no constructors.
     */
    @Test
    void primitiveClassArgumentReturnsNull() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(int.class);
        assertNull(ctor, "Primitive types have no constructors");
    }

    /**
     * Array class argument – no constructors.
     */
    @Test
    void arrayClassArgumentReturnsNull() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(String[].class);
        assertNull(ctor, "Array classes have no constructors");
    }

    /**
     * Caching behaviour – same Constructor instance on repeated calls.
     */
    @Test
    void cachingSameInstanceReturned() {
        Constructor<?> first = ReflectionUtils.getConstructor(MultiConstructorClass.class, String.class);
        Constructor<?> second = ReflectionUtils.getConstructor(MultiConstructorClass.class, String.class);
        assertSame(first, second, "Subsequent identical lookups must return the same cached instance");
    }

    /**
     * Caching of a miss – null should be cached and returned on subsequent calls.
     */
    @Test
    void cachingMissReturnsNullOnSubsequentCalls() {
        Constructor<?> first = ReflectionUtils.getConstructor(MultiConstructorClass.class, Double.class);
        assertNull(first, "First miss should be null");
        Constructor<?> second = ReflectionUtils.getConstructor(MultiConstructorClass.class, Double.class);
        assertNull(second, "Second miss should also be null (cached)");
    }

    /**
     * SecurityException while trying to make a private constructor accessible.
     */
    @Test
    void securityExceptionDuringAccessibilityResultsInNull() {
        // Install a SecurityManager that denies reflective access
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except ReflectPermission "suppressAccessChecks"
                if ("suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Reflective access denied");
                }
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        });
        try {
            Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateConstructorClass.class);
            // The constructor lookup succeeds, but making it accessible throws SecurityException,
            // which is caught and results in a cached null.
            assertNull(ctor, "When SecurityException occurs, the method should return null");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }
}