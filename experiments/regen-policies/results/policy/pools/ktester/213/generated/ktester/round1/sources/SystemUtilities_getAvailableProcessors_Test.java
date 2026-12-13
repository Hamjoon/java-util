package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getAvailableProcessors_Test {

    /**
     * Supplies the arguments for {@link #testGetAvailableProcessors_WithMockedRuntime}.
     *
     * @return a stream of {@link Arguments} containing:
     *         <ul>
     *           <li>mocked processor count</li>
     *           <li>expected result after applying {@code Math.max(1, …)}</li>
     *           <li>description for the test display name</li>
     *         </ul>
     */
    private static Stream<Arguments> processorProvider() {
        return Stream.of(// Typical scenario – the JVM reports 4 processors.
        Arguments.of(4, 4, "Typical scenario – JVM reports 4 processors"), // Edge scenario – the JVM reports 0 processors (simulated via mocking).
        Arguments.of(0, 1, "Edge scenario – JVM reports 0 processors, should clamp to 1"), // Edge scenario – the JVM reports a negative processor count (simulated via mocking).
        Arguments.of(-2, 1, "Edge scenario – JVM reports negative processors, should clamp to 1"));
    }

    /**
     * Verifies that {@code getAvailableProcessors()} returns a value
     * that is at least 1 and never exceeds the value reported by the JVM.
     */
    @Test
    void testGetAvailableProcessors() {
        // GIVEN – the current runtime processor count
        int runtimeProcessors = Runtime.getRuntime().availableProcessors();
        // WHEN – we call the utility method
        int utilProcessors = SystemUtilities.getAvailableProcessors();
        // THEN – the result respects the contract
        assertTrue(utilProcessors >= 1, "SystemUtilities.getAvailableProcessors() must never return less than 1");
        assertTrue(utilProcessors <= runtimeProcessors, "SystemUtilities.getAvailableProcessors() must not exceed Runtime.availableProcessors()");
    }

    /**
     * Verifies that {@code getAvailableProcessors()} returns a value
     * that is at least 1 and never exceeds the value reported by the JVM.
     */
    @Test
    void testGetAvailableProcessors_WithRealRuntime() {
        // GIVEN – the current runtime processor count
        int runtimeProcessors = Runtime.getRuntime().availableProcessors();
        // WHEN – we call the utility method
        int utilProcessors = SystemUtilities.getAvailableProcessors();
        // THEN – the result respects the contract
        assertTrue(utilProcessors >= 1, "SystemUtilities.getAvailableProcessors() must never return less than 1");
        assertTrue(utilProcessors <= runtimeProcessors, "SystemUtilities.getAvailableProcessors() must not exceed Runtime.availableProcessors()");
    }

    /**
     * Parameterised tests that mock {@link Runtime#availableProcessors()} to
     * simulate typical and edge‑case scenarios.
     *
     * @param mockedValue the value that {@code Runtime.availableProcessors()} should return
     * @param expected    the value that {@code SystemUtilities.getAvailableProcessors()} is expected to produce
     * @param description a short description of the scenario (used as the test name)
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("processorProvider")
    void testGetAvailableProcessors_WithMockedRuntime(int mockedValue, int expected, String description) {
        // Mock the static Runtime.getRuntime() call and the instance method availableProcessors()
        try (MockedStatic<Runtime> runtimeStaticMock = Mockito.mockStatic(Runtime.class)) {
            Runtime mockRuntime = Mockito.mock(Runtime.class);
            runtimeStaticMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
            Mockito.when(mockRuntime.availableProcessors()).thenReturn(mockedValue);
            // WHEN – invoke the method under test
            int actual = SystemUtilities.getAvailableProcessors();
            // THEN – verify that the clamping logic works as documented
            assertEquals(expected, actual, "For mocked Runtime.availableProcessors() = " + mockedValue + ", expected SystemUtilities.getAvailableProcessors() to be " + expected);
        }
    }
}
