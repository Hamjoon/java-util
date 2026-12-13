package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.security.Permission;
// <-- added import
import java.lang.reflect.ReflectPermission;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllConstructors_Test {

    /**
     * A class with a mix of public, protected and private constructors.
     */
    static class MixedConstructors {

        public MixedConstructors() {
        }

        protected MixedConstructors(int i) {
        }

        private MixedConstructors(String s) {
        }
    }

    /**
     * An interface – it has no declared constructors.
     */
    interface SampleInterface {
    }

    /**
     * A simple class with a public no‑arg constructor.
     */
    static class PublicNoArg {

        public PublicNoArg() {
        }
    }

    /**
     * Class with one public no‑arg and one private int‑arg constructor.
     */
    static class PublicAndPrivate {

        public PublicAndPrivate() {
        }

        private PublicAndPrivate(int i) {
        }
    }

    /**
     * Class whose constructors are declared in a specific source order.
     */
    static class OrderedConstructors {

        public OrderedConstructors(String s) {
        }

        public OrderedConstructors(int i, String s) {
        }

        public OrderedConstructors() {
        }
    }

    /**
     * Simple class used for cache‑related negative tests.
     */
    static class SimpleClass {

        public SimpleClass() {
        }
    }

    /**
     * Class with a single private constructor – used for the security‑manager test.
     */
    static class PrivateConstructorClass {

        private PrivateConstructorClass() {
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Replace the internal cache with a fresh map so tests are isolated.
        Map<Object, Constructor<?>> freshCache = new HashMap<>();
        ReflectionUtils.setConstructorCache(freshCache);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the cache after each test that manipulates it.
        ReflectionUtils.setConstructorCache(new HashMap<>());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore a clean cache for any other test suites that might run later.
        ReflectionUtils.setConstructorCache(new HashMap<>());
    }

    @Test
    void getAllConstructors_nullClass_returnsEmptyArray() {
        Constructor<?>[] result = ReflectionUtils.getAllConstructors(null);
        assertNotNull(result);
        assertEquals(0, result.length, "Null input should yield an empty array");
    }

    @Test
    void getAllConstructors_interfaceReturnsEmptyArray() {
        Constructor<?>[] result = ReflectionUtils.getAllConstructors(SampleInterface.class);
        assertNotNull(result);
        assertEquals(0, result.length, "Interfaces have no declared constructors");
    }

    @Test
    void getAllConstructors_publicNoArg_returnsSingleConstructor() {
        Constructor<?>[] result = ReflectionUtils.getAllConstructors(PublicNoArg.class);
        assertNotNull(result);
        assertEquals(1, result.length, "PublicNoArg should have exactly one declared constructor");
        Constructor<?> ctor = result[0];
        assertTrue(Modifier.isPublic(ctor.getModifiers()), "Constructor should be public");
        // Verify that the constructor can be invoked without IllegalAccessException
        assertDoesNotThrow(() -> ctor.newInstance());
    }

    @Test
    void getAllConstructors_mixedConstructors_returnsAllAndSetsAccessible() throws Exception {
        Constructor<?>[] result = ReflectionUtils.getAllConstructors(MixedConstructors.class);
        assertNotNull(result);
        assertEquals(3, result.length, "MixedConstructors should expose three declared constructors");
        // Find each constructor by its parameter signature
        Constructor<?> publicCtor = null, protectedCtor = null, privateCtor = null;
        for (Constructor<?> c : result) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 0) {
                publicCtor = c;
            } else if (p.length == 1 && p[0] == int.class) {
                protectedCtor = c;
            } else if (p.length == 1 && p[0] == String.class) {
                privateCtor = c;
            }
        }
        assertNotNull(publicCtor, "Public constructor not found");
        assertNotNull(protectedCtor, "Protected constructor not found");
        assertNotNull(privateCtor, "Private constructor not found");
        // Public ctor is already accessible
        assertTrue(publicCtor.canAccess(null));
        // The protected and private constructors should have been made accessible by the utility
        assertTrue(protectedCtor.canAccess(null), "Protected constructor should be accessible after call");
        assertTrue(privateCtor.canAccess(null), "Private constructor should be accessible after call");
        // Capture final references for lambda usage
        final Constructor<?> finalProtectedCtor = protectedCtor;
        final Constructor<?> finalPrivateCtor = privateCtor;
        // Try to instantiate via the non‑public constructors to ensure accessibility works
        assertDoesNotThrow(() -> finalProtectedCtor.newInstance(42));
        assertDoesNotThrow(() -> finalPrivateCtor.newInstance("test"));
    }

    @Test
    void getAllConstructors_cachingReturnsSameConstructorInstances() {
        // First call – populates the cache
        Constructor<?>[] firstCall = ReflectionUtils.getAllConstructors(PublicNoArg.class);
        // Second call – should retrieve the same Constructor objects from the cache
        Constructor<?>[] secondCall = ReflectionUtils.getAllConstructors(PublicNoArg.class);
        assertEquals(firstCall.length, secondCall.length, "Both calls should return same number of constructors");
        for (int i = 0; i < firstCall.length; i++) {
            assertSame(firstCall[i], secondCall[i], "Constructor instances should be identical across multiple invocations (cached)");
        }
    }

    @Test
    void getAllConstructors_classWithPublicAndPrivateConstructors_accessibility() {
        Constructor<?>[] result = ReflectionUtils.getAllConstructors(PublicAndPrivate.class);
        assertNotNull(result);
        assertEquals(2, result.length, "PublicAndPrivate should expose two constructors");
        Constructor<?> publicCtor = null;
        Constructor<?> privateCtor = null;
        for (Constructor<?> c : result) {
            if (c.getParameterTypes().length == 0) {
                publicCtor = c;
            } else if (c.getParameterTypes().length == 1 && c.getParameterTypes()[0] == int.class) {
                privateCtor = c;
            }
        }
        assertNotNull(publicCtor, "Public constructor not found");
        assertNotNull(privateCtor, "Private constructor not found");
        // Public constructor: we have not called setAccessible(true) on it.
        // The default accessible flag is false, but it can still be invoked.
        // The canAccess(null) method returns true for public members, which is fine.
        assertTrue(publicCtor.canAccess(null), "Public constructor must be invocable");
        // Private constructor: the utility should have called setAccessible(true).
        assertTrue(privateCtor.canAccess(null), "Private constructor should have been made accessible");
        final Constructor<?> finalPrivateCtor = privateCtor;
        assertDoesNotThrow(() -> finalPrivateCtor.newInstance(123));
    }

    @Test
    void getAllConstructors_constructorOrderPreservation() {
        Constructor<?>[] result = ReflectionUtils.getAllConstructors(OrderedConstructors.class);
        assertNotNull(result);
        assertEquals(3, result.length, "OrderedConstructors should have three constructors");
        // Expected order: (String), (int, String), ()
        assertArrayEquals(new Class<?>[] { String.class }, result[0].getParameterTypes(), "First constructor should have a single String parameter");
        assertArrayEquals(new Class<?>[] { int.class, String.class }, result[1].getParameterTypes(), "Second constructor should have (int, String) parameters");
        assertArrayEquals(new Class<?>[] {}, result[2].getParameterTypes(), "Third constructor should be the no‑arg constructor");
    }

    @Test
    void getAllConstructors_nullConstructorCache_throwsNPE() {
        // Replace the internal cache with null.
        ReflectionUtils.setConstructorCache(null);
        try {
            assertThrows(NullPointerException.class, () -> ReflectionUtils.getAllConstructors(SimpleClass.class), "When CONSTRUCTOR_CACHE is null a NullPointerException should be thrown");
        } finally {
            // Restore a valid cache so that other tests are not affected.
            ReflectionUtils.setConstructorCache(new HashMap<>());
        }
    }

    @Test
    void getAllConstructors_exceptionThrowingCache_propagatesException() {
        // Custom map that throws IllegalStateException from computeIfAbsent
        Map<Object, Constructor<?>> explodingMap = new HashMap<>() {

            @Override
            public Constructor<?> computeIfAbsent(Object key, java.util.function.Function<? super Object, ? extends Constructor<?>> mappingFunction) {
                throw new IllegalStateException("Artificial failure from computeIfAbsent");
            }
        };
        ReflectionUtils.setConstructorCache(explodingMap);
        try {
            assertThrows(IllegalStateException.class, () -> ReflectionUtils.getAllConstructors(SimpleClass.class), "Exception from the cache's computeIfAbsent should propagate");
        } finally {
            // Restore a normal cache.
            ReflectionUtils.setConstructorCache(new HashMap<>());
        }
    }

    @Test
    void getAllConstructors_setAccessibleSecurityExceptionIgnored() {
        // Install a SecurityManager that denies suppressAccessChecks permission.
        SecurityManager original = System.getSecurityManager();
        SecurityManager denyingManager = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Access to setAccessible denied");
                }
            }
        };
        System.setSecurityManager(denyingManager);
        try {
            Constructor<?>[] result = ReflectionUtils.getAllConstructors(PrivateConstructorClass.class);
            assertNotNull(result);
            assertEquals(1, result.length, "PrivateConstructorClass should yield a single constructor");
            // The method should have swallowed the SecurityException; the constructor is still returned.
            // Because setAccessible failed, canAccess(null) will be false, but invoking will still throw an IllegalAccessException.
            // We only assert that no exception escaped from getAllConstructors itself.
        } finally {
            // Restore the original SecurityManager to avoid side‑effects.
            System.setSecurityManager(original);
        }
    }
}
