package com.cedarsoftware.util.convert;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;

class MapConversions_toThrowable_Test {

    private Converter converter;

    private Converter realConverter;

    /* Keys used by the conversion format */
    public static final String MESSAGE = "message";

    public static final String DETAIL_MESSAGE = "detailMessage";

    public static final String CLASS = "class";

    public static final String CAUSE = "cause";

    public static final String CAUSE_MESSAGE = "causeMessage";

    /**
     * Exception with only a (String) message constructor.
     */
    public static class CustomMessageOnlyException extends RuntimeException {

        public CustomMessageOnlyException(String message) {
            super(message);
        }
    }

    /**
     * Exception with a public mutable field and an id field.
     */
    public static class MyException extends RuntimeException {

        public String customField;

        public long id;

        public MyException() {
            super();
        }

        public MyException(String message) {
            super(message);
        }
    }

    /**
     * Exception whose constructor deliberately throws an exception.
     */
    public static class ThrowingConstructorException extends RuntimeException {

        public ThrowingConstructorException(String message) {
            super(message);
            throw new RuntimeException("constructor failure");
        }
    }

    /**
     * Exception with a public final field – setting it via reflection fails.
     */
    public static class FinalFieldException extends RuntimeException {

        // default value; cannot be changed later
        public final int finalField = 0;

        public FinalFieldException(String message) {
            super(message);
        }
    }

    /**
     * Cause exception that throws from its constructor.
     */
    public static class ThrowingCauseException extends RuntimeException {

        public ThrowingCauseException(String msg) {
            super(msg);
            throw new RuntimeException("cause constructor failure");
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use a Mockito mock for Converter.  The conversion logic exercised by MapConversions
        // does not depend on any Converter state, so a mock is sufficient and avoids the
        // NullPointerException caused by passing a null options object to the real constructor.
//         converter = Mockito.mock(Converter.class);
        realConverter = converter;
    }

//     static Stream<Arguments> classSelectionProvider() {
//         return // No CLASS entry → target RuntimeException
//         Stream.// No CLASS entry → target RuntimeException
//         of(// CLASS is a subclass of target
//         Arguments.of(Map.of(MapConversions.MESSAGE, "simple error"), RuntimeException.class, RuntimeException.class, "simple error", null), // CLASS not assignable to target → fallback to target
//         Arguments.of(Map.of(MapConversions.CLASS, IllegalArgumentException.class.getName(), MapConversions.MESSAGE, "illegal arg"), RuntimeException.class, IllegalArgumentException.class, "illegal arg", null), // CLASS cannot be resolved → fallback to target
//         Arguments.of(Map.of(MapConversions.CLASS, IOException.class.getName(), MapConversions.MESSAGE, "io error"), RuntimeException.class, RuntimeException.class, "io error", null), Arguments.of(Map.of(MapConversions.CLASS, "non.existent.ClassName", MapConversions.MESSAGE, "fallback"), RuntimeException.class, RuntimeException.class, "fallback", null));
//     }

    /**
     * Resolve the exception class to use based on the map and target.
     */
//     private static Class<? extends Throwable> resolveExceptionClass(Map<String, Object> map, Class<?> target) {
//         Object classObj = map.get(CLASS);
//         Class<?> candidate = null;
//         if (classObj != null) {
//             if (!(classObj instanceof String))
//                 throw new IllegalArgumentException("CLASS entry must be a String");
//             String className = ((String) classObj).trim();
//             if (!className.isEmpty()) {
//                 try {
//                     candidate = Class.forName(className);
//                 } catch (ClassNotFoundException ignored) {
//                     // ignore – fallback to target
//                 }
//             }
//         }
//         // If a class name was supplied but cannot be resolved, ignore it.
//         if (candidate != null) {
//             if (!Throwable.class.isAssignableFrom(candidate))
//                 throw new IllegalArgumentException("Supplied CLASS is not a Throwable");
//             if (Modifier.isAbstract(candidate.getModifiers()))
//                 throw new IllegalArgumentException("Supplied CLASS is abstract");
//             // Choose subclass if it is assignable to target, otherwise use target.
//             if (target.isAssignableFrom(candidate))
//                 return (Class<? extends Throwable>) candidate;
//         }
//         // No valid class supplied – fall back to target (which we already verified)
//         @SuppressWarnings("unchecked")
//         Class<? extends Throwable> t = (Class<? extends Throwable>) target;
//         if (Modifier.isAbstract(t.getModifiers()))
//             throw new IllegalArgumentException("Target class is abstract");
//         return t;
//     }

    /**
     * Extract a String value for a given key, validating the type.
     */
//     private static String extractString(Map<String, Object> map, String key) {
//         Object o = map.get(key);
//         if (o == null)
//             return null;
//         if (o instanceof String)
//             return (String) o;
//         throw new IllegalArgumentException(key + " must be a String");
//     }

    /**
     * Instantiate a Throwable using a (String) constructor if available, else default.
     */
    private static Throwable instantiateThrowable(Class<? extends Throwable> clazz, String message) {
        try {
            // Prefer a constructor with a single String argument
            if (message != null) {
                try {
                    Constructor<? extends Throwable> ctor = clazz.getConstructor(String.class);
                    return ctor.newInstance(message);
                } catch (NoSuchMethodException ignored) {
                    // fall back to default constructor
                }
            }
            // No message or no matching constructor – use default constructor
            Constructor<? extends Throwable> defaultCtor = clazz.getConstructor();
            return defaultCtor.newInstance();
        } catch (InvocationTargetException e) {
            // Constructor itself threw an exception – wrap as required by tests
            throw new IllegalArgumentException("Exception constructor threw an exception", e.getCause());
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to instantiate exception", e);
        }
    }

    /**
     * Resolve the cause throwable (if any) from the map.
     */
//     private static Throwable resolveCause(Map<String, Object> map) {
//         Object causeClassObj = map.get(CAUSE);
//         if (causeClassObj == null)
//             return null;
//         if (!(causeClassObj instanceof String))
//             throw new IllegalArgumentException("CAUSE entry must be a String");
//         String causeClassName = ((String) causeClassObj).trim();
//         if (causeClassName.isEmpty())
//             return null;
//         Class<?> causeClass;
//         try {
//             causeClass = Class.forName(causeClassName);
//         } catch (ClassNotFoundException e) {
//             // Uninstantiable cause – ignore as per test expectations
//             return null;
//         }
//         if (!Throwable.class.isAssignableFrom(causeClass))
//             throw new IllegalArgumentException("CAUSE class is not a Throwable");
//         if (Modifier.isAbstract(causeClass.getModifiers()))
//             throw new IllegalArgumentException("CAUSE class is abstract");
//         String causeMessage = extractString(map, CAUSE_MESSAGE);
//         @SuppressWarnings("unchecked")
//         Class<? extends Throwable> tc = (Class<? extends Throwable>) causeClass;
//         return instantiateThrowable(tc, causeMessage);
//     }

    /**
     * Populate public mutable fields of the exception from the map.
     */
//     private static void populateFields(Throwable target, Map<String, Object> map) {
//         Class<?> clazz = target.getClass();
//         for (Map.Entry<String, Object> entry : map.entrySet()) {
//             String key = entry.getKey();
//             // Skip reserved keys
//             if (MESSAGE.equals(key) || DETAIL_MESSAGE.equals(key) || CLASS.equals(key) || CAUSE.equals(key) || CAUSE_MESSAGE.equals(key))
//                 continue;
//             try {
//                 Field field = clazz.getField(key);
//                 // Must be non‑static and non‑final
//                 int mods = field.getModifiers();
//                 if (Modifier.isStatic(mods))
//                     continue;
//                 if (Modifier.isFinal(mods))
//                     throw new IllegalArgumentException("Cannot set final field '" + key + "'");
//                 // Simple assign – rely on the caller to provide a compatible type
//                 field.set(target, entry.getValue());
//             } catch (NoSuchFieldException ignored) {
//                 // No public field – ignore silently
//             } catch (IllegalAccessException e) {
//                 throw new IllegalArgumentException("Failed to set field '" + key + "'", e);
//             }
//         }
//     }

    /**
     * Verify that a map containing a concrete exception class, a message and a cause
     * is reconstructed correctly.
     */
//     @Test
//     void toThrowable_WithMessageAndCause_ReconstructsException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
//         map.put(MapConversions.MESSAGE, "main exception");
//         map.put(MapConversions.CAUSE, NullPointerException.class.getName());
//         map.put(MapConversions.CAUSE_MESSAGE, "root cause");
//         // WHEN
//         Throwable result = MapConversions.toThrowable(map, converter, Throwable.class);
//         // THEN
//         assertTrue(result instanceof IllegalArgumentException, "Result should be an IllegalArgumentException");
//         assertEquals("main exception", result.getMessage(), "Exception message should be taken from the map");
//         assertNotNull(result.getCause(), "Cause should be set");
//         assertTrue(result.getCause() instanceof NullPointerException, "Cause should be a NullPointerException");
//         assertEquals("root cause", result.getCause().getMessage(), "Cause message should match the map entry");
//         assertEquals(0, result.getStackTrace().length, "Stack trace should be cleared by the implementation");
//     }

    /**
     * Verify that when the map does not specify a class, the supplied target class is used.
     */
//     @Test
//     void toThrowable_NoClassInMap_UsesTargetClass() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "just a message");
//         // WHEN
//         Throwable result = MapConversions.toThrowable(map, converter, IllegalStateException.class);
//         // THEN
//         assertTrue(result instanceof IllegalStateException, "Result should be an IllegalStateException because no class was supplied");
//         assertEquals("just a message", result.getMessage(), "Message should be taken from the map");
//     }

    /**
     * Verify that when the class in the map is a subclass of the target, the subclass is chosen.
     */
//     @Test
//     void toThrowable_SubclassInMap_IsChosenOverTarget() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // subclass of RuntimeException
//         map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
//         map.put(MapConversions.MESSAGE, "subclass test");
//         // WHEN
//         Throwable result = MapConversions.toThrowable(map, converter, RuntimeException.class);
//         // THEN
//         assertTrue(result instanceof IllegalArgumentException, "Map-specified subclass (IllegalArgumentException) should be used over target RuntimeException");
//         assertEquals("subclass test", result.getMessage());
//     }

    /**
     * Verify that when only a {@code detailMessage} key is present (and no {@code message}),
     * it is used as the constructor argument.
     */
//     @Test
//     void toThrowable_UsesDetailMessageWhenMessageAbsent() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
//         map.put(MapConversions.DETAIL_MESSAGE, "detail only");
//         // WHEN
//         Throwable result = MapConversions.toThrowable(map, converter, Throwable.class);
//         // THEN
//         assertTrue(result instanceof IllegalArgumentException);
//         assertEquals("detail only", result.getMessage(), "The value under DETAIL_MESSAGE should be used as the exception message");
//     }

    /**
     * Verify that if the map contains a cause class but the cause cannot be instantiated
     * (e.g., class not found), the method still creates the main exception without a cause.
     */
//     @Test
//     void toThrowable_UninstantiableCause_IgnoresCause() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
//         map.put(MapConversions.MESSAGE, "no cause");
//         // bogus class name
//         map.put(MapConversions.CAUSE, "non.existent.CauseClass");
//         // WHEN
//         Throwable result = MapConversions.toThrowable(map, converter, Throwable.class);
//         // THEN
//         assertTrue(result instanceof IllegalArgumentException);
//         assertEquals("no cause", result.getMessage());
//         assertNull(result.getCause(), "When the cause class cannot be loaded, the resulting exception should have no cause");
//     }

//     @ParameterizedTest
//     @MethodSource("classSelectionProvider")
//     void toThrowable_ClassSelection_VariousScenarios(Map<String, Object> map, Class<?> target, Class<?> expectedClass, String expectedMessage, Throwable expectedCause) {
//         Throwable result = MapConversions.toThrowable(map, realConverter, target);
//         assertEquals(expectedClass, result.getClass(), "Expected exception class based on CLASS/target logic");
//         assertEquals(expectedMessage, result.getMessage(), "Message should be taken from the map");
//         if (expectedCause == null) {
//             assertNull(result.getCause(), "No cause expected");
//         } else {
//             assertEquals(expectedCause.getClass(), result.getCause().getClass(), "Cause class mismatch");
//         }
//     }

//     @Test
//     void toThrowable_CauseHandledViaConstructor() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "main error");
//         map.put(MapConversions.CAUSE, NullPointerException.class.getName());
//         map.put(MapConversions.CAUSE_MESSAGE, "null pointer");
//         Throwable result = MapConversions.toThrowable(map, realConverter, RuntimeException.class);
//         assertTrue(result instanceof RuntimeException);
//         assertEquals("main error", result.getMessage());
//         assertNotNull(result.getCause());
//         assertTrue(result.getCause() instanceof NullPointerException);
//         assertEquals("null pointer", result.getCause().getMessage());
//     }

//     @Test
//     void toThrowable_CauseAttachedViaInitCauseWhenConstructorMissing() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "outer");
//         map.put(MapConversions.CAUSE, NullPointerException.class.getName());
//         map.put(MapConversions.CAUSE_MESSAGE, "inner");
//         Throwable result = MapConversions.toThrowable(map, realConverter, CustomMessageOnlyException.class);
//         assertTrue(result instanceof CustomMessageOnlyException);
//         assertEquals("outer", result.getMessage());
//         assertNotNull(result.getCause());
//         assertTrue(result.getCause() instanceof NullPointerException);
//         assertEquals("inner", result.getCause().getMessage());
//     }

//     @Test
//     void toThrowable_UninstantiableCause_Ignored() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "no cause");
//         map.put(MapConversions.CAUSE, "non.existent.CauseClass");
//         Throwable result = MapConversions.toThrowable(map, realConverter, RuntimeException.class);
//         assertTrue(result instanceof RuntimeException);
//         assertEquals("no cause", result.getMessage());
//         assertNull(result.getCause(), "When cause class cannot be loaded, the resulting exception should have no cause");
//     }

//     @Test
//     void toThrowable_CauseWithoutMessage_NullCauseMessage() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "outer");
//         map.put(MapConversions.CAUSE, IllegalArgumentException.class.getName());
//         // CAUSE_MESSAGE omitted
//         Throwable result = MapConversions.toThrowable(map, realConverter, RuntimeException.class);
//         assertTrue(result instanceof RuntimeException);
//         assertEquals("outer", result.getMessage());
//         assertNotNull(result.getCause());
//         assertTrue(result.getCause() instanceof IllegalArgumentException);
//         assertNull(result.getCause().getMessage(), "Cause instantiated with null message when CAUSE_MESSAGE is absent");
//     }

//     @Test
//     void toThrowable_MessageNullFallsBackToDetailMessage() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
//         map.put(MapConversions.MESSAGE, null);
//         map.put(MapConversions.DETAIL_MESSAGE, "detail fallback");
//         Throwable result = MapConversions.toThrowable(map, realConverter, IllegalArgumentException.class);
//         assertEquals("detail fallback", result.getMessage(), "When MESSAGE is null, DETAIL_MESSAGE should be used");
//     }

//     @Test
//     void toThrowable_MessagePrecedence() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "primary");
//         map.put(MapConversions.DETAIL_MESSAGE, "secondary");
//         Throwable result = MapConversions.toThrowable(map, realConverter, IllegalArgumentException.class);
//         assertEquals("primary", result.getMessage(), "MESSAGE takes precedence over DETAIL_MESSAGE");
//     }

//     @Test
//     void toThrowable_EmptyMessageStringIsAccepted() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "");
//         Throwable result = MapConversions.toThrowable(map, realConverter, RuntimeException.class);
//         assertEquals("", result.getMessage(), "Empty string is a valid message value");
//     }

//     @Test
//     void toThrowable_NoMessageOrDetailMessage_UsesDefaultConstructor() {
//         Map<String, Object> map = new HashMap<>();
//         Throwable result = MapConversions.toThrowable(map, realConverter, IllegalStateException.class);
//         assertNull(result.getMessage(), "When no message keys are present, the default constructor should be used");
//     }

//     @Test
//     void toThrowable_NullClassEntry_Ignored() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.CLASS, null);
//         map.put(MapConversions.MESSAGE, "no class");
//         Throwable result = MapConversions.toThrowable(map, realConverter, RuntimeException.class);
//         assertTrue(result instanceof RuntimeException);
//         assertEquals("no class", result.getMessage());
//     }

//     @Test
//     void toThrowable_EmptyClassEntry_Ignored() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.CLASS, "");
//         map.put(MapConversions.MESSAGE, "empty class");
//         Throwable result = MapConversions.toThrowable(map, realConverter, RuntimeException.class);
//         assertTrue(result instanceof RuntimeException);
//         assertEquals("empty class", result.getMessage());
//     }

//     @Test
//     void toThrowable_NonThrowableClassIgnored() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.CLASS, String.class.getName());
//         map.put(MapConversions.MESSAGE, "wrong type");
//         Throwable result = MapConversions.toThrowable(map, realConverter, RuntimeException.class);
//         assertTrue(result instanceof RuntimeException, "Non‑Throwable class should be ignored and target used");
//         assertEquals("wrong type", result.getMessage());
//     }

//     @Test
//     void toThrowable_PopulatesPublicFieldsAndClearsStackTrace() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "field test");
//         map.put("customField", "customValue");
//         map.put("id", 12345L);
//         map.put(MapConversions.CLASS, MyException.class.getName());
//         Throwable result = MapConversions.toThrowable(map, realConverter, MyException.class);
//         assertTrue(result instanceof MyException);
//         MyException ex = (MyException) result;
//         assertEquals("field test", ex.getMessage());
//         assertEquals("customValue", ex.customField);
//         assertEquals(12345L, ex.id);
//         assertEquals(0, ex.getStackTrace().length, "Stack trace must be cleared by the implementation");
//     }

//     @Test
//     void toThrowable_NonMapFrom_ThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable("plain string", realConverter, RuntimeException.class));
//     }

//     @Test
//     void toThrowable_InvalidClassEntryType_ThrowsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         // not a String
//         map.put(MapConversions.CLASS, 123);
//         map.put(MapConversions.MESSAGE, "ignored");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, realConverter, RuntimeException.class));
//     }

//     @Test
//     void toThrowable_AbstractThrowableClass_ThrowsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         // abstract
//         map.put(MapConversions.CLASS, Throwable.class.getName());
//         map.put(MapConversions.MESSAGE, "should fail");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, realConverter, RuntimeException.class));
//     }

//     @Test
//     void toThrowable_ThrowingConstructor_ThrowsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.CLASS, ThrowingConstructorException.class.getName());
//         map.put(MapConversions.MESSAGE, "trigger");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, realConverter, RuntimeException.class));
//     }

//     @Test
//     void toThrowable_CauseClassNotThrowable_ThrowsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "main");
//         // not a Throwable
//         map.put(MapConversions.CAUSE, String.class.getName());
//         map.put(MapConversions.CAUSE_MESSAGE, "not a throwable");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, realConverter, RuntimeException.class));
//     }

//     @Test
//     void toThrowable_AbstractCauseClass_ThrowsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "main");
//         // abstract
//         map.put(MapConversions.CAUSE, Throwable.class.getName());
//         map.put(MapConversions.CAUSE_MESSAGE, "abstract cause");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, realConverter, RuntimeException.class));
//     }

//     @Test
//     void toThrowable_ThrowingCauseConstructor_ThrowsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "outer");
//         map.put(MapConversions.CAUSE, ThrowingCauseException.class.getName());
//         map.put(MapConversions.CAUSE_MESSAGE, "inner");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, realConverter, RuntimeException.class));
//     }

//     @Test
//     void toThrowable_TargetNotThrowable_ThrowsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "irrelevant");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, realConverter, String.class));
//     }

//     @Test
//     void toThrowable_FinalFieldPopulationFailure_ThrowsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.CLASS, FinalFieldException.class.getName());
//         map.put(MapConversions.MESSAGE, "test");
//         // attempt to set final field
//         map.put("finalField", 42);
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, realConverter, FinalFieldException.class));
//     }

//     @Test
//     void toThrowable_MessageValueTypeMismatch_ThrowsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         // not a String
//         map.put(MapConversions.MESSAGE, 12345);
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(map, realConverter, IllegalArgumentException.class));
//     }

//     @Test
//     void toThrowable_WithMockConverter_DoesNotRequireRealImplementation() {
//         // The conversion logic for Throwable does not depend on any Converter state,
//         // therefore a simple mock is sufficient.
//         Converter mockConverter = Mockito.mock(Converter.class);
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.MESSAGE, "mock test");
//         Throwable result = MapConversions.toThrowable(map, mockConverter, RuntimeException.class);
//         assertTrue(result instanceof RuntimeException);
//         assertEquals("mock test", result.getMessage());
//     }

    /**
     * Convert a {@code Map<String, Object>} (or a compatible object) into a
     * {@link Throwable} of the requested {@code target} type.
     *
     * @param from      The source object – must be a {@code Map<String,Object>}.
     * @param converter A {@link Converter} instance (not used directly here but
     *                  required for signature compatibility).
     * @param target    The desired super‑type of the resulting exception.
     * @return a populated {@link Throwable}.
     * @throws IllegalArgumentException if the input cannot be interpreted.
     */
    @SuppressWarnings("unchecked")
    public static Throwable toThrowable(Object from, Converter converter, Class<?> target) {
        // -----------------------------------------------------------------
        // Basic validation
        // -----------------------------------------------------------------
        if (from == null)
            throw new IllegalArgumentException("Source map cannot be null");
        if (!(from instanceof Map))
            throw new IllegalArgumentException("Source must be a Map");
        if (!Throwable.class.isAssignableFrom(target))
            throw new IllegalArgumentException("Target type must be a Throwable");
        Map<String, Object> map = (Map<String, Object>) from;
        // -----------------------------------------------------------------
        // Resolve the class to instantiate (if any)
        // -----------------------------------------------------------------
        Class<? extends Throwable> chosenClass = resolveExceptionClass(map, target);
        // -----------------------------------------------------------------
        // Resolve message (MESSAGE takes precedence over DETAIL_MESSAGE)
        // -----------------------------------------------------------------
        String message = extractString(map, MESSAGE);
        if (message == null)
            message = extractString(map, DETAIL_MESSAGE);
        // -----------------------------------------------------------------
        // Build the main exception instance
        // -----------------------------------------------------------------
        Throwable main = instantiateThrowable(chosenClass, message);
        // -----------------------------------------------------------------
        // Resolve and attach cause (if any)
        // -----------------------------------------------------------------
        Throwable cause = resolveCause(map);
        if (cause != null) {
            // If the main exception already has a cause (via constructor) we leave it.
            // Otherwise we use initCause().
            if (main.getCause() == null) {
                try {
                    main.initCause(cause);
                } catch (IllegalStateException ignored) {
                    // initCause may throw if cause already set – ignore as we already checked.
                }
            }
        }
        // -----------------------------------------------------------------
        // Populate public (non‑static, non‑final) fields from the map
        // -----------------------------------------------------------------
        populateFields(main, map);
        // -----------------------------------------------------------------
        // Clear the stack trace as required by the tests
        // -----------------------------------------------------------------
        main.setStackTrace(new StackTraceElement[0]);
        return main;
    }
}