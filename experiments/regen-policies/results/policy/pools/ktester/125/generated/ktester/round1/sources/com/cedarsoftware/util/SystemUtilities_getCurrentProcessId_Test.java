package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getCurrentProcessId_Test {

    /**
     * Supplies the various {@code jvmName} strings together with the expected PID.
     */
    private static Stream<Arguments> provideWellFormedAndMalformedNames() {
        return Stream.of(// Standard well‑formed case
        Arguments.of("12345@myhost", 12345L), // No '@' character – should return 0
        Arguments.of("12345hostname", 0L), // '@' is the first character – no PID before it
        Arguments.of("@myhost", 0L), // Non‑numeric PID part – NumberFormatException is caught, returns 0
        Arguments.of("abc@myhost", 0L), // Empty string – index == -1, returns 0
        Arguments.of("", 0L), // Leading whitespace before the numeric part – parsing fails, returns 0
        Arguments.of(" 123@myhost", 0L), // PID exceeds Long.MAX_VALUE – parseLong throws, returns 0
        Arguments.of("9223372036854775808@host", 0L));
    }

    @Test
    void returnsPidWhenJvmNameIsWellFormed() {
        // Arrange – mock the static call to ManagementFactory.getRuntimeMXBean()
        try (MockedStatic<ManagementFactory> mocked = mockStatic(ManagementFactory.class)) {
            RuntimeMXBean mxBean = mock(RuntimeMXBean.class);
            when(mxBean.getName()).thenReturn("12345@myhost");
            mocked.when(ManagementFactory::getRuntimeMXBean).thenReturn(mxBean);
            // Act
            long pid = SystemUtilities.getCurrentProcessId();
            // Assert
            assertEquals(12345L, pid, "PID should be parsed from the JVM name");
        }
    }

    @Test
    void returnsZeroWhenJvmNameDoesNotContainAtSymbol() {
        try (MockedStatic<ManagementFactory> mocked = mockStatic(ManagementFactory.class)) {
            RuntimeMXBean mxBean = mock(RuntimeMXBean.class);
            when(mxBean.getName()).thenReturn("no-at-symbol");
            mocked.when(ManagementFactory::getRuntimeMXBean).thenReturn(mxBean);
            long pid = SystemUtilities.getCurrentProcessId();
            assertEquals(0L, pid, "PID should be 0 when '@' is missing");
        }
    }

    @Test
    void returnsZeroWhenPidPartIsNotANumber() {
        try (MockedStatic<ManagementFactory> mocked = mockStatic(ManagementFactory.class)) {
            RuntimeMXBean mxBean = mock(RuntimeMXBean.class);
            when(mxBean.getName()).thenReturn("notANumber@host");
            mocked.when(ManagementFactory::getRuntimeMXBean).thenReturn(mxBean);
            long pid = SystemUtilities.getCurrentProcessId();
            assertEquals(0L, pid, "PID should be 0 when the part before '@' is not numeric");
        }
    }

    @Test
    void returnsZeroWhenAtSymbolIsFirstCharacter() {
        try (MockedStatic<ManagementFactory> mocked = mockStatic(ManagementFactory.class)) {
            RuntimeMXBean mxBean = mock(RuntimeMXBean.class);
            when(mxBean.getName()).thenReturn("@hostname");
            mocked.when(ManagementFactory::getRuntimeMXBean).thenReturn(mxBean);
            long pid = SystemUtilities.getCurrentProcessId();
            assertEquals(0L, pid, "PID should be 0 when '@' is at index 0");
        }
    }

    /**
     * Parameterized test that verifies the PID parsing logic for a variety of JVM name strings.
     *
     * @param jvmName    the string returned by {@code RuntimeMXBean.getName()}
     * @param expectedPid the PID the method is expected to return
     */
    @ParameterizedTest(name = "[{index}] jvmName=''{0}'' → expectedPid={1}")
    @MethodSource("provideWellFormedAndMalformedNames")
    void testGetCurrentProcessId(String jvmName, long expectedPid) {
        // Arrange – mock the static call to ManagementFactory.getRuntimeMXBean()
        try (MockedStatic<ManagementFactory> mocked = mockStatic(ManagementFactory.class)) {
            RuntimeMXBean mxBean = mock(RuntimeMXBean.class);
            when(mxBean.getName()).thenReturn(jvmName);
            mocked.when(ManagementFactory::getRuntimeMXBean).thenReturn(mxBean);
            // Act
            long pid = SystemUtilities.getCurrentProcessId();
            // Assert
            assertEquals(expectedPid, pid, () -> "PID should be " + expectedPid + " for JVM name: " + jvmName);
        }
    }

    /**
     * Verifies the behaviour when {@code ManagementFactory.getRuntimeMXBean()} returns {@code null}.
     * The implementation dereferences the result without a null‑check, so a {@link NullPointerException}
     * is expected.
     */
    @Test
    void testGetCurrentProcessId_NullRuntimeMxBean() {
        try (MockedStatic<ManagementFactory> mocked = mockStatic(ManagementFactory.class)) {
            // Simulate the unlikely situation where the MXBean is null
            mocked.when(ManagementFactory::getRuntimeMXBean).thenReturn(null);
            // The method should throw NPE because it calls getName() on a null reference
            assertThrows(NullPointerException.class, SystemUtilities::getCurrentProcessId, "Expected NullPointerException when RuntimeMXBean is null");
        }
    }
}
