package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class InetAddressUtilities_getIpAddress_Test {

    /**
     * Mocked static context for {@link InetAddressUtilities}.
     */
    private MockedStatic<InetAddressUtilities> mockedStatic;

    /**
     * Captures anything written to {@code System.err}.
     */
    private ByteArrayOutputStream errContent;

    /**
     * Preserve the original {@code System.err} so we can restore it after each test.
     */
    private final PrintStream originalErr = System.err;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mocked static context for the utility class.
        mockedStatic = Mockito.mockStatic(InetAddressUtilities.class);
        // By default we want the real implementation of getIpAddress() to be executed.
        mockedStatic.when(InetAddressUtilities::getIpAddress).thenCallRealMethod();
        // Prepare a stream to capture System.err output.
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock and restore System.err.
        mockedStatic.close();
        System.setErr(originalErr);
    }

    /**
     * Supplies various IPv4 and IPv6 byte arrays together with a human‑readable
     * description for the parameterized test above.
     */
    private static Stream<Arguments> successfulIpProvider() {
        return Stream.of(arguments(new byte[] { 127, 0, 0, 1 }, "Loopback IPv4 address (127.0.0.1)"), arguments(new byte[] { (byte) 192, (byte) 168, 1, 100 }, "Typical LAN IPv4 address (192.168.1.100)"), arguments(new byte[] { 0, 0, 0, 0 }, "Edge case IPv4 address (0.0.0.0)"), arguments(new byte[] { // 2001:db8
        32, // 2001:db8
        1, // 2001:db8
        13, // 2001:db8
        (byte) 184, 0, 0, 0, 0, 0, 0, 0, 0, // ::1
        0, // ::1
        0, // ::1
        0, // ::1
        1 }, "IPv6 address (2001:db8::1)"));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(arguments(new UnknownHostException("simulated unknown host"), "Checked UnknownHostException"), arguments(new SecurityException("simulated security violation"), "Unchecked RuntimeException (SecurityException)"), arguments(null, "Null InetAddress (simulated by returning null)"));
    }

    @Test
    void getIpAddress_returnsActualAddress_whenLocalHostSucceeds() throws Exception {
        // ----- given ---------------------------------------------------------
        // Expected byte array that a real InetAddress would return.
        byte[] expected = new byte[] { (byte) 192, (byte) 168, 1, 10 };
        // Mock an InetAddress instance.
        InetAddress mockInet = Mockito.mock(InetAddress.class);
        Mockito.when(mockInet.getAddress()).thenReturn(expected);
        // Stub the static getLocalHost() to return our mock.
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // ----- when ----------------------------------------------------------
        byte[] actual = InetAddressUtilities.getIpAddress();
        // ----- then ----------------------------------------------------------
        assertArrayEquals(expected, actual, "The returned IP address should match the mocked address.");
        assertEquals("", errContent.toString().trim(), "No error should be printed on success.");
    }

    @Test
    void getIpAddress_returnsZeroArray_whenLocalHostThrows() throws Exception {
        // ----- given ---------------------------------------------------------
        // Simulate a failure when trying to obtain the local host.
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));
        // ----- when ----------------------------------------------------------
        byte[] actual = InetAddressUtilities.getIpAddress();
        // ----- then ----------------------------------------------------------
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "When getLocalHost() throws, the method should return a zeroed byte array.");
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("Failed to obtain computer's IP address"), "An error message should be printed to System.err on failure.");
    }

    /**
     * Parameterized test that verifies {@code getIpAddress()} forwards the
     * exact byte array returned by {@code InetAddress#getAddress()}.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("successfulIpProvider")
    void getIpAddress_returnsAddress_unchanged(byte[] mockedAddress, String description) throws Exception {
        // ----- given ---------------------------------------------------------
        InetAddress mockInet = Mockito.mock(InetAddress.class);
        Mockito.when(mockInet.getAddress()).thenReturn(mockedAddress);
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // ----- when ----------------------------------------------------------
        byte[] actual = InetAddressUtilities.getIpAddress();
        // ----- then ----------------------------------------------------------
        assertArrayEquals(mockedAddress, actual, "The returned IP address should match the mocked address.");
        assertEquals("", errContent.toString().trim(), "No error output should be produced on successful retrieval.");
    }

    /**
     * Parameterized test that forces {@code getLocalHost()} to throw a checked
     * or unchecked exception. The method should swallow the exception,
     * print an error message to {@code System.err}, and return the default
     * zeroed byte array.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("exceptionProvider")
    void getIpAddress_returnsZeroArray_whenExceptionThrown(Exception toThrow, String description) throws Exception {
        // ----- given ---------------------------------------------------------
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenThrow(toThrow);
        // ----- when ----------------------------------------------------------
        byte[] actual = InetAddressUtilities.getIpAddress();
        // ----- then ----------------------------------------------------------
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "When getLocalHost() throws, the method must return a zeroed byte array.");
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("Failed to obtain computer's IP address"), "An error message should be printed to System.err on failure.");
    }

    /**
     * Special case where {@code getLocalHost()} returns {@code null}.
     * The subsequent call to {@code null.getAddress()} throws a
     * {@link NullPointerException}, which is caught as an {@code Exception}
     * by the method under test.
     */
    @Test
    void getIpAddress_returnsZeroArray_whenLocalHostIsNull() throws Exception {
        // ----- given ---------------------------------------------------------
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenReturn(null);
        // ----- when ----------------------------------------------------------
        byte[] actual = InetAddressUtilities.getIpAddress();
        // ----- then ----------------------------------------------------------
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "When getLocalHost() returns null, the method should return the default zero array.");
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("Failed to obtain computer's IP address"), "An error message should be printed to System.err when a NullPointerException occurs.");
    }

    /**
     * Verifies that {@code Error}s (e.g., {@link AssertionError}) are not
     * caught by the generic {@code catch (Exception)} block and therefore
     * propagate to the caller.
     */
    @Test
    void getIpAddress_propagatesError_whenLocalHostThrowsError() {
        // ----- given ---------------------------------------------------------
        mockedStatic.when(InetAddressUtilities::getLocalHost).thenThrow(new AssertionError("simulated assertion error"));
        // ----- when / then --------------------------------------------------
        AssertionError thrown = assertThrows(AssertionError.class, InetAddressUtilities::getIpAddress, "Errors should propagate and not be transformed into the default address.");
        assertEquals("simulated assertion error", thrown.getMessage(), "The original error message must be preserved.");
    }
}
