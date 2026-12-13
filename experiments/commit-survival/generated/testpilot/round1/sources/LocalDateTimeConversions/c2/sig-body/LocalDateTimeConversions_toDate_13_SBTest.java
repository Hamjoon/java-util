package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDate_13_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a mock Converter that pretends to convert any input to a known epoch‑millis value.
        Converter mockConverter = Mockito.mock(Converter.class);
        final long expectedEpochMillis = 1_622_548_800_000L; // 2021‑06‑01T00:00:00Z
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(expectedEpochMillis);

        // Act – invoke the method under test.
        Date actualDate = LocalDateTimeConversions.toDate("ignored input", mockConverter);

        // Assert – the returned Date must wrap the epoch millis supplied by the mock.
        assertEquals(new Date(expectedEpochMillis), actualDate);

        // Verify – the mock was asked to convert the original argument to a Long.
        Mockito.verify(mockConverter).convert("ignored input", Long.class);
    }
}
