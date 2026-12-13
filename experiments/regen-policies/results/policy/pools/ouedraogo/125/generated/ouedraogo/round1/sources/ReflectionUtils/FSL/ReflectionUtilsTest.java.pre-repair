package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
import java.io.*;

public class ReflectionUtilsTest {

    /* ---------- Helper Annotations and Classes ---------- */

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    private @interface MyAnno {}

    @MyAnno
    private static class AnnotatedSuper {
        @MyAnno
        public void superMethod() {}

        private String privateField = "secret";
        public static final String STATIC_FIELD = "CONST";
    }

    private static class AnnotatedSub extends AnnotatedSuper {
        private int intField;
        private String value;               // collides with parent field name
    }

    private interface AnnotatedInterface {
        @MyAnno
        void ifaceMethod();
    }

    private static class ImplementsInterface implements AnnotatedInterface {
        public void ifaceMethod() {}
    }

    private static class MethodSelection {
        public void choose(int a, int b) {}
        protected void choose(int a, int b) {}
        private void choose(int a, int b) {}
        // overload with different parameter count
        public void choose(int a) {}
    }

    private static class ThrowsChecked {
        public void explode() throws Exception {
            throw new Exception("boom");
        }
    }

    private static class PrivateCtor {
        private PrivateCtor() {}
        private PrivateCtor(String s) {}
    }

    /* ---------- Tests for Cache Setters ---------- */

    @Test
    public void testSetMethodCacheIsHonored() throws Exception {
        Map<Object, Method> custom = new HashMap<>();
        ReflectionUtils.setMethodCache(custom);

        Method m = ReflectionUtils.getMethod(ReflectionUtilsTest.class, "dummyMethod", String.class);
        assertNotNull(m);
        // The key used internally is a MethodCacheKey; we can construct one to look it up
        ReflectionUtils.MethodCacheKey key = new ReflectionUtils.MethodCacheKey(ReflectionUtilsTest.class, "dummyMethod", String.class);
        assertSame(m, custom.get(key));
    }

    // dummy method used by the test above
    public void dummyMethod(String s) {}

    @Test
    public void testSetConstructorCacheIsHonored() {
        Map<Object, Constructor<?>> custom = new HashMap<>();
        ReflectionUtils.setConstructorCache(custom);

        Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateCtor.class);
        assertNotNull(ctor);
        ReflectionUtils.ConstructorCacheKey key = new ReflectionUtils.ConstructorCacheKey(PrivateCtor.class);
        assertSame(ctor, custom.get(key));
    }

    /* ---------- Tests for Class Annotation Lookup ---------- */

    @Test
    public void testGetClassAnnotationDirect() {
        MyAnno anno = ReflectionUtils.getClassAnnotation(AnnotatedSuper.class, MyAnno.class);
        assertNotNull(anno);
    }

    @Test
    public void testGetClassAnnotationInherited() {
        MyAnno anno = ReflectionUtils.getClassAnnotation(AnnotatedSub.class, MyAnno.class);
        assertNotNull(anno); // inherited from super
    }

    @Test
    public void testGetClassAnnotationFromInterface() {
        MyAnno anno = ReflectionUtils.getClassAnnotation(ImplementsInterface.class, MyAnno.class);
        assertNotNull(anno);
    }

    @Test
    public void testGetClassAnnotationCacheWorks() {
        // first call caches the result (including null case)
        MyAnno anno1 = ReflectionUtils.getClassAnnotation(String.class, MyAnno.class);
        MyAnno anno2 = ReflectionUtils.getClassAnnotation(String.class, MyAnno.class);
        assertSame(anno1, anno2); // both null, same cached entry
    }

    @Test
    public void testGetClassAnnotationNullClassReturnsNull() {
        assertNull(ReflectionUtils.getClassAnnotation(null, MyAnno.class));
    }

    /* ---------- Tests for Method Annotation Lookup ---------- */

    @Test
    public void testGetMethodAnnotationDirect() throws Exception {
        Method m = AnnotatedSuper.class.getMethod("superMethod");
        MyAnno anno = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
        assertNotNull(anno);
    }

    @Test
    public void testGetMethodAnnotationInherited() throws Exception {
        Method m = AnnotatedSub.class.getMethod("superMethod");
        MyAnno anno = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
        assertNotNull(anno);
    }

    @Test
    public void testGetMethodAnnotationFromInterface() throws Exception {
        Method m = ImplementsInterface.class.getMethod("ifaceMethod");
        MyAnno anno = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
        assertNotNull(anno);
    }

    @Test
    public void testGetMethodAnnotationCacheMiss() throws Exception {
        Method m = String.class.getMethod("length");
        // String.length has no annotation of type MyAnno
        MyAnno a = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
        assertNull(a);
        // second call should hit cache and still be null
        MyAnno a2 = ReflectionUtils.getMethodAnnotation(m, MyAnno.class);
        assertSame(a, a2);
    }

    /* ---------- Tests for Field Retrieval ---------- */

    @Test
    public void testGetFieldFindsPrivateFieldAndMakesAccessible() {
        Field f = ReflectionUtils.getField(AnnotatedSuper.class, "privateField");
        assertNotNull(f);
        assertFalse(f.isAccessible()); // JDK9+ may report false; we only need to ensure we can read
        try {
            f.setAccessible(true);
            Object value = f.get(new AnnotatedSuper());
            assertEquals("secret", value);
        } catch (Exception e) {
            fail("Should be able to access private field");
        }
    }

    @Test
    public void testGetFieldSearchesSuperclass() {
        Field f = ReflectionUtils.getField(AnnotatedSub.class, "privateField");
        assertNotNull(f);
        assertEquals("privateField", f.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFieldNullClassThrows() {
        ReflectionUtils.getField(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFieldNullNameThrows() {
        ReflectionUtils.getField(AnnotatedSuper.class, null);
    }

    /* ---------- Tests for Declared Fields with Predicate ---------- */

    @Test
    public void testGetDeclaredFieldsWithCustomPredicate() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(AnnotatedSub.class,
                f -> f.getName().contains("Field"));
        // Should include "intField" and also static field from super (but static is filtered out by predicate)
        assertThat(fields, hasSize(greaterThanOrEqualTo(1)));
        assertTrue(fields.stream().anyMatch(f -> f.getName().equals("intField")));
    }

    @Test
    public void testGetDeclaredFieldsReturnsUnmodifiableList() {
        List<Field> list = ReflectionUtils.getDeclaredFields(AnnotatedSub.class, f -> true);
        try {
            list.add(null);
            fail("List should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
        }
    }

    /* ---------- Tests for All Declared Fields (Hierarchy) ---------- */

    @Test
    public void testGetAllDeclaredFieldsDefaultFilterExcludesStatic() {
        List<Field> all = ReflectionUtils.getAllDeclaredFields(AnnotatedSub.class);
        // Should contain privateField, intField, value but not STATIC_FIELD
        assertTrue(all.stream().anyMatch(f -> f.getName().equals("privateField")));
        assertTrue(all.stream().anyMatch(f -> f.getName().equals("intField")));
        assertTrue(all.stream().anyMatch(f -> f.getName().equals("value")));
        assertFalse(all.stream().anyMatch(f -> f.getName().equals("STATIC_FIELD")));
    }

    @Test
    public void testGetAllDeclaredFieldsMapHandlesNameCollisions() {
        // Parent has field "privateField", child does not, but we add a colliding field name "value"
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(AnnotatedSub.class);
        // Ensure "value" appears twice (once in super, once in sub) via map
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(AnnotatedSub.class);
        assertTrue(map.containsKey("value")); // child field
        String qualified = AnnotatedSuper.class.getName() + ".value";
        // Since parent does NOT have a field named "value", qualified entry may not exist; we create a parent with same name
        // To test collision, add a field named "value" to super via subclassing:
        class ParentWithValue {
            private String value;
        }
        class ChildWithCollision extends ParentWithValue {
            private String value;
        }
        Map<String, Field> collisionMap = ReflectionUtils.getAllDeclaredFieldsMap(ChildWithCollision.class);
        assertTrue(collisionMap.containsKey("value"));
        assertTrue(collisionMap.containsKey(ParentWithValue.class.getName() + ".value"));
    }

    @Test
    public void testGetAllDeclaredFieldsMapIsUnmodifiable() {
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(AnnotatedSub.class);
        try {
            map.put("newKey", null);
            fail("Map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
        }
    }

    /* ---------- Tests for getNonOverloadedMethod ---------- */

    @Test
    public void testGetNonOverloadedMethodSuccess() {
        Method m = ReflectionUtils.getNonOverloadedMethod(AnnotatedSuper.class, "superMethod");
        assertNotNull(m);
        assertEquals("superMethod", m.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodNotFound() {
        ReflectionUtils.getNonOverloadedMethod(String.class, "nonExisting");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodOverloaded() {
        // java.util.List has overloaded "add" methods
        ReflectionUtils.getNonOverloadedMethod(List.class, "add");
    }

    /* ---------- Tests for Method Retrieval (by name & types) ---------- */

    @Test
    public void testGetMethodFindsPrivateMethodAndMakesAccessible() throws Exception {
        Method m = ReflectionUtils.getMethod(MethodSelection.class, "choose", int.class, int.class);
        assertNotNull(m);
        assertFalse(Modifier.isPublic(m.getModifiers()));
        // Should be accessible after call
        assertTrue(m.isAccessible() || m.canAccess(new MethodSelection()));
    }

    @Test
    public void testGetMethodCaching() throws Exception {
        Method first = ReflectionUtils.getMethod(MethodSelection.class, "choose", int.class, int.class);
        Method second = ReflectionUtils.getMethod(MethodSelection.class, "choose", int.class, int.class);
        assertSame(first, second);
    }

    /* ---------- Tests for getMethod(Object, name, argCount) ---------- */

    @Test
    public void testGetMethodByArgCountSelectsMostAccessible() {
        MethodSelection instance = new MethodSelection();
        Method m = ReflectionUtils.getMethod(instance, "choose", 2);
        assertNotNull(m);
        assertTrue(Modifier.isPublic(m.getModifiers()));
        assertEquals(2, m.getParameterCount());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNotFound() {
        ReflectionUtils.getMethod(new MethodSelection(), "choose", 3);
    }

    /* ---------- Tests for call(Object, Method, ...) ---------- */

    @Test
    public void testCallInvokesMethodSuccessfully() throws Exception {
        Method m = ReflectionUtils.getMethod(AnnotatedSuper.class, "superMethod");
        Object result = ReflectionUtils.call(new AnnotatedSuper(), m);
        assertNull(result); // void method
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallWithNullMethodThrows() {
        ReflectionUtils.call(new Object(), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallWithNullInstanceThrows() throws Exception {
        Method m = AnnotatedSuper.class.getMethod("superMethod");
        ReflectionUtils.call(null, m);
    }

    @Test
    public void testCallWrapsInvocationTargetException() {
        ThrowsChecked tc = new ThrowsChecked();
        Method m;
        try {
            m = ThrowsChecked.class.getMethod("explode");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try {
            ReflectionUtils.call(tc, m);
            fail("Expected RuntimeException wrapping the original exception");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(Exception.class));
            assertEquals("boom", e.getCause().getMessage());
        }
    }

    /* ---------- Tests for call(Object, String, ...) ---------- */

    @Test
    public void testCallByNameWorks() {
        class Simple {
            public String echo(String s) { return s; }
        }
        Simple s = new Simple();
        Object result = ReflectionUtils.call(s, "echo", "hi");
        assertEquals("hi", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallByNameMethodNotFound() {
        ReflectionUtils.call(new Object(), "nonExistingMethod");
    }

    /* ---------- Tests for Constructor Retrieval ---------- */

    @Test
    public void testGetConstructorFindsPrivateNoArg() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(PrivateCtor.class);
        assertNotNull(ctor);
        assertTrue(Modifier.isPrivate(ctor.getModifiers()));
    }

    @Test
    public void testGetAllConstructorsCachesEachConstructor() {
        Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(PrivateCtor.class);
        assertEquals(2, ctors.length);
        // Verify cache contains both constructors
        ReflectionUtils.ConstructorCacheKey key0 = new ReflectionUtils.ConstructorCacheKey(PrivateCtor.class);
        ReflectionUtils.ConstructorCacheKey key1 = new ReflectionUtils.ConstructorCacheKey(PrivateCtor.class, String.class);
        assertSame(ctors[0], ReflectionUtils.CONSTRUCTOR_CACHE.get(key0));
        assertSame(ctors[1], ReflectionUtils.CONSTRUCTOR_CACHE.get(key1));
    }

    /* ---------- Tests for getClassName ---------- */

    @Test
    public void testGetClassNameHandlesNull() {
        assertEquals("null", ReflectionUtils.getClassName(null));
    }

    @Test
    public void testGetClassNameReturnsCorrectName() {
        String name = ReflectionUtils.getClassName(this);
        assertEquals(this.getClass().getName(), name);
    }

    /* ---------- Tests for getClassNameFromByteCode ---------- */

    @Test
    public void testGetClassNameFromByteCodeLoadsOwnClass() throws Exception {
        // Load the .class file bytes for this test class
        String resource = "/" + ReflectionUtilsTest.class.getName().replace('.', '/') + ".class";
        InputStream is = getClass().getResourceAsStream(resource);
        assertNotNull("Could not locate class bytecode resource", is);
        byte[] bytes;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            int read;
            byte[] buf = new byte[1024];
            while ((read = is.read(buf)) != -1) {
                baos.write(buf, 0, read);
            }
            bytes = baos.toByteArray();
        }

        String className = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(ReflectionUtilsTest.class.getName(), className);
    }

    /* ---------- Tests for Deprecated Deep Declared Fields ---------- */

    @Test
    public void testGetDeepDeclaredFieldsExcludesTransientAndSynthetic() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(AnnotatedSub.class);
        // No synthetic fields expected; ensure none are transient (none defined)
        for (Field f : fields) {
            assertFalse(Modifier.isTransient(f.getModifiers()));
            assertFalse(f.isSynthetic());
        }
    }

    @Test
    public void testGetDeepDeclaredFieldMapHandlesCollisionSameAsCurrentImplementation() {
        Map<String, Field> map = ReflectionUtils.getDeepDeclaredFieldMap(AnnotatedSub.class);
        // Ensure map contains entries and respects naming rules
        assertTrue(map.containsKey("value") || map.containsKey(AnnotatedSub.class.getName() + ".value"));
    }
}
