package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;

public class DateConversions_toLocalDateTime_11_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a ZonedDateTime source (the method will extract the LocalDateTime directly)
        ZonedDateTime source = ZonedDateTime.of(
                2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC")
        );
        LocalDateTime expectedLdt = source.toLocalDateTime();

        // Mock a Converter – it should NOT be used for a ZonedDateTime source
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        LocalDateTime actual = DateConversions.toLocalDateTime(source, mockConverter);

        // Assert – the result should be the LocalDateTime part of the supplied ZonedDateTime
        assertEquals("The LocalDateTime returned should match the expected value",
                     expectedLdt, actual);

        // Verify – the converter was never called because the source type is already a ZonedDateTime
        Mockito.verifyNoInteractions(mockConverter);
    }
}
