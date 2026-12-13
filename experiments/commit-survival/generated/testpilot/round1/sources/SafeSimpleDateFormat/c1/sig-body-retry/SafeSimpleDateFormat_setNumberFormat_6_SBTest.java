package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.NumberFormat;
import java.text.DecimalFormat;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.lang.reflect.Field;

/**
 * Tests the {@code setNumberFormat(NumberFormat)} method of {@link SafeSimpleDateFormat}.
 * The test verifies that the supplied {@link NumberFormat} is delegated to the underlying
 * {@link SimpleDateFormat} instance used by {@code SafeSimpleDateFormat}.
 *
 * The original test failed because the underlying {@link SimpleDateFormat} is stored in a
 * {@link ThreadLocal} and is lazily created. By forcing the {@code SafeSimpleDateFormat}
 * to format a date we guarantee that the {@link SimpleDateFormat} instance exists and can
 * be inspected via reflection.
 */
public class SafeSimpleDateFormat_setNumberFormat_6_SBTest {

    @Test
    public void testSetNumberFormat() throws Exception {
        // Arrange: create a SafeSimpleDateFormat with a simple date pattern.
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd");

        // Create a custom NumberFormat (DecimalFormat) that we will set.
        NumberFormat customFormat = new DecimalFormat("#,###");

        // Act: set the custom NumberFormat on the SafeSimpleDateFormat.
        safe.setNumberFormat(customFormat);

        // Force the lazy creation of the underlying SimpleDateFormat.
        // The call to format() will cause the ThreadLocal to be populated.
        safe.format(new Date());

        // Retrieve the underlying SimpleDateFormat instance via reflection.
        // SafeSimpleDateFormat stores the actual DateFormat in a private field
        // (either directly or inside a ThreadLocal). We search for it dynamically.
        DateFormat underlying = null;
        for (Field field : SafeSimpleDateFormat.class.getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(safe);
            if (value instanceof DateFormat) {
                underlying = (DateFormat) value;
                break;
            }
            if (value instanceof ThreadLocal) {
                Object inner = ((ThreadLocal<?>) value).get();
                if (inner instanceof DateFormat) {
                    underlying = (DateFormat) inner;
                    break;
                }
            }
        }

        // Verify that we successfully located the underlying DateFormat.
        assertNotNull("Unable to locate underlying DateFormat in SafeSimpleDateFormat", underlying);
        assertTrue("Underlying DateFormat should be a SimpleDateFormat", underlying instanceof SimpleDateFormat);

        // Cast to SimpleDateFormat to access getNumberFormat().
        SimpleDateFormat simple = (SimpleDateFormat) underlying;

        // Assert that the NumberFormat set on SafeSimpleDateFormat was delegated correctly.
        NumberFormat actual = simple.getNumberFormat();
        assertSame(
                "The NumberFormat set on SafeSimpleDateFormat should be the same instance retrieved from the underlying SimpleDateFormat",
                customFormat,
                actual
        );
    }
}
