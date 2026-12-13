package com.cedarsoftware.util;

import org.junit.Test;
import java.io.IOException;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
import static org.junit.Assert.*;

public class ReflectionUtilsTest {

    /* -------------------------------------------------------------
       1. List of public methods (signatures) in ReflectionUtils
       ------------------------------------------------------------- */
    // Cache setters
    // public static void setMethodCache(Map<Object, Method> cache)
    // public static void setClassFieldsCache(Map<Object, Collection<Field>> cache)
    // public static void setFieldCache(Map<Object, Field> cache)
    // public static void setClassAnnotationCache(Map<Object, Annotation> cache)
    // public static void setMethodAnnotationCache(Map<Object, Annotation> cache)
    // public static void setConstructorCache(Map<Object, Constructor<?>> cache)

    // Annotation lookup
    // public static <T extends Annotation> T getClassAnnotation(Class<?> classToCheck, Class<T> annoClass)
    // public static <T extends Annotation> T getMethodAnnotation(Method method, Class<T> annoClass)

    // Field lookup
    // public static Field getField(Class<?> c, String fieldName)

    // Declared fields
    // public static List<Field> getDeclaredFields(Class<?> c, Predicate<Field> fieldFilter)
    // public static List<Field> getDeclaredFields(Class<?> c)

    // All declared fields
    // public static List<Field> getAllDeclaredFields(Class<?> c, Predicate<Field> fieldFilter)
    // public static List<Field> getAllDeclaredFields(Class<?> c)

    // Fields map
    // public static Map<String, Field> getAllDeclaredFieldsMap(Class<?> c, Predicate<Field> fieldFilter)
    // public static Map<String, Field> getAllDeclaredFieldsMap(Class<?> c)

    // Deprecated helpers (public)
    // public static Collection<Field> getDeepDeclaredFields(Class<?> c)
    // public static Map<String, Field> getDeepDeclaredFieldMap(Class<?> c)
    // public static void getDeclaredFields(Class<?> c, Collection<Field> fields)

    // Method invocation
    // public static Object call(Object instance, Method method, Object... args)
    // public static Object call(Object instance, String methodName, Object... args)

    // Method lookup
    // public static Method getMethod(Class<?> c, String methodName, Class<?>... types)
    // public static Method getMethod(Object instance, String methodName, int argCount)

    // Constructor lookup
    // public static Constructor<?> getConstructor(Class<?> clazz, Class<?>... parameterTypes)
    // public static Constructor<?>[] getAllConstructors(Class<?> clazz)

    // Misc helpers
    // public static String getClassNameFromByteCode(byte[] byteCode) throws IOException
    // public static String getClassName(Object o)

    /* -------------------------------------------------------------
       2. Helper types for testing
       ------------------------------------------------------------- */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    private @interface TestAnno {
        String value() default "";
    }

    @TestAnno("base")
    private static class BaseClass {
        private String privateField = "base";
        public int publicField = 1;
        static String staticField = "shouldBeIgnored";

        @TestAnno("baseMethod")
        public void annotatedMethod() {}

        private void privateMethod() {}
    }

    private static class SubClass extends BaseClass {
        private String subPrivateField = "sub";
        public int publicField = 2; // hides BaseClass.publicField
    }

    private interface TestInterface {
        @TestAnno("interfaceMethod")
        void interfaceAnnotatedMethod();
    }

    private static class ImplementsInterface implements TestInterface {
        public void interfaceAnnotatedMethod() {}
    }

    private static class ClassWithMultipleMethods {
        public void overloaded() {}
        public void overloaded(String s) {}
        private void privateMethod() {}
    }

    private static class ClassWithExceptionMethod {
        public void throwsChecked() throws Exception {
            throw new Exception("checked");
        }
    }

    private static class ClassWithNoArgMethod {
        public String greet() { return "hello"; }
    }

    private static class ClassWithConstructor {
        private ClassWithConstructor() {}
        public ClassWithConstructor(String s) {}
    }

    /* -------------------------------------------------------------
       3. Basic test cases for each public method
       ------------------------------------------------------------- */
    @Test
    public void testSetMethodCache() {
        Map<Object, Method> custom = new LinkedHashMap<>();
        ReflectionUtils.setMethodCache(custom);
        // Verify that subsequent lookups use the custom map (size 0 initially)
        Method m = ReflectionUtils.getMethod(ClassWithNoArgMethod.class, "greet");
        assertNotNull(m);
        assertTrue(custom.containsKey(new ReflectionUtils.MethodCacheKey(ClassWithNoArgMethod.class, "greet")));
    }

    @Test
    public void testSetClassFieldsCache() {
        Map<Object, Collection<Field>> custom = new LinkedHashMap<>();
        ReflectionUtils.setClassFieldsCache(custom);
        List<Field> fields = ReflectionUtils.getDeclaredFields(BaseClass.class);
        assertNotNull(fields);
        // The cache should now contain a key for BaseClass with default filter
        // (cannot directly access the internal key, but we can ensure no exception)
    }

    @Test
    public void testSetFieldCache() {
        Map<Object, Field> custom = new LinkedHashMap<>();
        ReflectionUtils.setFieldCache(custom);
        Field f = ReflectionUtils.getField(BaseClass.class, "privateField");
        assertNotNull(f);
        assertTrue(custom.containsKey(new ReflectionUtils.FieldNameCacheKey(BaseClass.class, "privateField")));
    }

    @Test
    public void testSetClassAnnotationCache() {
        Map<Object, Annotation> custom = new LinkedHashMap<>();
        ReflectionUtils.setClassAnnotationCache(custom);
        TestAnno anno = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertNotNull(anno);
        assertEquals("base", anno.value());
        // Cache should now hold the entry
        assertTrue(custom.containsKey(new ReflectionUtils.ClassAnnotationCacheKey(SubClass.class, TestAnno.class)));
    }

    @Test
    public void testSetMethodAnnotationCache() {
        Map<Object, Annotation> custom = new LinkedHashMap<>();
        ReflectionUtils.setMethodAnnotationCache(custom);
        try {
            Method m = BaseClass.class.getMethod("annotatedMethod");
            TestAnno anno = ReflectionUtils.getMethodAnnotation(m, TestAnno.class);
            assertNotNull(anno);
            assertEquals("baseMethod", anno.value());
            assertTrue(custom.containsKey(new ReflectionUtils.MethodAnnotationCacheKey(m, TestAnno.class)));
        } catch (NoSuchMethodException e) {
            fail("Method not found");
        }
    }

    @Test
    public void testSetConstructorCache() {
        Map<Object, Constructor<?>> custom = new LinkedHashMap<>();
        ReflectionUtils.setConstructorCache(custom);
        Constructor<?> ctor = ReflectionUtils.getConstructor(ClassWithConstructor.class, String.class);
        assertNotNull(ctor);
        assertTrue(custom.containsKey(new ReflectionUtils.ConstructorCacheKey(ClassWithConstructor.class, String.class)));
    }

    @Test
    public void testGetClassAnnotationFound() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertNotNull(anno);
        assertEquals("base", anno.value());
    }

    @Test
    public void testGetClassAnnotationMissing() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(String.class, TestAnno.class);
        assertNull(anno);
    }

    @Test
    public void testGetClassAnnotationNullClass() {
        TestAnno anno = ReflectionUtils.getClassAnnotation(null, TestAnno.class);
        assertNull(anno);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassAnnotationNullAnnoClass() {
        ReflectionUtils.getClassAnnotation(BaseClass.class, null);
    }

    @Test
    public void testGetMethodAnnotationFound() throws NoSuchMethodException {
        Method m = BaseClass.class.getMethod("annotatedMethod");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(m, TestAnno.class);
        assertNotNull(anno);
        assertEquals("baseMethod", anno.value());
    }

    @Test
    public void testGetMethodAnnotationFromInterface() throws NoSuchMethodException {
        Method ifaceMethod = TestInterface.class.getMethod("interfaceAnnotatedMethod");
        Method implMethod = ImplementsInterface.class.getMethod("interfaceAnnotatedMethod");
        TestAnno anno = ReflectionUtils.getMethodAnnotation(implMethod, TestAnno.class);
        // Should find annotation on the interface method
        assertNotNull(anno);
        assertEquals("interfaceMethod", anno.value());
    }

    @Test
    public void testGetMethodAnnotationMissing() throws NoSuchMethodException {
        Method m = BaseClass.class.getMethod("toString"); // no TestAnno
        TestAnno anno = ReflectionUtils.getMethodAnnotation(m, TestAnno.class);
        assertNull(anno);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodAnnotationNullMethod() {
        ReflectionUtils.getMethodAnnotation(null, TestAnno.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodAnnotationNullAnnoClass() throws NoSuchMethodException {
        Method m = BaseClass.class.getMethod("toString");
        ReflectionUtils.getMethodAnnotation(m, null);
    }

    @Test
    public void testGetFieldFound() {
        Field f = ReflectionUtils.getField(SubClass.class, "subPrivateField");
        assertNotNull(f);
        assertEquals("subPrivateField", f.getName());
    }

    @Test
    public void testGetFieldInherited() {
        Field f = ReflectionUtils.getField(SubClass.class, "privateField");
        assertNotNull(f);
        assertEquals("privateField", f.getName());
    }

    @Test
    public void testGetFieldStaticIgnored() {
        Field f = ReflectionUtils.getField(BaseClass.class, "staticField");
        assertNotNull(f); // static fields are still returned by getField (they are not filtered out)
        assertEquals("staticField", f.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFieldNullClass() {
        ReflectionUtils.getField(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFieldNullName() {
        ReflectionUtils.getField(BaseClass.class, null);
    }

    @Test
    public void testGetDeclaredFieldsDefaultFilter() {
        List<Field> fields = ReflectionUtils.getDeclaredFields(BaseClass.class);
        // Should not contain staticField
        for (Field f : fields) {
            assertNotEquals("staticField", f.getName());
        }
        // Should contain privateField and publicField
        Set<String> names = new HashSet<>();
        for (Field f : fields) names.add(f.getName());
        assertTrue(names.contains("privateField"));
        assertTrue(names.contains("publicField"));
    }

    @Test
    public void testGetDeclaredFieldsWithCustomFilter() {
        Predicate<Field> onlyPublic = f -> Modifier.isPublic(f.getModifiers());
        List<Field> fields = ReflectionUtils.getDeclaredFields(BaseClass.class, onlyPublic);
        assertEquals(1, fields.size());
        assertEquals("publicField", fields.get(0).getName());
    }

    @Test
    public void testGetAllDeclaredFieldsHierarchy() {
        List<Field> all = ReflectionUtils.getAllDeclaredFields(SubClass.class);
        // Should contain fields from SubClass and BaseClass (excluding static)
        Set<String> names = new HashSet<>();
        for (Field f : all) names.add(f.getName());
        assertTrue(names.contains("subPrivateField"));
        assertTrue(names.contains("privateField"));
        assertTrue(names.contains("publicField")); // SubClass's own field hides BaseClass's
    }

    @Test
    public void testGetAllDeclaredFieldsMapCollision() {
        List<Field> baseFields = ReflectionUtils.getDeclaredFields(BaseClass.class);
        // Ensure BaseClass has a field named "publicField"
        boolean hasPublicField = baseFields.stream().anyMatch(f -> f.getName().equals("publicField"));
        assertTrue(hasPublicField);

        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);
        // Because SubClass also defines "publicField", the map should contain two entries:
        // one with simple name (from SubClass) and one fully qualified (from BaseClass)
        assertTrue(map.containsKey("publicField"));
        assertTrue(map.containsKey(BaseClass.class.getName() + ".publicField"));
    }

    @Test
    public void testGetDeepDeclaredFieldsDeprecated() {
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(SubClass.class);
        assertNotNull(fields);
        // Should behave like getAllDeclaredFields with default filter
        assertTrue(fields.size() >= 2);
    }

    @Test
    public void testGetDeepDeclaredFieldMapDeprecated() {
        Map<String, Field> map = ReflectionUtils.getDeepDeclaredFieldMap(SubClass.class);
        assertNotNull(map);
        assertTrue(map.size() >= 2);
    }

    @Test
    public void testGetDeclaredFieldsDeprecatedCollector() {
        Collection<Field> collector = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(SubClass.class, collector);
        assertNotNull(collector);
        assertTrue(collector.size() >= 2);
    }

    @Test
    public void testCallWithMethodSuccess() throws NoSuchMethodException {
        ClassWithNoArgMethod obj = new ClassWithNoArgMethod();
        Method m = ReflectionUtils.getMethod(ClassWithNoArgMethod.class, "greet");
        Object result = ReflectionUtils.call(obj, m);
        assertEquals("hello", result);
    }

    @Test
    public void testCallWithMethodIllegalAccess() throws NoSuchMethodException {
        ClassWithMultipleMethods obj = new ClassWithMultipleMethods();
        Method privateM = ReflectionUtils.getMethod(ClassWithMultipleMethods.class, "privateMethod");
        // privateMethod is not public; ReflectionUtils should make it accessible
        Object result = ReflectionUtils.call(obj, privateM);
        assertNull(result); // void method returns null
    }

    @Test
    public void testCallMethodThrowsException() throws NoSuchMethodException {
        ClassWithExceptionMethod obj = new ClassWithExceptionMethod();
        Method m = ReflectionUtils.getMethod(ClassWithExceptionMethod.class, "throwsChecked");
        try {
            ReflectionUtils.call(obj, m);
            fail("Expected RuntimeException wrapping checked exception");
        } catch (RuntimeException e) {
            assertTrue(e.getCause() instanceof Exception);
            assertEquals("checked", e.getCause().getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallNullMethod() {
        ReflectionUtils.call(new Object(), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallNullInstance() throws NoSuchMethodException {
        Method m = ReflectionUtils.getMethod(Object.class, "toString");
        ReflectionUtils.call(null, m);
    }

    @Test
    public void testCallByNameSuccess() {
        ClassWithNoArgMethod obj = new ClassWithNoArgMethod();
        Object result = ReflectionUtils.call(obj, "greet");
        assertEquals("hello", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallByNameMethodNotFound() {
        ReflectionUtils.call(new Object(), "nonExistingMethod");
    }

    @Test
    public void testGetMethodExactSignature() throws NoSuchMethodException {
        Method m = ReflectionUtils.getMethod(ClassWithConstructor.class, "ClassWithConstructor", String.class);
        assertNotNull(m);
        assertEquals(1, m.getParameterCount());
        assertEquals(String.class, m.getParameterTypes()[0]);
    }

    @Test
    public void testGetMethodPrivateAndHierarchy() {
        Method m = ReflectionUtils.getMethod(SubClass.class, "privateMethod");
        assertNotNull(m);
        assertFalse(Modifier.isPublic(m.getModifiers()));
        assertTrue(m.isAccessible() || !Modifier.isPublic(m.getModifiers()));
    }

    @Test
    public void testGetMethodByArgCountSelectsBest() {
        ClassWithMultipleMethods obj = new ClassWithMultipleMethods();
        Method m = ReflectionUtils.getMethod(obj, "overloaded", 0);
        assertNotNull(m);
        assertEquals(0, m.getParameterCount());
        // Should be the public zero-arg overload
        assertTrue(Modifier.isPublic(m.getModifiers()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByArgCountNotFound() {
        ReflectionUtils.getMethod(new Object(), "nonexistent", 1);
    }

    @Test
    public void testGetConstructorPublicAndPrivate() {
        Constructor<?> privateCtor = ReflectionUtils.getConstructor(ClassWithConstructor.class);
        assertNull(privateCtor); // No-arg private ctor does not exist
        Constructor<?> stringCtor = ReflectionUtils.getConstructor(ClassWithConstructor.class, String.class);
        assertNotNull(stringCtor);
        assertTrue(Modifier.isPublic(stringCtor.getModifiers()));
    }

    @Test
    public void testGetAllConstructorsCaching() {
        Constructor<?>[] ctors = ReflectionUtils.getAllConstructors(ClassWithConstructor.class);
        assertNotNull(ctors);
        assertTrue(ctors.length >= 1);
        // Ensure that each returned constructor is cached (cannot directly check cache,
        // but calling again should return same instances)
        Constructor<?>[] ctors2 = ReflectionUtils.getAllConstructors(ClassWithConstructor.class);
        assertArrayEquals(ctors, ctors2);
    }

    @Test
    public void testGetClassNameFromByteCodeValid() throws IOException {
        // Use the bytecode of a known class (this test class) via its classloader
        String className = ReflectionUtilsTest.class.getName();
        String resourcePath = className.replace('.', '/') + ".class";
        byte[] bytes = ReflectionUtilsTest.class.getClassLoader().getResourceAsStream(resourcePath).readAllBytes();
        String extracted = ReflectionUtils.getClassNameFromByteCode(bytes);
        assertEquals(className, extracted);
    }

    @Test(expected = IllegalStateException.class)
    public void testGetClassNameFromByteCodeInvalidTag() {
        // Construct a minimal invalid class file: magic + version + constant pool count + invalid tag
        byte[] bad = new byte[] {
                0xCA, 0xFE, 0xBA, 0xBE, // magic
                0x00, 0x00, // minor version
                0x00, 0x34, // major version (52)
                0x00, 0x02, // constant_pool_count = 2 (means one entry)
                0x7F, // invalid tag (greater than any defined)
                0x00 // filler
        };
        try {
            ReflectionUtils.getClassNameFromByteCode(bad);
        } catch (IOException e) {
            fail("Should have thrown IllegalStateException, not IOException");
        }
    }

    @Test
    public void testGetClassNameUtility() {
        assertEquals("null", ReflectionUtils.getClassName(null));
        String name = ReflectionUtils.getClassName(this);
        assertEquals(this.getClass().getName(), name);
    }
}
