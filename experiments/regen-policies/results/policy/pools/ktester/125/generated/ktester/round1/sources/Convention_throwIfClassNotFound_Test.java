package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfClassNotFound_Test {

    @Test
    void testThrowIfClassNotFound_whenClassIsNotFound_throwsException() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("non.existent.FooBar", Convention_throwIfClassNotFound_Test.class.getClassLoader())).withMessageContaining("Unknown class");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testThrowIfClassNotFound_whenClassNameIsNullOrEmpty_throwsException(String fqName) {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(fqName, Convention_throwIfClassNotFound_Test.class.getClassLoader())).withMessageContaining("fully qualified ClassName cannot be null or empty");
    }

    @Test
    void testThrowIfClassNotFound_whenClassLoaderIsNull_throwsException() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", null)).withMessageContaining("loader cannot be null");
    }

    @Test
    void testThrowIfClassNotFound_withValidClassName_andNonNullClassLoader_doesNotThrowException() {
        assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", Convention_throwIfClassNotFound_Test.class.getClassLoader()));
    }

    /* --------------------------------------------------------------
     *  1. Valid class found – no exception
     * -------------------------------------------------------------- */
    @Test
    void testValidClassFound_noException() {
        // Arrange
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.forName("java.lang.String", mockClassLoader)).thenReturn(String.class);
            // Act / Assert
            assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", mockClassLoader));
        }
    }

    /* --------------------------------------------------------------
     *  2. Null or empty class name – IllegalArgumentException
     * -------------------------------------------------------------- */
    @ParameterizedTest
    @NullAndEmptySource
    void testClassNameNullOrEmpty_throwsException(String fqName) {
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(fqName, mockClassLoader)).withMessageContaining("fully qualified ClassName cannot be null or empty");
    }

    /* --------------------------------------------------------------
     *  3. Null loader – IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void testLoaderNull_throwsException() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", null)).withMessageContaining("loader cannot be null");
    }

    /* --------------------------------------------------------------
     *  4. Class not found – IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void testClassNotFound_throwsException() {
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.forName("com.example.NonExistent", mockClassLoader)).thenReturn(null);
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("com.example.NonExistent", mockClassLoader)).withMessageContaining("Unknown class: com.example.NonExistent was not found.");
        }
    }

    /* --------------------------------------------------------------
     *  5. Whitespace class name – class not found
     * -------------------------------------------------------------- */
    @Test
    void testWhitespaceClassName_classNotFound() {
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        String whitespace = "   ";
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.forName(whitespace, mockClassLoader)).thenReturn(null);
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(whitespace, mockClassLoader)).withMessageContaining("Unknown class:    was not found.");
        }
    }

    /* --------------------------------------------------------------
     *  6. Valid array class name – no exception
     * -------------------------------------------------------------- */
    @Test
    void testArrayClassName_noException() {
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        String arrayDescriptor = "[Ljava.lang.String;";
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.forName(arrayDescriptor, mockClassLoader)).thenReturn(String[].class);
            assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound(arrayDescriptor, mockClassLoader));
        }
    }

    /* --------------------------------------------------------------
     *  7. Valid inner class name – no exception
     * -------------------------------------------------------------- */
    @Test
    void testInnerClassName_noException() {
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        String innerName = "java.util.Map$Entry";
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.forName(innerName, mockClassLoader)).thenReturn(Map.Entry.class);
            assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound(innerName, mockClassLoader));
        }
    }

    /* --------------------------------------------------------------
     *  8. Both arguments null – prioritize class name validation
     * -------------------------------------------------------------- */
    @Test
    void testBothNull_prioritizeClassNameValidation() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(null, null)).withMessageContaining("fully qualified ClassName cannot be null or empty");
    }

    /* --------------------------------------------------------------
     *  9. ClassUtilities.forName throws RuntimeException – propagate
     * -------------------------------------------------------------- */
    @Test
    void testForNameThrowsRuntimeException_propagates() {
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.forName("java.lang.String", mockClassLoader)).thenThrow(new RuntimeException("unexpected"));
            assertThatExceptionOfType(RuntimeException.class).isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", mockClassLoader)).withMessage("unexpected");
        }
    }

    /* --------------------------------------------------------------
     * 10. Primitive type name – class not found
     * -------------------------------------------------------------- */
    @Test
    void testPrimitiveTypeName_classNotFound() {
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.forName("int", mockClassLoader)).thenReturn(null);
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("int", mockClassLoader)).withMessageContaining("Unknown class: int was not found.");
        }
    }

    /* --------------------------------------------------------------
     * 11. Empty class name with null loader – prioritize class name validation
     * -------------------------------------------------------------- */
    @Test
    void testEmptyClassNameAndNullLoader_prioritizeClassNameValidation() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("", null)).withMessageContaining("fully qualified ClassName cannot be null or empty");
    }

    /* --------------------------------------------------------------
     * 12. Whitespace class name with null loader – loader validation
     * -------------------------------------------------------------- */
    @Test
    void testWhitespaceClassNameAndNullLoader_loaderValidation() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("   ", null)).withMessageContaining("loader cannot be null");
    }

    /* --------------------------------------------------------------
     * 13. ClassUtilities.forName throws Error – propagate
     * -------------------------------------------------------------- */
    @Test
    void testForNameThrowsError_propagates() {
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.forName("java.lang.String", mockClassLoader)).thenThrow(new Error("critical failure"));
            assertThatExceptionOfType(Error.class).isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", mockClassLoader)).withMessage("critical failure");
        }
    }
}
