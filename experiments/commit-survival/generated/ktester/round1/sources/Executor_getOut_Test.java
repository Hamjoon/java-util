package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Executor_getOut_Test {

    private Executor executor;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        executor = new Executor();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the instance reference
        executor = null;
    }

    /**
     * Helper that sets the private field {@code _out} on the {@link Executor}
     * instance via reflection.
     */
    private void setOutField(String value) throws Exception {
        Field outField = Executor.class.getDeclaredField("_out");
        outField.setAccessible(true);
        outField.set(executor, value);
    }

    @Test
    void getOut_ReturnsNull_WhenExecutorIsNew() {
        // Given: a newly created Executor (handled in @BeforeEach)
        // When: getOut() is invoked
        String out = executor.getOut();
        // Then: it should return null because no command has been executed yet
        assertNull(out, "Expected getOut() to return null for a fresh Executor instance");
    }

    @Test
    void getOut_ReturnsValue_SetViaReflection() throws Exception {
        // Set a non‑null string and verify it is returned.
        String expected = "Hello, World!";
        setOutField(expected);
        String actual = executor.getOut();
        assertEquals(expected, actual, "getOut() should return the value set via reflection");
    }

    @Test
    void getOut_ReturnsEmptyString_WhenSetToEmpty() throws Exception {
        // Set the private field to an empty string.
        setOutField("");
        String actual = executor.getOut();
        assertEquals("", actual, "getOut() should return an empty string when _out is empty");
    }

    @Test
    void getOut_ReturnsLargeString_WhenSetViaReflection() throws Exception {
        // Build a large string (e.g., 2000 'A's) and verify it is returned.
        StringBuilder sb = new StringBuilder(2000);
        for (int i = 0; i < 2000; i++) {
            sb.append('A');
        }
        String largeString = sb.toString();
        setOutField(largeString);
        String actual = executor.getOut();
        assertEquals(largeString.length(), actual.length(), "Length of the returned string should match the large input");
        assertEquals(largeString, actual, "The content of the large string should be preserved exactly");
    }

    @Test
    void getOut_ReturnsNull_AfterResettingFieldToNull() throws Exception {
        // First set a non‑null value.
        setOutField("temporary");
        assertNotNull(executor.getOut(), "Pre‑condition: getOut() should not be null after setting a value");
        // Now reset the field to null.
        setOutField(null);
        assertNull(executor.getOut(), "After resetting _out to null, getOut() should return null");
    }

    @Test
    void getOut_MultipleAssignments_ReflectChanges() throws Exception {
        // First assignment.
        setOutField("First");
        assertEquals("First", executor.getOut(), "Should return the first assigned value");
        // Overwrite with a second value.
        setOutField("Second");
        assertEquals("Second", executor.getOut(), "Should return the second assigned value after overwrite");
    }

    @Test
    void getOut_ReturnsWhitespaceString_WhenSetViaReflection() throws Exception {
        // String containing spaces, a tab and a newline.
        String whitespace = "   \t\n";
        setOutField(whitespace);
        String actual = executor.getOut();
        assertEquals(whitespace, actual, "getOut() should return the exact whitespace string that was set");
    }

    @Test
    void getOut_ReturnsUnicodeString_WhenSetViaReflection() throws Exception {
        // Snowman, accented e, and smiley emoji.
        String unicode = "\u2603\u00E9\ud83d\ude00";
        setOutField(unicode);
        String actual = executor.getOut();
        assertEquals(unicode, actual, "getOut() should preserve Unicode characters exactly as they were set");
    }
}