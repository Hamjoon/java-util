package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.time.LocalDateTime;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class InstantConversions_toLocalTime_15_STest {

    @Test
    public void testToLocalTime() {
        // Create a mock Converter to verify the fallback path.
        Converter mockConverter = mock(Converter.class);
        Object unknown = new Object();
        LocalTime fallbackTime = LocalTime.of(1, 2, 3);
        // Note: Converter's signature is convert(Object source, Class<T> targetClass)
        when(mockConverter.convert(same(unknown), eq(LocalTime.class))).thenReturn(fallbackTime);

        // 1. Direct LocalTime instance – should be returned unchanged.
        LocalTime direct = LocalTime.of(9, 15, 30);
        assertSame("Direct LocalTime should be returned unchanged",
                direct, InstantConversions.toLocalTime(direct, mockConverter));

        // 2. LocalDateTime – should be converted to its LocalTime component.
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 10, 9, 15, 30);
        LocalTime fromLdt = InstantConversions.toLocalTime(ldt, mockConverter);
        assertEquals("LocalDateTime should be converted to its LocalTime part",
                LocalTime.of(9, 15, 30), fromLdt);

        // 3. String representation – should be parsed into a LocalTime.
        String timeString = "23:59:59";
        LocalTime fromString = InstantConversions.toLocalTime(timeString, mockConverter);
        assertEquals("String should be parsed into LocalTime",
                LocalTime.of(23, 59, 59), fromString);

        // 4. Unknown type – should delegate to the mock Converter.
        LocalTime fromUnknown = InstantConversions.toLocalTime(unknown, mockConverter);
        assertSame("Unknown type should be delegated to the Converter",
                fallbackTime, fromUnknown);
        verify(mockConverter, times(1)).convert(same(unknown), eq(LocalTime.class));
    }
}
