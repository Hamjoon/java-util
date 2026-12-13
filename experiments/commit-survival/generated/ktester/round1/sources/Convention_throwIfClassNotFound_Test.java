package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfClassNotFound_Test {

    /**
     * Mocked static version of {@link ClassUtilities}.
     */
    private MockedStatic<ClassUtilities> classUtilitiesMock;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh mock for every test to avoid cross‑test interference.
        classUtilitiesMock = mockStatic(ClassUtilities.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock; otherwise Mockito would keep the stub active.
        if (classUtilitiesMock != null) {
            classUtilitiesMock.close();
        }
    }

    @Test
    void testThrowIfClassNotFound_whenClassIsNotFound_throwsException() {
        // Arrange: simulate ClassUtilities.forName returning null.
        String unknownClass = "com.example.DoesNotExist";
        ClassLoader loader = Convention_throwIfClassNotFound_Test.class.getClassLoader();
        classUtilitiesMock.when(() -> ClassUtilities.forName(unknownClass, loader)).thenReturn(null);
        // Act / Assert
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(unknownClass, loader)).withMessageContaining("Unknown class");
    }

    @Test
    void testThrowIfClassNotFound_whenClassIsFound_doesNotThrowException() {
        // Arrange: simulate ClassUtilities.forName returning a concrete class.
        String knownClass = "java.lang.String";
        ClassLoader loader = Convention_throwIfClassNotFound_Test.class.getClassLoader();
        classUtilitiesMock.when(() -> ClassUtilities.forName(knownClass, loader)).thenReturn(String.class);
        // Act / Assert
        assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound(knownClass, loader));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testThrowIfClassNotFound_whenClassNameIsNullOrEmpty(String fqName) {
        // No need to mock ClassUtilities here – the method will fail before it is called.
        ClassLoader loader = Convention_throwIfClassNotFound_Test.class.getClassLoader();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(fqName, loader)).withMessageContaining("fully qualified ClassName cannot be null or empty");
    }

    @Test
    void testThrowIfClassNotFound_whenClassLoaderIsNull_throwsException() {
        // Arrange a valid class name; the loader is deliberately null.
        String className = "java.lang.String";
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(className, null)).withMessageContaining("loader cannot be null");
    }

    @Test
    void testThrowIfClassNotFound_whenClassNameIsWhitespaceOnly_throwsException() {
        // "   " is not considered empty, so the method proceeds to ClassUtilities.forName.
        String className = "   ";
        ClassLoader loader = Convention_throwIfClassNotFound_Test.class.getClassLoader();
        classUtilitiesMock.when(() -> ClassUtilities.forName(className, loader)).thenReturn(null);
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(className, loader)).withMessage("Unknown class:    was not found.");
    }

    @Test
    void testThrowIfClassNotFound_whenPrimitiveClassName_throwsException() {
        // Primitive type names are not valid fully qualified class names.
        String className = "int";
        ClassLoader loader = Convention_throwIfClassNotFound_Test.class.getClassLoader();
        classUtilitiesMock.when(() -> ClassUtilities.forName(className, loader)).thenReturn(null);
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(className, loader)).withMessage("Unknown class: int was not found.");
    }

    @Test
    void testThrowIfClassNotFound_whenInnerClassSpecifiedWithDollar_isFound() {
        // Inner class using '$' syntax should be located successfully.
        String className = "java.util.Map$Entry";
        ClassLoader loader = Convention_throwIfClassNotFound_Test.class.getClassLoader();
        classUtilitiesMock.when(() -> ClassUtilities.forName(className, loader)).thenReturn(java.util.Map.Entry.class);
        assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound(className, loader));
    }

    @Test
    void testThrowIfClassNotFound_whenClassNameHasLeadingTrailingSpaces_throwsException() {
        // Spaces make the name invalid for Class.forName; lookup fails.
        String className = " java.lang.String ";
        ClassLoader loader = Convention_throwIfClassNotFound_Test.class.getClassLoader();
        classUtilitiesMock.when(() -> ClassUtilities.forName(className, loader)).thenReturn(null);
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(className, loader)).withMessage("Unknown class:  java.lang.String  was not found.");
    }

    @Test
    void testThrowIfClassNotFound_withContextClassLoader_classExists_noException() {
        // Use a non‑system but valid ClassLoader (the context class loader).
        String className = "java.util.ArrayList";
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        classUtilitiesMock.when(() -> ClassUtilities.forName(className, loader)).thenReturn(java.util.ArrayList.class);
        assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound(className, loader));
    }

    @Test
    void testThrowIfClassNotFound_whenClassLoaderThrowsSecurityException_propagates() {
        // Simulate ClassUtilities.forName throwing a SecurityException.
        String className = "java.lang.String";
        ClassLoader loader = mock(ClassLoader.class, "MockClassLoaderThrowsSecurityException");
        classUtilitiesMock.when(() -> ClassUtilities.forName(className, loader)).thenThrow(new SecurityException("access denied"));
        assertThatExceptionOfType(SecurityException.class).isThrownBy(() -> Convention.throwIfClassNotFound(className, loader)).withMessage("access denied");
    }

    @Test
    void testThrowIfClassNotFound_whenClassLoaderThrowsRuntimeException_propagates() {
        // Simulate ClassUtilities.forName throwing a generic RuntimeException.
        String className = "java.lang.String";
        ClassLoader loader = mock(ClassLoader.class, "MockClassLoaderThrowsRuntimeException");
        classUtilitiesMock.when(() -> ClassUtilities.forName(className, loader)).thenThrow(new RuntimeException("unexpected error"));
        assertThatExceptionOfType(RuntimeException.class).isThrownBy(() -> Convention.throwIfClassNotFound(className, loader)).withMessage("unexpected error");
    }
}