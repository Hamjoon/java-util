package com.cedarsoftware.util;

import java.text.*;
import java.util.*;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link SafeSimpleDateFormat#setNumberFormat(NumberFormat)}.
 */
@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setNumberFormat_Test {

    /**
     * Mocked static methods of {@link SafeSimpleDateFormat}.
     */
    private MockedStatic<SafeSimpleDateFormat> mockedStatic;

    /**
     * Mocked delegate {@link SimpleDateFormat} returned by {@code SafeSimpleDateFormat.getDateFormat}.
     */
    private SimpleDateFormat mockDelegate;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock SimpleDateFormat that will act as the internal delegate.
        mockDelegate = mock(SimpleDateFormat.class);
        // Mock the static method getDateFormat(String) to always return the mock delegate.
        mockedStatic = mockStatic(SafeSimpleDateFormat.class);
        mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString()))
                    .thenReturn(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock so it does not affect other tests.
        if (mockedStatic != null) {
            mockedStatic.close();
        }
    }

    /**
     * Supplies the two normal‑behavior scenarios described in the JSON.
     */
    private static Stream<Arguments> provideNumberFormatScenarios() {
        return Stream.of(
                Arguments.of(new DecimalFormat("00"), "2023-04-07"),
                Arguments.of(new DecimalFormat("'X'"), "X-X-X")
        );
    }

    @Test
    void setNumberFormat_delegatesToUnderlyingSimpleDateFormat() {
        // Mock the delegate SimpleDateFormat that SafeSimpleDateFormat will use.
        SimpleDateFormat mockDelegate = mock(SimpleDateFormat.class);
        try (MockedStatic<SafeSimpleDateFormat> mockedStatic = mockStatic(SafeSimpleDateFormat.class)) {
            mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString()))
                        .thenReturn(mockDelegate);

            // GIVEN – a SafeSimpleDateFormat instance (constructor will call the mocked static method)
            String pattern = "yyyy/MM/dd";
            SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);

            // AND – a custom NumberFormat that we want to set
            NumberFormat customNumberFormat = mock(NumberFormat.class);

            // WHEN – invoking the method under test
            safeSdf.setNumberFormat(customNumberFormat);

            // THEN – the underlying SimpleDateFormat should receive the same NumberFormat instance.
            // The constructor already called setNumberFormat once (with the default NumberFormat),
            // so we verify that the custom instance is passed exactly once after the method call.
            verify(mockDelegate, times(2)).setNumberFormat(any(NumberFormat.class));
            verify(mockDelegate).setNumberFormat(customNumberFormat);
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: using NumberFormat {0} expects \"{1}\"")
    @MethodSource("provideNumberFormatScenarios")
    void setNumberFormat_usesCustomNumberFormat(NumberFormat nf, String expected) {
        // GIVEN – a SafeSimpleDateFormat with a standard pattern (real SimpleDateFormat is used).
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        // AND – the custom NumberFormat supplied by the test data.
        safeSdf.setNumberFormat(nf);

        // AND – a deterministic date (2023‑04‑07).
        Calendar cal = Calendar.getInstance();
        cal.set(2023, Calendar.APRIL, 7, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        // WHEN – formatting the date.
        String actual = safeSdf.format(date);

        // THEN – the output must match the expectation, proving that the custom
        // NumberFormat was actually used by the underlying SimpleDateFormat.
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setNumberFormat_null_throwsNullPointerException() {
        // GIVEN – a SafeSimpleDateFormat using the real SimpleDateFormat implementation.
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        // THEN – the underlying SimpleDateFormat throws NPE when setNumberFormat(null) is called.
        assertThrows(NullPointerException.class, () -> safeSdf.setNumberFormat(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setNumberFormat_invalidPattern_throwsIllegalArgumentException() {
        // An obviously malformed pattern (unterminated quote) that SimpleDateFormat rejects.
        String malformedPattern = "yyyy-MM-'";

        // WHEN – constructing the SafeSimpleDateFormat and then calling setNumberFormat,
        // the underlying SimpleDateFormat creation should fail.
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(malformedPattern);
        NumberFormat nf = new DecimalFormat("00");

        // THEN – an IllegalArgumentException is expected.
        assertThrows(IllegalArgumentException.class, () -> safeSdf.setNumberFormat(nf));
    }
}