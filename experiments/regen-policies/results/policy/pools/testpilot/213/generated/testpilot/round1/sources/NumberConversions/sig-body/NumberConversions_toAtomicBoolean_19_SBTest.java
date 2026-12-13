package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link NumberConversions#toAtomicBoolean(Object, Converter)}.
 */
public class NumberConversions_toAtomicBoolean_19_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Create a mock Converter that will be used for non‑numeric inputs.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Stub the converter to return a Long value for the given String inputs.
        Mockito.when(mockConverter.convert(Mockito.eq("0"), Mockito.eq(Long.class))).thenReturn(0L);
        Mockito.when(mockConverter.convert(Mockito.eq("123"), Mockito.eq(Long.class))).thenReturn(123L);
        // Stub the converter for Integer inputs (the method may still delegate to the converter).
        Mockito.when(mockConverter.convert(Mockito.eq(0), Mockito.eq(Long.class))).thenReturn(0L);
        Mockito.when(mockConverter.convert(Mockito.eq(5), Mockito.eq(Long.class))).thenReturn(5L);

        // 1. String "0" should produce false.
        AtomicBoolean resultFalseFromStringZero = NumberConversions.toAtomicBoolean("0", mockConverter);
        assertThat(resultFalseFromStringZero.get(), Matchers.is(false));

        // 2. String "123" should produce true.
        AtomicBoolean resultTrueFromString = NumberConversions.toAtomicBoolean("123", mockConverter);
        assertThat(resultTrueFromString.get(), Matchers.is(true));

        // 3. Integer 0 should produce false.
        AtomicBoolean resultFalseFromIntZero = NumberConversions.toAtomicBoolean(0, mockConverter);
        assertThat(resultFalseFromIntZero.get(), Matchers.is(false));

        // 4. Integer 5 should produce true.
        AtomicBoolean resultTrueFromInt = NumberConversions.toAtomicBoolean(5, mockConverter);
        assertThat(resultTrueFromInt.get(), Matchers.is(true));

        // Verify that the mock converter was invoked as expected.
        Mockito.verify(mockConverter).convert("0", Long.class);
        Mockito.verify(mockConverter).convert("123", Long.class);
        Mockito.verify(mockConverter).convert(0, Long.class);
        Mockito.verify(mockConverter).convert(5, Long.class);
    }
}
