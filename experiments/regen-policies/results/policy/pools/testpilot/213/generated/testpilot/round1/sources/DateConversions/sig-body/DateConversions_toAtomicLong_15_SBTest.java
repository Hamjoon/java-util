package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class DateConversions_toAtomicLong_15_SBTest {

    @Test
    public void testToAtomicLong() {
        // ----- case 1: direct numeric conversion (no Converter supplied) -----
        Long sourceNumber = 9_876L;
        AtomicLong result1 = DateConversions.toAtomicLong(sourceNumber, null);
        assertNotNull("Result should never be null", result1);
        assertThat("AtomicLong should contain the same long value as the source Number",
                result1.get(), is(sourceNumber));

        // ----- case 2: conversion via a mocked Converter -----
        // Prepare a mock Converter that knows how to turn the String "12345" into a Long
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(eq("12345"), eq(Long.class)))
               .thenReturn(12_345L);

        // Use the mock Converter in the toAtomicLong call
        AtomicLong result2 = DateConversions.toAtomicLong("12345", mockConverter);
        assertNotNull("Result should never be null when using a Converter", result2);
        assertThat("AtomicLong should contain the long value supplied by the mock Converter",
                result2.get(), is(12_345L));

        // Verify that the mock Converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq("12345"), eq(Long.class));
    }
}
