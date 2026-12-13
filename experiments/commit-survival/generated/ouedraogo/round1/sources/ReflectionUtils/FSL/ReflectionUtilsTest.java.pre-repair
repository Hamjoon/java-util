package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
import javax.tools.*;
import java.io.*;
import java.net.*;

public class ReflectionUtilsTest {

    /*-------------------------------------------------------------
     *  Helper annotation and classes for annotation tests
     *------------------------------------------------------------*/
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    public @interface TestAnno {
        String value();
    }

    interface IParent {}

    @TestAnno("IChild")
    interface IChild extends IParent {}

    @TestAnno("Super")
    static class SuperClass {
        @TestAnno("superMethod")
        public void superMethod() {}
    }

    @TestAnno("Sub")
    static class SubClass extends SuperClass implements IChild {
        @TestAnno("subMethod")
        public void subMethod() {}

        // overload to test getMethodNoArgs ambiguity
        public void overloaded() {}
        public int overloaded(int x) { return x; }
    }

    /*-------------------------------------------------------------
     *  Helper classes for field tests
     *------------------------------------------------------------*/
    static class FieldBase {
        public int pubBase;
        private String privBase;
        static int staticBase;
        transient long transientBase;
    }

    static class FieldChild extends FieldBase {
        private int dup;          // duplicate name with parent
        private int another;
    }

    static class ParentDup {
        private int dup;
    }

    static class ChildDup extends ParentDup {
        private int dup;
    }

    static class Outer {
        class Inner {
            // compiler will generate a synthetic field named this$0 in the Inner class
            void dummy() {}
        }
    }

    static class ExceptionThrower {
        public void explode() {
            throw new IllegalArgumentException("boom");
        }
    }

    /*-------------------------------------------------------------
     *  Tests for getClassAnnotation()
     *------------------------------------------------------------*/
    @Test
    public void testGetClassAnnotationDirectAndInherited() {
        TestAnno a1 = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertNotNull(a1);
        assertEquals("Sub", a1.value());

        TestAnno a2 = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertSame(a1, a2); // cached result (same instance from annotation)

        // annotation on interface
        TestAnno ia = ReflectionUtils.getClassAnnotation(IChild.class, TestAnno.class);
        assertNotNull(ia);
        assertEquals("IChild", ia.value());

        // inherited from interface via class
        TestAnno ia2 = ReflectionUtils.getClassAnnotation(SubClass.class, TestAnno.class);
        assertEquals("Sub", ia2.value()); // class annotation wins over interface
    }

    @Test
    public void testGetClassAnnotationNotFound() {
        assertNull(ReflectionUtils.getClassAnnotation(String.class, TestAnno.class));
    }

    /*-------------------------------------------------------------
     *  Tests for getMethodAnnotation()
     *------------------------------------------------------------*/
    @Test
    public void testGetMethodAnnotationDirectAndInherited() throws Exception {
        Method superM = SuperClass.class.getMethod("superMethod");
        TestAnno a = ReflectionUtils.getMethodAnnotation(superM, TestAnno.class);
        assertNotNull(a);
        assertEquals("superMethod", a.value());

        Method subM = SubClass.class.getMethod("subMethod");
        TestAnno a2 = ReflectionUtils.getMethodAnnotation(subM, TestAnno.class);
        assertNotNull(a2);
        assertEquals("subMethod", a2.value());

        // inherited method annotation when looking from subclass
        Method inherited = SubClass.class.getMethod("superMethod");
        TestAnno a3 = ReflectionUtils.getMethodAnnotation(inherited, TestAnno.class);
        assertNotNull(a3);
        assertEquals("superMethod", a3.value());
    }

    @Test
    public void testGetMethodAnnotationNotFound() throws Exception {
        Method m = String.class.getMethod("length");
        assertNull(ReflectionUtils.getMethodAnnotation(m, TestAnno.class));
    }

    /*-------------------------------------------------------------
     *  Tests for getMethod(Class, name, types) – caching & failures
     *------------------------------------------------------------*/
    @Test
    public void testGetMethodCacheAndSuccess() throws Exception {
        Method m1 = ReflectionUtils.getMethod(SubClass.class, "subMethod");
        assertNotNull(m1);
        assertEquals("subMethod", m1.getName());

        // second call should hit cache (same instance)
        Method m2 = ReflectionUtils.getMethod(SubClass.class, "subMethod");
        assertSame(m1, m2);
    }

    @Test
    public void testGetMethodNotFoundReturnsNull() {
        Method m = ReflectionUtils.getMethod(String.class, "nonExistingMethod");
        assertNull(m);
    }

    /*-------------------------------------------------------------
     *  Tests for getDeclaredFields & getDeepDeclaredFields
     *------------------------------------------------------------*/
    @Test
    public void testGetDeclaredFieldsFiltersStaticTransient() {
        List<Field> declared = ReflectionUtils.getDeclaredFields(FieldBase.class);
        // staticBase and transientBase should be absent
        Set<String> names = new HashSet<>();
        for (Field f : declared) names.add(f.getName());

        assertTrue(names.contains("pubBase"));
        assertTrue(names.contains("privBase"));
        assertFalse(names.contains("staticBase"));
        assertFalse(names.contains("transientBase"));
    }

    @Test
    public void testGetDeepDeclaredFieldsInheritanceAndSynthetic() {
        Collection<Field> deep = ReflectionUtils.getDeepDeclaredFields(Outer.Inner.class);
        // should contain fields from Inner (none of its own) and from Object, but not the synthetic this$0
        for (Field f : deep) {
            assertFalse("Synthetic this$ field should be filtered", f.getName().startsWith("this$"));
        }
    }

    @Test
    public void testGetDeepDeclaredFieldsCaching() {
        Collection<Field> first = ReflectionUtils.getDeepDeclaredFields(FieldBase.class);
        Collection<Field> second = ReflectionUtils.getDeepDeclaredFields(FieldBase.class);
        assertSame(first, second);
    }

    @Test
    public void testGetDeepDeclaredFieldMapDuplicateNames() {
        Map<String, Field> map = ReflectionUtils.getDeepDeclaredFieldMap(ChildDup.class);
        // simple key 'dup' should map to the field declared in ChildDup (the subclass, because it overwrites)
        assertTrue(map.containsKey("dup"));
        assertEquals(ChildDup.class, map.get("dup").getDeclaringClass());

        // there should also be a qualified key for the parent field
        String qualified = ParentDup.class.getName() + ".dup";
        assertTrue(map.containsKey(qualified));
        assertEquals(ParentDup.class, map.get(qualified).getDeclaringClass());
    }

    /*-------------------------------------------------------------
     *  Tests for call(Object, Method, ...) – normal and error paths
     *------------------------------------------------------------*/
    @Test
    public void testCallMethodSuccess() throws Exception {
        StringBuilder sb = new StringBuilder();
        Method append = StringBuilder.class.getMethod("append", String.class);
        Object result = ReflectionUtils.call(sb, append, "hello");
        assertEquals("hello", result);
        assertEquals("hello", sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallMethodNullMethod() {
        ReflectionUtils.call(new Object(), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallMethodNullBean() throws Exception {
        Method toString = Object.class.getMethod("toString");
        ReflectionUtils.call(null, toString);
    }

    @Test
    public void testCallMethodWrapsInvocationTargetException() throws Exception {
        ExceptionThrower et = new ExceptionThrower();
        Method explode = ExceptionThrower.class.getMethod("explode");
        try {
            ReflectionUtils.call(et, explode);
            fail("Expected RuntimeException");
        } catch (RuntimeException re) {
            assertTrue(re.getCause() instanceof IllegalArgumentException);
            assertEquals("boom", re.getCause().getMessage());
        }
    }

    /*-------------------------------------------------------------
     *  Tests for call(Object, String, args) – method lookup by arg count
     *------------------------------------------------------------*/
    @Test
    public void testCallByNameAndArgCountSuccess() {
        StringBuilder sb = new StringBuilder();
        Object result = ReflectionUtils.call(sb, "append", "world");
        assertEquals("world", result);
        assertEquals("world", sb.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCallByNameMethodNotFound() {
        ReflectionUtils.call(new Object(), "nonExistingMethod");
    }

    /*-------------------------------------------------------------
     *  Tests for getMethod(Object, String, int) – validation and caching
     *------------------------------------------------------------*/
    @Test
    public void testGetMethodByBeanAndArgCount() {
        SubClass obj = new SubClass();
        Method m1 = ReflectionUtils.getMethod(obj, "subMethod", 0);
        assertNotNull(m1);
        assertEquals("subMethod", m1.getName());

        // second call should retrieve same cached instance
        Method m2 = ReflectionUtils.getMethod(obj, "subMethod", 0);
        assertSame(m1, m2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByBeanNullBean() {
        ReflectionUtils.getMethod(null, "any", 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByBeanNullName() {
        ReflectionUtils.getMethod(new Object(), null, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMethodByBeanNotFound() {
        ReflectionUtils.getMethod(new Object(), "doesNotExist", 0);
    }

    /*-------------------------------------------------------------
     *  Tests for getConstructor()
     *------------------------------------------------------------*/
    static class SimpleCtor {
        public SimpleCtor() {}
        public SimpleCtor(String s, int i) {}
    }

    @Test
    public void testGetConstructorSuccess() throws Exception {
        Constructor<?> c = ReflectionUtils.getConstructor(SimpleCtor.class, String.class, int.class);
        assertNotNull(c);
        Object instance = c.newInstance("test", 42);
        assertTrue(instance instanceof SimpleCtor);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetConstructorNotFound() {
        ReflectionUtils.getConstructor(SimpleCtor.class, double.class);
    }

    /*-------------------------------------------------------------
     *  Tests for getNonOverloadedMethod()
     *------------------------------------------------------------*/
    @Test
    public void testGetNonOverloadedMethodSuccess() {
        Method m = ReflectionUtils.getNonOverloadedMethod(SubClass.class, "subMethod");
        assertNotNull(m);
        assertEquals("subMethod", m.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodAmbiguous() {
        // SubClass has overloaded() with two signatures → should throw
        ReflectionUtils.getNonOverloadedMethod(SubClass.class, "overloaded");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodNullClass() {
        ReflectionUtils.getNonOverloadedMethod(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetNonOverloadedMethodNullName() {
        ReflectionUtils.getNonOverloadedMethod(SubClass.class, null);
    }

    /*-------------------------------------------------------------
     *  Tests for getClassLoaderName()
     *------------------------------------------------------------*/
    @Test
    public void testGetClassLoaderNameBootstrap() {
        String name = ReflectionUtils.getClassLoaderName(Object.class);
        assertEquals("bootstrap", name);
    }

    @Test
    public void testGetClassLoaderNameNonBootstrap() {
        String name = ReflectionUtils.getClassLoaderName(ReflectionUtils.class);
        assertNotNull(name);
        assertFalse(name.isEmpty());
        assertNotEquals("bootstrap", name);
    }

    /*-------------------------------------------------------------
     *  Tests for getClassName()
     *------------------------------------------------------------*/
    @Test
    public void testGetClassName() {
        assertEquals("null", ReflectionUtils.getClassName(null));
        assertEquals(String.class.getName(), ReflectionUtils.getClassName("abc"));
    }

    /*-------------------------------------------------------------
     *  Tests for getClassNameFromByteCode()
     *------------------------------------------------------------*/
    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Dynamically compile a simple class and obtain its bytecode
        String className = "com.cedarsoftware.util.DynamicDummy";
        String source = "package com.cedarsoftware.util; public class DynamicDummy { }";

        byte[] byteCode = compileToByteCode(className, source);
        String extracted = ReflectionUtils.getClassNameFromByteCode(byteCode);
        assertEquals(className, extracted);
    }

    // Helper that uses JavaCompiler API to compile source code in‑memory and returns the raw .class bytes.
    private static byte[] compileToByteCode(String fullClassName, String source) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("No Java compiler available (are you running a JRE instead of a JDK?)");
        }
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        StandardJavaFileManager stdFileManager = compiler.getStandardFileManager(diagnostics, null, null);
        try (MemoryJavaFileManager fileManager = new MemoryJavaFileManager(stdFileManager)) {
            JavaFileObject javaFile = new MemorySourceJavaFileObject(fullClassName, source);
            JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, diagnostics, null, null,
                    Collections.singletonList(javaFile));
            Boolean success = task.call();
            if (success == null || !success) {
                StringBuilder sb = new StringBuilder("Compilation failed:");
                for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
                    sb.append("\n").append(d);
                }
                throw new IllegalStateException(sb.toString());
            }
            return fileManager.getClassBytes(fullClassName);
        }
    }

    // In‑memory file manager that stores compiled class bytes.
    static class MemoryJavaFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> implements Closeable {
        private final Map<String, MemoryByteCodeJavaFileObject> classBytes = new HashMap<>();

        MemoryJavaFileManager(StandardJavaFileManager sjfm) {
            super(sjfm);
        }

        @Override
        public JavaFileObject getJavaFileForOutput(Location location, String className,
                                                   JavaFileObject.Kind kind, FileObject sibling) {
            MemoryByteCodeJavaFileObject mbc = new MemoryByteCodeJavaFileObject(className, kind);
            classBytes.put(className, mbc);
            return mbc;
        }

        byte[] getClassBytes(String className) {
            MemoryByteCodeJavaFileObject mbc = classBytes.get(className);
            if (mbc == null) {
                throw new IllegalArgumentException("No compiled bytes for " + className);
            }
            return mbc.getBytes();
        }

        @Override
        public void close() throws IOException {
            super.close();
        }
    }

    // Represents source code in memory.
    static class MemorySourceJavaFileObject extends SimpleJavaFileObject {
        final String code;

        MemorySourceJavaFileObject(String className, String code) {
            super(URI.create("string:///" + className.replace('.', '/') + Kind.SOURCE.extension), Kind.SOURCE);
            this.code = code;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return code;
        }
    }

    // Holds compiled bytecode in memory.
    static class MemoryByteCodeJavaFileObject extends SimpleJavaFileObject {
        private ByteArrayOutputStream baos = new ByteArrayOutputStream();

        MemoryByteCodeJavaFileObject(String name, Kind kind) {
            super(URI.create("byte:///" + name.replace('.', '/') + kind.extension), kind);
        }

        @Override
        public OutputStream openOutputStream() {
            return baos;
        }

        byte[] getBytes() {
            return baos.toByteArray();
        }
    }
}
