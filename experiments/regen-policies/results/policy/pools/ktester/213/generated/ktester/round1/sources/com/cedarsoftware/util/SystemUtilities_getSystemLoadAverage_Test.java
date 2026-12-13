package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getSystemLoadAverage_Test {

    /**
     * Mocked static view of {@link ManagementFactory}.
     */
    private MockedStatic<ManagementFactory> managementFactoryMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mocked static context for ManagementFactory before each test.
        managementFactoryMock = Mockito.mockStatic(ManagementFactory.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid side‑effects on other tests.
        if (managementFactoryMock != null) {
            managementFactoryMock.close();
        }
    }

    /* --------------------------------------------------------------
     *  Parameterized numeric scenarios
     * -------------------------------------------------------------- */
    private static Stream<org.junit.jupiter.params.provider.Arguments> numericScenarios() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(2.5, "positive load average"), org.junit.jupiter.params.provider.Arguments.of(0.0, "zero load average (idle system)"), org.junit.jupiter.params.provider.Arguments.of(-1.0, "sentinel value when not available"), org.junit.jupiter.params.provider.Arguments.of(Double.NaN, "NaN load average (indeterminate)"), org.junit.jupiter.params.provider.Arguments.of(Double.MAX_VALUE, "extremely large positive value"), org.junit.jupiter.params.provider.Arguments.of(-2.5, "unexpected negative value other than -1.0"));
    }

    @Test
    void testGetSystemLoadAverage_MockedValue() {
        // Arrange – create a mock OperatingSystemMXBean that returns a known value.
        OperatingSystemMXBean osBean = mock(OperatingSystemMXBean.class);
        when(osBean.getSystemLoadAverage()).thenReturn(2.5);
        // Make ManagementFactory return the mocked bean.
        managementFactoryMock.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(osBean);
        // Act – invoke the method under test.
        double loadAvg = SystemUtilities.getSystemLoadAverage();
        // Assert – the value should be exactly the one we stubbed.
        assertEquals(2.5, loadAvg, 0.0001, "SystemUtilities should return the mocked load average value");
    }

    @Test
    void testGetSystemLoadAverage_RealValue() {
        // Close the static mock to let the real ManagementFactory be used.
        managementFactoryMock.close();
        // avoid double‑close in @AfterEach
        managementFactoryMock = null;
        double loadAvg = SystemUtilities.getSystemLoadAverage();
        // The contract states that -1 indicates “not available”.
        // Any real value must be >= -1.
        assertTrue(loadAvg >= -1.0, "Real system load average should be >= -1.0 (‑1 means unavailable)");
    }

    @ParameterizedTest(name = "loadAvg = {0} ({1})")
    @MethodSource("numericScenarios")
    void testGetSystemLoadAverage_NumericValues(double stubbedValue, String description) {
        // Arrange – mock the OperatingSystemMXBean to return the supplied stubbed value.
        OperatingSystemMXBean osBean = mock(OperatingSystemMXBean.class);
        when(osBean.getSystemLoadAverage()).thenReturn(stubbedValue);
        managementFactoryMock.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(osBean);
        // Act – invoke the method under test.
        double result = SystemUtilities.getSystemLoadAverage();
        // Assert – the result must be exactly the stubbed value (including NaN handling).
        if (Double.isNaN(stubbedValue)) {
            assertTrue(Double.isNaN(result), "Expected NaN for scenario: " + description);
        } else {
            assertEquals(stubbedValue, result, 0.000001, "Unexpected load average for scenario: " + description);
        }
    }

    /* --------------------------------------------------------------
     *  Exception propagation scenarios
     * -------------------------------------------------------------- */
    @Test
    void testGetSystemLoadAverage_RuntimeExceptionPropagation() {
        OperatingSystemMXBean osBean = mock(OperatingSystemMXBean.class);
        when(osBean.getSystemLoadAverage()).thenThrow(new RuntimeException("runtime"));
        managementFactoryMock.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(osBean);
        RuntimeException ex = assertThrows(RuntimeException.class, SystemUtilities::getSystemLoadAverage, "RuntimeException should propagate unchanged");
        assertEquals("runtime", ex.getMessage());
    }

    @Test
    void testGetSystemLoadAverage_IllegalStateExceptionPropagation() {
        OperatingSystemMXBean osBean = mock(OperatingSystemMXBean.class);
        when(osBean.getSystemLoadAverage()).thenThrow(new IllegalStateException("illegal state"));
        managementFactoryMock.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(osBean);
        IllegalStateException ex = assertThrows(IllegalStateException.class, SystemUtilities::getSystemLoadAverage, "IllegalStateException should propagate unchanged");
        assertEquals("illegal state", ex.getMessage());
    }

    @Test
    void testGetSystemLoadAverage_SecurityExceptionPropagation() {
        // Simulate ManagementFactory itself throwing SecurityException.
        managementFactoryMock.when(ManagementFactory::getOperatingSystemMXBean).thenThrow(new SecurityException("security"));
        SecurityException ex = assertThrows(SecurityException.class, SystemUtilities::getSystemLoadAverage, "SecurityException should propagate unchanged");
        assertEquals("security", ex.getMessage());
    }

    @Test
    void testGetSystemLoadAverage_UnsupportedOperationExceptionPropagation() {
        OperatingSystemMXBean osBean = mock(OperatingSystemMXBean.class);
        when(osBean.getSystemLoadAverage()).thenThrow(new UnsupportedOperationException("unsupported"));
        managementFactoryMock.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(osBean);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, SystemUtilities::getSystemLoadAverage, "UnsupportedOperationException should propagate unchanged");
        assertEquals("unsupported", ex.getMessage());
    }

    @Test
    void testGetSystemLoadAverage_ErrorPropagation() {
        // Simulate a serious error occurring while obtaining the MXBean.
        managementFactoryMock.when(ManagementFactory::getOperatingSystemMXBean).thenThrow(new NoClassDefFoundError("Missing class"));
        Error err = assertThrows(Error.class, SystemUtilities::getSystemLoadAverage, "Error should propagate unchanged");
        assertTrue(err instanceof NoClassDefFoundError);
    }

    @Test
    void testGetSystemLoadAverage_NullMxBean_NullPointerException() {
        // ManagementFactory returns null instead of a bean.
        managementFactoryMock.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(null);
        NullPointerException ex = assertThrows(NullPointerException.class, SystemUtilities::getSystemLoadAverage, "NullPointerException should be thrown when MXBean is null");
        // Message is not defined by the method; just ensure the exception type.
    }
}
