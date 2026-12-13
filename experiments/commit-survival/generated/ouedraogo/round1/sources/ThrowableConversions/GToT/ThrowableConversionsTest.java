package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThrowableConversionsTest {

    // ----------------------------------------------------------------------
    // Helper constants (imported from MapConversions)
    // ----------------------------------------------------------------------
    private static final String CLASS = MapConversions.CLASS;
    private static final String MESSAGE = MapConversions.MESSAGE;
    private static final String CAUSE = MapConversions.CAUSE;
    private static final String CAUSE_MESSAGE = MapConversions.CAUSE_MESSAGE;

    // ----------------------------------------------------------------------
    // 1. Basic functionality – throwable without a cause
    // ----------------------------------------------------------------------
    @Test
    public void testToMap_WithSimpleThrowable_NoCause() {
        // Arrange
        Exception ex = new Exception("simple message");
        Converter converter = new Converter(new ConverterOptions());

        // Act
        java.util.Map result = ThrowableConversions.toMap(ex, converter);

        // Assert
        assertThat(result, instanceOf(CompactLinkedMap.class));
        assertThat(result, aMapWithSize(2));
        assertEquals(ex.getClass().getName(), result.get(CLASS));
        assertEquals("simple message", result.get(MESSAGE));
        assertFalse(result.containsKey(CAUSE));
        assertFalse(result.containsKey(CAUSE_MESSAGE));
    }

    // ----------------------------------------------------------------------
    // 2. Throwable with a cause (both messages non‑null)
    // ----------------------------------------------------------------------
    @Test
    public void testToMap_WithCause_NonNullMessages() {
        // Arrange
        IllegalArgumentException cause = new IllegalArgumentException("root cause");
        RuntimeException ex = new RuntimeException("wrapper", cause);
        Converter converter = new Converter(new ConverterOptions());

        // Act
        java.util.Map result = ThrowableConversions.toMap(ex, converter);

        // Assert
        assertThat(result, aMapWithSize(4));
        assertEquals(RuntimeException.class.getName(), result.get(CLASS));
        assertEquals("wrapper", result.get(MESSAGE));
        assertEquals(IllegalArgumentException.class.getName(), result.get(CAUSE));
        assertEquals("root cause", result.get(CAUSE_MESSAGE));
    }

    // ----------------------------------------------------------------------
    // 3. Edge case – throwable message is null
    // ----------------------------------------------------------------------
    @Test
    public void testToMap_ThrowableMessageNull() {
        // Arrange
        Exception ex = new Exception((String) null);
        Converter converter = new Converter(new ConverterOptions());

        // Act
        java.util.Map result = ThrowableConversions.toMap(ex, converter);

        // Assert
        assertThat(result, aMapWithSize(2));
        assertEquals(null, result.get(MESSAGE));
        assertEquals(Exception.class.getName(), result.get(CLASS));
    }

    // ----------------------------------------------------------------------
    // 4. Edge case – cause present but its message is null
    // ----------------------------------------------------------------------
    @Test
    public void testToMap_CauseMessageNull() {
        // Arrange
        NullPointerException cause = new NullPointerException();
        Exception ex = new Exception("outer", cause);
        Converter converter = new Converter(new ConverterOptions());

        // Act
        java.util.Map result = ThrowableConversions.toMap(ex, converter);

        // Assert
        assertThat(result, aMapWithSize(4));
        assertEquals(NullPointerException.class.getName(), result.get(CAUSE));
        assertEquals(null, result.get(CAUSE_MESSAGE));
    }

    // ----------------------------------------------------------------------
    // 5. Edge case – throwable has no cause (getCause() returns null)
    // ----------------------------------------------------------------------
    @Test
    public void testToMap_NoCause_ExplicitNullCause() {
        // Arrange
        Exception ex = new Exception("msg", null);
        Converter converter = new Converter(new ConverterOptions());

        // Act
        java.util.Map result = ThrowableConversions.toMap(ex, converter);

        // Assert
        assertThat(result, aMapWithSize(2));
        assertFalse(result.containsKey(CAUSE));
        assertFalse(result.containsKey(CAUSE_MESSAGE));
    }

    // ----------------------------------------------------------------------
    // 6. Error scenario – from argument is null (should throw NPE)
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom_ThrowsNullPointerException() {
        // Arrange
        Converter converter = new Converter(new ConverterOptions());

        // Act
        ThrowableConversions.toMap(null, converter);
    }

    // ----------------------------------------------------------------------
    // 7. Error scenario – from argument is not a Throwable (should throw CCE)
    // ----------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToMap_FromNotThrowable_ThrowsClassCastException() {
        // Arrange
        String notAThrowable = "I am not a throwable";
        Converter converter = new Converter(new ConverterOptions());

        // Act
        ThrowableConversions.toMap(notAThrowable, converter);
    }
}
