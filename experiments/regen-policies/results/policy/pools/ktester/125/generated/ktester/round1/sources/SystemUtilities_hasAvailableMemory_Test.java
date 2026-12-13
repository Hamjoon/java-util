package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_hasAvailableMemory_Test {

    /**
     * Supplies the data for {@link #hasAvailableMemory_variousScenarios}.
     *
     * The freeMemory values are chosen to reflect the descriptions from the
     * supplied JSON test cases.
     */
    private static Stream<Arguments> provideMemoryScenarios() {
        return Stream.of(// requiredBytes, freeMemory, expected
        // zero required, any free memory
        Arguments.of(0L, 0L, true), // free > required
        Arguments.of(1_024L, 2_048L, true), // free == required
        Arguments.of(2_048L, 2_048L, true), // free < required
        Arguments.of(4_096L, 2_048L, false), // negative required
        Arguments.of(-1_024L, 0L, true), // free 0, required 1
        Arguments.of(1L, 0L, false), // both max
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, true), // required just below max
        Arguments.of(Long.MAX_VALUE - 1, Long.MAX_VALUE, true), // required min (negative)
        Arguments.of(Long.MIN_VALUE, 0L, true), // large equal values
        Arguments.of(123_456_789_012_345L, 123_456_789_012_345L, true), // large required > free
        Arguments.of(123_456_789_012_346L, 123_456_789_012_345L, false), // int max edge
        Arguments.of(Integer.MAX_VALUE, (long) Integer.MAX_VALUE - 1, false));
    }

    /**
     * Supplies the data for {@link #hasAvailableMemory_exceptionPropagation}.
     */
    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(// getMemoryInfo throws
        Arguments.of(0L, IllegalStateException.class), // getMemoryInfo returns null
        Arguments.of(1_024L, NullPointerException.class));
    }

    @Test
    void hasAvailableMemory_returnsTrueWhenFreeMemoryIsSufficient() {
        // GIVEN
        SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(// totalMemory (irrelevant for this test)
        10_000L, // freeMemory – enough for the required amount
        8_000L, // maxMemory (irrelevant)
        12_000L);
        try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
            // Stub only getMemoryInfo(); let other static methods behave normally
            mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
            // WHEN
            boolean result = SystemUtilities.hasAvailableMemory(5_000L);
            // THEN
            assertTrue(result, "Expected true when free memory (8_000) >= required (5_000)");
            mockedStatic.verify(SystemUtilities::getMemoryInfo, times(1));
        }
    }

    @Test
    void hasAvailableMemory_returnsFalseWhenFreeMemoryIsInsufficient() {
        // GIVEN
        SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(10_000L, // freeMemory – not enough
        2_000L, 12_000L);
        try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
            mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
            // WHEN
            boolean result = SystemUtilities.hasAvailableMemory(5_000L);
            // THEN
            assertFalse(result, "Expected false when free memory (2_000) < required (5_000)");
            mockedStatic.verify(SystemUtilities::getMemoryInfo, times(1));
        }
    }

    @Test
    void hasAvailableMemory_zeroRequiredBytes_alwaysTrue() {
        // GIVEN
        SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(1_000L, // freeMemory can be zero
        0L, 2_000L);
        try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
            mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
            // WHEN
            boolean result = SystemUtilities.hasAvailableMemory(0L);
            // THEN
            assertTrue(result, "Zero required bytes should always be satisfied");
        }
    }

    @Test
    void hasAvailableMemory_negativeRequiredBytes_alwaysTrue() {
        // GIVEN
        SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(1_000L, 0L, 2_000L);
        try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
            mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
            // WHEN
            boolean result = SystemUtilities.hasAvailableMemory(-1_000L);
            // THEN
            assertTrue(result, "Negative required bytes should always be satisfied");
        }
    }

    /**
     * Parameterized test that iterates over a matrix of required bytes,
     * mocked free memory values and the expected boolean outcome.
     */
    @ParameterizedTest(name = "requiredBytes={0}, freeMemory={1} => expected={2}")
    @MethodSource("provideMemoryScenarios")
    void hasAvailableMemory_variousScenarios(long requiredBytes, long freeMemory, boolean expected) {
        // GIVEN – a MemoryInfo instance with the supplied free memory
        SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(// totalMemory (not used)
        0L, freeMemory, // maxMemory (not used)
        0L);
        try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
            mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
            // WHEN
            boolean result = SystemUtilities.hasAvailableMemory(requiredBytes);
            // THEN
            assertEquals(expected, result, () -> "Unexpected result for requiredBytes=" + requiredBytes + " with freeMemory=" + freeMemory);
            mockedStatic.verify(SystemUtilities::getMemoryInfo, times(1));
        }
    }

    /**
     * Verifies that exceptions thrown (or null returns) from {@code getMemoryInfo()}
     * propagate out of {@code hasAvailableMemory}.
     */
    @ParameterizedTest(name = "requiredBytes={0} throws {1}")
    @MethodSource("provideExceptionScenarios")
    void hasAvailableMemory_exceptionPropagation(long requiredBytes, Class<? extends Throwable> expectedException) {
        try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
            if (expectedException == IllegalStateException.class) {
                mockedStatic.when(SystemUtilities::getMemoryInfo).thenThrow(new IllegalStateException("mocked exception"));
            } else if (expectedException == NullPointerException.class) {
                mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(null);
            }
            // The call should throw the expected exception
            assertThrows(expectedException, () -> SystemUtilities.hasAvailableMemory(requiredBytes), () -> "Expected " + expectedException.getSimpleName() + " when getMemoryInfo() misbehaves");
            mockedStatic.verify(SystemUtilities::getMemoryInfo, times(1));
        }
    }
}
