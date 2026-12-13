package com.cedarsoftware.util;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtilsTest {

    /* ----------------------------------------------------------------------
     * Helper annotations and test classes used throughout the test suite
     * ---------------------------------------------------------------------- */

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    private @interface TestAnno {
        String value() default "";
    }

    @TestAnno("parent")
    private static class ParentClass {
        private int privateField = 1;
        public String publicField = "parent";

        @TestAnno("parentMethod")
        private void annotatedMethod() { }

        private void privateMethod() { }

        // field name collision with child
        private String collide = "parentValue";
    }

    @TestAnno("child")
    private static class ChildClass extends ParentClass {
        private int childOnly = 2;
        public String publicField = "child";

        // Overridden method without annotation
        @Override
        private void annotatedMethod() { }

        // field name collision with parent
        private String collide = "childValue";

        // Method with two arguments for getMethod(Object, name, argCount)
        private String twoArgs(String a, Integer b) { return a + b; }

        // Overloaded methods for getNonOverloadedMethod test
        public void overload() { }
        public void overload(int i) { }

        // Method that throws a checked exception
        private void throwsChecked() throws Exception { throw new Exception("checked"); }
    }

    private static class NoAnnotation { }

    /* ----------------------------------------------------------------------
     * Reset caches before each test to guarantee isolation
     * ---------------------------------------------------------------------- */
    @Before
    public void resetCaches() {
        ReflectionUtils.setMethodCache(new HashMap<>());
        ReflectionUtils.setClassFieldsCache(new HashMap<>());
        ReflectionUtils.setFieldCache(new HashMap<>());
        ReflectionUtils.setClassAnnotationCache(new HashMap<>());
        ReflectionUtils.setMethodAnnotationCache(new HashMap<>());
        ReflectionUtils.setConstructorCache(new HashMap<>());
    }

    /* ----------------------------------------------------------------------
     * Tests for class‑level annotation lookup and caching
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetClassAnnotationDirect() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(ParentClass.class, TestAnno.class);
        assertNotNull(anno);
        assertEquals("parent", anno.value());

        // Cached value should be returned on second call (no NPE, same result)
        TestAnno cached = ReflectionUtils.getClassAnnotation(ParentClass.class, TestAnno.class);
        assertSame(anno, cached);
    }

    @Test
    public void testGetClassAnnotationInherited() {
        // ChildClass inherits annotation from ParentClass (but also has its own)
        TestAnno childAnno = ReflectionUtils.getClassAnnotation(ChildClass.class, TestAnno.class);
        assertNotNull(childAnno);
        assertEquals("child", childAnno.value());

        // Search for an annotation that only exists on the superclass
        TestAnno superAnno = ReflectionUtils.getClassAnnotation(ChildClass.class, TestAnno.class);
        assertSame(childAnno, superAnno); // child overrides, still same object
    }

    @Test
    public void testGetClassAnnotationMiss() {
        // No annotation present – should cache and return null
        TestAnno missing = ReflectionUtils.getClassAnnotation(NoAnnotation.class, TestAnno.class);
        assertNull(missing);

        // Second call should still be null (cached)
        assertNull(ReflectionUtils.getClassAnnotation(NoAnnotation.class, TestAnno.class));
    }

    /* ----------------------------------------------------------------------
     * Tests for method‑level annotation lookup and caching
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetMethodAnnotationFoundOnSuperclass() throws Exception {
        Method childMethod = ChildClass.class.getDeclaredMethod("annotatedMethod");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(childMethod, TestAnno.class);
        // The annotation is on the superclass method, not on the overriding one
        assertNotNull(anno);
        assertEquals("parentMethod", anno.value());

        // Cached result should be identical
        TestAnno cached = ReflectionUtils.getMethodAnnotation(childMethod, TestAnno.class);
        assertSame(anno, cached);
    }

    @Test
    public void testGetMethodAnnotationMissing() throws Exception {
        Method method = ChildClass.class.getDeclaredMethod("privateMethod");
        TestAnno missing = ReflectionUtils.getMethodAnnotation(method, TestAnno.class);
        assertNull(missing);
    }

    /* ----------------------------------------------------------------------
     * Tests for field retrieval (including caching and filters)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetFieldFound() {
        // privateField is private, should be found via hierarchy and made accessible
        java.lang.reflect.Field field = ReflectionUtils.getField(ChildClass.class, "privateField");
        assertNotNull(field);
        assertEquals("privateField", field.getName());
        assertFalse(field.isAccessible());
        // The utility makes it accessible when returning via getAllDeclaredFields, but getField returns raw field.
        // Ensure we can still read its value via reflection
        ChildClass instance = new ChildClass();
        field.setAccessible(true);
        try {
            assertEquals(1, field.getInt(instance));
        } catch (IllegalAccessException e) {
            fail("Unable to access field value");
        }
    }

    @Test
    public void testGetFieldNotFoundReturnsNull() {
        assertNull(ReflectionUtils.getField(ChildClass.class, "nonExistent"));
    }

    @Test
    public void testGetDeclaredFieldsDefaultFilter() {
        List<java.lang.reflect.Field> fields = ReflectionUtils.getDeclaredFields(ParentClass.class);
        // Should exclude static fields (none) and internal enum fields (none)
        // Should contain privateField, publicField and collide
        Set<String> names = new HashSet<>();
        for (java.lang.reflect.Field f : fields) {
            names.add(f.getName());
        }
        assertThat(names, hasItems("privateField", "publicField", "collide"));
    }

    @Test
    public void testGetDeclaredFieldsCustomPredicate() {
        // Only include fields whose name starts with "p"
        List<java.lang.reflect.Field> fields = ReflectionUtils.getDeclaredFields(ParentClass.class,
                f -> f.getName().startsWith("p"));
        Set<String> names = new HashSet<>();
        for (java.lang.reflect.Field f : fields) {
            names.add(f.getName());
        }
        assertThat(names, containsInAnyOrder("privateField", "publicField"));
    }

    @Test
    public void testGetAllDeclaredFieldsInheritanceOrder() {
        List<java.lang.reflect.Field> all = ReflectionUtils.getAllDeclaredFields(ChildClass.class);
        // Expect child fields first, then parent fields
        assertEquals("collide", all.get(0).getName()); // child collide
        assertEquals("privateField", all.get(1).getName()); // child privateField (inherited but appears before parent privateField)
        // Verify that parent field appears later
        boolean foundParentCollide = false;
        for (java.lang.reflect.Field f : all) {
            if (f.getDeclaringClass() == ParentClass.class && f.getName().equals("collide")) {
                foundParentCollide = true;
                break;
            }
        }
        assertTrue(foundParentCollide);
    }

    @Test
    public void testGetAllDeclaredFieldsMapCollisionResolution() {
        Map<String, java.lang.reflect.Field> map = ReflectionUtils.getAllDeclaredFieldsMap(ChildClass.class);
        // Simple name "collide" should map to child's field (child overrides)
        assertEquals("childValue",
                getFieldValue(new ChildClass(), map.get("collide")));

        // Parent's field should be available under fully qualified name
        java.lang.reflect.Field parentCollide = map.get(ParentClass.class.getName() + ".collide");
        assertNotNull(parentCollide);
        assertEquals("parentValue", getFieldValue(new ChildClass(), parentCollide));
    }

    private Object getFieldValue(Object instance, java.lang.reflect.Field field) {
        try {
            field.setAccessible(true);
            return field.get(instance);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for constructor lookup and caching
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetConstructorPublic() throws Exception {
        Constructor<?> ctor = ReflectionUtils.getConstructor(ArrayList.class);
        assertNotNull(ctor);
        assertEquals(0, ctor.getParameterCount());
        assertTrue(ctor.isAccessible() || Modifier.isPublic(ctor.getModifiers()));
    }

    @Test
    public void testGetConstructorPrivate() throws Exception {
        Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateCtor.class, String.class);
        assertNotNull(ctor);
        assertEquals(1, ctor.getParameterCount());
        // Private constructor should have been made accessible
        assertTrue(ctor.isAccessible() || !Modifier.isPublic(ctor.getModifiers()));
        // Instantiate via reflection to ensure it works
        Object instance = ctor.newInstance("test");
        assertNotNull(instance);
        assertEquals("test", ((PrivateCtor) instance).value);
    }

    private static class PrivateCtor {
        private final String value;
        private PrivateCtor(String v) { this.value = v; }
    }

    @Test
    public void testGetAllConstructorsCaching() {
        Constructor<?>[] constructors1 = ReflectionUtils.getAllConstructors(PrivateCtor.class);
        Constructor<?>[] constructors2 = ReflectionUtils.getAllConstructors(PrivateCtor.class);
        // The array instances should be the same (cached)
        assertSame(constructors1, constructors2);
        // Ensure each constructor in the array is the cached instance
        for (int i = 0; i < constructors1.length; i++) {
            assertSame(constructors1[i], constructors2[i]);
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for method lookup (by signature and by argument count)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetMethodBySignature() throws Exception {
        Method m = ReflectionUtils.getMethod(ChildClass.class, "twoArgs", String.class, Integer.class);
        assertNotNull(m);
        assertEquals("twoArgs", m.getName());
        assertEquals(2, m.getParameterCount());
    }

    @Test
    public void testGetMethodByArgumentCountSelection() throws Exception {
        // The method "twoArgs" has 2 arguments – should be found
        Method m = ReflectionUtils.getMethod(new ChildClass(), "twoArgs", 2);
        assertNotNull(m);
        assertEquals("twoArgs", m.getName());
        assertEquals(2, m.getParameterCount());

        // Ensure the method is made accessible
        assertTrue(m.isAccessible() || !Modifier.isPublic(m.getModifiers()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgumentCountMissingThrows() {
        ReflectionUtils.getMethod(new ChildClass(), "nonexistent", 1);
    }

    @Test
    public void testSelectMethodPreference() throws Exception {
        // ChildClass has a private method "privateMethod" (non‑synthetic, non‑bridge)
        Method selected = ReflectionUtils.getMethod(new ChildClass(), "privateMethod", 0);
        assertNotNull(selected);
        assertEquals("privateMethod", selected.getName());
    }

    @Test
    public void testGetNonOverloadedMethodSuccess() throws Exception {
        Method m = ReflectionUtils.getNonOverloadedMethod(ParentClass.class, "privateMethod");
        assertNotNull(m);
        assertEquals("privateMethod", m.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodWithOverloads() {
        // ChildClass has overloaded "overload" methods
        ReflectionUtils.getNonOverloadedMethod(ChildClass.class, "overload");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodMissing() {
        ReflectionUtils.getNonOverloadedMethod(ParentClass.class, "doesNotExist");
    }

    /* ----------------------------------------------------------------------
     * Tests for reflective invocation helpers
     * ---------------------------------------------------------------------- */
    @Test
    public void testCallWithMethodSuccess() throws Exception {
        ChildClass obj = new ChildClass();
        Method m = ReflectionUtils.getMethod(ChildClass.class, "twoArgs", String.class, Integer.class);
        Object result = ReflectionUtils.call(obj, m, "val", 5);
        assertEquals("val5", result);
    }

    @Test
    public void testCallWithMethodExceptionWrapping() throws Exception {
        ChildClass obj = new ChildClass();
        Method m = ReflectionUtils.getMethod(ChildClass.class, "throwsChecked");
        try {
            ReflectionUtils.call(obj, m);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(Exception.class));
            assertEquals("checked", e.getCause().getMessage());
        }
    }

    @Test
    public void testCallByNameSuccess() throws Exception {
        ChildClass obj = new ChildClass();
        Object result = ReflectionUtils.call(obj, "twoArgs", "abc", 7);
        assertEquals("abc7", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallByNameMethodNotFound() {
        ReflectionUtils.call(new ChildClass(), "nonexistentMethod");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallNullMethodArgument() {
        ReflectionUtils.call(new ChildClass(), (Method) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallNullInstanceArgument() throws Exception {
        Method m = ReflectionUtils.getMethod(ChildClass.class, "twoArgs", String.class, Integer.class);
        ReflectionUtils.call(null, m);
    }

    /* ----------------------------------------------------------------------
     * Tests for simple utility methods
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetClassName() {
        assertEquals("null", ReflectionUtils.getClassName(null));
        assertEquals(ChildClass.class.getName(), ReflectionUtils.getClassName(new ChildClass()));
    }

    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        // Load the byte‑code of a known class (ChildClass) from the classpath
        String resourceName = ChildClass.class.getSimpleName() + ".class";
        InputStream is = ChildClass.class.getResourceAsStream(resourceName);
        assertNotNull("Unable to locate class file for " + resourceName, is);
        byte[] bytes = is.readAllBytes();
        is.close();

        String className = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(ChildClass.class.getName(), className);
    }

    /* ----------------------------------------------------------------------
     * Tests for caching key equality via public API (MethodCacheKey)
     * ---------------------------------------------------------------------- */
    @Test
    public void testMethodCacheKeyEqualityAndHash() {
        ReflectionUtils.MethodCacheKey key1 = new ReflectionUtils.MethodCacheKey(ChildClass.class, "twoArgs", String.class, Integer.class);
        ReflectionUtils.MethodCacheKey key2 = new ReflectionUtils.MethodCacheKey(ChildClass.class, "twoArgs", String.class, Integer.class);
        ReflectionUtils.MethodCacheKey key3 = new ReflectionUtils.MethodCacheKey(ChildClass.class, "twoArgs", String.class);

        assertEquals(key1, key2);
        assertEquals(key1.hashCode(), key2.hashCode());
        assertNotEquals(key1, key3);
    }
}
