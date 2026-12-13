package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfClassNotFound_Test {

    @Test
    void testThrowIfClassNotFound_whenClassIsNotFound_throwsException() {
        // Mock ClassUtilities.forName to return null, simulating a missing class.
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.forName("com.example.DoesNotExist", Convention_throwIfClassNotFound_Test.class.getClassLoader())).thenReturn(null);
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("com.example.DoesNotExist", Convention_throwIfClassNotFound_Test.class.getClassLoader())).withMessageContaining("Unknown class: com.example.DoesNotExist was not found.");
        }
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testThrowIfClassNotFound_whenClassNameIsNullOrEmpty_throwsException(String fqName) {
        // The first argument is null or empty, therefore the internal
        // throwIfNullOrEmpty should raise an IllegalArgumentException.
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(fqName, Convention_throwIfClassNotFound_Test.class.getClassLoader())).withMessageContaining("fully qualified ClassName cannot be null or empty");
    }

    @Test
    void testThrowIfClassNotFound_whenClassLoaderIsNull_throwsException() {
        // The loader argument is null – the method should invoke throwIfNull.
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", null)).withMessageContaining("loader cannot be null");
    }

    @Test
    void testThrowIfClassNotFound_withValidClassName_andNonNullClassLoader_doesNotThrow() {
        // Mock ClassUtilities.forName to return a real class (java.lang.String) to avoid
        // any side‑effects from the actual implementation.
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.forName("java.lang.String", Convention_throwIfClassNotFound_Test.class.getClassLoader())).thenReturn(String.class);
            assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", Convention_throwIfClassNotFound_Test.class.getClassLoader()));
        }
    }

    @Test
    void testThrowIfClassNotFound_whenClassLoadingThrowsRuntimeException_propagatesException() {
        // Simulate a security restriction (or any RuntimeException) during class loading.
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.forName("com.example.RestrictedClass", Convention_throwIfClassNotFound_Test.class.getClassLoader())).thenThrow(new SecurityException("access denied"));
            assertThatExceptionOfType(SecurityException.class).isThrownBy(() -> Convention.throwIfClassNotFound("com.example.RestrictedClass", Convention_throwIfClassNotFound_Test.class.getClassLoader())).withMessageContaining("access denied");
        }
    }
}
