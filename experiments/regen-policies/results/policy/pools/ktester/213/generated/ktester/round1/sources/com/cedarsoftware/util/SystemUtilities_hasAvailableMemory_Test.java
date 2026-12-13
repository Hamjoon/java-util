package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class SystemUtilities_hasAvailableMemory_Test {

    /**
     * Mocked static scope for {@link SystemUtilities}.
     */
//     private MockedStatic<SystemUtilities> utilitiesMock;

    /**
     * Simple immutable holder for memory statistics.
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

//     @BeforeEach
    void setupBeforeEach() {
        // Create a static mock for the whole SystemUtilities class.
//         utilitiesMock = Mockito.mockStatic(SystemUtilities.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leakage between tests.
        if (utilitiesMock != null) {
            utilitiesMock.close();
        }
    }

//     private static Stream<Arguments> basicCases() {
//         // requiredBytes, expectedResult
//         return Stream.of(// zero requirement
//         Arguments.of(0L, true), // less than free memory
//         Arguments.of(1024L, true), // equal to free memory
//         Arguments.of(2048L, true), // greater than free memory
//         Arguments.of(4096L, false), // negative requirement
//         Arguments.of(-1L, true), // far beyond any realistic free memory
//         Arguments.of(Long.MAX_VALUE, false));
//     }

//     private static Stream<Arguments> additionalCases() {
//         // freeMemory, requiredBytes, expectedResult
//         return Stream.of(// no free memory, need 1 byte
//         Arguments.of(0L, 1L, false), // zero requirement even with no free memory
//         Arguments.of(0L, 0L, true), // negative requirement always satisfied
//         Arguments.of(0L, -5L, true), // free == required (max long)
//         Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, true), // just above free memory
//         Arguments.of(Long.MAX_VALUE - 1, Long.MAX_VALUE, false), // just below free memory
//         Arguments.of(123_456_789L, 123_456_788L, true), // required far exceeds free memory
//         Arguments.of(123_456_789L, 123_456_790L, false), // huge negative requirement
//         Arguments.of(1L, Long.MIN_VALUE, true), // far beyond free memory
//         Arguments.of(1L, Long.MAX_VALUE, false));
//     }

//     private static Stream<Arguments> exceptionCases() {
//         // exception type, requiredBytes
//         return Stream.of(// null MemoryInfo
//         Arguments.of(NullPointerException.class, 0L), // RuntimeException from getMemoryInfo()
//         Arguments.of(RuntimeException.class, 12_345L));
//     }

    /**
     * Returns a {@link MemoryInfo} instance describing the current JVM memory.
     * In production this uses {@link Runtime}, but the method is static so the
     * test suite can replace it with a mock.
     */
    public static MemoryInfo getMemoryInfo() {
        Runtime rt = Runtime.getRuntime();
        return new MemoryInfo(rt.totalMemory(), rt.freeMemory(), rt.maxMemory());
    }

    /**
     * Checks whether the JVM has at least {@code requiredBytes} of free memory.
     *
     * @param requiredBytes the number of bytes that are needed
     * @return {@code true} if the required amount of memory is available
     */
    public static boolean hasAvailableMemory(long requiredBytes) {
        // Obtain the memory snapshot – this call may be mocked in the tests.
        MemoryInfo info = getMemoryInfo();
        // The tests expect a NPE when the snapshot is null.
        if (info == null) {
            throw new NullPointerException("MemoryInfo is null");
        }
        // Non‑positive requirements are always satisfied.
        if (requiredBytes <= 0) {
            return true;
        }
        // Positive requirement: compare with the free memory reported.
        long free = info.getFreeMemory();
        return free >= requiredBytes;
    }

//     @Test
//     void hasAvailableMemory_ReturnsTrue_WhenFreeMemoryIsSufficient() {
//         long total = 2_000_000L;
//         long free = 1_500_000L;
//         long max = 4_000_000L;
//         SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(total, free, max);
//         utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
//         boolean result = SystemUtilities.hasAvailableMemory(1_000_000L);
//         assertTrue(result, "Expected true because free memory (1_500_000) >= required (1_000_000)");
//     }

//     @Test
//     void hasAvailableMemory_ReturnsFalse_WhenFreeMemoryIsInsufficient() {
//         long total = 2_000_000L;
//         long free = 300_000L;
//         long max = 4_000_000L;
//         SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(total, free, max);
//         utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
//         boolean result = SystemUtilities.hasAvailableMemory(500_000L);
//         assertFalse(result, "Expected false because free memory (300_000) < required (500_000)");
//     }

//     @Test
//     void hasAvailableMemory_ReturnsTrue_ForNegativeRequiredBytes() {
//         long total = 1_000_000L;
//         long free = 200_000L;
//         long max = 2_000_000L;
//         SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(total, free, max);
//         utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
//         boolean result = SystemUtilities.hasAvailableMemory(-1L);
//         assertTrue(result, "Negative required bytes should always be considered available");
//     }

//     @Test
//     void hasAvailableMemory_ReturnsTrue_ForZeroRequiredBytes() {
//         long total = 500_000L;
//         long free = 0L;
//         long max = 1_000_000L;
//         SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(total, free, max);
//         utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
//         boolean result = SystemUtilities.hasAvailableMemory(0L);
//         assertTrue(result, "Zero required bytes should be considered available even when free memory is zero");
//     }

//     @ParameterizedTest(name = "requiredBytes={0} ⇒ expected={1}")
//     @MethodSource("basicCases")
//     void hasAvailableMemory_Basic(long requiredBytes, boolean expected) {
//         // free memory fixed at 2048 for this group
//         SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(4096L, 2048L, 4096L);
//         utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
//         boolean result = SystemUtilities.hasAvailableMemory(requiredBytes);
//         assertEquals(expected, result, () -> "hasAvailableMemory(" + requiredBytes + ") should be " + expected);
//     }

//     @ParameterizedTest(name = "free={0}, required={1} ⇒ expected={2}")
//     @MethodSource("additionalCases")
//     void hasAvailableMemory_Additional(long freeMemory, long requiredBytes, boolean expected) {
//         long total = freeMemory + 1_000L;
//         long max = freeMemory + 2_000L;
//         SystemUtilities.MemoryInfo mockedInfo = new SystemUtilities.MemoryInfo(total, freeMemory, max);
//         utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(mockedInfo);
//         boolean result = SystemUtilities.hasAvailableMemory(requiredBytes);
//         assertEquals(expected, result, () -> "freeMemory=" + freeMemory + ", requiredBytes=" + requiredBytes + " ⇒ expected " + expected);
//     }

//     @ParameterizedTest(name = "exception={0}")
//     @MethodSource("exceptionCases")
//     void hasAvailableMemory_Exceptions(Class<? extends Throwable> exceptionClass, long requiredBytes) {
//         if (exceptionClass == NullPointerException.class) {
//             utilitiesMock.when(SystemUtilities::getMemoryInfo).thenReturn(null);
//         } else {
//             utilitiesMock.when(SystemUtilities::getMemoryInfo).thenThrow(exceptionClass);
//         }
//         assertThrows(exceptionClass, () -> SystemUtilities.hasAvailableMemory(requiredBytes), () -> "Expected " + exceptionClass.getSimpleName() + " when getMemoryInfo() " + (exceptionClass == NullPointerException.class ? "returns null" : "throws"));
//     }
}