package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Tests for {@link BigDecimalConversions#toLocalDate(Object, Converter)}.
 */
public class BigDecimalConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a BigDecimal representing the epoch day of the desired LocalDate
        LocalDate expectedDate = LocalDate.of(2023, 5, 17);
        BigDecimal epochDay = BigDecimal.valueOf(expectedDate.toEpochDay());

        // The converter is not used for this path, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        LocalDate result = BigDecimalConversions.toLocalDate(epochDay, mockConverter);

        // Assert: the result should be the expected LocalDate
        assertEquals(expectedDate, result);
    }
}
