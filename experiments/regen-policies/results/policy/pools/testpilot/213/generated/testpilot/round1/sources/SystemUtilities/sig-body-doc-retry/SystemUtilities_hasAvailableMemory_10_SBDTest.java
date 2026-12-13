package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.MemoryInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link SystemUtilities#hasAvailableMemory(long)}.
 */
public class SystemUtilities_hasAvailableMemory_10_SBDTest {

    @Test
    public void testHasAvailableMemory() {
        // Mock the static call to SystemUtilities.getMemoryInfo()
        try (MockedStatic<SystemUtilities> utilitiesMock = Mockito.mockStatic(SystemUtilities.class)) {
            // Create a mock MemoryInfo that reports a known amount of free memory
            MemoryInfo mockInfo = Mockito.mock(MemoryInfo.class);
            Mockito.when(mockInfo.getFreeMemory()).thenReturn(1_024L); // 1 KB free

            // Configure the static method to return our mock
            utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockInfo);

            // Case 1: required memory is less than the free memory → should be true
            assertTrue("Should report enough memory when required < free",
                    SystemUtilities.hasAvailableMemory(512L));

            // Case 2: required memory equals the free memory → should be true
            assertTrue("Should report enough memory when required == free",
                    SystemUtilities.hasAvailableMemory(1_024L));

            // Case 3: required memory exceeds the free memory → should be false
            assertFalse("Should report insufficient memory when required > free",
                    SystemUtilities.hasAvailableMemory(2_048L));
        }
    }
}
