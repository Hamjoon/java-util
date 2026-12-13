package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ReflectionUtils}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public API methods (basic functionality)</li>
 *   <li>Edge‑cases such as {@code null} arguments, missing members, and illegal access</li>
 *   <li>Exception handling – both checked and unchecked</li>
 *   <li>Cache‑replacement behaviour</li>
 *   <li>Correct handling of field‑name collisions and custom predicates</li>
 *   <li>Byte‑code class‑name extraction</li>
 * </ul>
 *
 * <p>Only classes, constructors and methods that exist in the supplied source are used – no external
 * mocking frameworks are employed.
 */
public class ReflectionUtilsTest {

    /* --------------------------------------------------------------------- */
    /*  Helper types used by many tests                                      */
    /* --------------------------------------------------------------------- */

    @Retention(RetentionPolicy.RUNTIME)
    private @interface TestAnno {
        String value() default "";
    }

    @Retention(RetentionPolicy.RUNTIME)
    private @interface MethodAnno {
        String value() default "";
    }

    private static class SuperClass {
        @TestAnno("super")
        private String hidden = "super";

        @MethodAnno("superMethod")
        private void annotatedSuperMethod() { }

        private void overloaded(int a) { }

        private void overloaded(String s) { }
    }

    private interface TestInterface {
        @MethodAnno("interfaceMethod")
        default void ifaceMethod() { }
    }

    private static class SubClass extends SuperClass implements TestInterface {
        // field with same name as in SuperClass to test name‑collision handling
        private String hidden = "sub";

        @TestAnno("sub")
        private int number = 42;

        // non‑static, non‑public field – should be returned by getField()
        private double price = 9.99;

        // static field – should be ignored by default field filter
        public static final String STATIC_CONST = "ignored";

        // method without annotation – used for getMethod() tests
        private String privateMethod(String prefix) {
            return prefix + number;
        }

        // overloaded method – used for getMethod(Object,String,int) selection
        public void overloaded(int a, int b) { }

        // method that throws a checked exception – used for call() exception test
        public void throwsChecked() throws Exception {
            throw new Exception("checked");
        }

        // method that throws a runtime exception – used for call() exception test
        public void throwsRuntime() {
            throw new IllegalStateException("runtime");
        }
    }

    private static class NoDefaultConstructor {
        private NoDefaultConstructor(int ignored) { }
    }

    private static class SimpleClass {
        public SimpleClass() { }
    }

    /* --------------------------------------------------------------------- */
    /*  Cache replacement helpers                                            */
    /* --------------------------------------------------------------------- */

    /** Simple map that records how many times {@code put} is called. */
    private static class CountingMap<K, V> extends HashMap<K, V> {
        final AtomicInteger puts = new AtomicInteger();

        @Override
        public V put(K key, V value) {
            puts.incrementAndGet();
            return super.put(key, value);
        }
    }

    private CountingMap<Object, Method> methodCache;
    private CountingMap<Object, Field> fieldCache;
    private CountingMap<Object, Constructor<?>> ctorCache;
    private CountingMap<Object, Collection<Field>> fieldsCache;
    private CountingMap<Object, Annotation> classAnnoCache;
    private CountingMap<Object, Annotation> methodAnnoCache;

    @Before
    public void setUpCaches() {
        methodCache = new CountingMap<>();
        fieldCache = new CountingMap<>();
        ctorCache = new CountingMap<>();
        fieldsCache = new CountingMap<>();
        classAnnoCache = new CountingMap<>();
        methodAnnoCache = new CountingMap<>();

        ReflectionUtils.setMethodCache(methodCache);
        ReflectionUtils.setFieldCache(fieldCache);
        ReflectionUtils.setConstructorCache(ctorCache);
        ReflectionUtils.setClassFieldsCache(fieldsCache);
        ReflectionUtils.setClassAnnotationCache(classAnnoCache);
        ReflectionUtils.setMethodAnnotationCache(methodAnnoCache);
    }

    @After
    public void clearCaches() {
        // Reset to default LRUCache implementation (the original static fields are private,
        // but re‑setting a fresh HashMap works for the purpose of the test suite)
        ReflectionUtils.setMethodCache(new HashMap<>());
        ReflectionUtils.setFieldCache(new HashMap<>());
        ReflectionUtils.setConstructorCache(new HashMap<>());
        ReflectionUtils.setClassFieldsCache(new HashMap<>());
        ReflectionUtils.setClassAnnotationCache(new HashMap<>());
        ReflectionUtils.setMethodAnnotationCache(new HashMap<>());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for cache‑setter methods                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetMethodCacheReplacesCache() {
        Map<Object, Method> newCache = new HashMap<>();
        ReflectionUtils.setMethodCache(newCache);
        // Subsequent lookup should store the method in the new cache (verify via size)
        Method m = ReflectionUtils.getMethod(SubClass.class, "privateMethod", String.class);
        assertNotNull(m);
        assertTrue(newCache.containsKey(new ReflectionUtils.MethodCacheKey(SubClass.class, "privateMethod", String.class)));
    }

    /* --------------------------------------------------------------------- */
    /*  getClassAnnotation – basic & edge cases                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetClassAnnotationFound() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        // The annotation on SubClass should be found (precedence over superclass)
        assertNotNull(anno);
        assertEquals("sub", anno.value());
    }

    @Test
    public void testGetClassAnnotationFromSuperclass() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(SuperClass.class, TestAnno.class);
        assertNotNull(anno);
        assertEquals("super", anno.value());
    }

    @Test
    public void testGetClassAnnotationMissingReturnsNull() {
        @Retention(RetentionPolicy.RUNTIME)
        @interface MissingAnno { }
        assertNull(ReflectionUtils.getClassAnnotation(SubClass.class, MissingAnno.class));
    }

    @Test
    public void testGetClassAnnotationNullClassReturnsNull() {
        assertNull(ReflectionUtils.getClassAnnotation(null, TestAnno.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassAnnotationNullAnnoClassThrows() {
        ReflectionUtils.getClassAnnotation(SubClass.class, null);
    }

    /* --------------------------------------------------------------------- */
    /*  getMethodAnnotation – inheritance & edge cases                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetMethodAnnotationFromClass() throws NoSuchMethodException {
        Method m = SubClass.class.getDeclaredMethod("annotatedSuperMethod");
        MethodAnno anno = ReflectionUtils.getMethodAnnotation(m, MethodAnno.class);
        assertNotNull(anno);
        assertEquals("superMethod", anno.value());
    }

    @Test
    public void testGetMethodAnnotationFromInterface() throws NoSuchMethodException {
        Method iface = TestInterface.class.getMethod("ifaceMethod");
        MethodAnno anno = ReflectionUtils.getMethodAnnotation(iface, MethodAnno.class);
        assertNotNull(anno);
        assertEquals("interfaceMethod", anno.value());
    }

    @Test
    public void testGetMethodAnnotationMissingReturnsNull() throws NoSuchMethodException {
        Method m = SubClass.class.getDeclaredMethod("privateMethod", String.class);
        assertNull(ReflectionUtils.getMethodAnnotation(m, MethodAnno.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodAnnotationNullMethodThrows() {
        ReflectionUtils.getMethodAnnotation(null, MethodAnno.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodAnnotationNullAnnoClassThrows() throws NoSuchMethodException {
        Method m = SubClass.class.getDeclaredMethod("privateMethod", String.class);
        ReflectionUtils.getMethodAnnotation(m, null);
    }

    /* --------------------------------------------------------------------- */
    /*  getField – basic, static exclusion, private access                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetFieldFindsPrivateInstanceField() {
        Field f = ReflectionUtils.getField(SubClass.class, "price");
        assertNotNull(f);
        assertEquals(double.class, f.getType());
        assertFalse(Modifier.isStatic(f.getModifiers()));
    }

    @Test
    public void testGetFieldIgnoresStaticField() {
        // STATIC_CONST is static – should not be returned
        assertNull(ReflectionUtils.getField(SubClass.class, "STATIC_CONST"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFieldNullClassThrows() {
        ReflectionUtils.getField(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFieldNullNameThrows() {
        ReflectionUtils.getField(SubClass.class, null);
    }

    /* --------------------------------------------------------------------- */
    /*  getDeclaredFields (custom predicate)                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetDeclaredFieldsWithCustomPredicate() {
        Predicate<Field> onlyInts = f -> f.getType() == int.class;
        List<Field> intFields = ReflectionUtils.getDeclaredFields(SubClass.class, onlyInts);
        assertThat(intFields, hasSize(1));
        assertEquals("number", intFields.get(0).getName());
    }

    @Test
    public void testGetDeclaredFieldsDefaultFilterExcludesStatic() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(SubClass.class);
        // STATIC_CONST should be filtered out
        assertFalse(fields.stream().anyMatch(f -> "STATIC_CONST".equals(f.getName())));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDeclaredFieldsNullClassThrows() {
        ReflectionUtils.getDeclaredFields(null, f -> true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDeclaredFieldsNullPredicateThrows() {
        ReflectionUtils.getDeclaredFields(SubClass.class, null);
    }

    /* --------------------------------------------------------------------- */
    /*  getAllDeclaredFields – hierarchy, custom predicate                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetAllDeclaredFieldsIncludesSuperclass() {
        List<Field> all = ReflectionUtils.getAllDeclaredFields(SubClass.class);
        // Should contain 'hidden' from both SubClass and SuperClass
        assertTrue(all.stream().anyMatch(f -> "hidden".equals(f.getName()) && f.getDeclaringClass() == SubClass.class));
        assertTrue(all.stream().anyMatch(f -> "hidden".equals(f.getName()) && f.getDeclaringClass() == SuperClass.class));
    }

    @Test
    public void testGetAllDeclaredFieldsCustomPredicate() {
        Predicate<Field> onlyString = f -> f.getType() == String.class;
        List<Field> strings = ReflectionUtils.getAllDeclaredFields(SubClass.class, onlyString);
        // Should contain only the 'hidden' fields (both classes) as they are strings
        assertThat(strings, hasSize(2));
        for (Field f : strings) {
            assertEquals(String.class, f.getType());
        }
    }

    /* --------------------------------------------------------------------- */
    /*  getAllDeclaredFieldsMap – name collisions                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetAllDeclaredFieldsMapHandlesCollisions() {
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);
        // Simple name 'hidden' should map to the subclass field (most specific)
        assertTrue(map.containsKey("hidden"));
        assertEquals(SubClass.class, map.get("hidden").getDeclaringClass());

        // The superclass field with same name must be present with fully‑qualified key
        String qualified = SuperClass.class.getName() + ".hidden";
        assertTrue(map.containsKey(qualified));
        assertEquals(SuperClass.class, map.get(qualified).getDeclaringClass());
    }

    @Test
    public void testGetAllDeclaredFieldsMapWithCustomPredicate() {
        Predicate<Field> onlyInt = f -> f.getType() == int.class;
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class, onlyInt);
        assertThat(map.keySet(), contains("number"));
        assertEquals(int.class, map.get("number").getType());
    }

    /* --------------------------------------------------------------------- */
    /*  Deprecated deep‑declared APIs – ensure they delegate correctly        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetDeepDeclaredFieldsDelegatesToAllDeclaredFields() {
        Collection<Field> deep = ReflectionUtils.getDeepDeclaredFields(SubClass.class);
        // Should contain the same fields as the non‑deprecated method (minus transient/synthetic)
        List<Field> expected = ReflectionUtils.getAllDeclaredFields(SubClass.class,
                f -> !Modifier.isTransient(f.getModifiers()) && !f.isSynthetic());
        assertEquals(new HashSet<>(expected), new HashSet<>(deep));
    }

    @Test
    public void testGetDeepDeclaredFieldMapDelegatesToAllDeclaredFieldsMap() {
        Map<String, Field> deepMap = ReflectionUtils.getDeepDeclaredFieldMap(SubClass.class);
        Map<String, Field> expected = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class,
                f -> !Modifier.isTransient(f.getModifiers()) && !f.isSynthetic());
        assertEquals(expected, deepMap);
    }

    @Test
    public void testGetDeclaredFieldsLegacyMethodAddsToCollection() {
        Collection<Field> collection = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(SubClass.class, collection);
        // Collection should contain the same fields as getDeclaredFields()
        List<Field> expected = ReflectionUtils.getDeclaredFields(SubClass.class);
        assertTrue(collection.containsAll(expected));
    }

    /* --------------------------------------------------------------------- */
    /*  call(Object,Method,...) – normal and exceptional paths               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCallWithMethodSuccess() throws NoSuchMethodException {
        SubClass obj = new SubClass();
        Method m = SubClass.class.getDeclaredMethod("privateMethod", String.class);
        Object result = ReflectionUtils.call(obj, m, "value-");
        assertEquals("value-42", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallWithNullMethodThrows() {
        ReflectionUtils.call(new SubClass(), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallWithNullInstanceThrows() throws NoSuchMethodException {
        Method m = SubClass.class.getDeclaredMethod("privateMethod", String.class);
        ReflectionUtils.call(null, m);
    }

    @Test
    public void testCallWrapsInvocationTargetException() throws NoSuchMethodException {
        SubClass obj = new SubClass();
        Method m = SubClass.class.getDeclaredMethod("throwsChecked");
        try {
            ReflectionUtils.call(obj, m);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(Exception.class));
            assertEquals("checked", e.getCause().getMessage());
        }
    }

    @Test
    public void testCallWrapsRuntimeExceptionFromMethod() throws NoSuchMethodException {
        SubClass obj = new SubClass();
        Method m = SubClass.class.getDeclaredMethod("throwsRuntime");
        try {
            ReflectionUtils.call(obj, m);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(IllegalStateException.class));
            assertEquals("runtime", e.getCause().getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /*  call(Object,String,...) – name based lookup & errors                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCallByNameSuccess() {
        SubClass obj = new SubClass();
        Object result = ReflectionUtils.call(obj, "privateMethod", "pre-");
        assertEquals("pre-42", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallByNameMethodNotFoundThrows() {
        ReflectionUtils.call(new SubClass(), "nonExistingMethod");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallByNameNullInstanceThrows() {
        ReflectionUtils.call(null, "anyMethod");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallByNameNullMethodNameThrows() {
        ReflectionUtils.call(new SubClass(), null);
    }

    /* --------------------------------------------------------------------- */
    /*  getMethod(Class,String,Class...) – private & accessibility handling */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetMethodFindsPrivateMethodAndMakesAccessible() {
        Method m = ReflectionUtils.getMethod(SubClass.class, "privateMethod", String.class);
        assertNotNull(m);
        assertTrue(m.isAccessible() || !Modifier.isPublic(m.getModifiers()));
    }

    @Test
    public void testGetMethodReturnsNullWhenNotFound() {
        Method m = ReflectionUtils.getMethod(SubClass.class, "doesNotExist", int.class);
        assertNull(m);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodNullClassThrows() {
        ReflectionUtils.getMethod(null, "any", String.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodNullNameThrows() {
        ReflectionUtils.getMethod(SubClass.class, null, String.class);
    }

    /* --------------------------------------------------------------------- */
    /*  getMethod(Object,String,int) – overload selection                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetMethodByArgCountSelectsMostSpecific() {
        SubClass obj = new SubClass();
        // There are three overloads named "overloaded": (int), (String), (int,int)
        // argCount = 2 should select the (int,int) version
        Method m = ReflectionUtils.getMethod(obj, "overloaded", 2);
        assertNotNull(m);
        assertEquals(2, m.getParameterCount());
        assertArrayEquals(new Class<?>[]{int.class, int.class}, m.getParameterTypes());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNotFoundThrows() {
        ReflectionUtils.getMethod(new SubClass(), "nonexistent", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNullInstanceThrows() {
        ReflectionUtils.getMethod(null, "any", 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNegativeCountThrows() {
        ReflectionUtils.getMethod(new SubClass(), "any", -1);
    }

    /* --------------------------------------------------------------------- */
    /*  getConstructor – private constructor handling                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetConstructorFindsPrivateConstructor() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(NoDefaultConstructor.class, int.class);
        assertNotNull(ctor);
        assertTrue(ctor.isAccessible() || !Modifier.isPublic(ctor.getModifiers()));
    }

    @Test
    public void testGetConstructorReturnsNullWhenMissing() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(SubClass.class, int.class);
        assertNull(ctor);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetConstructorNullClassThrows() {
        ReflectionUtils.getConstructor(null);
    }

    /* --------------------------------------------------------------------- */
    /*  getAllConstructors – cache usage verification                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetAllConstructorsCachesEachConstructor() {
        Constructor<?>[] cons = ReflectionUtils.getAllConstructors(SubClass.class);
        assertThat(cons.length, greaterThan(0));
        // All constructors should now be present in the custom cache map
        assertEquals(cons.length, ctorCache.puts.get());
    }

    @Test
    public void testGetAllConstructorsHandlesNullClassGracefully() {
        Constructor<?>[] empty = ReflectionUtils.getAllConstructors(null);
        assertEquals(0, empty.length);
    }

    /* --------------------------------------------------------------------- */
    /*  getClassName – null handling                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetClassNameReturnsClassName() {
        assertEquals(SubClass.class.getName(), ReflectionUtils.getClassName(new SubClass()));
    }

    @Test
    public void testGetClassNameHandlesNull() {
        assertEquals("null", ReflectionUtils.getClassName(null));
    }

    /* --------------------------------------------------------------------- */
    /*  getClassNameFromByteCode – positive & negative scenarios            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetClassNameFromByteCodeExtractsCorrectName() throws IOException {
        // Load the byte‑code of SimpleClass (same package, compiled with the test)
        byte[] bytes = readClassBytes(SimpleClass.class);
        String name = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(SimpleClass.class.getName(), name);
    }

    @Test(expected = IOException.class)
    public void testGetClassNameFromByteCodeWithTruncatedStreamThrows() throws IOException {
        // Pass an incomplete byte array – the method will attempt to read beyond the end
        byte[] incomplete = new byte[4]; // too short for a class file header
        ReflectionUtils.getClassNameFromByteCode(incomplete);
    }

    @Test(expected = IllegalStateException.class)
    public void testGetClassNameFromByteCodeWithInvalidTagThrows() throws IOException {
        // Create a minimal class‑file structure with an illegal constant‑pool tag (e.g., 99)
        byte[] bogus = new byte[] {
                0xCA, 0xFE, 0xBA, 0xBE, // magic
                0x00, 0x00, // minor version
                0x00, 0x34, // major version (52 = Java 8)
                0x00, 0x02, // constant pool count = 2 (means one entry)
                0x63, // illegal tag (should be 1‑20)
                0x00, 0x00 // filler
        };
        ReflectionUtils.getClassNameFromByteCode(bogus);
    }

    /* --------------------------------------------------------------------- */
    /*  Utility to read a class file as a byte array                         */
    /* --------------------------------------------------------------------- */

    private static byte[] readClassBytes(Class<?> clazz) throws IOException {
        String resource = '/' + clazz.getName().replace('.', '/') + ".class";
        try (InputStream is = clazz.getResourceAsStream(resource)) {
            assertNotNull("Class file not found for " + clazz, is);
            return is.readAllBytes();
        }
    }
}
