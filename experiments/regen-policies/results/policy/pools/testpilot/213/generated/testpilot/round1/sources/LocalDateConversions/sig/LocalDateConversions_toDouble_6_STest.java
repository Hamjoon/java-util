package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;

public class LocalDateConversions_toDouble_6_STest {

    @Test
    public void testToDouble() {
        // Arrange
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        LocalDate y2k   = LocalDate.of(2000, 1, 1);
        Converter dummyConverter = null; // not used by the conversion logic

        // Act
        double epochResult = LocalDateConversions.toDouble(epoch, dummyConverter);
        double y2kResult   = LocalDateConversions.toDouble(y2k, dummyConverter);

        // Assert
        // 1970‑01‑01 is the epoch, so the double representation should be 0.0
        assertEquals(0.0, epochResult, 0.0);

        // For other dates the conversion should be the epoch‑day count as a double
        double expectedY2k = (double) y2k.toEpochDay();
        assertEquals(expectedY2k, y2kResult, 0.0);
    }
}
