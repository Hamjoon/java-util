package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_getCurrentProcessId_Test {

    /**
     * Mock for the static {@link ManagementFactory} class.
     */
    private MockedStatic<ManagementFactory> managementFactoryMock;

    /**
     * Mock for the {@link RuntimeMXBean} returned by the static call.
     */
    private RuntimeMXBean runtimeMxBeanMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock RuntimeMXBean and wire it to the static ManagementFactory call.
        runtimeMxBeanMock = mock(RuntimeMXBean.class);
        managementFactoryMock = Mockito.mockStatic(ManagementFactory.class);
        managementFactoryMock.when(ManagementFactory::getRuntimeMXBean).thenReturn(runtimeMxBeanMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid side‑effects on other tests.
        if (managementFactoryMock != null) {
            managementFactoryMock.close();
        }
    }

    private static Stream<Arguments> pidProvider() {
        return Stream.of(// Valid PID extraction
        arguments("12345@hostname", 12345L, "Numeric PID followed by '@'"), arguments("0@my-machine", 0L, "Zero PID is valid"), arguments("987654321@somehost", 987654321L, "Large numeric PID without overflow"), arguments("12345@host@domain", 12345L, "Multiple '@' – only first delimiter matters"), arguments("0000123@myhost", 123L, "PID with leading zeros"), arguments("+4567@host", 4567L, "PID with leading '+' sign"), // Maximum long PID
        arguments("9223372036854775807@host", 9223372036854775807L, "Maximum long value should be parsed successfully"), // Edge cases that result in 0
        arguments("12345myhost", 0L, "Missing '@' delimiter"), arguments("@hostname", 0L, "'@' as first character"), arguments("", 0L, "Empty MXBean name"), arguments("abcde@host", 0L, "Non‑numeric PID part"), arguments("12a34@host", 0L, "Mixed alphanumeric PID"), arguments("-123@host", 0L, "Negative PID (NumberFormatException)"), arguments("9223372036854775808@host", 0L, "Overflow PID (exceeds Long.MAX_VALUE)"), arguments(" 7890@host", 0L, "Leading whitespace before PID"), arguments("1234 \t@host", 0L, "Whitespace inside PID part (tab)"), arguments(" @host", 0L, "PID part consists only of spaces"), arguments("١٢٣@host", 0L, "Unicode Eastern Arabic digits are not recognized"), arguments("123\n@host", 0L, "Newline inside PID part"));
    }

    private static Stream<Arguments> nullProvider() {
        return Stream.of(arguments("When MXBean name is null, a NullPointerException is thrown"));
    }

    @Test
    void testGetCurrentProcessId_ValidPid() {
        // Simulate a typical MXBean name: "12345@myhost"
        when(runtimeMxBeanMock.getName()).thenReturn("12345@myhost");
        long pid = SystemUtilities.getCurrentProcessId();
        assertEquals(12345L, pid, "PID should be parsed correctly from the MXBean name");
    }

    @Test
    void testGetCurrentProcessId_NoAtSymbol() {
        // Name without the '@' separator – method should return 0.
        when(runtimeMxBeanMock.getName()).thenReturn("12345myhost");
        long pid = SystemUtilities.getCurrentProcessId();
        assertEquals(0L, pid, "When '@' is missing, the method must return 0");
    }

    @Test
    void testGetCurrentProcessId_AtAtStart() {
        // Name where '@' is the first character – index == 0, also returns 0.
        when(runtimeMxBeanMock.getName()).thenReturn("@myhost");
        long pid = SystemUtilities.getCurrentProcessId();
        assertEquals(0L, pid, "When '@' is at position 0, the method must return 0");
    }

    @Test
    void testGetCurrentProcessId_NumberFormatException() {
        // Name where the part before '@' is not a number.
        when(runtimeMxBeanMock.getName()).thenReturn("abcde@myhost");
        long pid = SystemUtilities.getCurrentProcessId();
        assertEquals(0L, pid, "If parsing fails, the method must return 0");
    }

    @Test
    void testGetCurrentProcessId_EmptyString() {
        // Empty string – indexOf returns -1, leading to 0.
        when(runtimeMxBeanMock.getName()).thenReturn("");
        long pid = SystemUtilities.getCurrentProcessId();
        assertEquals(0L, pid, "Empty MXBean name should result in 0");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests – normal return values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("pidProvider")
    void testGetCurrentProcessId_ParsedValues(String jvmName, long expectedPid, String description) {
        when(runtimeMxBeanMock.getName()).thenReturn(jvmName);
        long actual = SystemUtilities.getCurrentProcessId();
        assertEquals(expectedPid, actual, description);
    }

    /* --------------------------------------------------------------
     *  Parameterized test – expected NullPointerException
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullProvider")
    void testGetCurrentProcessId_NullJvmName(String description) {
        when(runtimeMxBeanMock.getName()).thenReturn(null);
        assertThrows(NullPointerException.class, SystemUtilities::getCurrentProcessId, description);
    }

    /* --------------------------------------------------------------
     *  Legacy individual tests (kept for backward compatibility)
     * -------------------------------------------------------------- */
    @Test
    void testGetCurrentProcessId_ValidPid_Legacy() {
        when(runtimeMxBeanMock.getName()).thenReturn("12345@myhost");
        long pid = SystemUtilities.getCurrentProcessId();
        assertEquals(12345L, pid, "PID should be parsed correctly from the MXBean name");
    }

    @Test
    void testGetCurrentProcessId_NoAtSymbol_Legacy() {
        when(runtimeMxBeanMock.getName()).thenReturn("12345myhost");
        long pid = SystemUtilities.getCurrentProcessId();
        assertEquals(0L, pid, "When '@' is missing, the method must return 0");
    }

    @Test
    void testGetCurrentProcessId_AtAtStart_Legacy() {
        when(runtimeMxBeanMock.getName()).thenReturn("@myhost");
        long pid = SystemUtilities.getCurrentProcessId();
        assertEquals(0L, pid, "When '@' is at position 0, the method must return 0");
    }

    @Test
    void testGetCurrentProcessId_NumberFormatException_Legacy() {
        when(runtimeMxBeanMock.getName()).thenReturn("abcde@myhost");
        long pid = SystemUtilities.getCurrentProcessId();
        assertEquals(0L, pid, "If parsing fails, the method must return 0");
    }

    @Test
    void testGetCurrentProcessId_EmptyString_Legacy() {
        when(runtimeMxBeanMock.getName()).thenReturn("");
        long pid = SystemUtilities.getCurrentProcessId();
        assertEquals(0L, pid, "Empty MXBean name should result in 0");
    }
}
