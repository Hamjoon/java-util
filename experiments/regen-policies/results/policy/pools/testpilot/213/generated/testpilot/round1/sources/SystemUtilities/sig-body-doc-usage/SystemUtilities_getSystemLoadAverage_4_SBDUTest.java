package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link SystemUtilities#getSystemLoadAverage()}.
 */
public class SystemUtilities_getSystemLoadAverage_4_SBDUTest {

    @Test
    public void testGetSystemLoadAverage() {
        // Arrange – mock the OperatingSystemMXBean to return a known load value.
        double expectedLoad = 2.5;
        OperatingSystemMXBean mockOsBean = Mockito.mock(OperatingSystemMXBean.class);
        Mockito.when(mockOsBean.getSystemLoadAverage()).thenReturn(expectedLoad);

        // Mock the static call to ManagementFactory.getOperatingSystemMXBean()
        try (MockedStatic<ManagementFactory> mockedFactory = Mockito.mockStatic(ManagementFactory.class)) {
            mockedFactory.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(mockOsBean);

            // Act – invoke the method under test.
            double actualLoad = SystemUtilities.getSystemLoadAverage();

            // Assert – the returned value should match the mocked value.
            assertEquals("System load average should be the mocked value", expectedLoad, actualLoad, 0.0001);
        }
    }
}
