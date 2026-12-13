package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.InetAddress;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

@ExtendWith(MockitoExtension.class)
class InetAddressUtilities_getHostName_Test {

    /**
     * Mocked static context for {@link InetAddressUtilities}.
     */
    private MockedStatic<InetAddressUtilities> inetUtilitiesMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for every test so stubbing does not leak.
        inetUtilitiesMock = mockStatic(InetAddressUtilities.class);
        // By default we want the real implementation of getHostName() to be executed.
        inetUtilitiesMock.when(InetAddressUtilities::getHostName).thenCallRealMethod();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        if (inetUtilitiesMock != null) {
            inetUtilitiesMock.close();
        }
    }

    @Test
    @DisplayName("getHostName() returns the host name provided by InetAddress")
    void getHostName_ReturnsRealHostName() throws UnknownHostException {
        // Arrange
        InetAddress mockInet = mock(InetAddress.class);
        when(mockInet.getHostName()).thenReturn("my-test-host");
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // Act
        String result = InetAddressUtilities.getHostName();
        // Assert
        assertEquals("my-test-host", result, "When getLocalHost() succeeds, getHostName() should return the InetAddress host name.");
    }

    @Test
    @DisplayName("getHostName() falls back to \"localhost\" when an exception occurs")
    void getHostName_FallsBackToLocalhostOnException() throws UnknownHostException {
        // Arrange
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));
        // Act
        String result = InetAddressUtilities.getHostName();
        // Assert
        assertEquals("localhost", result, "When getLocalHost() throws, getHostName() should return the fallback value \"localhost\".");
    }

    @Test
    @DisplayName("Normal flow – successful hostname retrieval (Unicode hostname)")
    void getHostName_ReturnsUnicodeHostName() throws UnknownHostException {
        // Arrange
        InetAddress mockInet = mock(InetAddress.class);
        String unicodeHost = "服务器-测试.example.org";
        when(mockInet.getHostName()).thenReturn(unicodeHost);
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // Act
        String result = InetAddressUtilities.getHostName();
        // Assert
        assertEquals(unicodeHost, result, "Unicode hostnames must be returned unchanged.");
    }

    @Test
    @DisplayName("getHostName() returns null when InetAddress.getHostName() returns null")
    void getHostName_PropagatesNullHostname() throws UnknownHostException {
        // Arrange
        InetAddress mockInet = mock(InetAddress.class);
        when(mockInet.getHostName()).thenReturn(null);
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // Act
        String result = InetAddressUtilities.getHostName();
        // Assert
        assertNull(result, "A null hostname from InetAddress should be propagated as null.");
    }

    @Test
    @DisplayName("getHostName() returns empty string when InetAddress.getHostName() returns empty")
    void getHostName_EmptyStringReturned() throws UnknownHostException {
        // Arrange
        InetAddress mockInet = mock(InetAddress.class);
        when(mockInet.getHostName()).thenReturn("");
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // Act
        String result = InetAddressUtilities.getHostName();
        // Assert
        assertEquals("", result, "An empty hostname string should be returned unchanged.");
    }

    @Test
    @DisplayName("Exception flow – getHostName() of InetAddress throws RuntimeException")
    void getHostName_RuntimeExceptionFromInetAddress() throws UnknownHostException {
        // Arrange
        InetAddress mockInet = mock(InetAddress.class);
        when(mockInet.getHostName()).thenThrow(new RuntimeException("simulated runtime"));
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // Act
        String result = InetAddressUtilities.getHostName();
        // Assert
        assertEquals("localhost", result, "RuntimeException from InetAddress#getHostName() should be caught and fallback to \"localhost\".");
    }

    @Test
    @DisplayName("Exception flow – getLocalHost() throws SecurityException")
    void getHostName_SecurityExceptionFromGetLocalHost() {
        // Arrange
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new SecurityException("simulated security"));
        // Act
        String result = InetAddressUtilities.getHostName();
        // Assert
        assertEquals("localhost", result, "SecurityException from getLocalHost() should be caught and fallback to \"localhost\".");
    }

    @Test
    @DisplayName("Error propagation – InetAddress.getHostName() throws AssertionError")
    void getHostName_AssertionErrorPropagates() throws UnknownHostException {
        // Arrange
        InetAddress mockInet = mock(InetAddress.class);
        when(mockInet.getHostName()).thenThrow(new AssertionError("assertion failure"));
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(mockInet);
        // Act & Assert
        AssertionError error = assertThrows(AssertionError.class, InetAddressUtilities::getHostName, "Errors should not be caught; they must propagate.");
        assertEquals("assertion failure", error.getMessage());
    }

    @Test
    @DisplayName("Exception flow – getLocalHost() returns null causing NullPointerException")
    void getHostName_NullFromGetLocalHost() {
        // Arrange
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenReturn(null);
        // Act
        String result = InetAddressUtilities.getHostName();
        // Assert
        assertEquals("localhost", result, "NullPointerException caused by a null InetAddress should be caught and fallback to \"localhost\".");
    }

    @Test
    @DisplayName("Exception flow – getLocalHost() throws IllegalArgumentException")
    void getHostName_IllegalArgumentExceptionFromGetLocalHost() {
        // Arrange
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new IllegalArgumentException("bad argument"));
        // Act
        String result = InetAddressUtilities.getHostName();
        // Assert
        assertEquals("localhost", result, "Unchecked exceptions from getLocalHost() must be caught and fallback to \"localhost\".");
    }

    @Test
    @DisplayName("Exception flow – getLocalHost() throws IOException (checked)")
    void getHostName_IOExceptionFromGetLocalHost() {
        // Arrange
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new IOException("IO problem"));
        // Act
        String result = InetAddressUtilities.getHostName();
        // Assert
        assertEquals("localhost", result, "Checked exceptions from getLocalHost() must be caught and fallback to \"localhost\".");
    }

    @Test
    @DisplayName("Error propagation – System.err.println throws SecurityException during catch handling")
    void getHostName_SystemErrThrowsSecurityException() throws UnknownHostException {
        // Arrange
        // Simulate getLocalHost throwing an exception so the catch block executes.
        inetUtilitiesMock.when(InetAddressUtilities::getLocalHost).thenThrow(new UnknownHostException("trigger catch"));
        // Replace System.err with a PrintStream that throws SecurityException on println.
        PrintStream originalErr = System.err;
        PrintStream throwingErr = new PrintStream(new OutputStream() {

            @Override
            public void write(int b) {
                // no‑op
            }
        }) {

            @Override
            public void println(String x) {
                throw new SecurityException("System.err failure");
            }
        };
        System.setErr(throwingErr);
        try {
            // Act & Assert
            SecurityException secEx = assertThrows(SecurityException.class, InetAddressUtilities::getHostName, "SecurityException from System.err.println should propagate.");
            assertEquals("System.err failure", secEx.getMessage());
        } finally {
            // Restore original System.err to avoid side effects on other tests.
            System.setErr(originalErr);
        }
    }
}
