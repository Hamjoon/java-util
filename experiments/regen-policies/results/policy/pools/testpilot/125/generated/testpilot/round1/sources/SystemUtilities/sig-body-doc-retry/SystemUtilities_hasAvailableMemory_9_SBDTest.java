package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link SystemUtilities#hasAvailableMemory(long)}.
 */
public class SystemUtilities_hasAvailableMemory_9_SBDTest {

    @Test
    public void testHasAvailableMemory() {
        // Create a mock of the internal MemoryInfo class (the real type is
        // SystemUtilities.MemoryInfo, which is package‑private, so we can refer to it
        // via the enclosing class).
        SystemUtilities.MemoryInfo mockInfo = Mockito.mock(SystemUtilities.MemoryInfo.class);

        // Use Mockito's ability to mock static methods (requires mockito‑inline on the classpath).
        try (MockedStatic<SystemUtilities> mockedStatic = Mockito.mockStatic(SystemUtilities.class)) {
            // Stub the static getMemoryInfo() call to return our mock.
            mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(mockInfo);

            // -----------------------------------------------------------------
            // Scenario 1: enough free memory -> should return true
            // -----------------------------------------------------------------
            Mockito.when(mockInfo.getFreeMemory()).thenReturn(1_024L); // 1 KB free
            assertTrue("Expected true when free memory >= required bytes",
                    SystemUtilities.hasAvailableMemory(512L)); // request 512 bytes

            // -----------------------------------------------------------------
            // Scenario 2: not enough free memory -> should return false
            // -----------------------------------------------------------------
            Mockito.when(mockInfo.getFreeMemory()).thenReturn(256L); // 256 bytes free
            assertFalse("Expected false when free memory < required bytes",
                    SystemUtilities.hasAvailableMemory(512L)); // request 512 bytes
        }
    }
}
