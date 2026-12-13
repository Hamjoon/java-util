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
        Object source = new Object(); // the actual value is irrelevant – the mock will supply the result
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 8, 15,
                10, 15, 30, 0,
                ZoneId.of("Europe/Paris")
        );
        LocalTime expectedLocalTime = expectedZdt.toLocalTime();

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, ZonedDateTime.class)).thenReturn(expectedZdt);

        // Act
        LocalTime actual = ZonedDateTimeConversions.toLocalTime(source, mockConverter);

        // Assert
        assertEquals("The LocalTime extracted from the ZonedDateTime should match", expectedLocalTime, actual);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, ZonedDateTime.class);
    }
}
