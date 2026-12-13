package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class DateConversions_toAtomicLong_15_SBTest {

    @Test
    public void testToAtomicLong() {
        // ----- case 1: direct Date conversion (no Converter supplied) -----
        Date sourceDate = new Date(9_876L);
        AtomicLong result1 = DateConversions.toAtomicLong(sourceDate, null);
        assertNotNull("Result should never be null", result1);
        assertThat("AtomicLong should contain the same long value as the source Date's time",
                result1.get(), is(sourceDate.getTime()));

        // ----- case 2: conversion via a mocked Converter -----
        // Prepare a mock Converter that knows how to turn the String "12345" into a Date
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Date mockedDate = new Date(12_345L);
        Mockito.when(mockConverter.convert(eq("12345"), eq(Date.class)))
               .thenReturn(mockedDate);

        // Use the mock Converter in the toAtomicLong call
        AtomicLong result2 = DateConversions.toAtomicLong("12345", mockConverter);
        assertNotNull("Result should never be null when using a Converter", result2);
        assertThat("AtomicLong should contain the long value supplied by the mock Converter",
                result2.get(), is(mockedDate.getTime()));

        // Verify that the mock Converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq("12345"), eq(Date.class));
    }
}
