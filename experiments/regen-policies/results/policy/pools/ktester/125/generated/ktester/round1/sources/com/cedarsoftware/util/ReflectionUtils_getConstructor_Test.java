import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getConstructor_Test {

    /**
     * Simple class with a **private** constructor that takes an int.
     */
    static class PrivateCtor {

        private PrivateCtor(int ignored) {
        }
    }

    /**
     * Class that does **not** have a constructor matching the supplied signature.
     */
    static class NoMatchingCtor {

        public NoMatchingCtor(String s) {
        }
    }

    /**
     * Public no‑arg constructor.
     */
    static class PublicNoArg {

        public PublicNoArg() {
        }
    }

    /**
     * Public constructor with (String, int) arguments.
     */
    static class PublicWithArgs {

        public PublicWithArgs(String s, int i) {
        }
    }

    /**
     * Private no‑arg constructor.
     */
    static class PrivateNoArg {

        private PrivateNoArg() {
        }
    }

    /**
     * Protected constructor with a single int argument.
     */
    static class ProtectedWithArgs {

        protected ProtectedWithArgs(int i) {
        }
    }

    /**
     * Package‑private (default) no‑arg constructor.
     */
    static class PackagePrivateNoArg {

        PackagePrivateNoArg() {
        }
    }

    /**
     * Constructor with a var‑args parameter (String...).
     */
    static class VarArgsConstructor {

        public VarArgsConstructor(String... args) {
        }
    }

    /**
     * Constructor that takes primitive parameters.
     */
    static class PrimitiveParamConstructor {

        public PrimitiveParamConstructor(int i, double d) {
        }
    }

    /**
     * Abstract class with a protected no‑arg constructor.
     */
    static abstract class AbstractWithProtectedCtor {

        protected AbstractWithProtectedCtor() {
        }
    }

    /**
     * Outer class containing a non‑static inner class.
     */
    static class Outer {

        class Inner {

            Inner(Outer outer, String s) {
            }
        }
    }

    class Inner {

        Inner(Outer outer, String s) {
        }
    }

//     class Inner {

        Inner(Outer outer, String s) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean cache before each test so that caching does not leak between tests.
//         ReflectionUtils.setConstructorCache(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache again – defensive, mirrors the setup.
//         ReflectionUtils.setConstructorCache(new HashMap<>());
    }

    static Stream<Arguments> publicConstructorProvider() {
        return Stream.of(Arguments.of(PublicNoArg.class, new Class<?>[] {}, "public no‑arg"), Arguments.of(PublicWithArgs.class, new Class<?>[] { String.class, int.class }, "public (String, int)"));
    }

    static Stream<Arguments> nonPublicConstructorProvider() {
        return Stream.of(Arguments.of(PrivateNoArg.class, new Class<?>[] {}, "private no‑arg"), Arguments.of(ProtectedWithArgs.class, new Class<?>[] { int.class }, "protected with int"));
    }

    static Stream<Arguments> constructorNotFoundProvider() {
        return Stream.of(Arguments.of(PublicNoArg.class, new Class<?>[] { String.class }, "no matching String ctor"), Arguments.of(Integer.class, new Class<?>[] { String.class }, "Integer with String"));
    }

    static Stream<Arguments> cacheBehaviorProvider() {
        return Stream.of(Arguments.of(PublicNoArg.class, new Class<?>[] {}, "cache hit on repeated calls"), Arguments.of(PublicNoArg.class, new Class<?>[] { String.class }, "cache miss on repeated calls"));
    }

//     @Test
//     void getPublicConstructor_returnsConstructor() {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(PublicNoArg.class);
//         assertNotNull(ctor, "Constructor should be found");
//         assertTrue(ctor.getDeclaringClass() == PublicNoArg.class);
//         assertEquals(0, ctor.getParameterCount(), "Public no‑arg constructor should have zero parameters");
//         // The returned constructor should be the same as the one obtained via reflection.
//         try {
//             Constructor<?> expected = PublicNoArg.class.getDeclaredConstructor();
//             assertSame(expected, ctor, "Should return the exact cached constructor instance");
//         } catch (NoSuchMethodException e) {
//             fail("Unexpected NoSuchMethodException", e);
//         }
//     }

//     @Test
//     void getPrivateConstructor_returnsConstructorAndMakesAccessible() {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateCtor.class, int.class);
//         assertNotNull(ctor, "Private constructor should be located");
//         assertEquals(1, ctor.getParameterCount());
//         // The constructor is private; after the utility call it should be accessible.
//         assertTrue(ctor.isAccessible(), "Utility should have called setAccessible(true) on a non‑public ctor");
//         // Verify we can actually instantiate the class via the returned constructor.
//         try {
//             Object instance = ctor.newInstance(42);
//             assertNotNull(instance);
//             assertTrue(instance instanceof PrivateCtor);
//         } catch (Exception e) {
//             fail("Failed to instantiate via the private constructor", e);
//         }
//     }

//     @Test
//     void getConstructor_whenNoSuchConstructor_returnsNull() {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(NoMatchingCtor.class, int.class);
//         assertNull(ctor, "Should return null when the requested constructor does not exist");
//     }

//     @Test
//     void getConstructor_nullClass_throwsException() {
//         // Convention.throwIfNull throws IllegalArgumentException for a null class argument.
//         assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getConstructor(null, int.class));
//     }

//     @Test
//     void getConstructor_cachesResult() {
//         // First call – cache miss, constructor is computed.
//         Constructor<?> first = ReflectionUtils.getConstructor(PublicNoArg.class);
//         assertNotNull(first);
//         // Second call – should hit the cache and return the *same* instance.
//         Constructor<?> second = ReflectionUtils.getConstructor(PublicNoArg.class);
//         assertSame(first, second, "Subsequent calls must return the cached constructor instance");
//         // Clear the cache manually and verify a new instance is produced.
//         ReflectionUtils.setConstructorCache(new HashMap<>());
//         Constructor<?> afterClear = ReflectionUtils.getConstructor(PublicNoArg.class);
//         assertNotSame(first, afterClear, "After clearing the cache a new constructor instance should be created");
//     }

//     @Test
//     void getPublicConstructorWithArgs_returnsConstructor() throws NoSuchMethodException {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(PublicWithArgs.class, String.class, int.class);
//         assertNotNull(ctor);
//         assertEquals(2, ctor.getParameterCount());
//         Constructor<?> expected = PublicWithArgs.class.getDeclaredConstructor(String.class, int.class);
//         assertSame(expected, ctor);
//         assertTrue(ctor.isAccessible());
//     }

//     @Test
//     void getPrivateNoArgConstructor_makesAccessible() throws Exception {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateNoArg.class);
//         assertNotNull(ctor);
//         assertEquals(0, ctor.getParameterCount());
//         assertTrue(ctor.isAccessible(), "Private no‑arg ctor should be made accessible");
//         Object instance = ctor.newInstance();
//         assertNotNull(instance);
//         assertTrue(instance instanceof PrivateNoArg);
//     }

//     @Test
//     void getProtectedConstructor_makesAccessible() throws Exception {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(ProtectedWithArgs.class, int.class);
//         assertNotNull(ctor);
//         assertEquals(1, ctor.getParameterCount());
//         assertTrue(ctor.isAccessible(), "Protected ctor should be made accessible");
//         Object instance = ctor.newInstance(7);
//         assertNotNull(instance);
//         assertTrue(instance instanceof ProtectedWithArgs);
//     }

//     @Test
//     void getPackagePrivateConstructor_makesAccessible() throws Exception {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(PackagePrivateNoArg.class);
//         assertNotNull(ctor);
//         assertEquals(0, ctor.getParameterCount());
//         assertTrue(ctor.isAccessible(), "Package‑private ctor should be made accessible");
//         Object instance = ctor.newInstance();
//         assertNotNull(instance);
//         assertTrue(instance instanceof PackagePrivateNoArg);
//     }

//     @Test
//     void getVarArgsConstructor_returnsConstructor() throws Exception {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(VarArgsConstructor.class, String[].class);
//         assertNotNull(ctor);
//         assertEquals(1, ctor.getParameterCount());
//         assertTrue(ctor.isAccessible());
//         // Instantiation with a var‑args array.
//         Object instance = ctor.newInstance(((Object) (new String[] { "a", "b" })));
//         assertNotNull(instance);
//         assertTrue(instance instanceof VarArgsConstructor);
//     }

//     @Test
//     void getPrimitiveParameterConstructor_returnsConstructor() throws Exception {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(PrimitiveParamConstructor.class, int.class, double.class);
//         assertNotNull(ctor);
//         assertEquals(2, ctor.getParameterCount());
//         assertTrue(ctor.isAccessible());
//         Object instance = ctor.newInstance(5, 3.14);
//         assertNotNull(instance);
//         assertTrue(instance instanceof PrimitiveParamConstructor);
//     }

//     @Test
//     void getAbstractClassConstructor_returnsConstructor() throws Exception {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(AbstractWithProtectedCtor.class);
//         assertNotNull(ctor);
//         assertEquals(0, ctor.getParameterCount());
//         assertTrue(ctor.isAccessible(), "Protected ctor of abstract class should be made accessible");
//     }

//     @Test
//     void getInnerClassConstructor_returnsConstructor() throws Exception {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(Outer.Inner.class, Outer.class, String.class);
//         assertNotNull(ctor);
//         assertEquals(2, ctor.getParameterCount());
//         assertTrue(ctor.isAccessible());
//         Outer outer = new Outer();
//         Object inner = ctor.newInstance(outer, "payload");
//         assertNotNull(inner);
//         assertTrue(inner instanceof Outer.Inner);
//     }

//     @Test
//     void getConstructor_primitiveClass_returnsNull() {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(int.class);
//         assertNull(ctor, "Primitive types have no constructors");
//     }

//     @Test
//     void getConstructor_nullParameterTypes_returnsNull() {
//         // Passing a null var‑args array leads to a NullPointerException inside the utility,
//         // which is caught and results in a null return value.
//         Constructor<?> ctor = ReflectionUtils.getConstructor(PublicNoArg.class, ((Class<?>[]) (null)));
//         assertNull(ctor);
//     }

//     @Test
//     void getConstructor_nullElementInParameterTypes_returnsNull() {
//         // One of the parameter type elements is null.
//         Constructor<?> ctor = ReflectionUtils.getConstructor(PublicWithArgs.class, String.class, null);
//         assertNull(ctor);
//     }

//     @Test
//     void getConstructor_cachesMisses() {
//         // First miss – returns null.
//         Constructor<?> miss1 = ReflectionUtils.getConstructor(PublicNoArg.class, String.class);
//         assertNull(miss1);
//         // Second call with same signature – should also return null (cached miss).
//         Constructor<?> miss2 = ReflectionUtils.getConstructor(PublicNoArg.class, String.class);
//         assertNull(miss2);
//         assertSame(miss1, miss2, "Both misses should be the same cached null reference");
//     }

//     @Test
//     void getConstructor_setAccessibleThrowsSecurityException_constructorRemainsInaccessible() {
//         // Install a SecurityManager that denies suppressAccessChecks.
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything except the reflective permission used by setAccessible.
//                 if ((perm instanceof ReflectPermission) && "suppressAccessChecks".equals(perm.getName())) {
//                     throw new SecurityException("Access denied by test SecurityManager");
//                 }
//             }
//         });
//         try {
//             Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateNoArg.class);
//             assertNotNull(ctor, "Constructor should still be returned even if setAccessible fails");
//             assertFalse(ctor.isAccessible(), "When setAccessible throws SecurityException, the accessible flag must stay false");
//         } finally {
//             // Restore original SecurityManager to avoid side effects on other tests.
//             System.setSecurityManager(original);
//         }
//     }

//     @ParameterizedTest(name = "public constructor: {2}")
//     @MethodSource("publicConstructorProvider")
//     void getConstructor_publicConstructors(Class<?> clazz, Class<?>[] paramTypes, String description) throws Exception {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(clazz, paramTypes);
//         assertNotNull(ctor, "Constructor should be found for " + description);
//         assertTrue(ctor.isAccessible(), "Public constructors must be accessible");
//         // Verify parameter count matches the supplied types.
//         assertEquals(paramTypes.length, ctor.getParameterCount(), "Parameter count must match for " + description);
//     }

//     @ParameterizedTest(name = "non‑public constructor: {2}")
//     @MethodSource("nonPublicConstructorProvider")
//     void getConstructor_nonPublicConstructors(Class<?> clazz, Class<?>[] paramTypes, String description) throws Exception {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(clazz, paramTypes);
//         assertNotNull(ctor, "Constructor should be found for " + description);
//         assertTrue(ctor.isAccessible(), "Utility must make non‑public ctor accessible for " + description);
//     }

//     @ParameterizedTest(name = "constructor not found: {2}")
//     @MethodSource("constructorNotFoundProvider")
//     void getConstructor_notFoundReturnsNull(Class<?> clazz, Class<?>[] paramTypes, String description) {
//         Constructor<?> ctor = ReflectionUtils.getConstructor(clazz, paramTypes);
//         assertNull(ctor, "Expected null when constructor does not exist: " + description);
//     }

//     @ParameterizedTest(name = "cache behavior: {2}")
//     @MethodSource("cacheBehaviorProvider")
//     void getConstructor_cacheBehavior(Class<?> clazz, Class<?>[] paramTypes, String description) {
//         Constructor<?> first = ReflectionUtils.getConstructor(clazz, paramTypes);
//         Constructor<?> second = ReflectionUtils.getConstructor(clazz, paramTypes);
//         if (first == null) {
//             assertNull(second, "Both calls should return null for a cached miss");
//         } else {
//             assertSame(first, second, "Both calls should return the same cached constructor");
//         }
//     }
}