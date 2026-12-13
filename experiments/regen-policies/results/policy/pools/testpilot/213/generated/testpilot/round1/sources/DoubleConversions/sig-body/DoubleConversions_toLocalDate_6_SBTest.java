package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link DoubleConversions#toLocalDate(Object, Converter)}.
 */
public class DoubleConversions_toLocalDate_6_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: create a mock Converter that will return a known ZonedDateTime
        Converter converter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 17, 12, 30, 0, 0, ZoneId.of("UTC"));
        Object dummyInput = new Object(); // the actual value is irrelevant – the mock will handle it

        // Stub the converter to return the expected ZonedDateTime when asked for one
        Mockito.when(converter.convert(dummyInput, ZonedDateTime.class)).thenReturn(expectedZdt);

        // Act: invoke the method under test
        LocalDate result = DoubleConversions.toLocalDate(dummyInput, converter);

        // Assert: the result should be the LocalDate part of the ZonedDateTime we supplied
        assertEquals("The LocalDate returned should match the ZonedDateTime's date component",
                     expectedZdt.toLocalDate(), result);

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1)).convert(dummyInput, ZonedDateTime.class);
    }
}
