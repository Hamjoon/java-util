package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Year;
import org.mockito.Mockito;

public class YearConversions_toBigDecimal_10_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a Year instance and a mock Converter
        Year year = Year.of(2023);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        BigDecimal result = YearConversions.toBigDecimal(year, mockConverter);

        // Assert: the result should be a BigDecimal representing the year value
        assertEquals(new BigDecimal("2023"), result);

        // Verify that the converter was not used for a Year instance
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
