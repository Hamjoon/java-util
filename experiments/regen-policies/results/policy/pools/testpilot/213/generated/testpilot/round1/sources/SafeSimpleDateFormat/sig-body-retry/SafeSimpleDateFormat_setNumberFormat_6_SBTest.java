package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.text.NumberFormat;
import java.text.FieldPosition;
import java.util.Calendar;

/**
 * Tests the {@link SafeSimpleDateFormat#setNumberFormat(NumberFormat)} method.
 */
public class SafeSimpleDateFormat_setNumberFormat_6_SBTest {

    @Test
    public void testSetNumberFormat() {
        // Create a SafeSimpleDateFormat whose pattern contains a numeric field (year)
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        // Mock a NumberFormat that will be injected into the SafeSimpleDateFormat
        NumberFormat mockNumberFormat = Mockito.mock(NumberFormat.class);

        // Stub the three‑argument format method that SimpleDateFormat actually calls.
        // It must append the desired string to the supplied StringBuffer and return it.
        Mockito.when(mockNumberFormat.format(
                Mockito.any(),
                Mockito.any(StringBuffer.class),
                Mockito.any(FieldPosition.class)))
                .thenAnswer(invocation -> {
                    StringBuffer sb = invocation.getArgument(1);
                    sb.append("XXXX");
                    return sb;
                });

        // Inject the mock NumberFormat
        safeSdf.setNumberFormat(mockNumberFormat);

        // Prepare a known date (2023-01-01)
        Calendar cal = Calendar.getInstance();
        cal.set(2023, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);

        // Format the date using the SafeSimpleDateFormat
        String formatted = safeSdf.format(cal.getTime());

        // Verify that the mock NumberFormat's three‑argument format method was invoked at least once
        Mockito.verify(mockNumberFormat, Mockito.atLeastOnce())
                .format(Mockito.any(),
                        Mockito.any(StringBuffer.class),
                        Mockito.any(FieldPosition.class));

        // The year part of the formatted string should be replaced by the mock's return value
        assertThat(formatted, Matchers.startsWith("XXXX"));
        // The rest of the pattern should still be present (e.g., "-01-01")
        assertThat(formatted, Matchers.endsWith("-01-01"));
    }
}
