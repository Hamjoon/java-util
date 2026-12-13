package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getNonOverloadedMethod_Test {

    /* --------------------------------------------------------------------- */
    static class Sample {

        public void sampleMethod() {
        }
    }

    /**
     * Simple class with a single public no‑arg method.
     */
    static class SampleClass {

        public void foo() {
        }

        public void sampleMethod() {
        }
    }

    /**
     * Class that defines an overloaded method name “dup”.
     */
    static class Overloaded {

        public void dup() {
        }

        public void dup(int x) {
        }
    }

    /**
     * Class with several overloads of `doWork`, including a no‑arg version.
     */
    static class OverloadedClass {

        public void doWork() {
        }

        public void doWork(int i) {
        }

        public void doWork(String s) {
        }
    }

    /**
     * Class with only overloaded variants – no no‑arg method.
     */
    static class OverloadedOnlyClass {

        public void onlyOverloaded(int i) {
        }

        public void onlyOverloaded(String s) {
        }
    }

    /**
     * Base class providing both public and private no‑arg methods.
     */
    static class BaseClass {

        public void inheritedNoArg() {
        }

        private void privateInherited() {
        }
    }

    /**
     * Subclass that does not override any method from BaseClass.
     */
    static class SubClass extends BaseClass {
    }

    /**
     * Two unrelated classes that each declare a method with the same name.
     */
    static class FirstClass {

        public void sharedName() {
        }
    }

    static class SecondClass {

        public void sharedName() {
        }
    }

    /**
     * Class with a protected method – should not be visible via getMethodNoArgs.
     */
    static class ProtectedClass {

        protected void protectedMethod() {
        }
    }

    /* --------------------------------------------------------------------- */
    @AfterEach
    void afterEach() {
        // Explicitly clear the cache so that each test starts with a clean state.
        clearMethodCache();
    }

    /**
     * Puts a given method into the cache under the key that the utility would generate.
     */
    private static void putIntoCache(Class<?> clazz, String methodName, Method method) {
        try {
            var field = ReflectionUtils.class.getDeclaredField("METHOD_MAP3");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentMap<String, Method> map = (ConcurrentMap<String, Method>) field.get(null);
            String key = ReflectionUtils.getClassLoaderName(clazz) + '.' + clazz.getName() + '.' + methodName;
            map.put(key, method);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNonOverloadedMethod_nullClass_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(null, "anyMethod"));
        assertTrue(ex.getMessage().contains("null class"));
    }

    @Test
    void getNonOverloadedMethod_nullMethodName_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(SampleClass.class, null));
        assertTrue(ex.getMessage().contains("null method name"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNonOverloadedMethod_methodNotFound_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(String.class, "nonExistentMethod"));
        assertTrue(ex.getMessage().contains("is not found on class"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNonOverloadedMethod_validMethod_returnsMethod() throws NoSuchMethodException {
        clearMethodCache();
        Method expected = SampleClass.class.getMethod("sampleMethod");
        Method actual = ReflectionUtils.getNonOverloadedMethod(SampleClass.class, "sampleMethod");
        assertNotNull(actual, "Returned method should not be null");
        assertEquals(expected, actual, "Returned method should match the expected reflective Method");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNonOverloadedMethod_overloadedMethodName_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "dup"));
        // The exact message is implementation‑specific; we only verify that an exception occurs.
        assertTrue(ex.getMessage().contains("is not found") || ex.getMessage().contains("overloaded"));
    }

    /**
     * Clears the internal METHOD_MAP3 cache via reflection.
     */
    @SuppressWarnings("unchecked")
    private static void clearMethodCache() {
        try {
            var field = ReflectionUtils.class.getDeclaredField("METHOD_MAP3");
            field.setAccessible(true);
            ConcurrentMap<String, Method> map = (ConcurrentMap<String, Method>) field.get(null);
            map.clear();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getNonOverloadedMethod_overloadedClass_withNoArg_returnsNoArgMethod() throws NoSuchMethodException {
        clearMethodCache();
        Method expected = OverloadedClass.class.getMethod("doWork");
        Method actual = ReflectionUtils.getNonOverloadedMethod(OverloadedClass.class, "doWork");
        assertNotNull(actual);
        assertEquals(expected, actual);
        assertEquals(0, actual.getParameterCount(), "Should be the no‑arg overload");
    }

    @Test
    void getNonOverloadedMethod_overloadedOnlyClass_withoutNoArg_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(OverloadedOnlyClass.class, "onlyOverloaded"));
        assertTrue(ex.getMessage().contains("is not found"));
    }

    @Test
    void getNonOverloadedMethod_inheritedPublicMethod_returnsMethodFromSuperclass() throws NoSuchMethodException {
        clearMethodCache();
        Method expected = BaseClass.class.getMethod("inheritedNoArg");
        Method actual = ReflectionUtils.getNonOverloadedMethod(SubClass.class, "inheritedNoArg");
        assertNotNull(actual);
        assertEquals(expected, actual);
        assertEquals(BaseClass.class, actual.getDeclaringClass(), "Declaring class should be the superclass where the method is defined");
    }

    @Test
    void getNonOverloadedMethod_privateInheritedMethod_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(SubClass.class, "privateInherited"));
        assertTrue(ex.getMessage().contains("is not found"));
    }

    @Test
    void getNonOverloadedMethod_caching_firstAndSecondCallReturnSameInstance() throws NoSuchMethodException {
        clearMethodCache();
        Method first = ReflectionUtils.getNonOverloadedMethod(SampleClass.class, "foo");
        Method second = ReflectionUtils.getNonOverloadedMethod(SampleClass.class, "foo");
        assertSame(first, second, "Subsequent calls should return the cached Method instance");
    }

    @Test
    void getNonOverloadedMethod_prepopulatedCache_returnsCachedMethod() throws NoSuchMethodException {
        clearMethodCache();
        // Choose an arbitrary method to act as the pre‑populated value.
        Method prepopulated = Object.class.getMethod("toString");
        putIntoCache(SampleClass.class, "foo", prepopulated);
        Method actual = ReflectionUtils.getNonOverloadedMethod(SampleClass.class, "foo");
        assertSame(prepopulated, actual, "Method should be taken directly from the cache, not from reflection");
    }

    @Test
    void getNonOverloadedMethod_sameMethodNameDifferentClasses_returnDistinctMethods() throws NoSuchMethodException {
        clearMethodCache();
        Method first = ReflectionUtils.getNonOverloadedMethod(FirstClass.class, "sharedName");
        Method second = ReflectionUtils.getNonOverloadedMethod(SecondClass.class, "sharedName");
        assertNotSame(first, second, "Cache keys must include the class name, yielding distinct entries");
        assertEquals(FirstClass.class, first.getDeclaringClass());
        assertEquals(SecondClass.class, second.getDeclaringClass());
    }

    @ParameterizedTest(name = "methodName=''{0}''")
    @CsvSource({ "'',   ''", "'   ',   ''" })
    void getNonOverloadedMethod_emptyOrWhitespaceName_throwsIllegalArgumentException(String methodName, String _ignored) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(SampleClass.class, methodName));
        assertTrue(ex.getMessage().contains("is not found"));
    }

    @Test
    void getNonOverloadedMethod_primitiveClass_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(int.class, "any"));
        assertTrue(ex.getMessage().contains("int"));
        assertTrue(ex.getMessage().contains("is not found"));
    }

    @Test
    void getNonOverloadedMethod_arrayClass_cloneMethod_returnsObjectClone() throws NoSuchMethodException {
        clearMethodCache();
        Method method = ReflectionUtils.getNonOverloadedMethod(String[].class, "clone");
        assertNotNull(method);
        assertEquals("clone", method.getName());
        assertEquals(Object.class, method.getDeclaringClass(), "clone() for arrays is declared in java.lang.Object");
    }

    @Test
    void getNonOverloadedMethod_protectedMethod_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getNonOverloadedMethod(ProtectedClass.class, "protectedMethod"));
        assertTrue(ex.getMessage().contains("is not found"));
    }

    @Test
    @Disabled("SecurityManager is deprecated and may be disabled on modern JVMs")
    void getNonOverloadedMethod_securityManagerBlocksReflection_throwsSecurityException() {
        // Arrange – install a SecurityManager that denies reflective access to SampleClass
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            public void checkMemberAccess(Class<?> clazz, int which) {
                if (clazz == SampleClass.class) {
                    throw new SecurityException("Reflective access denied for SampleClass");
                }
            }

            public void checkPermission(Permission perm) {
                // allow everything else
            }
        });
        try {
            // Act & Assert
            assertThrows(SecurityException.class, () -> ReflectionUtils.getNonOverloadedMethod(SampleClass.class, "foo"));
        } finally {
            // Restore original security manager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }
}
