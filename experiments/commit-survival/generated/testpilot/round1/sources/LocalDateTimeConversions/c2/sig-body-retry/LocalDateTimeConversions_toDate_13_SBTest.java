package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDate_13_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a mock Converter that pretends to convert any LocalDateTime input to a known epoch‑millis value.
        Converter mockConverter = Mockito.mock(Converter.class);
        final long expectedEpochMillis = 1_622_548_800_000L; // 2021‑06‑01T00:00:00Z

        // The input that will be passed to the method under test.
        LocalDateTime input = LocalDateTime.of(2021, 6, 1, 0, 0);

        // Configure the mock to return the expected epoch millis when asked to convert the LocalDateTime to Long.
        Mockito.when(mockConverter.convert(Mockito.eq(input), Mockito.eq(Long.class)))
               .thenReturn(expectedEpochMillis);

        // Act – invoke the method under test.
        Date actualDate = LocalDateTimeConversions.toDate(input, mockConverter);

        // Assert – the returned Date must wrap the epoch millis supplied by the mock.
        assertEquals(new Date(expectedEpochMillis), actualDate);

        // Verify – the mock was asked to convert the original argument to a Long.
        Mockito.verify(mockConverter).convert(input, Long.class);
    }
}
