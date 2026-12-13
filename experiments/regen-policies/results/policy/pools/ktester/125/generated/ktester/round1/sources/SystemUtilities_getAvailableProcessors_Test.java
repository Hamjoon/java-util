package com.cedarsoftware.util;

import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getAvailableProcessors_Test {

    /**
     * Provides a stream of test data: the value that {@code Runtime.availableProcessors()}
     * should return, and the expected result from {@link SystemUtilities#getAvailableProcessors()}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> processorProvider() {
        return Stream.of(// Normal case – JVM reports 4 processors.
        Arguments.of(4, 4, "When the JVM reports 4 processors, the method should return 4."), // Edge case – JVM reports 0 processors.
        Arguments.of(0, 1, "When the JVM reports 0 processors, the method must fall back to 1."), // Edge case – JVM reports a negative number.
        Arguments.of(-2, 1, "When the JVM reports -2 processors, the method must still return 1."));
    }

    @Test
    @DisplayName("getAvailableProcessors() returns a value between 1 and Runtime.availableProcessors()")
    void testGetAvailableProcessors() {
        // Act
        int reported = SystemUtilities.getAvailableProcessors();
        // Assert
        assertTrue(reported >= 1, "The method must never return a value less than 1.");
        int runtimeProcessors = Runtime.getRuntime().availableProcessors();
        assertTrue(reported <= runtimeProcessors, "The method must never report more processors than the JVM reports.");
    }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("processorProvider")
//     @DisplayName("getAvailableProcessors() respects Runtime.availableProcessors() with fallback to 1")
//     void testGetAvailableProcessorsWithMockedRuntime(int runtimeValue, int expected, String description) {
//         // Arrange: create a mock Runtime that returns the desired processor count.
//         Runtime mockRuntime = mock(Runtime.class);
//         when(mockRuntime.availableProcessors()).thenReturn(runtimeValue);
//         // Mock the static Runtime.getRuntime() call to return our mock Runtime.
//         try (MockedStatic<Runtime> mockedRuntime = mockStatic(Runtime.class)) {
//             mockedRuntime.when(Runtime::getRuntime).thenReturn(mockRuntime);
//             // Act: invoke the method under test.
//             int actual = SystemUtilities.getAvailableProcessors();
//             // Assert: the result must equal Math.max(1, runtimeValue).
//             assertEquals(expected, actual, "Expected getAvailableProcessors() to return " + expected + " for mocked Runtime value " + runtimeValue);
//         }
//     }

    @Test
    @DisplayName("getAvailableProcessors() returns a value between 1 and Runtime.availableProcessors() without mocking")
    void testGetAvailableProcessorsDefaultBehavior() {
        // Act
        int reported = SystemUtilities.getAvailableProcessors();
        // Assert that the method never returns less than 1.
        assertTrue(reported >= 1, "The method must never return a value less than 1.");
        // And never more than the raw Runtime value.
        int runtimeProcessors = Runtime.getRuntime().availableProcessors();
        assertTrue(reported <= runtimeProcessors, "The method must never report more processors than the JVM reports.");
    }
}