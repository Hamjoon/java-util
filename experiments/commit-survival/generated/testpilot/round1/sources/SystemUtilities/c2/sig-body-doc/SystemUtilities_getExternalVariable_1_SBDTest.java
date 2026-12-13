package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class SystemUtilities_getExternalVariable_1_SBDTest {

    @Test
    public void testGetExternalVariable() {
        // Mock the static methods of java.lang.System
        try (MockedStatic<System> systemMock = Mockito.mockStatic(System.class)) {
            // Scenario 1: property not set, environment variable present
            systemMock.when(() -> System.getProperty("VAR1")).thenReturn(null);
            systemMock.when(() -> System.getenv("VAR1")).thenReturn("envValue1");

            // Scenario 2: property set, environment variable also present (property should win)
            systemMock.when(() -> System.getProperty("VAR2")).thenReturn("propValue2");
            systemMock.when(() -> System.getenv("VAR2")).thenReturn("envValue2");

            // Scenario 3: neither property nor environment variable set
            systemMock.when(() -> System.getProperty("VAR3")).thenReturn(null);
            systemMock.when(() -> System.getenv("VAR3")).thenReturn(null);

            // Execute and verify
            assertEquals("envValue1", SystemUtilities.getExternalVariable("VAR1"));
            assertEquals("propValue2", SystemUtilities.getExternalVariable("VAR2"));
            assertNull(SystemUtilities.getExternalVariable("VAR3"));
        }
    }
}
