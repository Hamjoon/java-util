package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;

public class LocalDateTimeConversions_toString_16_STest {

    @Test
    public void testToString() {
        // Arrange – a known LocalDateTime and a mock Converter (not used by the implementation)
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 12, 34, 56);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        String result = LocalDateTimeConversions.toString(ldt, mockConverter);

        // Assert – the result matches the LocalDateTime's default string representation
        assertEquals("2023-05-17T12:34:56", result);

        // The implementation does not delegate to the Converter, so verify no interaction
        Mockito.verifyNoInteractions(mockConverter);

        // Additional sanity check – null input should yield null (no conversion attempted)
        assertNull(LocalDateTimeConversions.toString(null, mockConverter));
    }
}
