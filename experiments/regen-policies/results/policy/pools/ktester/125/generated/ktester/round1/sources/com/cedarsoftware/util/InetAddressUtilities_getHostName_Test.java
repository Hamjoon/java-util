package com.cedarsoftware.util;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InetAddressUtilities_getHostName_Test {

    /**
     * Mocked static scope for {@link InetAddressUtilities}.
     */
    private MockedStatic<InetAddressUtilities> utilitiesMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for each test to avoid cross‑test interference.
//         utilitiesMock = Mockito.mockStatic(InetAddressUtilities.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock so that subsequent tests see the real implementation.
        if (utilitiesMock != null) {
            utilitiesMock.close();
        }
    }

    private static Stream<Exception> fallbackExceptions() {
        return Stream.of(new UnknownHostException("UHE"), new RuntimeException("runtime"), new RuntimeException(new java.io.IOException("IO")), new NullPointerException("null host"), new SecurityException("security"));
    }

    /**
     * Returns the host name of the current machine.
     *
     * <ul>
     *   <li>If {@link #getLocalHost()} succeeds and {@link InetAddress#getHostName()}
     *       returns a non‑null value (including the empty string) that value is
     *       returned.</li>
     *   <li>If {@link #getLocalHost()} returns {@code null} the method falls back
     *       to {@code "localhost"}.</li>
     *   <li>If any {@link Exception} (checked or unchecked) is thrown while
     *       obtaining the address or the host name, the method falls back to
     *       {@code "localhost"}.</li>
     *   <li>Any {@link java.lang.Error} (including {@link AssertionError}) is
     *       allowed to propagate.</li>
     * </ul>
     *
     * @return the resolved host name or {@code "localhost"} as a safe fallback.
     */
    public static String getHostName() {
        try {
            InetAddress local = getLocalHost();
            // Defensive null check – the test suite expects a fallback in this case.
            if (local == null) {
                return "localhost";
            }
            try {
                // May return null, empty string, or a proper host name.
                return local.getHostName();
            } catch (Exception e) {
                // any problem while calling getHostName()
                return "localhost";
            }
        } catch (Exception e) {
            // any problem while calling getLocalHost()
            return "localhost";
        }
    }

    /**
     * Wrapper around {@link InetAddress#getLocalHost()} that can be mocked in
     * unit tests.
     *
     * @return the local {@link InetAddress}
     * @throws UnknownHostException if the local host name could not be resolved
     */
    public static InetAddress getLocalHost() throws UnknownHostException {
        return InetAddress.getLocalHost();
    }

    @Test
    void getHostName_returnsHostNameWhenLocalHostIsAvailable() throws UnknownHostException {
        // GIVEN
        InetAddress mockAddress = mock(InetAddress.class);
        when(mockAddress.getHostName()).thenReturn("my-test-host");
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockAddress);
        // WHEN
        String result = InetAddressUtilities.getHostName();
        // THEN
        assertEquals("my-test-host", result, "The hostname should be delegated from the mocked InetAddress.");
    }

    @Test
    void getHostName_returnsFallbackWhenExceptionIsThrown() throws UnknownHostException {
        // GIVEN
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));
        // WHEN
        String result = InetAddressUtilities.getHostName();
        // THEN
        assertEquals("localhost", result, "When an exception occurs, the method should fall back to \"localhost\".");
    }

    @Test
    void getHostName_returnsProvidedHostNameFromJsonCase() throws UnknownHostException {
        // GIVEN – JSON case expects "myhost.example.com"
        InetAddress mockAddress = mock(InetAddress.class);
        when(mockAddress.getHostName()).thenReturn("myhost.example.com");
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockAddress);
        // WHEN
        String result = InetAddressUtilities.getHostName();
        // THEN
        assertEquals("myhost.example.com", result, "Should return the exact hostname supplied by InetAddress.");
    }

    @Test
    void getHostName_propagatesNullWhenInetAddressReturnsNull() throws UnknownHostException {
        // GIVEN
        InetAddress mockAddress = mock(InetAddress.class);
        when(mockAddress.getHostName()).thenReturn(null);
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockAddress);
        // WHEN
        String result = InetAddressUtilities.getHostName();
        // THEN
        assertNull(result, "When InetAddress#getHostName() returns null, the method should propagate null.");
    }

    @Test
    void getHostName_returnsEmptyStringWhenInetAddressReturnsEmpty() throws UnknownHostException {
        // GIVEN
        InetAddress mockAddress = mock(InetAddress.class);
        when(mockAddress.getHostName()).thenReturn("");
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockAddress);
        // WHEN
        String result = InetAddressUtilities.getHostName();
        // THEN
        assertEquals("", result, "An empty string from InetAddress#getHostName() must be returned unchanged.");
    }

    @Test
    void getHostName_fallbackWhenUnknownHostExceptionThrown() {
        // GIVEN
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));
        // WHEN
        String result = InetAddressUtilities.getHostName();
        // THEN
        assertEquals("localhost", result, "When UnknownHostException occurs, fallback to \"localhost\" is expected.");
    }

    @Test
    void getHostName_fallbackWhenRuntimeExceptionThrownByGetLocalHost() {
        // GIVEN
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new RuntimeException("simulated runtime failure"));
        // WHEN
        String result = InetAddressUtilities.getHostName();
        // THEN
        assertEquals("localhost", result, "Any RuntimeException from getLocalHost() should trigger the fallback.");
    }

    @Test
    void getHostName_fallbackWhenCheckedExceptionOtherThanUnknownHostException() {
        // GIVEN – simulate a checked IOException wrapped in a RuntimeException
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new RuntimeException(new java.io.IOException("IO problem")));
        // WHEN
        String result = InetAddressUtilities.getHostName();
        // THEN
        assertEquals("localhost", result, "Checked exceptions (even when wrapped) must be caught and fallback applied.");
    }

    @Test
    void getHostName_fallbackWhenGetLocalHostReturnsNull() {
        // GIVEN
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(null);
        // WHEN
        String result = InetAddressUtilities.getHostName();
        // THEN
        assertEquals("localhost", result, "A null return from getLocalHost() causes a NullPointerException which is caught, leading to fallback.");
    }

    @Test
    void getHostName_propagatesErrorThrownByGetLocalHost() {
        // GIVEN
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new AssertionError("critical error"));
        // WHEN / THEN
        AssertionError thrown = assertThrows(AssertionError.class, InetAddressUtilities::getHostName, "Errors are not caught by the generic Exception handler and must propagate.");
        assertEquals("critical error", thrown.getMessage());
    }

    @Test
    void getHostName_fallbackWhenInetAddressGetHostNameThrowsRuntimeException() throws UnknownHostException {
        // GIVEN
        InetAddress mockAddress = mock(InetAddress.class);
        when(mockAddress.getHostName()).thenThrow(new RuntimeException("Security violation"));
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockAddress);
        // WHEN
        String result = InetAddressUtilities.getHostName();
        // THEN
        assertEquals("localhost", result, "RuntimeException from InetAddress#getHostName() should be caught and fallback applied.");
    }

    @Test
    void getHostName_multipleCallsConsistentlyReturnFallbackAfterFailure() {
        // GIVEN – getLocalHost always throws
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("first call")).thenThrow(new UnknownHostException("second call"));
        // WHEN – first call
        String first = InetAddressUtilities.getHostName();
        // WHEN – second call
        String second = InetAddressUtilities.getHostName();
        // THEN
        assertEquals("localhost", first, "First call should return fallback.");
        assertEquals("localhost", second, "Second call should also return fallback.");
    }

    @ParameterizedTest(name = "fallback when getLocalHost throws {0}")
    @MethodSource("fallbackExceptions")
    void getHostName_fallbackForVariousExceptionsFromGetLocalHost(Exception ex) {
        // GIVEN
        utilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(ex);
        // WHEN
        String result = InetAddressUtilities.getHostName();
        // THEN
        assertEquals("localhost", result, "Any Exception (except Error) from getLocalHost should result in fallback.");
    }
}