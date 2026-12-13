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
        // Each test gets its own SafeSimpleDateFormat instance whose delegate is mocked.
        safeSdf = createSutWithMockedDelegate();
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leaking it into other tests.
        if (staticMock != null) {
            staticMock.close();
        }
    }

    /**
     * Creates a {@link SafeSimpleDateFormat} with a mocked underlying {@link SimpleDateFormat}.
     * The static method {@code SafeSimpleDateFormat.getDateFormat(String)} is mocked only for the
     * duration of this method, ensuring no static‑mock leakage between tests.
     */
    private SafeSimpleDateFormat createSutWithMockedDelegate() {
        mockedSdf = mock(SimpleDateFormat.class);
        try (MockedStatic<SafeSimpleDateFormat> staticMock = mockStatic(SafeSimpleDateFormat.class)) {
            staticMock.when(() -> SafeSimpleDateFormat.getDateFormat(DEFAULT_PATTERN)).thenReturn(mockedSdf);
            return new SafeSimpleDateFormat(DEFAULT_PATTERN);
        }
    }

    @Test
    void format_delegatesToUnderlyingSimpleDateFormat_andReturnsAppendedBuffer() {
        // GIVEN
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
        // Verify that the underlying SimpleDateFormat.format was invoked with the correct arguments.
        verify(mockedSdf, times(1)).format(eq(epoch), same(buffer), same(fp));
    }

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
