package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.net.URL;
import java.net.URLClassLoader;
import static org.junit.jupiter.api.Assertions.*;

class ClassUtilities_getClassLoader_2_Test {

    private ClassLoader originalContextClassLoader;

    //     @BeforeEach
    void setupBeforeEach() {
        originalContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    //     @AfterEach
    void teardownAfterEach() {
        Thread.currentThread().setContextClassLoader(originalContextClassLoader);
    }

    /**
     * Obtains the appropriate {@link ClassLoader} depending on the runtime environment.
     * The lookup order is:
     * <ul>
     *   <li>Thread‑context ClassLoader (if present)</li>
     *   <li>ClassLoader of the {@code ClassUtilities} class (anchor class)</li>
     *   <li>System ClassLoader</li>
     * </ul>
     *
     * @return a non‑null {@link ClassLoader} suitable for loading classes/resources.
     */
    public static ClassLoader getClassLoader() {
        // 1. Prefer the thread‑context ClassLoader.
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader != null) {
            return loader;
        }
        // 2. Fall back to the ClassLoader that loaded this utility class.
        loader = ClassUtilities.class.getClassLoader();
        if (loader != null) {
            return loader;
        }
        // 3. As a last resort, use the system ClassLoader.
        return ClassLoader.getSystemClassLoader();
    }

    @Test
    void testReturnsThreadContextClassLoaderWhenPresent() {
        // Arrange: create a distinct ClassLoader and install it as the thread‑context loader
        ClassLoader customLoader = new URLClassLoader(new URL[0], getClass().getClassLoader());
        Thread.currentThread().setContextClassLoader(customLoader);
        // Act: ask the utility for a loader
        ClassLoader result = ClassUtilities.getClassLoader();
        // Assert: the returned loader should be the thread‑context loader we set
        assertSame(customLoader, result, "Expected the thread‑context ClassLoader to be returned when it is non‑null");
    }

    @Test
    void testFallsBackToAnchorClassLoaderWhenThreadContextIsNull() {
        // Arrange: clear the thread‑context ClassLoader
        Thread.currentThread().setContextClassLoader(null);
        // Determine the expected loader according to the utility’s contract
        ClassLoader expected = ClassUtilities.class.getClassLoader();
        if (expected == null) {
            expected = ClassLoader.getSystemClassLoader();
        }
        // Act: obtain the loader from the utility
        ClassLoader result = ClassUtilities.getClassLoader();
        // Assert: the result should match the expected fallback loader
        assertSame(expected, result, "When the thread‑context ClassLoader is null, the method should fall back to the anchor class's ClassLoader");
    }
}
