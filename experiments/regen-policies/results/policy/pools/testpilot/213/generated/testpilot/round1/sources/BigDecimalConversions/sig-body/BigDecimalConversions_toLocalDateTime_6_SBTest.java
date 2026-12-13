package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BigDecimalConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a LocalDateTime instance that should be returned unchanged
        LocalDateTime expected = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
        // A mock Converter – the method should not invoke any conversion on it for this input
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the method under test
        LocalDateTime actual = BigDecimalConversions.toLocalDateTime(expected, mockConverter);

        // Assert: the result is the same instance/value and the converter was never used
        assertEquals("The returned LocalDateTime should match the input value", expected, actual);
        verifyNoInteractions(mockConverter);
    }
}
