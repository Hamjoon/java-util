package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_forName_Test {

    /**
     * Mocked ClassLoader used for error‑scenario tests.
     */
    @Mock
    private ClassLoader mockLoader;

    /**
     * Simple class used by the custom loader test.
     */
    public static class CustomTestClass {
        // No content needed.
    }

    /**
     * A {@link ClassLoader} that knows how to load {@link CustomTestClass}
     * when the fully‑qualified name matches, otherwise delegates to its parent.
     */
    private static class CustomTestClassLoader extends ClassLoader {

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            if (name.equals("com.example.test.CustomTestClass")) {
                // Return the inner class defined above (its binary name is this test class's name + "$CustomTestClass").
                return ClassUtilities_forName_Test.CustomTestClass.class;
            }
            return super.loadClass(name);
        }
    }

    /**
     * Loader that throws a generic RuntimeException (IllegalArgumentException) from loadClass.
     */
    private static class RuntimeExceptionThrowingClassLoader extends ClassLoader {

        @Override
        public Class<?> loadClass(String name) {
            throw new IllegalArgumentException("boom");
        }
    }

    /**
     * Loader that throws an Error (NoClassDefFoundError) from loadClass.
     */
    private static class ErrorThrowingClassLoader extends ClassLoader {

        @Override
        public Class<?> loadClass(String name) {
            throw new NoClassDefFoundError("simulated error");
        }
    }

    @Test
    @DisplayName("forName returns null when name is null or empty")
    void testForName_NullOrEmpty_ReturnsNull() {
        assertNull(ClassUtilities.forName(null, getClass().getClassLoader()), "null name should result in null");
        assertNull(ClassUtilities.forName("", getClass().getClassLoader()), "empty name should result in null");
        assertNull(ClassUtilities.forName("   ", getClass().getClassLoader()), "blank name should result in null");
    }

    @Test
    @DisplayName("forName successfully loads an existing class")
    void testForName_ValidClass_ReturnsClass() {
        Class<?> expected = java.util.ArrayList.class;
        Class<?> actual = ClassUtilities.forName(expected.getName(), getClass().getClassLoader());
        assertNotNull(actual, "Class should be found");
        assertEquals(expected, actual, "Returned class must match the requested class");
    }

    @Test
    @DisplayName("forName returns null when the class cannot be found")
    void testForName_ClassNotFound_ReturnsNull() throws Exception {
        // Arrange: mock the loader to throw ClassNotFoundException for any name.
        when(mockLoader.loadClass(anyString())).thenThrow(ClassNotFoundException.class);
        // Act
        Class<?> result = ClassUtilities.forName("com.nonexistent.Foo", mockLoader);
        // Assert
        assertNull(result, "When ClassNotFoundException occurs, forName should return null");
        verify(mockLoader).loadClass("com.nonexistent.Foo");
    }

    @Test
    @DisplayName("forName throws IllegalArgumentException when a SecurityException occurs")
    void testForName_SecurityException_ThrowsIllegalArgumentException() throws Exception {
        // Arrange: mock the loader to throw SecurityException.
        when(mockLoader.loadClass(anyString())).thenThrow(SecurityException.class);
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.forName("java.lang.String", mockLoader), "SecurityException should be wrapped in IllegalArgumentException");
        assertTrue(ex.getMessage().contains("Security exception"), "Exception message should indicate a security problem");
        verify(mockLoader).loadClass("java.lang.String");
    }

    @Test
    @DisplayName("Whitespace name is not trimmed; loading fails and returns null")
    void testForName_WhitespaceName_NotTreatedAsEmpty_ReturnsNull() {
        // The name contains leading/trailing spaces, so StringUtilities.isEmpty returns false.
        // internalClassForName will attempt to load the exact string and fail.
        String nameWithSpaces = " java.lang.String ";
        Class<?> result = ClassUtilities.forName(nameWithSpaces, getClass().getClassLoader());
        assertNull(result, "Name with surrounding whitespace should not be found and return null");
    }

    @Test
    @DisplayName("Custom ClassLoader loads a class supplied by the loader")
    void testForName_CustomClassLoader_UsesProvidedLoader() {
        // Arrange
        ClassLoader customLoader = new CustomTestClassLoader();
        // Act
        Class<?> result = ClassUtilities.forName("com.example.test.CustomTestClass", customLoader);
        // Assert
        assertNotNull(result, "Custom loader should return a Class object");
        assertEquals(CustomTestClass.class, result, "Returned class must be the one provided by the custom loader");
    }

    @Test
    @DisplayName("forName returns null when loader throws a RuntimeException")
    void testForName_RuntimeException_HandledAsGenericException() {
        // Arrange
        ClassLoader badLoader = new RuntimeExceptionThrowingClassLoader();
        // Act
        Class<?> result = ClassUtilities.forName("java.lang.String", badLoader);
        // Assert
        assertNull(result, "A RuntimeException from the loader should be caught by the generic Exception handler and result in null");
    }

    @Test
    @DisplayName("forName propagates Errors thrown by the ClassLoader")
    void testForName_ErrorPropagation() {
        // Arrange
        ClassLoader errorLoader = new ErrorThrowingClassLoader();
        // Act & Assert
        NoClassDefFoundError err = assertThrows(NoClassDefFoundError.class, () -> ClassUtilities.forName("java.lang.String", errorLoader), "Errors should not be caught and must propagate");
        assertEquals("simulated error", err.getMessage(), "Error message should match the one thrown by the custom loader");
    }
}