package com.cedarsoftware.util;

import java.text.SimpleDateFormat;
import java.util.stream.Stream;
import java.util.TimeZone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setTimeZone_Test {

    /**
     * Mocked static methods of {@link SafeSimpleDateFormat}.
     */
    private MockedStatic<SafeSimpleDateFormat> safeSimpleDateFormatStatic;

    /**
     * Mocked {@link SimpleDateFormat} that will be returned by the static factory.
     */
    private SimpleDateFormat mockDelegate;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock SimpleDateFormat that will act as the delegate.
        mockDelegate = mock(SimpleDateFormat.class);
        // Mock the static method getDateFormat(String) to always return the mock delegate.
        safeSimpleDateFormatStatic = mockStatic(SafeSimpleDateFormat.class);
        safeSimpleDateFormatStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock so it does not affect other tests.
        if (safeSimpleDateFormatStatic != null) {
            safeSimpleDateFormatStatic.close();
        }
    }

    /**
     * Helper that disables the static mock for the duration of a test that
     * needs the real {@code getDateFormat} implementation.
     */
    private void disableStaticMock() {
        if (safeSimpleDateFormatStatic != null) {
            safeSimpleDateFormatStatic.close();
            safeSimpleDateFormatStatic = null;
        }
    }

    static Stream<Arguments> utcFormattingProvider() {
        return Stream.of(Arguments.of("UTC", "1970-01-01 00:00:00"));
    }

    @Test
    void setTimeZone_delegatesToUnderlyingSimpleDateFormat() {
        // GIVEN
        String format = "yyyy/MM/dd";
        TimeZone tz = TimeZone.getTimeZone("UTC");
        // WHEN
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(format);
        safeSdf.setTimeZone(tz);
        // THEN
        // Verify that the delegate SimpleDateFormat received the same TimeZone.
        verify(mockDelegate, times(1)).setTimeZone(tz);
        // Verify that getDateFormat was invoked twice (construction + setTimeZone).
        safeSimpleDateFormatStatic.verify(() -> SafeSimpleDateFormat.getDateFormat(format), times(2));
    }
}
