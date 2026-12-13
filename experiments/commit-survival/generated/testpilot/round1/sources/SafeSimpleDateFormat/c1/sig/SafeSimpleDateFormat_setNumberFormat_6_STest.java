package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.NumberFormat;
import java.text.DecimalFormat;
import java.lang.reflect.Field;

/**
 * Tests the {@code setNumberFormat(NumberFormat)} method of {@link SafeSimpleDateFormat}.
 * The test verifies that the supplied {@link NumberFormat} instance is stored internally
 * and later used by the formatter.  Because the internal field is private, reflection
 * is used to retrieve it and compare it with the instance passed to the setter.
 */
public class SafeSimpleDateFormat_setNumberFormat_6_STest {

    @Test
    public void testSetNumberFormat() throws Exception {
        // Arrange: create a SafeSimpleDateFormat and a custom NumberFormat
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        NumberFormat customFormat = new DecimalFormat("#,##0.00");

        // Act: set the custom NumberFormat
        sdf.setNumberFormat(customFormat);

        // Use reflection to locate the private NumberFormat field inside SafeSimpleDateFormat
        Field numberFormatField = null;
        for (Field f : SafeSimpleDateFormat.class.getDeclaredFields()) {
            if (NumberFormat.class.isAssignableFrom(f.getType())) {
                numberFormatField = f;
                break;
            }
        }
        assertNotNull("SafeSimpleDateFormat should contain a NumberFormat field", numberFormatField);
        numberFormatField.setAccessible(true);
        Object storedFormat = numberFormatField.get(sdf);

        // Assert: the stored NumberFormat is the same instance that was set
        assertSame("The NumberFormat stored inside SafeSimpleDateFormat must be the same instance passed to setNumberFormat",
                customFormat, storedFormat);
    }
}
