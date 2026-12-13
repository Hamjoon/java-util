package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import java.util.Date;
import java.text.NumberFormat;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class SafeSimpleDateFormat_setNumberFormat_6_STest {

    @Test
    public void testSetNumberFormat() {
        // Arrange: a date whose millisecond component is known (345 ms)
        Date date = new Date(12_345L);               // 12 seconds + 345 ms
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("SSS");

        // Create a mock NumberFormat that always returns the string "XYZ"
        NumberFormat mockNumberFormat = mock(NumberFormat.class);
        // SafeSimpleDateFormat uses the long‑overload of NumberFormat.format()
        when(mockNumberFormat.format(anyLong())).thenReturn("XYZ");
        // (also stub the double overload just in case)
        when(mockNumberFormat.format(anyDouble())).thenReturn("XYZ");

        // Act: install the mock NumberFormat and format the date
        sdf.setNumberFormat(mockNumberFormat);
        String formatted = sdf.format(date);

        // Assert: the result should be the value returned by the mock
        assertEquals("XYZ", formatted);

        // Verify that the mock's format method was invoked with the expected millisecond value (345)
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(mockNumberFormat).format(captor.capture());
        assertEquals(345L, captor.getValue().longValue());
    }
}
