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
public class SystemUtilities_getSystemLoadAverage_4_SBDTest {

    @Test
    public void testGetSystemLoadAverage() {
        // -----------------------------------------------------------------
        // Scenario 1: a valid load average is reported (e.g., 2.5)
        // -----------------------------------------------------------------
        OperatingSystemMXBean beanWithLoad = Mockito.mock(OperatingSystemMXBean.class);
        Mockito.when(beanWithLoad.getSystemLoadAverage()).thenReturn(2.5);

        try (MockedStatic<ManagementFactory> mocked = Mockito.mockStatic(ManagementFactory.class)) {
            mocked.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(beanWithLoad);

            double load = SystemUtilities.getSystemLoadAverage();
            assertEquals("Expected the mocked load average to be returned", 2.5, load, 0.0001);
        }

        // -----------------------------------------------------------------
        // Scenario 2: the platform does not provide a load average (-1.0)
        // -----------------------------------------------------------------
        OperatingSystemMXBean beanWithoutLoad = Mockito.mock(OperatingSystemMXBean.class);
        Mockito.when(beanWithoutLoad.getSystemLoadAverage()).thenReturn(-1.0);

        try (MockedStatic<ManagementFactory> mocked = Mockito.mockStatic(ManagementFactory.class)) {
            mocked.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(beanWithoutLoad);

            double load = SystemUtilities.getSystemLoadAverage();
            assertEquals("When unavailable, -1.0 should be returned", -1.0, load, 0.0001);
        }
    }
}
