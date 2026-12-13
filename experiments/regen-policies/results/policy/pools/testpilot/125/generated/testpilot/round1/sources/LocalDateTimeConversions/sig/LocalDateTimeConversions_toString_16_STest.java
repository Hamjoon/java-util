package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;

public class LocalDateTimeConversions_toString_16_STest {

    @Test
    public void testToString() {
        // Arrange – a known LocalDateTime and a mock Converter that returns a predictable String
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 12, 34, 56);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(ldt, String.class))
               .thenReturn("2023-05-17T12:34:56");

        // Act – invoke the method under test
        String result = LocalDateTimeConversions.toString(ldt, mockConverter);

        // Assert – the result matches the mock's return value and the converter was called correctly
        assertEquals("2023-05-17T12:34:56", result);
        Mockito.verify(mockConverter).convert(ldt, String.class);

        // Additional sanity check – null input should yield null (no conversion attempted)
        assertNull(LocalDateTimeConversions.toString(null, mockConverter));
    }
}
