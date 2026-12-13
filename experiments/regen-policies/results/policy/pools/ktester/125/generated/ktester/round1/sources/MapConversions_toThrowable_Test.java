package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toThrowable_Test {

    private Converter converter;

    /* ----------------------------------------------------------------------
     * Helper exception classes used by several test scenarios.
     * ---------------------------------------------------------------------- */
    public static class NoStringCtorException extends Exception {

        public NoStringCtorException() {
            super();
        }
    }

    public static class OnlyDefaultCtorException extends Exception {

        public OnlyDefaultCtorException() {
            super();
        }
    }

    public static class OnlyIntCtorException extends Exception {

        public OnlyIntCtorException(int i) {
            super("int ctor: " + i);
        }
    }

    public static class FieldException extends Exception {

        // public mutable field for populateFields test
        public int errorCode;

        public FieldException() {
            super();
        }

        public FieldException(String msg) {
            super(msg);
        }
    }

    public static class FinalFieldException extends Exception {

        // final field – population should fail
        public final int finalValue = 0;

        public FinalFieldException() {
            super();
        }
    }

    public static class SelfCauseException extends Exception {

        public SelfCauseException() {
            super();
        }

        public SelfCauseException(String msg) {
            super(msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        converter = null;
    }

    /**
     * Simple conversion where only the exception class and a message are supplied.
     */
    @Test
    void toThrowable_WithMessageOnly_ReturnsCorrectException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
        map.put(MapConversions.MESSAGE, "simple error");
        Throwable result = MapConversions.toThrowable(map, converter, RuntimeException.class);
        assertTrue(result instanceof IllegalArgumentException, "Resulting exception should be an IllegalArgumentException");
        assertEquals("simple error", result.getMessage(), "Message should be taken from the map");
        assertNull(result.getCause(), "No cause should be set");
        assertEquals(0, result.getStackTrace().length, "Stack trace should be cleared");
    }

    /**
     * Conversion where a cause exception is also supplied via class name and causeMessage.
     */
    @Test
    void toThrowable_WithCause_ReturnsExceptionWithCause() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, IllegalStateException.class.getName());
        map.put(MapConversions.MESSAGE, "main error");
        map.put(MapConversions.CAUSE, NullPointerException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "null pointer");
        Throwable result = MapConversions.toThrowable(map, converter, RuntimeException.class);
        assertTrue(result instanceof IllegalStateException, "Resulting exception should be an IllegalStateException");
        assertEquals("main error", result.getMessage(), "Main message should be set");
        assertNotNull(result.getCause(), "Cause should be present");
        assertTrue(result.getCause() instanceof NullPointerException, "Cause should be a NullPointerException");
        assertEquals("null pointer", result.getCause().getMessage(), "Cause message should be taken from the map");
        assertEquals(0, result.getStackTrace().length, "Stack trace should be cleared");
    }

    /**
     * When the map does not contain a "message" key but contains "detailMessage",
     * the latter should be used as the constructor argument.
     */
    @Test
    void toThrowable_WithDetailMessage_UsesDetailMessage() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
        map.put(MapConversions.DETAIL_MESSAGE, "detail only");
        Throwable result = MapConversions.toThrowable(map, converter, RuntimeException.class);
        assertTrue(result instanceof IllegalArgumentException, "Resulting exception should be an IllegalArgumentException");
        assertEquals("detail only", result.getMessage(), "DetailMessage should be used when Message is absent");
        assertEquals(0, result.getStackTrace().length, "Stack trace should be cleared");
    }

    /**
     * Verify that the target class parameter is used only when the map does not specify a more
     * derived class. Here we pass a target of RuntimeException and a map class of
     * IllegalArgumentException – the map class should win.
     */
    @Test
    void toThrowable_TargetClassIsFallbackWhenMapClassNotPresent() {
        Map<String, Object> map = new HashMap<>();
        // No CLASS entry – should fall back to the target
        map.put(MapConversions.MESSAGE, "fallback test");
        Throwable result = MapConversions.toThrowable(map, converter, IllegalArgumentException.class);
        assertTrue(result instanceof IllegalArgumentException, "When no class is supplied in the map, the target class should be used");
        assertEquals("fallback test", result.getMessage(), "Message should be taken from the map");
        assertEquals(0, result.getStackTrace().length, "Stack trace should be cleared");
    }

    @Test
    void defaultClassSelectionAndSimpleMessage() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MESSAGE, "simple error");
        // No CLASS entry – target should be used
        Throwable t = MapConversions.toThrowable(map, converter, IllegalArgumentException.class);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("simple error", t.getMessage());
        assertNull(t.getCause());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void mapClassMoreDerivedThanTarget() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
        map.put(MapConversions.MESSAGE, "derived class");
        // target is RuntimeException, but map specifies a subclass
        Throwable t = MapConversions.toThrowable(map, converter, RuntimeException.class);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("derived class", t.getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void mapClassNotAssignableToTargetFallsBack() {
        Map<String, Object> map = new HashMap<>();
        // not a Throwable subclass
        map.put(MapConversions.CLASS, String.class.getName());
        map.put(MapConversions.MESSAGE, "not assignable");
        Throwable t = MapConversions.toThrowable(map, converter, IllegalArgumentException.class);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("not assignable", t.getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void causeHandlingConstructorWithString() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MESSAGE, "main error");
        map.put(MapConversions.CAUSE, IllegalArgumentException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "root cause");
        Throwable t = MapConversions.toThrowable(map, converter, Exception.class);
        assertTrue(t instanceof Exception);
        assertEquals("main error", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof IllegalArgumentException);
        assertEquals("root cause", t.getCause().getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void causeHandlingClassWithoutStringCtor() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MESSAGE, "main error");
        map.put(MapConversions.CAUSE, NoStringCtorException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "ignored");
        Throwable t = MapConversions.toThrowable(map, converter, Exception.class);
        assertTrue(t instanceof Exception);
        assertEquals("main error", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof NoStringCtorException);
        // NoStringCtorException has no-arg ctor → message null
        assertNull(t.getCause().getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void messageFallbackToDetailMessage() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DETAIL_MESSAGE, "fallback message");
        Throwable t = MapConversions.toThrowable(map, converter, IllegalArgumentException.class);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("fallback message", t.getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void causeNotSuppliedViaConstructorInitCauseUsed() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MESSAGE, "main");
        map.put(MapConversions.CAUSE, OnlyDefaultCtorException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "cause");
        Throwable t = MapConversions.toThrowable(map, converter, OnlyDefaultCtorException.class);
        assertTrue(t instanceof OnlyDefaultCtorException);
        assertEquals("main", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof OnlyDefaultCtorException);
        // cause instantiated via default ctor → message null
        assertNull(t.getCause().getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void invalidClassNameLeadsToIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, "non.existent.ClassName");
        map.put(MapConversions.MESSAGE, "won't matter");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, converter, Exception.class));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception"));
    }

    @Test
    void messagePriorityOverDetailMessage() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MESSAGE, "primary message");
        map.put(MapConversions.DETAIL_MESSAGE, "fallback message");
        Throwable t = MapConversions.toThrowable(map, converter, IllegalArgumentException.class);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("primary message", t.getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void causeWithNullCauseMessage() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MESSAGE, "main error");
        map.put(MapConversions.CAUSE, IllegalArgumentException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, null);
        Throwable t = MapConversions.toThrowable(map, converter, Exception.class);
        assertTrue(t instanceof Exception);
        assertEquals("main error", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof IllegalArgumentException);
        // constructor invoked with null → message null
        assertNull(t.getCause().getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void invalidCauseClassNameResultsInNoCause() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MESSAGE, "no cause class");
        map.put(MapConversions.CAUSE, "non.existent.CauseClass");
        map.put(MapConversions.CAUSE_MESSAGE, "ignored");
        Throwable t = MapConversions.toThrowable(map, converter, Exception.class);
        assertTrue(t instanceof Exception);
        assertEquals("no cause class", t.getMessage());
        assertNull(t.getCause());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void extraCustomFieldPopulation() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, FieldException.class.getName());
        map.put(MapConversions.MESSAGE, "field test");
        // custom field
        map.put("errorCode", 42);
        Throwable t = MapConversions.toThrowable(map, converter, Exception.class);
        assertTrue(t instanceof FieldException);
        assertEquals("field test", t.getMessage());
        assertEquals(42, ((FieldException) t).errorCode);
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void nonMapInputLeadsToIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable("I am not a map", converter, Exception.class));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception"));
    }

    @Test
    void nullMessageAndNoDetailMessageUsesDefaultConstructor() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, OnlyDefaultCtorException.class.getName());
        // No MESSAGE or DETAIL_MESSAGE
        Throwable t = MapConversions.toThrowable(map, converter, Exception.class);
        assertTrue(t instanceof OnlyDefaultCtorException);
        assertNull(t.getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void selfCauseAttachment() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, SelfCauseException.class.getName());
        map.put(MapConversions.MESSAGE, "self cause");
        map.put(MapConversions.CAUSE, SelfCauseException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "inner");
        Throwable t = MapConversions.toThrowable(map, converter, SelfCauseException.class);
        assertTrue(t instanceof SelfCauseException);
        assertEquals("self cause", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof SelfCauseException);
        assertEquals("inner", t.getCause().getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    void nullFromArgumentLeadsToIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(null, converter, Exception.class));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception"));
    }

    @Test
    void nullTargetArgumentLeadsToIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MESSAGE, "some error");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, converter, null));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception"));
    }

    @Test
    void nullConverterArgumentLeadsToIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MESSAGE, "error without converter");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, null, Exception.class));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception"));
    }

    @Test
    void causeClassConstructorMismatchLeadsToIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MESSAGE, "main error");
        map.put(MapConversions.CAUSE, OnlyIntCtorException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "ignored");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, converter, Exception.class));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception"));
    }

    @Test
    void mainExceptionConstructorMismatchLeadsToIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, OnlyIntCtorException.class.getName());
        map.put(MapConversions.MESSAGE, "cannot use String ctor");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, converter, Exception.class));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception"));
    }

    @Test
    void populateFieldsFailureDueToNonExistentField() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, FieldException.class.getName());
        map.put(MapConversions.MESSAGE, "field error");
        map.put("nonExistentField", 123);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, converter, Exception.class));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception"));
    }

    @Test
    void populateFieldsFailureDueToFinalField() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, FinalFieldException.class.getName());
        map.put(MapConversions.MESSAGE, "final field test");
        map.put("finalValue", 99);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, converter, Exception.class));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception"));
    }
}
