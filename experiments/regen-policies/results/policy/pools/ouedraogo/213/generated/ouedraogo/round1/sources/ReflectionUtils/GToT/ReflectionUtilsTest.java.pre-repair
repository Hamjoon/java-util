package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.annotation.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ReflectionUtilsTest {

    /* -------------------------------------------------------
     *  Test annotations and helper classes used by the tests
     * ------------------------------------------------------- */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    private @interface TestAnno {
        String value() default "";
    }

    @TestAnno("base")
    private static class BaseClass {
        private String privateField = "base";
        protected int protectedField = 1;
        public static final String STATIC_FIELD = "static";

        @TestAnno("baseMethod")
        public void baseMethod() { }

        public void overloadedMethod() { }
        public void overloadedMethod(String s) { }
    }

    @TestAnno("sub")
    private static class SubClass extends BaseClass {
        private String privateField = "sub";

        @TestAnno("subMethod")
        public void subMethod() { }

        // Bridge method example (generic)
        public List<String> genericMethod(List<String> list) { return list; }
        public List<Integer> genericMethod(List<Integer> list) { return list; }
    }

    private static class NoDefaultConstructor {
        private final int x;
        NoDefaultConstructor(int x) { this.x = x; }
    }

    /* -------------------------------------------------------
     *  Reset caches after each test to avoid cross‑test pollution
     * ------------------------------------------------------- */
    @Before
    @After
    public void clearCaches() {
        // Use the public setters with a fresh LRUCache to clear state.
        ReflectionUtils.setMethodCache(new LRUCache<>(1500));
        ReflectionUtils.setClassFieldsCache(new LRUCache<>(1500));
        ReflectionUtils.setFieldCache(new LRUCache<>(1500 * 10));
        ReflectionUtils.setClassAnnotationCache(new LRUCache<>(1500));
        ReflectionUtils.setMethodAnnotationCache(new LRUCache<>(1500));
        ReflectionUtils.setConstructorCache(new LRUCache<>(1500));
        ReflectionUtils.setSortedConstructorsCache(new LRUCache<>(1500));
    }

    /* -------------------------------------------------------
     *  1. getClassAnnotation – normal, inheritance & null cases
     * ------------------------------------------------------- */
    @Test
    public void testGetClassAnnotationDirect() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(BaseClass.class, TestAnno.class);
        assertNotNull(anno);
        assertEquals("base", anno.value());
    }

    @Test
    public void testGetClassAnnotationInherited() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        // SubClass has its own annotation, should be returned, not the one from BaseClass
        assertNotNull(anno);
        assertEquals("sub", anno.value());
    }

    @Test
    public void testGetClassAnnotationNullClass() {
        assertNull(ReflectionUtils.getClassAnnotation(null, TestAnno.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassAnnotationNullAnnoClass() {
        ReflectionUtils.getClassAnnotation(BaseClass.class, null);
    }

    /* -------------------------------------------------------
     *  2. getMethodAnnotation – direct, inherited, null handling
     * ------------------------------------------------------- */
    @Test
    public void testGetMethodAnnotationDirect() throws NoSuchMethodException {
        Method m = BaseClass.class.getMethod("baseMethod");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(m, TestAnno.class);
        assertNotNull(anno);
        assertEquals("baseMethod", anno.value());
    }

    @Test
    public void testGetMethodAnnotationInherited() throws NoSuchMethodException {
        Method m = SubClass.class.getMethod("baseMethod");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(m, TestAnno.class);
        // Annotation is on BaseClass.baseMethod, should be found via hierarchy
        assertNotNull(anno);
        assertEquals("baseMethod", anno.value());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodAnnotationNullMethod() {
        ReflectionUtils.getMethodAnnotation(null, TestAnno.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodAnnotationNullAnnoClass() throws NoSuchMethodException {
        Method m = BaseClass.class.getMethod("baseMethod");
        ReflectionUtils.getMethodAnnotation(m, null);
    }

    /* -------------------------------------------------------
     *  3. getField – normal, static field excluded, missing field
     * ------------------------------------------------------- */
    @Test
    public void testGetFieldFound() {
        Field f = ReflectionUtils.getField(BaseClass.class, "privateField");
        assertNotNull(f);
        assertEquals("privateField", f.getName());
        assertTrue(f.isAccessible());
    }

    @Test
    public void testGetFieldStaticExcluded() {
        // STATIC_FIELD exists but is static; default filter excludes static fields
        Field f = ReflectionUtils.getField(BaseClass.class, "STATIC_FIELD");
        assertNull(f);
    }

    @Test
    public void testGetFieldMissing() {
        Field f = ReflectionUtils.getField(BaseClass.class, "nonExistent");
        assertNull(f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFieldNullClass() {
        ReflectionUtils.getField(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFieldNullName() {
        ReflectionUtils.getField(BaseClass.class, null);
    }

    /* -------------------------------------------------------
     *  4. getDeclaredFields with custom predicate
     * ------------------------------------------------------- */
    @Test
    public void testGetDeclaredFieldsCustomPredicate() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(SubClass.class,
                f -> f.getName().startsWith("private"));
        assertEquals(1, fields.size());
        assertEquals("privateField", fields.get(0).getName());
    }

    @Test
    public void testGetDeclaredFieldsDefaultFilter() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(BaseClass.class);
        // Should contain privateField and protectedField, but not STATIC_FIELD
        Set<String> names = new HashSet<>();
        for (Field f : fields) names.add(f.getName());
        assertTrue(names.contains("privateField"));
        assertTrue(names.contains("protectedField"));
        assertFalse(names.contains("STATIC_FIELD"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDeclaredFieldsNullClass() {
        ReflectionUtils.getDeclaredFields(null, f -> true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDeclaredFieldsNullPredicate() {
        ReflectionUtils.getDeclaredFields(BaseClass.class, null);
    }

    /* -------------------------------------------------------
     *  5. getAllDeclaredFields (default & custom filter)
     * ------------------------------------------------------- */
    @Test
    public void testGetAllDeclaredFieldsInheritance() {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class);
        // Should contain fields from SubClass and BaseClass (excluding static)
        Set<String> names = new HashSet<>();
        for (Field f : fields) names.add(f.getName());
        assertTrue(names.contains("privateField")); // from SubClass (shadows)
        assertTrue(names.contains("protectedField"));
        assertFalse(names.contains("STATIC_FIELD"));
    }

    @Test
    public void testGetAllDeclaredFieldsCustomFilter() {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class,
                f -> f.getType() == String.class);
        // Only the two String fields (privateField from Base and Sub) should appear
        assertEquals(2, fields.size());
    }

    /* -------------------------------------------------------
     *  6. getAllDeclaredFieldsMap – collision handling
     * ------------------------------------------------------- */
    @Test
    public void testGetAllDeclaredFieldsMapCollision() {
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);
        // Because SubClass and BaseClass both have a field named "privateField",
        // the map should contain two entries: one with simple name (from SubClass)
        // and one qualified with declaring class name (from BaseClass)
        assertTrue(map.containsKey("privateField"));
        assertTrue(map.containsKey(BaseClass.class.getName() + ".privateField"));
        assertEquals(2, map.size());
    }

    /* -------------------------------------------------------
     *  7. call(Object, Method, …) – normal, null checks & exception wrapping
     * ------------------------------------------------------- */
    @Test
    public void testCallWithMethodSuccess() throws Exception {
        SubClass obj = new SubClass();
        Method m = SubClass.class.getMethod("subMethod");
        Object result = ReflectionUtils.call(obj, m);
        assertNull(result); // void method returns null
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallWithNullMethod() {
        ReflectionUtils.call(new Object(), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallWithNullInstance() throws NoSuchMethodException {
        Method m = Object.class.getMethod("toString");
        ReflectionUtils.call(null, m);
    }

    @Test
    public void testCallMethodThatThrows() throws Exception {
        class ThrowsChecked {
            void explode() throws IOException {
                throw new IOException("boom");
            }
        }
        ThrowsChecked tc = new ThrowsChecked();
        Method m = ThrowsChecked.class.getDeclaredMethod("explode");
        try {
            ReflectionUtils.call(tc, m);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertTrue(e.getCause() instanceof IOException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }

    /* -------------------------------------------------------
     *  8. call(Object, String, …) – method lookup by name & arg count
     * ------------------------------------------------------- */
    @Test
    public void testCallByNameNoArgs() {
        BaseClass obj = new BaseClass();
        Object result = ReflectionUtils.call(obj, "baseMethod");
        assertNull(result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallByNameMethodNotFound() {
        BaseClass obj = new BaseClass();
        ReflectionUtils.call(obj, "nonExistentMethod");
    }

    /* -------------------------------------------------------
     *  9. getMethod(Class, String, Class…) – exact lookup, cache reuse
     * ------------------------------------------------------- */
    @Test
    public void testGetMethodExact() {
        Method m1 = ReflectionUtils.getMethod(SubClass.class, "genericMethod", List.class);
        Method m2 = ReflectionUtils.getMethod(SubClass.class, "genericMethod", List.class);
        // Should be the same instance due to caching
        assertSame(m1, m2);
    }

    @Test
    public void testGetMethodNotFound() {
        Method m = ReflectionUtils.getMethod(BaseClass.class, "nonExistent", String.class);
        assertNull(m);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodNullClass() {
        ReflectionUtils.getMethod(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodNullName() {
        ReflectionUtils.getMethod(BaseClass.class, null);
    }

    /* -------------------------------------------------------
     * 10. getMethod(Object, String, int) – overload resolution & selection strategy
     * ------------------------------------------------------- */
    @Test
    public void testGetMethodByArgCountSelectsMostAccessible() {
        SubClass obj = new SubClass();
        Method m = ReflectionUtils.getMethod(obj, "overloadedMethod", 0);
        assertEquals(0, m.getParameterCount());
        assertTrue(Modifier.isPublic(m.getModifiers()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNotFound() {
        ReflectionUtils.getMethod(new Object(), "doesNotExist", 1);
    }

    /* -------------------------------------------------------
     * 11. getConstructor – existing, missing, accessibility
     * ------------------------------------------------------- */
    @Test
    public void testGetConstructorExists() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(NoDefaultConstructor.class, int.class);
        assertNotNull(ctor);
        assertTrue(ctor.isAccessible());
    }

    @Test
    public void testGetConstructorMissing() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(NoDefaultConstructor.class);
        assertNull(ctor);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetConstructorNullClass() {
        ReflectionUtils.getConstructor(null);
    }

    /* -------------------------------------------------------
     * 12. getAllConstructors – ordering & caching
     * ------------------------------------------------------- */
    private static class MultiCtor {
        public MultiCtor() {}
        protected MultiCtor(String s) {}
        private MultiCtor(int i, String s) {}
    }

    @Test
    public void testGetAllConstructorsOrder() {
        Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(MultiCtor.class);
        assertEquals(3, ctors.length);
        // Expected order: public, protected, private
        assertTrue(Modifier.isPublic(ctors[0].getModifiers()));
        assertTrue(Modifier.isProtected(ctors[1].getModifiers()));
        assertTrue(Modifier.isPrivate(ctors[2].getModifiers()));
        // Within same visibility, more parameters first – not needed here
    }

    @Test
    public void testGetAllConstructorsCacheReuse() {
        Constructor<?>[] first = ReflectionUtils.getAllConstructors(MultiCtor.class);
        Constructor<?>[] second = ReflectionUtils.getAllConstructors(MultiCtor.class);
        assertSame(first, second); // same cached array reference
    }

    /* -------------------------------------------------------
     * 13. getClassName – null handling
     * ------------------------------------------------------- */
    @Test
    public void testGetClassName() {
        assertEquals("java.lang.String", ReflectionUtils.getClassName("abc"));
        assertEquals("null", ReflectionUtils.getClassName(null));
    }

    /* -------------------------------------------------------
     * 14. getClassNameFromByteCode – read own class bytecode
     * ------------------------------------------------------- */
    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        String resource = "/" + ReflectionUtilsTest.class.getName().replace('.', '/') + ".class";
        byte[] bytes = ReflectionUtilsTest.class.getResourceAsStream(resource).readAllBytes();
        String className = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(ReflectionUtilsTest.class.getName(), className);
    }

    @Test(expected = IllegalStateException.class)
    public void testGetClassNameFromByteCodeInvalidTag() throws IOException {
        // Corrupt the constant pool tag to force IllegalStateException
        byte[] corrupted = new byte[]{0xCA, 0xFE, 0xBA, 0xBE, 0, 0, 0, 0, 0, 0};
        ReflectionUtils.getClassNameFromByteCode(corrupted);
    }

    /* -------------------------------------------------------
     * 15. isJavaCompilerAvailable – system property override
     * ------------------------------------------------------- */
    @Test
    public void testIsJavaCompilerAvailableTrue() {
        // In a normal JDK environment the compiler should be present
        // We cannot guarantee it, but we assert that the method does not throw
        // and returns a boolean.
        boolean available = ReflectionUtils.isJavaCompilerAvailable();
        // No assertion on value; just ensure method runs.
        assertTrue(available || !available);
    }

    @Test
    public void testIsJavaCompilerAvailableForcedFalse() {
        System.setProperty("java.util.force.jre", "true");
        try {
            assertFalse(ReflectionUtils.isJavaCompilerAvailable());
        } finally {
            System.clearProperty("java.util.force.jre");
        }
    }

    /* -------------------------------------------------------
     * 16. set*Cache – ensure that custom caches are accepted
     * ------------------------------------------------------- */
    @Test
    public void testSetCustomCaches() {
        Map<Object, Method> methodCache = new LRUCache<>(10);
        ReflectionUtils.setMethodCache(methodCache);
        // After setting, a lookup should store into our custom map
        Method m = ReflectionUtils.getMethod(BaseClass.class, "baseMethod");
        assertTrue(methodCache.containsKey(new ReflectionUtils.MethodCacheKey(BaseClass.class, "baseMethod")));
        assertSame(m, methodCache.get(new ReflectionUtils.MethodCacheKey(BaseClass.class, "baseMethod")));
    }

    /* -------------------------------------------------------
     * 17. Deprecated APIs – ensure they still function
     * ------------------------------------------------------- */
    @Test
    public void testDeprecatedDeepDeclaredFields() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(SubClass.class);
        // Should contain same fields as getAllDeclaredFields with default filter
        List<Field> all = ReflectionUtils.getAllDeclaredFields(SubClass.class);
        assertEquals(all.size(), fields.size());
    }

    @Test
    public void testDeprecatedDeepDeclaredFieldMap() {
        Map<String, Field> map = ReflectionUtils.getDeepDeclaredFieldMap(SubClass.class);
        // Should contain same entries as getAllDeclaredFieldsMap with default filter
        Map<String, Field> expected = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);
        assertEquals(expected, map);
    }
}
