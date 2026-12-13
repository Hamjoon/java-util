package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code OffsetDateTimeConversions.toLocalDate(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toLocalDate_4_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – create a mock Converter that returns a known OffsetDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetDateTime expectedOdt = OffsetDateTime.of(
                2021, 5, 15,               // year, month, day
                10, 30, 0, 0,              // hour, minute, second, nano
                ZoneOffset.ofHours(-4));   // offset

        Mockito.when(mockConverter.convert(
                Mockito.any(),
                Mockito.eq(OffsetDateTime.class)))
                .thenReturn(expectedOdt);

        // Act – invoke the method under test
        LocalDate result = OffsetDateTimeConversions.toLocalDate("any input", mockConverter);

        // Assert – the LocalDate part of the OffsetDateTime should be returned
        assertEquals(LocalDate.of(2021, 5, 15), result);

        // Verify that the converter was called with the original object and the correct target type
        Mockito.verify(mockConverter).convert("any input", OffsetDateTime.class);
    }
}
