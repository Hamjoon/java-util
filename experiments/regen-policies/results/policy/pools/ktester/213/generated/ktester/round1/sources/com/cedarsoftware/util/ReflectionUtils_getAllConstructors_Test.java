import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.security.Permission;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_getAllConstructors_Test {

    /* -----------------------------------------------------------
       Sample classes used by the tests
       -----------------------------------------------------------
    */
    static class SampleClass {

        public SampleClass() {
        }

        private SampleClass(int i) {
        }

        protected SampleClass(String s) {
        }

        SampleClass(double d) {
        }
    }

    /**
     * Class with exactly three constructors of different visibility.
     */
    static class SampleClassMultiple {

        public SampleClassMultiple() {
        }

        protected SampleClassMultiple(String s) {
        }

        private SampleClassMultiple(int i, String s) {
        }
    }

    /**
     * Super class with a public constructor; subclass declares none.
     */
    static class SuperClass {

        public SuperClass(int x) {
        }
    }

    static class SubClass extends SuperClass {

        // No explicit constructors – inherits SuperClass's constructor only.
        // optional explicit to make class concrete
        public SubClass() {
            super(0);
        }
    }

    /**
     * Class that only defines private constructors.
     */
    static class PrivateCtorClass {

        private PrivateCtorClass() {
        }

        private PrivateCtorClass(String s) {
        }
    }

    /**
     * Class with a var‑args constructor.
     */
    static class VarargsCtorClass {

        public VarargsCtorClass(String... args) {
        }
    }

    /**
     * Simple outer/inner pair to test synthetic inner‑class constructor.
     */
    static class OuterClass {

        class InnerClass {
        }
    }

    class InnerClass {
    }

//     class InnerClass {
    }

    /**
     * Simple class loader that reads the byte‑code of a class from the current classpath
     * and defines it in a new loader, thereby producing a distinct {@link Class} object.
     */
    static class ByteArrayClassLoader extends ClassLoader {

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            // Delegate to parent for all JDK classes.
            if ((name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("jdk."))) {
                return super.loadClass(name);
            }
            try {
                String resource = name.replace('.', '/') + ".class";
                try (var is = getSystemClassLoader().getResourceAsStream(resource)) {
                    if (is == null) {
                        throw new ClassNotFoundException(name);
                    }
                    byte[] bytes = is.readAllBytes();
                    return defineClass(name, bytes, 0, bytes.length);
                }
            } catch (Exception e) {
                throw new ClassNotFoundException(name, e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the internal cache before each test so that tests are independent.
        // The cache expects a Map<? super SortedConstructorsCacheKey, Constructor<?>[]>.
        // Providing a plain HashMap satisfies the contract.
//         ReflectionUtils.setSortedConstructorsCache(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared as a safety net.
//         ReflectionUtils.setSortedConstructorsCache(new HashMap<>());
        // Reset any custom SecurityManager that a test may have installed.
        System.setSecurityManager(null);
    }

//     @Test
//     void testNullClassReturnsEmptyArray() {
//         Constructor<?>[] result = ReflectionUtils.getAllConstructors(null);
//         assertNotNull(result, "Result should never be null");
//         assertEquals(0, result.length, "Null input must yield an empty array");
//     }

//     @Test
//     void testInterfaceReturnsEmptyArray() {
//         Constructor<?>[] result = ReflectionUtils.getAllConstructors(Runnable.class);
//         assertNotNull(result);
//         assertEquals(0, result.length, "Interfaces have no constructors");
//     }

//     @Test
//     void testClassWithMultipleConstructorsReturnsAllAndIsCached() {
//         // First invocation – cache is empty.
//         Constructor<?>[] firstCall = ReflectionUtils.getAllConstructors(SampleClass.class);
//         assertNotNull(firstCall);
//         assertEquals(4, firstCall.length, "All declared constructors should be returned");
//         // Verify that each constructor belongs to SampleClass.
//         for (Constructor<?> ctor : firstCall) {
//             assertEquals(SampleClass.class, ctor.getDeclaringClass(), "Constructor should belong to SampleClass");
//         }
//         // Second invocation – should hit the cache and return the *same* array instance.
//         Constructor<?>[] secondCall = ReflectionUtils.getAllConstructors(SampleClass.class);
//         assertSame(firstCall, secondCall, "Subsequent calls must return the cached array instance");
//         // Invalidate the cache manually and ensure a new array instance is created.
//         Map<Object, Constructor<?>[]> newCache = new HashMap<>();
//         ReflectionUtils.setSortedConstructorsCache(newCache);
//         Constructor<?>[] afterReset = ReflectionUtils.getAllConstructors(SampleClass.class);
//         assertNotSame(firstCall, afterReset, "After resetting the cache a new array instance should be produced");
//         assertEquals(4, afterReset.length, "The new result must still contain all constructors");
//     }

//     @Test
//     void testClassWithNoExplicitConstructors_Object() {
//         Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(Object.class);
//         assertNotNull(ctors);
//         assertEquals(1, ctors.length, "Object should expose its single public no‑arg constructor");
//         assertTrue(Modifier.isPublic(ctors[0].getModifiers()), "Constructor must be public");
//         assertEquals(0, ctors[0].getParameterCount(), "Constructor must have no parameters");
//     }

//     @Test
//     void testClassWithMultipleConstructors_LengthAndCache() {
//         // First call – compute and cache.
//         Constructor<?>[] first = ReflectionUtils.getAllConstructors(SampleClassMultiple.class);
//         assertNotNull(first);
//         assertEquals(3, first.length, "Exactly three constructors should be returned");
//         // Verify visibility ordering (public, protected, private) – not required but useful sanity check.
//         assertTrue(Modifier.isPublic(first[0].getModifiers()));
//         assertTrue(Modifier.isProtected(first[1].getModifiers()));
//         assertTrue(Modifier.isPrivate(first[2].getModifiers()));
//         // Second call – should retrieve the same cached array.
//         Constructor<?>[] second = ReflectionUtils.getAllConstructors(SampleClassMultiple.class);
//         assertSame(first, second, "Cache hit must return the same array instance");
//     }

//     @Test
//     void testInheritedConstructorsOnly_SubClass() {
//         Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(SubClass.class);
//         assertNotNull(ctors);
//         // SubClass declares its own public constructor (the explicit one above).
//         // No synthetic default constructor is generated because we already have a declared one.
//         assertEquals(1, ctors.length, "SubClass should expose its own declared constructor only");
//         assertEquals(SubClass.class, ctors[0].getDeclaringClass());
//     }

//     @Test
//     void testCacheIsolationAcrossClassLoaders() throws Exception {
//         // Load SampleClassMultiple with two distinct class loaders.
//         ByteArrayClassLoader loaderA = new ByteArrayClassLoader();
//         ByteArrayClassLoader loaderB = new ByteArrayClassLoader();
//         Class<?> classA = loaderA.loadClass(SampleClassMultiple.class.getName());
//         Class<?> classB = loaderB.loadClass(SampleClassMultiple.class.getName());
//         assertNotSame(classA, classB, "Classes loaded by different loaders must be distinct");
//         Constructor<?>[] ctorsA = ReflectionUtils.getAllConstructors(classA);
//         Constructor<?>[] ctorsB = ReflectionUtils.getAllConstructors(classB);
//         assertNotSame(ctorsA, ctorsB, "Cache entries must be isolated per class‑loader");
//         assertEquals(3, ctorsA.length);
//         assertEquals(3, ctorsB.length);
//     }

//     @Test
//     void testClassWithOnlyPrivateConstructors() {
//         Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(PrivateCtorClass.class);
//         assertNotNull(ctors);
//         assertEquals(2, ctors.length, "Both private constructors must be returned");
//         for (Constructor<?> ctor : ctors) {
//             assertTrue(Modifier.isPrivate(ctor.getModifiers()), "Constructor should be private");
//         }
//         // Cache hit verification
//         Constructor<?>[] second = ReflectionUtils.getAllConstructors(PrivateCtorClass.class);
//         assertSame(ctors, second, "Second call should hit the cache");
//     }

//     @Test
//     void testPrimitiveTypeReturnsEmptyArray() {
//         Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(int.class);
//         assertNotNull(ctors);
//         assertEquals(0, ctors.length, "Primitive types have no constructors");
//     }

//     @Test
//     void testArrayClassReturnsEmptyArray() {
//         Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(String[].class);
//         assertNotNull(ctors);
//         assertEquals(0, ctors.length, "Array classes have no declared constructors");
//     }

//     @Test
//     void testNonStaticInnerClassConstructor() {
//         Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(OuterClass.InnerClass.class);
//         assertNotNull(ctors);
//         assertEquals(1, ctors.length, "Inner class should have a single synthetic constructor");
//         Constructor<?> ctor = ctors[0];
//         assertEquals(1, ctor.getParameterCount(), "Synthetic inner‑class constructor takes the outer instance");
//         assertEquals(OuterClass.class, ctor.getParameterTypes()[0], "First parameter must be the enclosing OuterClass");
//     }

//     @Test
//     void testAnonymousClassConstructor() {
//         // Create an anonymous subclass of SampleClassMultiple.
//         SampleClassMultiple anon = new SampleClassMultiple() {
//         };
//         Class<?> anonClass = anon.getClass();
//         Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(anonClass);
//         assertNotNull(ctors);
//         // The anonymous class will have exactly one constructor mirroring the superclass's no‑arg ctor.
//         assertEquals(1, ctors.length, "Anonymous class should expose a single synthetic constructor");
//         assertEquals(0, ctors[0].getParameterCount(), "The generated constructor should have no parameters (matches super no‑arg ctor)");
//     }

//     @Test
//     void testEnumTypeConstructors() {
//         Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(SampleEnum.class);
//         assertNotNull(ctors);
//         // Every enum has two implicit private constructors (String name, int ordinal) plus any user‑declared ones.
//         assertEquals(2, ctors.length, "Enum should expose its two implicit constructors");
//         for (Constructor<?> ctor : ctors) {
//             assertTrue(Modifier.isPrivate(ctor.getModifiers()), "Enum constructors must be private");
//             assertEquals(2, ctor.getParameterCount(), "Enum implicit constructors have exactly two parameters");
//             Class<?>[] params = ctor.getParameterTypes();
//             assertEquals(String.class, params[0], "First parameter is the enum name");
//             assertEquals(int.class, params[1], "Second parameter is the ordinal");
//         }
//     }

//     @Test
//     void testVarargsConstructor() {
//         Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(VarargsCtorClass.class);
//         assertNotNull(ctors);
//         assertEquals(1, ctors.length, "Exactly one constructor should be present");
//         Constructor<?> ctor = ctors[0];
//         assertEquals(1, ctor.getParameterCount(), "Varargs constructor has a single parameter");
//         assertTrue(ctor.isVarArgs(), "Constructor must be recognised as var‑args");
//         assertEquals(String[].class, ctor.getParameterTypes()[0], "Varargs parameter type should be an array of the component type");
//     }

//     @Test
//     void testSecurityManagerRestriction() {
//         // Install a SecurityManager that denies reflective access to SampleClassMultiple.
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything else.
//             }
// 
//             @Override
//             public void checkMemberAccess(Class<?> clazz, int which) {
//                 if (clazz == SampleClassMultiple.class) {
//                     throw new SecurityException("Reflective access denied for testing");
//                 }
//             }
//         });
//         // Expect a SecurityException when attempting to retrieve constructors.
//         assertThrows(SecurityException.class, () -> ReflectionUtils.getAllConstructors(SampleClassMultiple.class), "SecurityManager should block reflective constructor access");
//     }
}