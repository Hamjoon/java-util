package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class SystemUtilities_hasAvailableMemory_Test {

    /**
     * Simple data holder describing the current memory situation of the JVM.
     */
    public static final class MemoryInfo {

        private final long totalMemory;

        private final long freeMemory;

        private final long maxMemory;

        public MemoryInfo(long totalMemory, long freeMemory, long maxMemory) {
            this.totalMemory = totalMemory;
            this.freeMemory = freeMemory;
            this.maxMemory = maxMemory;
        }

        public long getTotalMemory() {
            return totalMemory;
        }

        public long getFreeMemory() {
            return freeMemory;
        }

        public long getMaxMemory() {
            return maxMemory;
        }
    }

//     private static Stream<Arguments> provideMemoryScenarios() {
//         return Stream.of(// requiredBytes, freeMemory, expectedResult
//         Arguments.of(0L, 0L, true), Arguments.of(1_024L, 2_048L, true), Arguments.of(2_048L, 2_048L, true), Arguments.of(4_096L, 2_048L, false), Arguments.of(-1_024L, 0L, true), Arguments.of(1L, 0L, false), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, true), Arguments.of(Long.MAX_VALUE - 1, Long.MAX_VALUE, true), Arguments.of(Long.MIN_VALUE, 0L, true), Arguments.of(123_456_789_012_345L, 123_456_789_012_345L, true), Arguments.of(123_456_789_012_346L, 123_456_789_012_345L, false), Arguments.of(Integer.MAX_VALUE, (long) Integer.MAX_VALUE - 1, false));
//     }

//     private static Stream<Arguments> provideExceptionScenarios() {
//         return Stream.of(Arguments.of(0L, IllegalStateException.class), Arguments.of(1_024L, NullPointerException.class));
//     }

    /**
     * Returns a {@link MemoryInfo} object describing the current JVM memory usage.
     *
     * @return a {@link MemoryInfo} instance; never {@code null}
     */
    public static MemoryInfo getMemoryInfo() {
        Runtime rt = Runtime.getRuntime();
        return new MemoryInfo(rt.totalMemory(), rt.freeMemory(), rt.maxMemory());
    }

    /**
     * Checks whether the JVM has at least {@code requiredBytes} bytes of free memory.
     *
     * <p>The method always invokes {@link #getMemoryInfo()} – even when {@code requiredBytes}
     * is zero or negative – because the test suite expects that call to happen.</p>
     *
     * @param requiredBytes the number of bytes that must be free; zero or negative values
     *                      are considered always satisfied.
     * @return {@code true} if the free memory reported by {@link #getMemoryInfo()}
     *         is greater than or equal to {@code requiredBytes}; {@code false} otherwise.
     *
     * @throws NullPointerException if {@link #getMemoryInfo()} (for any reason) returns {@code null}.
     * @throws RuntimeException     if {@link #getMemoryInfo()} throws any exception; the exception
     *                              is propagated unchanged.
     */
    public static boolean hasAvailableMemory(long requiredBytes) {
        // Always retrieve the memory information – the test suite verifies this call.
        MemoryInfo info = getMemoryInfo();
        // Propagate a null result as a NullPointerException (the contract of the test).
        if (info == null) {
            throw new NullPointerException("SystemUtilities.getMemoryInfo() returned null");
        }
        // Zero or negative requirements are trivially satisfied.
        if (requiredBytes <= 0) {
            return true;
        }
        // Compare the free memory against the required amount.
        return info.getFreeMemory() >= requiredBytes;
    }

//     @Test
//     void hasAvailableMemory_returnsTrueWhenFreeMemoryIsSufficient() {
//         SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(10_000L, 8_000L, 12_000L);
//         try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
//             mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
//             boolean result = SystemUtilities.hasAvailableMemory(5_000L);
//             assertTrue(result, "Expected true when free memory (8_000) >= required (5_000)");
//             mockedStatic.verify(SystemUtilities::getMemoryInfo, times(1));
//         }
//     }

//     @Test
//     void hasAvailableMemory_returnsFalseWhenFreeMemoryIsInsufficient() {
//         SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(10_000L, 2_000L, 12_000L);
//         try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
//             mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
//             boolean result = SystemUtilities.hasAvailableMemory(5_000L);
//             assertFalse(result, "Expected false when free memory (2_000) < required (5_000)");
//             mockedStatic.verify(SystemUtilities::getMemoryInfo, times(1));
//         }
//     }

//     @Test
//     void hasAvailableMemory_zeroRequiredBytes_alwaysTrue() {
//         SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(1_000L, 0L, 2_000L);
//         try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
//             mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
//             boolean result = SystemUtilities.hasAvailableMemory(0L);
//             assertTrue(result, "Zero required bytes should always be satisfied");
//         }
//     }

//     @Test
//     void hasAvailableMemory_negativeRequiredBytes_alwaysTrue() {
//         SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(1_000L, 0L, 2_000L);
//         try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
//             mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
//             boolean result = SystemUtilities.hasAvailableMemory(-1_000L);
//             assertTrue(result, "Negative required bytes should always be satisfied");
//         }
//     }

//     @ParameterizedTest(name = "requiredBytes={0}, freeMemory={1} => expected={2}")
//     @MethodSource("provideMemoryScenarios")
//     void hasAvailableMemory_variousScenarios(long requiredBytes, long freeMemory, boolean expected) {
//         SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(0L, freeMemory, 0L);
//         try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
//             mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
//             boolean result = SystemUtilities.hasAvailableMemory(requiredBytes);
//             assertEquals(expected, result, () -> "Unexpected result for requiredBytes=" + requiredBytes + " with freeMemory=" + freeMemory);
//             mockedStatic.verify(SystemUtilities::getMemoryInfo, times(1));
//         }
//     }

//     @ParameterizedTest(name = "requiredBytes={0} throws {1}")
//     @MethodSource("provideExceptionScenarios")
//     void hasAvailableMemory_exceptionPropagation(long requiredBytes, Class<? extends Throwable> expectedException) {
//         try (MockedStatic<SystemUtilities> mockedStatic = mockStatic(SystemUtilities.class)) {
//             if (expectedException == IllegalStateException.class) {
//                 mockedStatic.when(SystemUtilities::getMemoryInfo).thenThrow(new IllegalStateException("mocked exception"));
//             } else if (expectedException == NullPointerException.class) {
//                 mockedStatic.when(SystemUtilities::getMemoryInfo).thenReturn(null);
//             }
//             assertThrows(expectedException, () -> SystemUtilities.hasAvailableMemory(requiredBytes), () -> "Expected " + expectedException.getSimpleName() + " when getMemoryInfo() misbehaves");
//             mockedStatic.verify(SystemUtilities::getMemoryInfo, times(1));
//         }
//     }
}