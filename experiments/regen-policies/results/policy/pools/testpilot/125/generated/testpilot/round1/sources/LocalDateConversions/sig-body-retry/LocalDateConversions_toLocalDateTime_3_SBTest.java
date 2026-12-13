package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link LocalDateConversions#toLocalDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toLocalDateTime_3_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: create a mock Converter that pretends to convert any input to a known ZonedDateTime
        Converter converter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));

        // The library's toZonedDateTime implementation ultimately calls
        // converter.convert(Object source, Class<T> targetClass)
        Mockito.when(converter.convert(Mockito.eq("irrelevant input"), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act: invoke the method under test
        Object dummyInput = "irrelevant input";
        LocalDateTime result = LocalDateConversions.toLocalDateTime(dummyInput, converter);

        // Assert: the result should be the LocalDateTime part of the mocked ZonedDateTime
        assertEquals("The LocalDateTime should match the one extracted from the mocked ZonedDateTime",
                     expectedZdt.toLocalDateTime(), result);

        // Verify that the converter was asked to convert the exact input to ZonedDateTime
        Mockito.verify(converter).convert(Mockito.eq(dummyInput), Mockito.eq(ZonedDateTime.class));
    }
}
