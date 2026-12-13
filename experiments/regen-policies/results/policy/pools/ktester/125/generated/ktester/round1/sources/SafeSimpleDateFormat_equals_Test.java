package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.text.SimpleDateFormat;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_equals_Test {

    private static final String FORMAT = "yyyy/MM/dd";

    private SafeSimpleDateFormat safeSimpleDateFormat;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference
        safeSimpleDateFormat = new SafeSimpleDateFormat(FORMAT);
    }

    @Test
    @DisplayName("equals returns true when compared with a SimpleDateFormat having the same pattern")
    void equalsSamePattern() {
        SimpleDateFormat samePattern = new SimpleDateFormat(FORMAT);
        assertTrue(safeSimpleDateFormat.equals(samePattern), "SafeSimpleDateFormat should be equal to a SimpleDateFormat with the same pattern");
    }

    @Test
    @DisplayName("equals returns false when compared with a SimpleDateFormat having a different pattern")
    void equalsDifferentPattern() {
        SimpleDateFormat differentPattern = new SimpleDateFormat("dd-MM-yyyy");
        assertFalse(safeSimpleDateFormat.equals(differentPattern), "SafeSimpleDateFormat should not be equal to a SimpleDateFormat with a different pattern");
    }

    @Test
    @DisplayName("equals returns false when compared with an object that is not a DateFormat")
    void equalsNonDateFormatObject() {
        Object nonDateFormat = new Object();
        assertFalse(safeSimpleDateFormat.equals(nonDateFormat), "SafeSimpleDateFormat should not be equal to an object that is not a DateFormat");
    }

    @Test
    @DisplayName("equals returns false when compared with null")
    void equalsNull() {
        assertFalse(safeSimpleDateFormat.equals(null), "SafeSimpleDateFormat should not be equal to null");
    }

    @Test
    @DisplayName("equals is reflexive – an instance equals itself")
    void equalsSelfComparison() {
        // According to the contract of Object.equals, x.equals(x) must be true.
        assertTrue(safeSimpleDateFormat.equals(safeSimpleDateFormat), "SafeSimpleDateFormat must be equal to itself");
    }

    @Test
    @DisplayName("equals throws NullPointerException when internal format string is null")
    void equalsNullFormat_throwsNPE() throws Exception {
        // Arrange: create a normal instance and then force the private _format field to null.
        SafeSimpleDateFormat instanceWithNullFormat = new SafeSimpleDateFormat(FORMAT);
        Field formatField = SafeSimpleDateFormat.class.getDeclaredField("_format");
        formatField.setAccessible(true);
        // simulate construction with null format
        formatField.set(instanceWithNullFormat, null);
        SimpleDateFormat anyOther = new SimpleDateFormat(FORMAT);
        // Act & Assert: calling equals should propagate the NPE thrown by getDateFormat(null)
        assertThrows(NullPointerException.class, () -> instanceWithNullFormat.equals(anyOther), "Calling equals on a SafeSimpleDateFormat with a null internal format should throw NullPointerException");
    }
}
