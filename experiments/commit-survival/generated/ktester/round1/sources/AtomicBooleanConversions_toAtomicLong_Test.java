package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toAtomicLong_Test {

    @Mock
    private Converter // not used by the method but required for the signature
    mockConverter;

    /**
     * Supplies the test data extracted from the JSON description.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@code from} object to convert</li>
     *   <li>a {@link Converter} instance (null, mock, or dummy)</li>
     *   <li>the expected exception class (or {@code null} if no exception)</li>
     *   <li>the expected long value (or {@code null} if an exception is expected)</li>
     * </ul>
     */
    private static Stream<Arguments> provideToAtomicLongCases() {
        // a dummy Converter – the method never calls it
        Converter dummyConverter = Mockito.mock(Converter.class);
        // a Converter that would throw if used – again, the method never touches it
        Converter throwingConverter = Mockito.mock(Converter.class);
        return Stream.of(// 1. true -> 1 (converter null)
        Arguments.of(new AtomicBoolean(true), null, null, 1L), // 2. false -> 0 (converter null)
        Arguments.of(new AtomicBoolean(false), null, null, 0L), // 3. true -> 1 (non‑null dummy converter)
        Arguments.of(new AtomicBoolean(true), dummyConverter, null, 1L), // 4. false -> 0 (non‑null dummy converter)
        Arguments.of(new AtomicBoolean(false), dummyConverter, null, 0L), // 5. true -> 1 (throwing converter – should still succeed)
        Arguments.of(new AtomicBoolean(true), throwingConverter, null, 1L), // 6. non‑AtomicBoolean source -> ClassCastException
        Arguments.of(Boolean.TRUE, null, ClassCastException.class, null));
    }

    @Test
    void toAtomicLong_whenAtomicBooleanTrue_returnsAtomicLongWithOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(1L, result.get(), "AtomicLong value should be 1 for true AtomicBoolean");
    }

    @Test
    void toAtomicLong_whenAtomicBooleanFalse_returnsAtomicLongWithZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(0L, result.get(), "AtomicLong value should be 0 for false AtomicBoolean");
    }

    @Test
    void toAtomicLong_whenNullSource_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toAtomicLong(source, mockConverter), "Passing null should result in NullPointerException");
    }

    @ParameterizedTest(name = "{index}: from={0}, converter={1}")
    @MethodSource("provideToAtomicLongCases")
    void toAtomicLong_parameterized(Object from, Converter converter, Class<? extends Throwable> expectedException, Long expectedValue) {
        if (expectedException != null) {
            // Expect an exception – the result should never be produced.
            assertThrows(expectedException, () -> AtomicBooleanConversions.toAtomicLong(from, converter));
        } else {
            // Normal conversion – verify the produced AtomicLong.
            AtomicLong result = AtomicBooleanConversions.toAtomicLong(from, converter);
            assertNotNull(result, "Result must not be null");
            assertEquals(expectedValue.longValue(), result.get(), "AtomicLong value does not match expected for input: " + from);
        }
    }
}
