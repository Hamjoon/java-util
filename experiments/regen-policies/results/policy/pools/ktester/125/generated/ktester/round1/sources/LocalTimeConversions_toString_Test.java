package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toString_Test {

    @Mock
    private Converter // supplied only to satisfy the method signature
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (the @Mock field above)
        MockitoAnnotations.openMocks(this);
    }

    private static Stream<Arguments> provideTypicalTimes() {
        return Stream.of(// Standard LocalTime without nanoseconds
        Arguments.of(LocalTime.of(13, 45, 30), LocalTime.of(13, 45, 30).format(DateTimeFormatter.ISO_LOCAL_TIME)), // Midnight
        Arguments.of(LocalTime.of(0, 0, 0), LocalTime.of(0, 0, 0).format(DateTimeFormatter.ISO_LOCAL_TIME)), // LocalTime with nanosecond precision
        Arguments.of(LocalTime.of(23, 59, 59, 123_456_789), LocalTime.of(23, 59, 59, 123_456_789).format(DateTimeFormatter.ISO_LOCAL_TIME)));
    }

    private static Stream<Arguments> provideInvalidTypes() {
        return Stream.of(// String
        Arguments.of("13:45:30"), // java.util.Date
        Arguments.of(java.util.Date.from(java.time.Instant.now())));
    }

    private static Stream<Arguments> provideBoundaryNanosecondValues() {
        return Stream.of(// Maximum LocalTime (23:59:59.999999999)
        Arguments.of(LocalTime.MAX, LocalTime.MAX.format(DateTimeFormatter.ISO_LOCAL_TIME)), // Single nanosecond (should retain leading zeros)
        Arguments.of(LocalTime.of(0, 0, 0, 1), LocalTime.of(0, 0, 0, 1).format(DateTimeFormatter.ISO_LOCAL_TIME)));
    }

    @Test
    void toStringFormatsLocalTime_WithNanos() {
        // given
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        String expected = time.format(DateTimeFormatter.ISO_LOCAL_TIME);
        // when
        String actual = LocalTimeConversions.toString(time, mockConverter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toStringFormatsLocalTime_WithoutNanos() {
        // given
        // seconds and nanos are zero
        LocalTime time = LocalTime.of(9, 5);
        String expected = time.format(DateTimeFormatter.ISO_LOCAL_TIME);
        // when
        String actual = LocalTimeConversions.toString(time, mockConverter);
        // then
        assertEquals(expected, actual);
    }

//     @Test
//     void toStringThrowsNullPointerExceptionWhenFromIsNull() {
//         // given
//         Object nullObj = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> LocalTimeConversions.toString(nullObj, mockConverter));
//         verifyNoInteractions(mockConverter);
//     }

    @Test
    void toStringThrowsClassCastExceptionWhenFromIsNotLocalTime() {
        // given
        Object notATime = "2023-01-01T12:00:00";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toString(notATime, mockConverter));
    }

    /* --------------------------------------------------------------------- *
     *  Group: Normal behavior – typical times
     * --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] from={0} => expected=\"{1}\"")
//     @MethodSource("provideTypicalTimes")
//     void toStringFormatsTypicalTimes(LocalTime from, String expected) {
//         // when
//         String actual = LocalTimeConversions.toString(from, mockConverter);
//         // then
//         assertEquals(expected, actual);
//         verifyNoInteractions(mockConverter);
//     }

    /* --------------------------------------------------------------------- *
     *  Group: Converter argument ignored
     * --------------------------------------------------------------------- */
//     @Test
//     void toStringIgnoresNonNullConverterArgument() {
//         // given
//         LocalTime time = LocalTime.of(12, 0, 0);
//         // a distinct mock
//         Converter dummyConverter = mock(Converter.class);
//         // when
//         String actual = LocalTimeConversions.toString(time, dummyConverter);
//         // then
//         String expected = time.format(DateTimeFormatter.ISO_LOCAL_TIME);
//         assertEquals(expected, actual);
//         // The method must not interact with the supplied converter
//         verifyNoInteractions(dummyConverter);
//     }

    /* --------------------------------------------------------------------- *
     *  Group: Boundary nanosecond values
     * --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] from={0} => expected=\"{1}\"")
//     @MethodSource("provideBoundaryNanosecondValues")
//     void toStringFormatsBoundaryNanosecondValues(LocalTime from, String expected) {
//         // when
//         String actual = LocalTimeConversions.toString(from, mockConverter);
//         // then
//         assertEquals(expected, actual);
//         verifyNoInteractions(mockConverter);
//     }
}