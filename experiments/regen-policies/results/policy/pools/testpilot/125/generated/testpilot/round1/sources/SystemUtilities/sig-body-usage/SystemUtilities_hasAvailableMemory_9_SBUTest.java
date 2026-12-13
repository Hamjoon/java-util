package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class SystemUtilities_hasAvailableMemory_9_SBUTest {

    @Test
    public void testHasAvailableMemory() {
        // Create a mock MemoryInfo that will report a known amount of free memory
        MemoryInfo mockInfo = Mockito.mock(MemoryInfo.class);
        // free memory = 200 bytes
        Mockito.when(mockInfo.getFreeMemory()).thenReturn(200L);

        // Mock the static SystemUtilities class, but let all other static methods call the real implementation
        try (MockedStatic<SystemUtilities> mocked = Mockito.mockStatic(SystemUtilities.class, Mockito.CALLS_REAL_METHODS)) {
            // Stub only getMemoryInfo() to return our mock
            mocked.when(SystemUtilities::getMemoryInfo).thenReturn(mockInfo);

            // Required bytes less than or equal to free memory → should be true
            assertTrue("Expected true when required bytes are within free memory", 
                       SystemUtilities.hasAvailableMemory(100L));

            // Required bytes greater than free memory → should be false
            assertFalse("Expected false when required bytes exceed free memory", 
                        SystemUtilities.hasAvailableMemory(300L));
        }
    }
}
