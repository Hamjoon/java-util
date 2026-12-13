package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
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
     * Mocked static scope for {@link SystemUtilities}.
     */
    private MockedStatic<SystemUtilities> utilitiesMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a static mock for the whole SystemUtilities class.
        utilitiesMock = Mockito.mockStatic(SystemUtilities.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leakage between tests.
        if (utilitiesMock != null) {
            utilitiesMock.close();
        }
    }

    private static Stream<Arguments> basicCases() {
        return Stream.of(// requiredBytes, expectedResult
        // zero requirement
        Arguments.of(0L, true), // less than free memory
        Arguments.of(1024L, true), // equal to free memory
        Arguments.of(2048L, true), // greater than free memory
        Arguments.of(4096L, false), // negative requirement
        Arguments.of(-1L, true), // far beyond any realistic free memory
        Arguments.of(Long.MAX_VALUE, false));
    }

    private static Stream<Arguments> additionalCases() {
        return Stream.of(// freeMemory, requiredBytes, expectedResult
        // no free memory, need 1 byte
        Arguments.of(0L, 1L, false), // zero requirement even with no free memory
        Arguments.of(0L, 0L, true), // negative requirement always satisfied
        Arguments.of(0L, -5L, true), // free == required (max long)
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, true), // required exceeds free by 1
        Arguments.of(Long.MAX_VALUE - 1, Long.MAX_VALUE, false), // just below free memory
        Arguments.of(123_456_789L, 123_456_788L, true), // just above free memory
        Arguments.of(123_456_789L, 123_456_790L, false), // huge negative requirement
        Arguments.of(1L, Long.MIN_VALUE, true), // required far exceeds free memory
        Arguments.of(1L, Long.MAX_VALUE, false));
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// exception type, requiredBytes
        // null MemoryInfo
        Arguments.of(NullPointerException.class, 0L), // RuntimeException from getMemoryInfo()
        Arguments.of(RuntimeException.class, 12_345L));
    }

    /**
     * When the JVM reports enough free memory, {@code hasAvailableMemory}
     * should return {@code true}.
     */
    @Test
    void hasAvailableMemory_ReturnsTrue_WhenFreeMemoryIsSufficient() {
        // GIVEN
        long total = 2_000_000L;
        long free = 1_500_000L;
        long max = 4_000_000L;
        SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(total, free, max);
        // Stub the static call to getMemoryInfo()
        utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
        // WHEN
        // required < free
        boolean result = SystemUtilities.hasAvailableMemory(1_000_000L);
        // THEN
        assertTrue(result, "Expected true because free memory (1_500_000) >= required (1_000_000)");
    }

    /**
     * When the JVM reports less free memory than required, the method
     * should return {@code false}.
     */
    @Test
    void hasAvailableMemory_ReturnsFalse_WhenFreeMemoryIsInsufficient() {
        // GIVEN
        long total = 2_000_000L;
        long free = 300_000L;
        long max = 4_000_000L;
        SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(total, free, max);
        utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
        // WHEN
        // required > free
        boolean result = SystemUtilities.hasAvailableMemory(500_000L);
        // THEN
        assertFalse(result, "Expected false because free memory (300_000) < required (500_000)");
    }

    /**
     * A negative required byte count should always succeed because any
     * non‑negative free memory is greater than a negative number.
     */
    @Test
    void hasAvailableMemory_ReturnsTrue_ForNegativeRequiredBytes() {
        // GIVEN
        long total = 1_000_000L;
        long free = 200_000L;
        long max = 2_000_000L;
        SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(total, free, max);
        utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
        // WHEN
        boolean result = SystemUtilities.hasAvailableMemory(-1L);
        // THEN
        assertTrue(result, "Negative required bytes should always be considered available");
    }

    /**
     * Zero required bytes should always succeed as free memory is never negative.
     */
    @Test
    void hasAvailableMemory_ReturnsTrue_ForZeroRequiredBytes() {
        // GIVEN
        long total = 500_000L;
        // edge case: no free memory
        long free = 0L;
        long max = 1_000_000L;
        SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(total, free, max);
        utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
        // WHEN
        boolean result = SystemUtilities.hasAvailableMemory(0L);
        // THEN
        assertTrue(result, "Zero required bytes should be considered available even when free memory is zero");
    }

    /**
     * Validates the method against a fixed free‑memory value (2048 bytes)
     * and a set of required byte counts derived from the JSON specification.
     */
    @ParameterizedTest(name = "requiredBytes={0} ⇒ expected={1}")
    @MethodSource("basicCases")
    void hasAvailableMemory_Basic(long requiredBytes, boolean expected) {
        // GIVEN – free memory is 2048, total & max are arbitrary but > free.
        SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(// totalMemory (arbitrary)
        4096L, // freeMemory (fixed for this group)
        2048L, // maxMemory (arbitrary)
        4096L);
        utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
        // WHEN
        boolean result = SystemUtilities.hasAvailableMemory(requiredBytes);
        // THEN
        assertEquals(expected, result, () -> "hasAvailableMemory(" + requiredBytes + ") should be " + expected);
    }

    /**
     * Tests a variety of free‑memory values, including edge cases such as
     * {@code 0}, {@code Long.MAX_VALUE}, and typical numbers. Each case
     * supplies the free memory, the required bytes, and the expected boolean.
     */
    @ParameterizedTest(name = "free={0}, required={1} ⇒ expected={2}")
    @MethodSource("additionalCases")
    void hasAvailableMemory_Additional(long freeMemory, long requiredBytes, boolean expected) {
        // GIVEN – total and max are set to values larger than freeMemory.
        long total = freeMemory + 1_000L;
        long max = freeMemory + 2_000L;
        SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(total, freeMemory, max);
        utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
        // WHEN
        boolean result = SystemUtilities.hasAvailableMemory(requiredBytes);
        // THEN
        assertEquals(expected, result, () -> "freeMemory=" + freeMemory + ", requiredBytes=" + requiredBytes + " ⇒ expected " + expected);
    }

    /**
     * Verifies that a {@code null} return from {@code getMemoryInfo()} leads to a
     * {@link NullPointerException}, and that any runtime exception thrown by
     * {@code getMemoryInfo()} propagates unchanged.
     */
    @ParameterizedTest(name = "exception={0}")
    @MethodSource("exceptionCases")
    void hasAvailableMemory_Exceptions(Class<? extends Throwable> exceptionClass, long requiredBytes) {
        // GIVEN – configure the static mock to either return null or throw.
        if (exceptionClass == NullPointerException.class) {
            utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(null);
        } else {
            utilitiesMock.when(SystemUtilities::getMemoryInfo).thenThrow(exceptionClass);
        }
        // WHEN / THEN – the expected exception should be thrown.
        assertThrows(exceptionClass, () -> SystemUtilities.hasAvailableMemory(requiredBytes), () -> "Expected " + exceptionClass.getSimpleName() + " when getMemoryInfo() " + (exceptionClass == NullPointerException.class ? "returns null" : "throws"));
    }
}
