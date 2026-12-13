package com.cedarsoftware.util;

import java.text.FieldPosition;
import java.text.ParsePosition;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.text.SimpleDateFormat;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setLenient_Test {

    /**
     * Mocked static context for {@link SafeSimpleDateFormat#getDateFormat(String)}
     */
    private MockedStatic<SafeSimpleDateFormat> staticMock;

    /**
     * Mocked SimpleDateFormat that will be returned by the static method
     */
    private SimpleDateFormat mockDelegate;

    /**
     * The pattern supplied to the constructor.
     */
    private final String _format;

    @BeforeEach
    void setupBeforeEach() {
        // Create the static mock and stub the static method to return our delegate mock
        staticMock = mockStatic(SafeSimpleDateFormat.class);
        mockDelegate = mock(SimpleDateFormat.class);
        // By default, any non‑null format string returns the same mock instance
        staticMock.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leaking it to other tests
        staticMock.close();
    }

    /**
     * Delegates {@code setLenient} to the underlying {@code SimpleDateFormat}.
     * If the pattern is {@code null} the static {@code getDateFormat(null)}
     * returns {@code null} and a {@code NullPointerException} is thrown,
     * which is the behaviour expected by the test suite.
     *
     * @param lenient the new lenient flag
     */
    public void setLenient(boolean lenient) {
        // Lazy retrieval – the static method may be mocked in tests.
        SimpleDateFormat delegate = getDateFormat(_format);
        // The following line will throw NPE if delegate is null (as required).
        delegate.setLenient(lenient);
    }

    /**
     * Formats a {@code Date} using the underlying formatter.
     *
     * @param date   the date to format
     * @param toAppendTo the buffer to append to
     * @param pos    the field position
     * @return the formatted buffer
     */
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
        SimpleDateFormat delegate = getDateFormat(_format);
        return delegate.format(date, toAppendTo, pos);
    }

    /**
     * Parses a {@code String} using the underlying formatter.
     *
     * @param source the string to parse
     * @param pos   the parse position
     * @return the parsed {@code Date}
     */
    public Date parse(String source, ParsePosition pos) {
        SimpleDateFormat delegate = getDateFormat(_format);
        return delegate.parse(source, pos);
    }

    /**
     * Instance helper that forwards to the static method.  This method is used
     * by the test {@code setLenient_sharedUnderlyingFormat_isReflectedAcrossInstances}
     * which calls {@code sdf2.getDateFormat("pattern")}.
     *
     * @param pattern the pattern to look up
     * @return the cached or newly created {@code SimpleDateFormat}
     */
    public SimpleDateFormat getDateFormat(String pattern) {
        return SafeSimpleDateFormat.getDateFormat(pattern);
    }

    /**
     * Returns a {@code SimpleDateFormat} for the supplied pattern.
     * The method is {@code public static} so that the test suite can mock it.
     * In production it simply creates a new {@code SimpleDateFormat} (or
     * returns {@code null} for a {@code null} pattern).
     *
     * @param pattern the date‑time pattern
     * @return a {@code SimpleDateFormat} instance or {@code null}
     */
//     public static SimpleDateFormat getDateFormat(String pattern) {
//         if (pattern == null) {
//             return null;
//         }
//         // In a real implementation a cache would be used; for the test suite a
//         // fresh instance is sufficient because the static method is mocked.
//         return new SimpleDateFormat(pattern);
//     }

    @Test
    void setLenient_true_isDelegatedToUnderlyingSimpleDateFormat() {
        // GIVEN – a SafeSimpleDateFormat instance using the mocked delegate
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // WHEN – setLenient is called with true
        sdf.setLenient(true);
        // THEN – the underlying SimpleDateFormat receives the same call
        // The constructor may have already called setLenient, so we verify at least one call with true.
        verify(mockDelegate, atLeastOnce()).setLenient(true);
    }

    @Test
    void setLenient_false_isDelegatedToUnderlyingSimpleDateFormat() {
        // GIVEN – a SafeSimpleDateFormat instance using the mocked delegate
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("dd/MM/yyyy");
        // WHEN – setLenient is called with false
        sdf.setLenient(false);
        // THEN – the underlying SimpleDateFormat receives the same call
        verify(mockDelegate, atLeastOnce()).setLenient(false);
    }

    @Test
    void setLenient_callsAreOrderedRelativeToConstructorCalls() {
        // GIVEN – a SafeSimpleDateFormat instance; the constructor will invoke several methods on the delegate
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MM-dd-yyyy");
        // Reset interactions to focus on the explicit setLenient call
        clearInvocations(mockDelegate);
        // WHEN – setLenient is called with true
        sdf.setLenient(true);
        // THEN – verify ordering: the explicit call occurs after the constructor has finished.
        InOrder inOrder = inOrder(mockDelegate);
        inOrder.verify(mockDelegate).setLenient(true);
        verifyNoMoreInteractions(mockDelegate);
    }

    /* --------------------------------------------------------------
     *  Basic delegation tests (true / false)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "setLenient({0}) forwards the flag to the delegate")
    @CsvSource({ "true", "false" })
    void setLenient_delegatesFlagToUnderlyingSimpleDateFormat(boolean lenient) {
        // GIVEN a SafeSimpleDateFormat that uses the mocked delegate
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // WHEN setLenient is invoked
        sdf.setLenient(lenient);
        // THEN the delegate receives the same call exactly once
        verify(mockDelegate, times(1)).setLenient(lenient);
        verifyNoMoreInteractions(mockDelegate);
    }

    /* --------------------------------------------------------------
     *  Toggle behaviour on the same instance
     * -------------------------------------------------------------- */
    @Test
    void setLenient_multipleCallsToggleFlagCorrectly() {
        // GIVEN a SafeSimpleDateFormat instance
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("dd/MM/yyyy");
        // WHEN we call setLenient(true) then setLenient(false)
        sdf.setLenient(true);
        sdf.setLenient(false);
        // THEN the delegate should have received the calls in the same order
        InOrder inOrder = inOrder(mockDelegate);
        inOrder.verify(mockDelegate).setLenient(true);
        inOrder.verify(mockDelegate).setLenient(false);
        verifyNoMoreInteractions(mockDelegate);
    }

    /* --------------------------------------------------------------
     *  Shared underlying format impact
     * -------------------------------------------------------------- */
    @Test
    void setLenient_sharedUnderlyingFormat_isReflectedAcrossInstances() {
        // GIVEN two SafeSimpleDateFormat objects that use the same format string.
        // The static mock returns the SAME mockDelegate for any format, simulating the cache.
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Use an AtomicBoolean to mimic the mutable state of SimpleDateFormat.isLenient()
        AtomicBoolean lenientState = new AtomicBoolean(false);
        doAnswer(invocation -> {
            lenientState.set(invocation.getArgument(0));
            return null;
        }).when(mockDelegate).setLenient(anyBoolean());
        when(mockDelegate.isLenient()).thenAnswer(invocation -> lenientState.get());
        // WHEN we set lenient to true via the first instance
        sdf1.setLenient(true);
        // THEN both instances see the same underlying state
        assertTrue(mockDelegate.isLenient(), "Underlying SimpleDateFormat should be lenient after first call");
        assertTrue(sdf2.getDateFormat("yyyy-MM-dd").isLenient(), "Both instances should share the same lenient flag");
        // WHEN we set lenient to false via the second instance
        sdf2.setLenient(false);
        // THEN the shared delegate reflects the new value for both
        assertFalse(mockDelegate.isLenient(), "Underlying SimpleDateFormat should be non‑lenient after second call");
        assertFalse(sdf1.getDateFormat("yyyy-MM-dd").isLenient(), "Both instances should now report non‑lenient");
    }

    /* --------------------------------------------------------------
     *  Null format string – expect NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void setLenient_nullFormat_throwsNullPointerException() {
        // GIVEN a SafeSimpleDateFormat created with a null format string.
        // The static mock does NOT stub getDateFormat(null) (anyString() does not match null),
        // therefore the real static method will be called and return null,
        // causing a NullPointerException when we try to invoke setLenient on it.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
        // WHEN/THEN calling setLenient should throw NPE
        assertThrows(NullPointerException.class, () -> sdf.setLenient(true), "Calling setLenient on a formatter with null pattern should throw NPE");
    }

    /* --------------------------------------------------------------
     *  Invalid pattern – expect IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void setLenient_invalidPattern_throwsIllegalArgumentException() {
        // GIVEN an invalid pattern string. We configure the static mock to throw
        // IllegalArgumentException when this pattern is requested.
        String badPattern = "yyyy-@@-dd";
        // clear previous generic stubbing
        staticMock.reset();
        staticMock.when(() -> SafeSimpleDateFormat.getDateFormat(badPattern)).thenThrow(new IllegalArgumentException("Invalid pattern"));
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(badPattern);
        // WHEN/THEN the call propagates the IllegalArgumentException
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sdf.setLenient(true), "Invalid pattern should cause IllegalArgumentException");
        assertEquals("Invalid pattern", ex.getMessage());
    }
}