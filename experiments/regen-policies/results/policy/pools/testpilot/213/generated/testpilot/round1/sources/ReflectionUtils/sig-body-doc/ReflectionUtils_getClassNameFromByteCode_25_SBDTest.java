package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.tools.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#getClassNameFromByteCode(byte[])}.
 */
public class ReflectionUtils_getClassNameFromByteCode_25_SBDTest {

    /**
     * Compiles a tiny class in‑memory, extracts its byte‑code and verifies that
     * {@code ReflectionUtils.getClassNameFromByteCode} returns the fully qualified
     * class name.
     */
    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // source code of a simple class
        final String className = "com.example.TestClass";
        final String source = "package com.example; public class TestClass {}";

        // --- in‑memory compilation -------------------------------------------------
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull("JDK compiler not available", compiler);

        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        StandardJavaFileManager stdFileManager = compiler.getStandardFileManager(diagnostics, null, null);
        InMemoryFileManager fileManager = new InMemoryFileManager(stdFileManager);

        JavaFileObject compilationUnit = new InMemorySourceFileObject(className, source);
        JavaCompiler.CompilationTask task = compiler.getTask(
                null, fileManager, diagnostics, null, null, java.util.Collections.singletonList(compilationUnit));

        boolean success = task.call();
        if (!success) {
            StringBuilder sb = new StringBuilder("Compilation failed:\n");
            for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
                sb.append(d).append('\n');
            }
            fail(sb.toString());
        }

        byte[] byteCode = fileManager.getClassBytes(className);
        assertNotNull("Compiled byte code should not be null", byteCode);
        // ---------------------------------------------------------------------------

        // invoke the method under test
        String extractedName = ReflectionUtils.getClassNameFromByteCode(byteCode);

        // verify the result
        assertEquals("The extracted class name must match the compiled class", className, extractedName);
    }

    // -------------------------------------------------------------------------
    // Helper classes for in‑memory compilation
    // -------------------------------------------------------------------------

    /** Simple {@link JavaFileObject} that holds source code in a String. */
    private static class InMemorySourceFileObject extends SimpleJavaFileObject {
        private final String sourceCode;

        InMemorySourceFileObject(String className, String sourceCode) {
            super(URI.create("string:///" + className.replace('.', '/') + Kind.SOURCE.extension), Kind.SOURCE);
            this.sourceCode = sourceCode;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return sourceCode;
        }
    }

    /** {@link JavaFileObject} that captures compiled byte code in a byte array. */
    private static class InMemoryClassFileObject extends SimpleJavaFileObject {
        private final ByteArrayOutputStream bos = new ByteArrayOutputStream();

        InMemoryClassFileObject(String className, Kind kind) {
            super(URI.create("mem:///" + className.replace('.', '/') + kind.extension), kind);
        }

        @Override
        public OutputStream openOutputStream() {
            return bos;
        }

        byte[] getBytes() {
            return bos.toByteArray();
        }
    }

    /** File manager that stores compiled classes in memory. */
    private static class InMemoryFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> {
        private final Map<String, InMemoryClassFileObject> compiledClasses = new HashMap<>();

        InMemoryFileManager(StandardJavaFileManager standardManager) {
            super(standardManager);
        }

        @Override
        public JavaFileObject getJavaFileForOutput(Location location,
                                                   String className,
                                                   JavaFileObject.Kind kind,
                                                   FileObject sibling) {
            InMemoryClassFileObject fileObject = new InMemoryClassFileObject(className, kind);
            compiledClasses.put(className, fileObject);
            return fileObject;
        }

        byte[] getClassBytes(String className) {
            InMemoryClassFileObject fileObject = compiledClasses.get(className);
            return (fileObject == null) ? null : fileObject.getBytes();
        }
    }
}
