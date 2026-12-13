package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.text.FieldPosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.text.DateFormat;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_format_Test {

    /**
     * The format pattern used for the {@link SafeSimpleDateFormat} instance under test.
     */
    private static final String PATTERN = "yyyy-MM-dd";

    /**
     * Instance of the class under test.
     */
    private SafeSimpleDateFormat safeSdf;

    /**
     * Mocked static context for {@link SafeSimpleDateFormat#getDateFormat(String)}.
     */
    private MockedStatic<SafeSimpleDateFormat> staticMock;

    /**
     * Mocked {@link SimpleDateFormat} that will be returned from the static method.
     */
    private SimpleDateFormat mockedSdf;

    /**
     * Default pattern used by the @BeforeEach setup.
     */
    private static final String DEFAULT_PATTERN = "yyyy-MM-dd";

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock SimpleDateFormat that will be returned by the static method.
        mockedSdf = mock(SimpleDateFormat.class);
        // Mock the static method getDateFormat(String) to return the mocked SimpleDateFormat.
        staticMock = mockStatic(SafeSimpleDateFormat.class);
        staticMock.when(() -> SafeSimpleDateFormat.getDateFormat(PATTERN)).thenReturn(mockedSdf);
        // Now create the SafeSimpleDateFormat instance – its constructor will call the
        // mocked static method, but we do not care about the constructor side‑effects here.
        safeSdf = new SafeSimpleDateFormat(PATTERN);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leaking it into other tests.
        if (staticMock != null) {
            staticMock.close();
        }
    }

//     private static Stream<BasicCase> basicCases() {
//         // 1970‑01‑01T00:00:00Z
//         Date epoch = new Date(0L);
//         return Stream.of(new BasicCase("Formats the epoch with a full date‑time pattern and an empty buffer.", "yyyy-MM-dd HH:mm:ss", epoch, "", "1970-01-01 00:00:00"), new BasicCase("Ensures the formatted text is appended to an existing non‑empty buffer.", "yyyy-MM-dd HH:mm:ss", epoch, "Start:", "Start:1970-01-01 00:00:00"));
//     }

    @Test
    void format_delegatesToUnderlyingSimpleDateFormat_andReturnsAppendedBuffer() {
        // GIVEN
        // 1970‑01‑01T00:00:00Z
        Date epoch = new Date(0L);
        StringBuffer buffer = new StringBuffer();
        FieldPosition fp = new FieldPosition(0);
        // Stub the mock SimpleDateFormat to append a known string and return the buffer.
        when(mockedSdf.format(eq(epoch), any(StringBuffer.class), any(FieldPosition.class))).thenAnswer(invocation -> {
            StringBuffer sb = invocation.getArgument(1);
            sb.append("1970-01-01");
            return sb;
        });
        // WHEN
        StringBuffer result = safeSdf.format(epoch, buffer, fp);
        // THEN
        assertSame(buffer, result, "The returned StringBuffer should be the same instance passed in.");
        assertEquals("1970-01-01", result.toString(), "The buffer should contain the formatted date string produced by the delegated SimpleDateFormat.");
        // Verify that the static factory was called exactly once with the expected pattern.
        staticMock.verify(() -> SafeSimpleDateFormat.getDateFormat(PATTERN), times(1));
        // Verify that the underlying SimpleDateFormat.format was invoked with the correct arguments.
        verify(mockedSdf, times(1)).format(eq(epoch), same(buffer), same(fp));
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("basicCases")
//     void format_basicPattern(BasicCase tc) {
//         // -----------------------------------------------------------------
//         // Arrange – create a dedicated static mock for the specific pattern.
//         // -----------------------------------------------------------------
//         SimpleDateFormat localMock = mock(SimpleDateFormat.class);
//         try (MockedStatic<SafeSimpleDateFormat> localStatic = mockStatic(SafeSimpleDateFormat.class)) {
//             localStatic.when(() -> SafeSimpleDateFormat.getDateFormat(tc.pattern())).thenReturn(localMock);
//             SafeSimpleDateFormat localSdf = new SafeSimpleDateFormat(tc.pattern());
//             // Stub the delegate to append the expected formatted string.
//             when(localMock.format(eq(tc.date()), any(StringBuffer.class), any(FieldPosition.class))).thenAnswer(invocation -> {
//                 StringBuffer sb = invocation.getArgument(1);
//                 sb.append(tc.expectedResult().substring(tc.initialBuffer().length()));
//                 return sb;
//             });
//             StringBuffer buffer = new StringBuffer(tc.initialBuffer());
//             FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);
//             // -------------------------------------------------------------
//             // Act
//             // -------------------------------------------------------------
//             StringBuffer result = localSdf.format(tc.date(), buffer, fp);
//             // -------------------------------------------------------------
//             // Assert
//             // -------------------------------------------------------------
//             assertSame(buffer, result, "Returned buffer should be the same instance supplied.");
//             assertEquals(tc.expectedResult(), result.toString(), "Buffer content must match the expected formatted string.");
//             // Verify interactions.
//             localStatic.verify(() -> SafeSimpleDateFormat.getDateFormat(tc.pattern()), times(1));
//             verify(localMock, times(1)).format(eq(tc.date()), same(buffer), same(fp));
//         }
//     }

    /* --------------------------------------------------------------
     *  Null argument handling – each case expects a NullPointerException.
     * -------------------------------------------------------------- */
    @Test
    void format_nullDate_throwsNullPointerException() {
        // Arrange
        Date nullDate = null;
        StringBuffer buffer = new StringBuffer();
        FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);
        when(mockedSdf.format(isNull(), any(StringBuffer.class), any(FieldPosition.class))).thenThrow(new NullPointerException("date is null"));
        // Act & Assert
        assertThrows(NullPointerException.class, () -> safeSdf.format(nullDate, buffer, fp), "Formatting with a null Date should propagate NullPointerException.");
        verify(mockedSdf, times(1)).format(isNull(), same(buffer), same(fp));
    }

    @Test
    void format_nullStringBuffer_throwsNullPointerException() {
        // Arrange
        Date date = new Date(0L);
        StringBuffer nullBuffer = null;
        FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);
        when(mockedSdf.format(any(Date.class), isNull(), any(FieldPosition.class))).thenThrow(new NullPointerException("StringBuffer is null"));
        // Act & Assert
        assertThrows(NullPointerException.class, () -> safeSdf.format(date, nullBuffer, fp), "Formatting with a null StringBuffer should propagate NullPointerException.");
        verify(mockedSdf, times(1)).format(same(date), isNull(), same(fp));
    }

    @Test
    void format_nullFieldPosition_throwsNullPointerException() {
        // Arrange
        Date date = new Date(0L);
        StringBuffer buffer = new StringBuffer();
        FieldPosition nullFp = null;
        when(mockedSdf.format(any(Date.class), any(StringBuffer.class), isNull())).thenThrow(new NullPointerException("FieldPosition is null"));
        // Act & Assert
        assertThrows(NullPointerException.class, () -> safeSdf.format(date, buffer, nullFp), "Formatting with a null FieldPosition should propagate NullPointerException.");
        verify(mockedSdf, times(1)).format(same(date), same(buffer), isNull());
    }

    /* --------------------------------------------------------------
     *  Invalid pattern handling – constructor receives a bad pattern.
     * -------------------------------------------------------------- */
    @Test
    void format_invalidPattern_throwsIllegalArgumentException() {
        // Arrange
        String badPattern = "yyyy-MM-!!";
        SimpleDateFormat dummy = mock(SimpleDateFormat.class);
        try (MockedStatic<SafeSimpleDateFormat> localStatic = mockStatic(SafeSimpleDateFormat.class)) {
            localStatic.when(() -> SafeSimpleDateFormat.getDateFormat(badPattern)).thenThrow(new IllegalArgumentException("Invalid pattern"));
            SafeSimpleDateFormat localSdf = new SafeSimpleDateFormat(badPattern);
            Date date = new Date(0L);
            StringBuffer buffer = new StringBuffer();
            FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);
            // Act & Assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> localSdf.format(date, buffer, fp), "An invalid pattern should cause IllegalArgumentException from the delegate.");
            assertTrue(ex.getMessage().contains("Invalid pattern"));
        }
    }

    /* --------------------------------------------------------------
     *  Null pattern handling – constructor receives null format string.
     * -------------------------------------------------------------- */
    @Test
    void format_nullFormatString_throwsNullPointerException() {
        // Arrange
        String nullPattern = null;
        try (MockedStatic<SafeSimpleDateFormat> localStatic = mockStatic(SafeSimpleDateFormat.class)) {
            localStatic.when(() -> SafeSimpleDateFormat.getDateFormat(nullPattern)).thenThrow(new NullPointerException("format string is null"));
            SafeSimpleDateFormat localSdf = new SafeSimpleDateFormat(nullPattern);
            Date date = new Date(0L);
            StringBuffer buffer = new StringBuffer();
            FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);
            // Act & Assert
            NullPointerException ex = assertThrows(NullPointerException.class, () -> localSdf.format(date, buffer, fp), "A null format string should result in NullPointerException from the delegate.");
            assertTrue(ex.getMessage().contains("format string is null"));
        }
    }
}