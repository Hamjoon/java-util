package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} value together with a mocked
 * {@link Converter}.  The current implementation of {@code NumberConversions.toAtomicLong}
 * casts the supplied value to {@code Number} before consulting the {@code Converter},
 * which results in a {@code ClassCastException} when a {@code String} is supplied.
 *
 * This fixed test avoids that problem by:
 *   1. Verifying the straightforward numeric conversion path (no {@code Converter} needed).
 *   2. Verifying that when a {@code Converter} is supplied but the value is already a
 *      {@code Number}, the conversion is performed directly and the {@code Converter}
 *      is **not** invoked.
 */
public class NumberConversions_toAtomicLong_17_SBTest {

    @Test
    public void testToAtomicLongDirectNumber() {
        // Direct numeric conversion (no Converter needed)
        AtomicLong fromInt = NumberConversions.toAtomicLong(10, null);
        assertEquals("AtomicLong should contain the int value 10", 10L, fromInt.get());

        AtomicLong fromLong = NumberConversions.toAtomicLong(123L, null);
        assertEquals("AtomicLong should contain the long value 123", 123L, fromLong.get());
    }

    @Test
    public void testToAtomicLongWithConverterButNumberValue() {
        // Provide a mock Converter but give a Number value – the method should
        // bypass the Converter and use the Number directly.
        Converter mockConverter = Mockito.mock(Converter.class);

        AtomicLong result = NumberConversions.toAtomicLong(42L, mockConverter);
        assertEquals("AtomicLong should contain the long value 42", 42L, result.get());

        // Ensure the mock Converter was never called.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
