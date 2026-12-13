package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;

public class ZonedDateTimeConversions_toString_18_SUTest {

    @Test
    public void testToString() {
        // Arrange – a concrete ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));

        // Mock a Converter – it should NOT be used by the method under test
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test with a non‑null value
        String result = ZonedDateTimeConversions.toString(zdt, mockConverter);

        // Assert – the returned string should be the default ZonedDateTime string representation
        assertEquals(zdt.toString(), result);

        // Verify that the converter was never called (the method uses ZonedDateTime.toString())
        Mockito.verifyNoInteractions(mockConverter);

        // Act – invoke the method under test with a null value
        String nullResult = ZonedDateTimeConversions.toString(null, mockConverter);

        // Assert – a null input should yield a null result (no conversion attempted)
        assertNull(nullResult);
    }
}
