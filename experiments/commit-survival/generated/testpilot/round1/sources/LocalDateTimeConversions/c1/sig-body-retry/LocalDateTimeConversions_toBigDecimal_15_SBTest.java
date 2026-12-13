package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigDecimal_15_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a Converter instance with default options and a known LocalDateTime at the epoch.
        Converter converter = new Converter(new ConverterOptions());
        LocalDateTime epoch = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);

        // Act: convert the LocalDateTime to a BigDecimal via the method under test.
        BigDecimal result = LocalDateTimeConversions.toBigDecimal(epoch, converter);

        // Assert: the result should be exactly zero, because the instant represented is the epoch start.
        assertEquals("Conversion of epoch LocalDateTime should yield BigDecimal.ZERO",
                     BigDecimal.ZERO, result);
    }
}
