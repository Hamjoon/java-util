package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AtomicLongConversions_toLocalTime_Test {

    // real instance – we only need it as a parameter
    private Converter converter;

    /**
     * A minimal Converter that does nothing – sufficient for passing as a parameter.
     */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object from, Class<?> to) {
//             // No real conversion; this method is never called in our tests because we mock LongConversions.
//             return null;
//         }
    }

    /**
     * Converter that throws a generic ConversionException when invoked.
     */
//     private static class ThrowingConverter extends Converter {

        ThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object from, Class<?> to) {
//             throw new ConversionException("Forced conversion failure");
//         }
    }

    /**
     * Converter that throws NullPointerException.
     */
//     private static class NPEThrowingConverter extends Converter {

        NPEThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object from, Class<?> to) {
//             throw new NullPointerException("Forced NPE");
//         }
    }

    /**
     * Converter that throws IllegalArgumentException.
     */
//     private static class IllegalArgumentExceptionThrowingConverter extends Converter {

        IllegalArgumentExceptionThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object from, Class<?> to) {
//             throw new IllegalArgumentException("Forced IAE");
//         }
    }

    /**
     * Converter that throws a generic RuntimeException.
     */
//     private static class RuntimeExceptionThrowingConverter extends Converter {

        RuntimeExceptionThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object from, Class<?> to) {
//             throw new RuntimeException("Forced runtime exception");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a generic mock is sufficient – the real conversion logic is never exercised
        converter = mock(Converter.class);
    }

    /**
     * Provides successful conversion scenarios (including boundary values).
     */
//     private static Stream<SuccessCase> successCases() {
//         return Stream.of(new SuccessCase(new AtomicLong(0L), mock(Converter.class), LocalTime.of(0, 0, 0)), new SuccessCase(new AtomicLong(123_456_789L), mock(Converter.class), LocalTime.of(12, 34, 56)), new SuccessCase(new AtomicLong(Long.MAX_VALUE), mock(Converter.class), LocalTime.of(23, 59, 59)), new SuccessCase(new AtomicLong(Long.MIN_VALUE), mock(Converter.class), LocalTime.of(0, 0, 0)), new SuccessCase(new AtomicLong(-1L), mock(Converter.class), LocalTime.of(23, 59, 59)));
//     }

    @Test
    void toLocalTime_delegatesToLongConversions_andReturnsResult() {
        // GIVEN
        long atomicValue = 12_345L;
        AtomicLong atomicLong = new AtomicLong(atomicValue);
        LocalTime expected = LocalTime.of(12, 34, 56);
        try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
            mocked.when(() -> LongConversions.toLocalTime(atomicValue, converter)).thenReturn(expected);
            // WHEN
            LocalTime actual = AtomicLongConversions.toLocalTime(atomicLong, converter);
            // THEN
            assertEquals(expected, actual, "The returned LocalTime should be the stubbed value");
            mocked.verify(() -> LongConversions.toLocalTime(atomicValue, converter), times(1));
        }
    }

    @Test
    void toLocalTime_invalidSource_throwsClassCastException() {
        // GIVEN
        Object notAnAtomicLong = "not an atomic long";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> AtomicLongConversions.toLocalTime(notAnAtomicLong, converter), "Passing a non‑AtomicLong should result in ClassCastException");
    }

    @Test
    void toLocalTime_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> AtomicLongConversions.toLocalTime(nullSource, converter), "Passing null as the source should result in NullPointerException");
    }

//     @ParameterizedTest(name = "[{index}] toLocalTime should delegate and return result for value={0}")
//     @MethodSource("successCases")
//     void toLocalTime_successfulDelegation(SuccessCase tc) {
//         // GIVEN
//         long atomicValue = tc.from().get();
//         LocalTime stubbed = tc.expected();
//         try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
//             mocked.when(() -> LongConversions.toLocalTime(atomicValue, tc.conv())).thenReturn(stubbed);
//             // WHEN
//             LocalTime actual = AtomicLongConversions.toLocalTime(tc.from(), tc.conv());
//             // THEN
//             assertEquals(stubbed, actual, "The method must return the value supplied by LongConversions");
//             mocked.verify(() -> LongConversions.toLocalTime(atomicValue, tc.conv()), times(1));
//         }
//     }

    @Test
    void toLocalTime_nullConverter_propagatesNullPointerExceptionFromLongConversions() {
        // GIVEN
        AtomicLong atomicLong = new AtomicLong(42L);
        Converter nullConverter = null;
        try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
            mocked.when(() -> LongConversions.toLocalTime(42L, nullConverter)).thenThrow(NullPointerException.class);
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> AtomicLongConversions.toLocalTime(atomicLong, nullConverter), "A null Converter should be passed through and cause NPE from LongConversions");
        }
    }

    @Test
    void toLocalTime_invalidSource_throwsClassCastException_string() {
        // GIVEN
        Object notAnAtomicLong = "not an atomic long";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> AtomicLongConversions.toLocalTime(notAnAtomicLong, converter), "Providing a non‑AtomicLong should result in ClassCastException");
    }

    @Test
    void toLocalTime_invalidSource_throwsClassCastException_atomicInteger() {
        // GIVEN
        Object atomicInteger = new java.util.concurrent.atomic.AtomicInteger(5);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> AtomicLongConversions.toLocalTime(atomicInteger, converter), "Providing an AtomicInteger should result in ClassCastException");
    }

//     @Test
//     void toLocalTime_LongConversionsThrowsConversionException_propagates() {
//         // GIVEN
//         AtomicLong atomicLong = new AtomicLong(0L);
//         Converter throwingConverter = mock(Converter.class);
//         try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
//             mocked.when(() -> LongConversions.toLocalTime(0L, throwingConverter)).thenThrow(ConversionException.class);
//             // WHEN / THEN
//             assertThrows(ConversionException.class, () -> AtomicLongConversions.toLocalTime(atomicLong, throwingConverter), "ConversionException from LongConversions must propagate");
//         }
//     }

    @Test
    void toLocalTime_LongConversionsThrowsDateTimeException_propagates() {
        // GIVEN
        AtomicLong atomicLong = new AtomicLong(9_999_999_999L);
        Converter dummy = mock(Converter.class);
        try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
            mocked.when(() -> LongConversions.toLocalTime(9_999_999_999L, dummy)).thenThrow(DateTimeException.class);
            // WHEN / THEN
            assertThrows(DateTimeException.class, () -> AtomicLongConversions.toLocalTime(atomicLong, dummy), "DateTimeException from LongConversions must propagate");
        }
    }

    @Test
    void toLocalTime_converterThrowsNullPointerException_propagates() {
        // GIVEN
        AtomicLong atomicLong = new AtomicLong(5L);
        Converter npeConverter = mock(Converter.class);
        doThrow(new NullPointerException("Forced NPE")).when(npeConverter).convert(any(), any());
        try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
            mocked.when(() -> LongConversions.toLocalTime(5L, npeConverter)).thenAnswer(invocation -> {
                // Simulate real behavior: delegate to the converter which throws.
                npeConverter.convert(null, null);
                // unreachable
                return null;
            });
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> AtomicLongConversions.toLocalTime(atomicLong, npeConverter), "NullPointerException from Converter must propagate");
        }
    }

    @Test
    void toLocalTime_converterThrowsIllegalArgumentException_propagates() {
        // GIVEN
        AtomicLong atomicLong = new AtomicLong(5L);
        Converter iaeConverter = mock(Converter.class);
        doThrow(new IllegalArgumentException("Forced IAE")).when(iaeConverter).convert(any(), any());
        try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
            mocked.when(() -> LongConversions.toLocalTime(5L, iaeConverter)).thenAnswer(invocation -> {
                iaeConverter.convert(null, null);
                // unreachable
                return null;
            });
            // WHEN / THEN
            assertThrows(IllegalArgumentException.class, () -> AtomicLongConversions.toLocalTime(atomicLong, iaeConverter), "IllegalArgumentException from Converter must propagate");
        }
    }

    @Test
    void toLocalTime_converterThrowsRuntimeException_propagates() {
        // GIVEN
        AtomicLong atomicLong = new AtomicLong(5L);
        Converter runtimeConverter = mock(Converter.class);
        doThrow(new RuntimeException("Forced runtime exception")).when(runtimeConverter).convert(any(), any());
        try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
            mocked.when(() -> LongConversions.toLocalTime(5L, runtimeConverter)).thenAnswer(invocation -> {
                runtimeConverter.convert(null, null);
                // unreachable
                return null;
            });
            // WHEN / THEN
            assertThrows(RuntimeException.class, () -> AtomicLongConversions.toLocalTime(atomicLong, runtimeConverter), "RuntimeException from Converter must propagate");
        }
    }
}