package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.net.URL;
import java.net.URLClassLoader;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito not used but kept from template
@ExtendWith(MockitoExtension.class)
class ClassUtilities_getClassLoader_2_Test {

    private ClassLoader originalContextClassLoader;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original thread‑context ClassLoader so we can restore it later
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original context ClassLoader to avoid side‑effects on other tests
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    @Test
    void testReturnsThreadContextClassLoaderWhenPresent() {
        // Arrange: create a distinct ClassLoader and set it as the thread‑context loader
        ClassLoader customLoader = new URLClassLoader(new URL[0], getClass().getClassLoader());
        Thread.currentThread().setContextClassLoader(customLoader);
        // Act: ask ClassUtilities for a loader (no‑arg version)
        ClassLoader result = ClassUtilities.getClassLoader();
        // Assert: the returned loader should be the thread‑context loader we set
        assertSame(customLoader, result, "Expected the thread‑context ClassLoader to be returned when it is non‑null");
    }

    @Test
    void testFallsBackToAnchorClassLoaderWhenThreadContextIsNull() {
        // Arrange: ensure the thread‑context ClassLoader is null
        Thread.currentThread().setContextClassLoader(null);
        // Use a class that is loaded by the application ClassLoader (non‑null)
        Class<?> anchor = ClassUtilities.class;
        ClassLoader expected = anchor.getClassLoader();
        // If, for any reason, the anchor's loader is null we would expect the system loader.
        if (expected == null) {
            expected = ClassLoader.getSystemClassLoader();
        }
        // Act
        ClassLoader result = ClassUtilities.getClassLoader();
        // Assert
        assertSame(expected, result, "When the thread‑context ClassLoader is null, the method should fall back to the anchor class's ClassLoader");
    }

    @Test
    void testFallsBackToSystemClassLoaderWhenBothNull() {
        // Arrange: make thread‑context ClassLoader null
        Thread.currentThread().setContextClassLoader(null);
        // Use a bootstrap class (Object) whose ClassLoader is null
        Class<?> bootstrapClass = Object.class;
        assertNull(bootstrapClass.getClassLoader(), "Bootstrap classes should have a null ClassLoader");
        // Expected result is the system ClassLoader
        ClassLoader expected = ClassLoader.getSystemClassLoader();
        // Act
        ClassLoader result = ClassUtilities.getClassLoader();
        // Assert
        assertSame(expected, result, "When both thread‑context and anchor ClassLoaders are null, the system ClassLoader should be returned");
    }
}
