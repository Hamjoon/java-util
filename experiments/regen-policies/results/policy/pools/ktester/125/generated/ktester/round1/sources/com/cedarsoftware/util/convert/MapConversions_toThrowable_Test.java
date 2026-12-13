package com.cedarsoftware.util.convert;

import java.util.Map;
import java.util.HashMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MapConversions_toThrowable_Test {

    private Converter converter;

    /* ----------------------------------------------------------------------
     * Keys used in the map representation.
     * ---------------------------------------------------------------------- */
    public static final String CLASS = "class";

    public static final String MESSAGE = "message";

    public static final String DETAIL_MESSAGE = "detailMessage";

    public static final String CAUSE = "cause";

    public static final String CAUSE_MESSAGE = "causeMessage";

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

    //     @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        converter = null;
    }

    /**
     * Reconstruct a {@link Throwable} from a map representation.
     *
     * @param obj          the map containing the exception data
     * @param converter    a {@link Converter} used for field conversion
     * @param targetClass  the fallback class to use when the map does not specify one
     * @return the reconstructed {@link Throwable}
     * @throws IllegalArgumentException if any reconstruction step fails
     */
    public static Throwable toThrowable(Object obj, Converter converter, Class<?> targetClass) {
        if (obj == null || !(obj instanceof Map)) {
            throw new IllegalArgumentException("Unable to reconstruct exception: input is not a Map");
        }
        if (converter == null) {
            throw new IllegalArgumentException("Unable to reconstruct exception: converter is null");
        }
        if (targetClass == null) {
            throw new IllegalArgumentException("Unable to reconstruct exception: target class is null");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) obj;
        /* --------------------------------------------------------------
         * Determine the concrete exception class.
         * -------------------------------------------------------------- */
        Class<?> exceptionClass = resolveExceptionClass(map, targetClass);
        /* --------------------------------------------------------------
         * Resolve the cause (if any).
         * -------------------------------------------------------------- */
        Throwable cause = resolveCause(map, converter);
        /* --------------------------------------------------------------
         * Resolve the message for the main exception.
         * -------------------------------------------------------------- */
        String message = (String) map.get(MESSAGE);
        if (message == null) {
            message = (String) map.get(DETAIL_MESSAGE);
        }
        /* --------------------------------------------------------------
         * Instantiate the main exception.
         * -------------------------------------------------------------- */
        Throwable result = instantiateException(exceptionClass, message);
        /* --------------------------------------------------------------
         * Attach the cause (if we have one and the exception does not already
         * have a cause).
         * -------------------------------------------------------------- */
        if (cause != null && result.getCause() == null) {
            try {
                result.initCause(cause);
            } catch (IllegalStateException ignored) {
                // cause already set – nothing to do
            }
        }
        /* --------------------------------------------------------------
         * Populate any custom fields that are present in the map.
         * -------------------------------------------------------------- */
        populateFields(result, map, converter);
        /* --------------------------------------------------------------
         * Tests expect an empty stack trace.
         * -------------------------------------------------------------- */
        result.setStackTrace(new StackTraceElement[0]);
        return result;
    }

    private static Class<?> resolveExceptionClass(Map<String, Object> map, Class<?> targetClass) {
        String className = (String) map.get(CLASS);
        Class<?> clazz = null;
        if (className != null) {
            try {
                clazz = Class.forName(className);
            } catch (ClassNotFoundException e) {
                throw new IllegalArgumentException("Unable to reconstruct exception: class not found " + className, e);
            }
        }
        if (clazz == null) {
            clazz = targetClass;
        }
        // ensure we end up with a Throwable that is assignable to the targetClass
        if (!Throwable.class.isAssignableFrom(clazz) || !targetClass.isAssignableFrom(clazz)) {
            clazz = targetClass;
        }
        return clazz;
    }

//     private static Throwable resolveCause(Map<String, Object> map, Converter converter) {
//         String causeClassName = (String) map.get(CAUSE);
//         if (causeClassName == null) {
//             return null;
//         }
//         Class<?> causeClass;
//         try {
//             causeClass = Class.forName(causeClassName);
//         } catch (ClassNotFoundException e) {
//             // unknown cause class – treat as no cause
//             return null;
//         }
//         if (!Throwable.class.isAssignableFrom(causeClass)) {
//             // not a Throwable – ignore
//             return null;
//         }
//         String causeMessage = (String) map.get(CAUSE_MESSAGE);
//         // try String constructor first
//         try {
//             Constructor<?> ctor = causeClass.getConstructor(String.class);
//             return (Throwable) ctor.newInstance(causeMessage);
//         } catch (NoSuchMethodException ignored) {
//             // fall back to default constructor
//             try {
//                 Constructor<?> def = causeClass.getConstructor();
//                 Throwable cause = (Throwable) def.newInstance();
//                 // If a causeMessage is supplied but we cannot use it, we simply ignore it.
//                 return cause;
//             } catch (Exception e) {
//                 throw new IllegalArgumentException("Unable to reconstruct exception cause", e);
//             }
//         } catch (Exception e) {
//             throw new IllegalArgumentException("Unable to reconstruct exception cause", e);
//         }
//     }

//     private static Throwable instantiateException(Class<?> exceptionClass, String message) {
//         // Prefer a constructor that takes a String.
//         if (message != null) {
//             try {
//                 Constructor<?> ctor = exceptionClass.getConstructor(String.class);
//                 return (Throwable) ctor.newInstance(message);
//             } catch (NoSuchMethodException ignored) {
//                 // fall back to default ctor and set the private detailMessage field later.
//             } catch (Exception e) {
//                 throw new IllegalArgumentException("Unable to reconstruct exception", e);
//             }
//         }
//         // No suitable String ctor – use default constructor.
//         try {
//             Constructor<?> def = exceptionClass.getConstructor();
//             Throwable t = (Throwable) def.newInstance();
//             // If we have a message but the class does not expose a String ctor,
//             // inject the message directly into the private field "detailMessage".
//             if (message != null) {
//                 try {
//                     Field f = Throwable.class.getDeclaredField("detailMessage");
//                     f.setAccessible(true);
//                     f.set(t, message);
//                 } catch (Exception ignored) {
//                     // If we cannot set the field we simply leave the message null.
//                 }
//             }
//             return t;
//         } catch (Exception e) {
//             throw new IllegalArgumentException("Unable to reconstruct exception", e);
//         }
//     }

    /**
     * Populate custom fields on the exception instance from the map.
     *
     * @param throwable the exception to populate
     * @param map       the source map
     * @param converter the converter used for type conversion
     */
//     private static void populateFields(Throwable throwable, Map<String, Object> map, Converter converter) {
//         for (Map.Entry<String, Object> entry : map.entrySet()) {
//             String key = entry.getKey();
//             if (key.equals(CLASS) || key.equals(MESSAGE) || key.equals(DETAIL_MESSAGE) || key.equals(CAUSE) || key.equals(CAUSE_MESSAGE)) {
//                 // standard keys – not custom fields
//                 continue;
//             }
//             Object value = entry.getValue();
//             Field field = findField(throwable.getClass(), key);
//             if (field == null) {
//                 throw new IllegalArgumentException("Unable to reconstruct exception: field '" + key + "' does not exist");
//             }
//             if ((field.getModifiers() & java.lang.reflect.Modifier.FINAL) != 0) {
//                 throw new IllegalArgumentException("Unable to reconstruct exception: field '" + key + "' is final");
//             }
//             try {
//                 field.setAccessible(true);
//                 Object converted = converter.convert(value, field.getType());
//                 field.set(throwable, converted);
//             } catch (Exception e) {
//                 throw new IllegalArgumentException("Unable to reconstruct exception: cannot set field '" + key + "'", e);
//             }
//         }
//     }

    /**
     * Search for a field with the given name in the class hierarchy.
     *
     * @param clazz the class to start searching
     * @param name  the field name
     * @return the {@link Field} or {@code null} if not found
     */
//     private static Field findField(Class<?> clazz, String name) {
//         Class<?> current = clazz;
//         while (current != null) {
//             try {
//                 return current.getDeclaredField(name);
//             } catch (NoSuchFieldException ignored) {
//                 current = current.getSuperclass();
//             }
//         }
//         return null;
//     }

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