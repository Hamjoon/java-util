package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toLocalTime_6_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange
        ZonedDateTime source = ZonedDateTime.of(
                2023, 8, 15,
                10, 15, 30, 0,
                ZoneId.of("Europe/Paris")
        );
        LocalTime expectedLocalTime = source.toLocalTime();

        // The Converter is not used by the current implementation of toLocalTime,
        // but we still provide a mock to satisfy the method signature.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        LocalTime actual = ZonedDateTimeConversions.toLocalTime(source, mockConverter);

        // Assert
        assertEquals("The LocalTime extracted from the ZonedDateTime should match",
                expectedLocalTime, actual);
        // No verification of the mock is performed because the implementation
        // does not invoke the Converter for this conversion.
    }
}
