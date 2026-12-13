package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StringConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // ----- 1. Convert a numeric String using a mocked Converter -----
        Converter mockConverter = mock(Converter.class);
        // The implementation of StringConversions.toAtomicLong asks the converter to produce an AtomicLong,
        // not a Long, so we stub that exact call.
        when(mockConverter.convert(eq("42"), eq(AtomicLong.class))).thenReturn(new AtomicLong(42L));

        AtomicLong resultFromString = StringConversions.toAtomicLong("42", mockConverter);
        assertNotNull("Result should not be null", resultFromString);
        assertThat("AtomicLong value should match converted long", resultFromString.get(), is(42L));

        // Verify that the converter was indeed called for the String case
        verify(mockConverter, times(1)).convert(eq("42"), eq(AtomicLong.class));

        // ----- 2. Convert a Number directly (no conversion needed) -----
        // The mock should not be invoked for a Number input
        AtomicLong resultFromNumber = StringConversions.toAtomicLong(99L, mockConverter);
        assertNotNull("Result should not be null", resultFromNumber);
        assertThat("AtomicLong value should match the original number", resultFromNumber.get(), is(99L));

        // Ensure no additional interactions with the mock for the Number case
        verifyNoMoreInteractions(mockConverter);

        // ----- 3. Convert a null reference (should yield 0) -----
        AtomicLong resultFromNull = StringConversions.toAtomicLong(null, mockConverter);
        assertNotNull("Result should not be null", resultFromNull);
        assertThat("AtomicLong value for null input should be 0", resultFromNull.get(), is(0L));

        // The mock should not be called for null either
        verifyNoMoreInteractions(mockConverter);
    }
}
