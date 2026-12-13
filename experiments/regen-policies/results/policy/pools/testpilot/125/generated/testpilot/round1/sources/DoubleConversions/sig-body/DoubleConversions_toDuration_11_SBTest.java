package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import org.mockito.Mockito;

public class DoubleConversions_toDuration_11_SBTest {

    @Test
    public void testToDuration() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- Positive double with fractional part ----
        Double pos = 123.456789012;
        Duration resultPos = DoubleConversions.toDuration(pos, mockConverter);
        long secondsPos = (long) pos; // 123
        long nanosPos = (long) ((pos - secondsPos) * 1_000_000_000L); // 456_789_012
        Duration expectedPos = Duration.ofSeconds(secondsPos, nanosPos);
        assertEquals("Positive double conversion failed", expectedPos, resultPos);

        // ---- Negative double with fractional part ----
        Double neg = -5.25;
        Duration resultNeg = DoubleConversions.toDuration(neg, mockConverter);
        long secondsNeg = (long) neg; // -5 (truncates toward zero)
        long nanosNeg = (long) ((neg - secondsNeg) * 1_000_000_000L); // -250_000_000
        Duration expectedNeg = Duration.ofSeconds(secondsNeg, nanosNeg);
        assertEquals("Negative double conversion failed", expectedNeg, resultNeg);

        // ---- Zero value ----
        Double zero = 0.0;
        Duration resultZero = DoubleConversions.toDuration(zero, mockConverter);
        assertEquals("Zero double conversion failed", Duration.ZERO, resultZero);
    }
}
