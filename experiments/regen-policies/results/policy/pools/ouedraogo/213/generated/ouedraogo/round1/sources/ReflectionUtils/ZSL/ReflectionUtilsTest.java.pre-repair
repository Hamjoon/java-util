package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtilsTest {

    /*--------------------------------------------------------------------
     *  Helper types for the tests
     *--------------------------------------------------------------------*/

    // Simple annotation used for class and method tests
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    private @interface TestAnno { }

    // -----------------------------------------------------------------
    //  Classes for annotation inheritance tests
    // -----------------------------------------------------------------
    @TestAnno
    private static class AnnotatedParent { }

    private static class AnnotatedChild extends AnnotatedParent { }

    private interface AnnotatedInterface {
        @TestAnno
        void annotatedMethod();
    }

    private static class InterfaceImpl implements AnnotatedInterface {
        public void annotatedMethod() { }
    }

    // -----------------------------------------------------------------
    //  Classes for field related tests
    // -----------------------------------------------------------------
    private static class SuperFieldClass {
        private int parentField;
        private static int staticParentField;
    }

    private static class SubFieldClass extends SuperFieldClass {
        private String childField;
    }

    private static class CollisionParent {
        private int value;
    }

    private static class CollisionChild extends CollisionParent {
        private int value; // hides parent field
    }

    // -----------------------------------------------------------------
    //  Classes for method selection tests
    // -----------------------------------------------------------------
    private static class MethodSelection {
        public void foo() { }
        protected void foo(int i) { }
        private void foo(String s) { }
    }

    // -----------------------------------------------------------------
    //  Classes for constructor ordering tests
    // -----------------------------------------------------------------
    private static class ConstructorOrder {
        public ConstructorOrder() { }
        protected ConstructorOrder(int a) { }
        ConstructorOrder(String s) { }
        private ConstructorOrder(double d) { }
    }

    // -----------------------------------------------------------------
    //  Class used for getNonOverloadedMethod tests
    // -----------------------------------------------------------------
    private static class SingleMethod {
        public String greet() { return "hello"; }
    }

    private static class OverloadedMethods {
        public void doIt() { }
        public void doIt(String s) { }
    }

    // -----------------------------------------------------------------
    //  Class used for call(Object, Method) tests
    // -----------------------------------------------------------------
    private static class CallTarget {
        public String echo(String s) { return s; }

        public void explode() throws Exception { throw new Exception("boom"); }
    }

    // -----------------------------------------------------------------
    //  Dummy class for byte‑code name extraction test
    // -----------------------------------------------------------------
    private static class DummyClass { }

    // -----------------------------------------------------------------
    //  System property handling for isJavaCompilerAvailable()
    // -----------------------------------------------------------------
    private static final String FORCE_JRE_PROP = "java.util.force.jre";

    private String originalForceJre;

    @Before
    public void saveSystemProperty() {
        originalForceJre = System.getProperty(FORCE_JRE_PROP);
    }

    @After
    public void restoreSystemProperty() {
        if (originalForceJre != null) {
            System.setProperty(FORCE_JRE_PROP, originalForceJre);
        } else {
            System.clearProperty(FORCE_JRE_PROP);
        }
    }

    /*--------------------------------------------------------------------
     *  Cache‑replacement tests
     *--------------------------------------------------------------------*/

    @Test
    public void testSetMethodCacheReplacesCache() throws Exception {
        Map<Object, Method> custom = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodCache(custom);

        Field field = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Method>> ref = (AtomicReference<Map<Object, Method>>) field.get(null);
        assertSame("Custom cache should be stored in METHOD_CACHE", custom, ref.get());

        // trigger a lookup to ensure the custom map is used
        Method m = ReflectionUtils.getMethod(String.class, "length");
        assertNotNull(m);
        assertTrue(custom.containsKey(m)); // key type is internal, but map will contain something
    }

    @Test
    public void testSetClassFieldsCacheReplacesCache() throws Exception {
        Map<Object, Collection<Field>> custom = new ConcurrentHashMap<>();
        ReflectionUtils.setClassFieldsCache(custom);

        Field f = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Collection<Field>>> ref = (AtomicReference<Map<Object, Collection<Field>>>) f.get(null);
        assertSame(custom, ref.get());
    }

    @Test
    public void testSetFieldCacheReplacesCache() throws Exception {
        Map<Object, Field> custom = new ConcurrentHashMap<>();
        ReflectionUtils.setFieldCache(custom);

        Field f = ReflectionUtils.class.getDeclaredField("FIELD_NAME_CACHE");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Field>> ref = (AtomicReference<Map<Object, Field>>) f.get(null);
        assertSame(custom, ref.get());
    }

    @Test
    public void testSetClassAnnotationCacheReplacesCache() throws Exception {
        Map<Object, Annotation> custom = new ConcurrentHashMap<>();
        ReflectionUtils.setClassAnnotationCache(custom);

        Field f = ReflectionUtils.class.getDeclaredField("CLASS_ANNOTATION_CACHE");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Annotation>> ref = (AtomicReference<Map<Object, Annotation>>) f.get(null);
        assertSame(custom, ref.get());
    }

    @Test
    public void testSetMethodAnnotationCacheReplacesCache() throws Exception {
        Map<Object, Annotation> custom = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodAnnotationCache(custom);

        Field f = ReflectionUtils.class.getDeclaredField("METHOD_ANNOTATION_CACHE");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Annotation>> ref = (AtomicReference<Map<Object, Annotation>>) f.get(null);
        assertSame(custom, ref.get());
    }

    @Test
    public void testSetConstructorCacheReplacesCache() throws Exception {
        Map<Object, Constructor<?>> custom = new ConcurrentHashMap<>();
        ReflectionUtils.setConstructorCache(custom);

        Field f = ReflectionUtils.class.getDeclaredField("CONSTRUCTOR_CACHE");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Constructor<?>>> ref = (AtomicReference<Map<Object, Constructor<?>>>) f.get(null);
        assertSame(custom, ref.get());
    }

    @Test
    public void testSetSortedConstructorsCacheReplacesCache() throws Exception {
        Map<Object, Constructor<?>[]> custom = new ConcurrentHashMap<>();
        ReflectionUtils.setSortedConstructorsCache(custom);

        Field f = ReflectionUtils.class.getDeclaredField("SORTED_CONSTRUCTORS_CACHE");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Constructor<?>[]>> ref = (AtomicReference<Map<Object, Constructor<?>[]>>) f.get(null);
        assertSame(custom, ref.get());
    }

    /*--------------------------------------------------------------------
     *  Annotation lookup tests
     *--------------------------------------------------------------------*/

    @Test
    public void testGetClassAnnotationInherited() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(AnnotatedChild.class, TestAnno.class);
        assertNotNull("Annotation should be inherited from parent", anno);
        // second call should hit the cache – same instance
        TestAnno anno2 = ReflectionUtils.getClassAnnotation(AnnotatedChild.class, TestAnno.class);
        assertSame("Cached annotation instance should be reused", anno, anno2);
    }

    @Test
    public void testGetClassAnnotationReturnsNullWhenMissing() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(String.class, TestAnno.class);
        assertNull(anno);
    }

    @Test
    public void testGetMethodAnnotationFromInterface() throws Exception {
        Method ifaceMethod = AnnotatedInterface.class.getMethod("annotatedMethod");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(ifaceMethod, TestAnno.class);
        assertNotNull(anno);

        // The implementation does not redeclare the annotation – should still be found
        Method implMethod = InterfaceImpl.class.getMethod("annotatedMethod");
        TestAnno anno2 = ReflectionUtils.getMethodAnnotation(implMethod, TestAnno.class);
        assertNotNull(anno2);
        assertSame(anno, anno2);
    }

    @Test
    public void testGetMethodAnnotationReturnsNullWhenMissing() throws Exception {
        Method m = String.class.getMethod("length");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(m, TestAnno.class);
        assertNull(anno);
    }

    /*--------------------------------------------------------------------
     *  Field lookup tests
     *--------------------------------------------------------------------*/

    @Test
    public void testGetFieldFindsDeclaredAndInheritedField() {
        Field f = ReflectionUtils.getField(SubFieldClass.class, "parentField");
        assertNotNull(f);
        assertEquals("parentField", f.getName());

        // second call should return the cached Field instance
        Field f2 = ReflectionUtils.getField(SubFieldClass.class, "parentField");
        assertSame(f, f2);
    }

    @Test
    public void testGetFieldReturnsNullWhenNotFound() {
        Field f = ReflectionUtils.getField(String.class, "nonExistent");
        assertNull(f);
    }

    @Test
    public void testGetDeclaredFieldsWithCustomFilter() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(SubFieldClass.class, f -> !Modifier.isStatic(f.getModifiers()));
        assertTrue(fields.stream().anyMatch(f -> f.getName().equals("childField")));
        assertTrue(fields.stream().anyMatch(f -> f.getName().equals("parentField")));
        // static fields should be filtered out
        assertFalse(fields.stream().anyMatch(Modifier::isStatic));
    }

    @Test
    public void testGetAllDeclaredFieldsDefaultFilterExcludesStatic() {
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubFieldClass.class);
        assertTrue(fields.stream().anyMatch(f -> f.getName().equals("childField")));
        assertTrue(fields.stream().anyMatch(f -> f.getName().equals("parentField")));
        assertFalse(fields.stream().anyMatch(Modifier::isStatic));
    }

    @Test
    public void testGetAllDeclaredFieldsMapCollisionResolution() {
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(CollisionChild.class);
        // child field should win the simple name
        Field childField = map.get("value");
        assertNotNull(childField);
        assertEquals(CollisionChild.class, childField.getDeclaringClass());

        // parent field should be stored under fully qualified name
        String fqName = CollisionParent.class.getName() + ".value";
        Field parentField = map.get(fqName);
        assertNotNull(parentField);
        assertEquals(CollisionParent.class, parentField.getDeclaringClass());
    }

    @Test
    public void testDeprecatedDeepDeclaredFieldsBehaveAsExpected() {
        // The deprecated method simply forwards to the new implementation with extra filters.
        Collection<Field> deep = ReflectionUtils.getDeepDeclaredFields(CollisionChild.class);
        assertNotNull(deep);
        // Ensure that the collection contains the child field (the parent field is filtered out by the extra criteria)
        assertTrue(deep.stream().anyMatch(f -> f.getName().equals("value") && f.getDeclaringClass() == CollisionChild.class));
    }

    @Test
    public void testDeprecatedDeepDeclaredFieldMapBehaveAsExpected() {
        Map<String, Field> map = ReflectionUtils.getDeepDeclaredFieldMap(CollisionChild.class);
        assertNotNull(map);
        assertTrue(map.containsKey("value"));
        assertEquals(CollisionChild.class, map.get("value").getDeclaringClass());
    }

    /*--------------------------------------------------------------------
     *  Method lookup tests
     *--------------------------------------------------------------------*/

    @Test
    public void testGetMethodFindsPrivateMethodAndMakesAccessible() throws Exception {
        Method m = ReflectionUtils.getMethod(MethodSelection.class, "foo", String.class);
        assertNotNull(m);
        assertTrue("Method should be accessible after lookup", m.isAccessible());
    }

    @Test
    public void testGetMethodByNameAndArgCountSelectsMostAccessible() {
        MethodSelection obj = new MethodSelection();
        Method m = ReflectionUtils.getMethod(obj, "foo", 1);
        assertNotNull(m);
        // Expect the protected int version (more accessible than private)
        assertEquals(1, m.getParameterCount());
        assertEquals(int.class, m.getParameterTypes()[0]);
        assertTrue(Modifier.isProtected(m.getModifiers()));
    }

    @Test
    public void testGetNonOverloadedMethodSuccess() throws Exception {
        Method m = ReflectionUtils.getNonOverloadedMethod(SingleMethod.class, "greet");
        assertNotNull(m);
        assertEquals("greet", m.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodFailsWhenOverloaded() throws Exception {
        ReflectionUtils.getNonOverloadedMethod(OverloadedMethods.class, "doIt");
    }

    /*--------------------------------------------------------------------
     *  Call (reflection invocation) tests
     *--------------------------------------------------------------------*/

    @Test
    public void testCallWithMethodObject() throws Exception {
        CallTarget target = new CallTarget();
        Method m = ReflectionUtils.getMethod(CallTarget.class, "echo", String.class);
        Object result = ReflectionUtils.call(target, m, "test");
        assertEquals("test", result);
    }

    @Test
    public void testCallWithMethodObjectPropagatesExceptionAsRuntimeException() throws Exception {
        CallTarget target = new CallTarget();
        Method m = ReflectionUtils.getMethod(CallTarget.class, "explode");
        try {
            ReflectionUtils.call(target, m);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertTrue(e.getCause() instanceof Exception);
            assertEquals("boom", e.getCause().getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallWithNullMethodThrows() {
        ReflectionUtils.call(new Object(), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallWithNullInstanceThrows() throws Exception {
        Method m = String.class.getMethod("length");
        ReflectionUtils.call(null, m);
    }

    @Test
    public void testCallByNameUsesCachedMethodLookup() {
        CallTarget target = new CallTarget();
        Object result = ReflectionUtils.call(target, "echo", "hello");
        assertEquals("hello", result);
    }

    /*--------------------------------------------------------------------
     *  Constructor lookup tests
     *--------------------------------------------------------------------*/

    @Test
    public void testGetConstructorFindsPrivateConstructor() {
        Constructor<?> ctor = ReflectionUtils.getConstructor(ConstructorOrder.class, double.class);
        assertNotNull(ctor);
        assertTrue(ctor.isAccessible());
        assertEquals(double.class, ctor.getParameterTypes()[0]);
    }

    @Test
    public void testGetAllConstructorsOrdering() {
        Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(ConstructorOrder.class);
        assertNotNull(ctors);
        assertTrue(ctors.length >= 4);

        // Expected order: public, protected, package (default), private
        int[] expectedModifiers = {
                Modifier.PUBLIC,
                Modifier.PROTECTED,
                0, // package‑private has no modifier bits set
                Modifier.PRIVATE
        };
        for (int i = 0; i < expectedModifiers.length && i < ctors.length; i++) {
            int actual = ctors[i].getModifiers() & (Modifier.PUBLIC | Modifier.PROTECTED | Modifier.PRIVATE);
            assertEquals("Constructor at position " + i + " should have correct accessibility",
                    expectedModifiers[i], actual);
        }

        // Within same accessibility, more parameters first – verify for public (only one public ctor with 0 params)
        // For protected (only one with 1 param) – okay.
    }

    /*--------------------------------------------------------------------
     *  Miscellaneous utility tests
     *--------------------------------------------------------------------*/

    @Test
    public void testGetNonNullClassName() {
        assertEquals("java.lang.String", ReflectionUtils.getClassName("test"));
    }

    @Test
    public void testGetNullClassName() {
        assertEquals("null", ReflectionUtils.getClassName(null));
    }

    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        // Load the compiled byte‑code of the inner DummyClass
        String resource = DummyClass.class.getName().replace('.', '/') + ".class";
        byte[] bytes;
        try (java.io.InputStream is = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull("Unable to locate class file for DummyClass", is);
            bytes = is.readAllBytes();
        }

        String className = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(DummyClass.class.getName(), className);
    }

    @Test
    public void testIsJavaCompilerAvailableRespectsForceJreProperty() {
        // Force JRE mode – should return false regardless of actual environment
        System.setProperty(FORCE_JRE_PROP, "true");
        assertFalse("Forced JRE should make compiler unavailable", ReflectionUtils.isJavaCompilerAvailable());

        // Remove the override and rely on the real environment
        System.clearProperty(FORCE_JRE_PROP);
        // The result may be true or false depending on the runtime; we only assert that the method does not throw
        ReflectionUtils.isJavaCompilerAvailable();
    }
}
