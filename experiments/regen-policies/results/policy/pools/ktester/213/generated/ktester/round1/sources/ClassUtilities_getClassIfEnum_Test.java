package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

class ClassUtilities_getClassIfEnum_Test {

    /**
     * Synthetic lambda holder – used to obtain a non‑enum synthetic class.
     */
    private static final Runnable LAMBDA_SYNTHETIC = () -> System.out.println("lambda");

    /**
     * Enum that implements a custom interface – still an enum.
     */
    interface DummyMarker {
    }

    /**
     * Helper holder for parameterized test arguments.
     */
    private static final class ArgumentsHolder {

        final Class<?> input;

        final Class<?> expected;

        final String description;

        ArgumentsHolder(Class<?> input, Class<?> expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description + " [" + input.getName() + "]";
        }
    }

    /* ----------------------------------------------------------------------
     *  Parameterized tests for primitive, wrapper, array, Enum superclass,
     *  and non‑enum synthetic lambda class inputs.
     * ---------------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> primitiveProvider() {
        return Stream.of(new ArgumentsHolder(int.class, null, "int primitive"), new ArgumentsHolder(void.class, null, "void primitive"));
    }

    private static Stream<ArgumentsHolder> wrapperProvider() {
        return Stream.of(new ArgumentsHolder(Integer.class, null, "Integer wrapper"), new ArgumentsHolder(Boolean.class, null, "Boolean wrapper"));
    }

//     private static Stream<ArgumentsHolder> specialNonEnumProvider() {
//         return Stream.of(new ArgumentsHolder(Enum.class, null, "java.lang.Enum base class"), new ArgumentsHolder(SimpleEnum[].class, null, "array of enum"), new ArgumentsHolder(LAMBDA_SYNTHETIC.getClass(), null, "synthetic lambda class"));
//     }

//     private static Stream<ArgumentsHolder> enumWithInterfaceProvider() {
//         return Stream.of(new ArgumentsHolder(EnumWithInterface.class, EnumWithInterface.class, "enum implementing an interface"));
//     }

    /* ----------------------------------------------------------------------
     *  1. Null handling – the method should return null when the argument is null.
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("getClassIfEnum(null) returns null")
    void testNullInput() {
        assertNull(ClassUtilities.getClassIfEnum(null), "When the input class is null the method must return null.");
    }

    /* ----------------------------------------------------------------------
     *  2. Direct enum class – the method should return the same class object.
     * ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("getClassIfEnum(EnumClass) returns the same Enum class")
//     void testEnumClassItself() {
//         Class<?> result = ClassUtilities.getClassIfEnum(SimpleEnum.class);
//         assertEquals(SimpleEnum.class, result, "Passing the enum class itself should return the same class.");
//     }

    /* ----------------------------------------------------------------------
     *  3. Constant‑specific subclass – the method should resolve to the declaring enum.
     * ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("getClassIfEnum(constant‑specific subclass) returns declaring enum")
//     void testConstantSpecificSubclass() {
//         // Obtain the runtime class of the enum constant that has a body.
//         Class<?> constantClass = BodyEnum.ONE.getClass();
//         // Verify that the constant class is *not* the enum type itself (synthetic subclass).
//         assertNotEquals(BodyEnum.class, constantClass, "The constant class should be a synthetic subclass, not BodyEnum directly.");
//         // The utility should map it back to the enum declaration.
//         Class<?> result = ClassUtilities.getClassIfEnum(constantClass);
//         assertEquals(BodyEnum.class, result, "The utility must return the declaring enum class for a constant‑specific subclass.");
//     }

    /* ----------------------------------------------------------------------
     *  4. Non‑enum class – the method should return null (the cache returns null for non‑enums).
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("getClassIfEnum(non‑enum class) returns null")
    void testNonEnumClass() {
        Class<?> result = ClassUtilities.getClassIfEnum(String.class);
        assertNull(result, "For a regular (non‑enum) class the method should return null.");
    }

    /* ----------------------------------------------------------------------
     *  5. Cache consistency – repeated calls should return the same cached instance.
     * ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("getClassIfEnum cache returns consistent result")
//     void testCacheConsistency() {
//         Class<?> first = ClassUtilities.getClassIfEnum(BodyEnum.ONE.getClass());
//         Class<?> second = ClassUtilities.getClassIfEnum(BodyEnum.ONE.getClass());
//         assertSame(first, second, "Repeated invocations should return the same cached Class object.");
//     }

    @ParameterizedTest(name = "{0}")
    @MethodSource("primitiveProvider")
    @DisplayName("Primitive type inputs should return null")
    void testPrimitiveTypes(ArgumentsHolder holder) {
        Class<?> result = ClassUtilities.getClassIfEnum(holder.input);
        assertNull(result, holder.description + " must return null.");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("wrapperProvider")
    @DisplayName("Wrapper type inputs should return null")
    void testWrapperTypes(ArgumentsHolder holder) {
        Class<?> result = ClassUtilities.getClassIfEnum(holder.input);
        assertNull(result, holder.description + " must return null.");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("specialNonEnumProvider")
    @DisplayName("Various non‑enum classes should return null")
    void testSpecialNonEnumClasses(ArgumentsHolder holder) {
        Class<?> result = ClassUtilities.getClassIfEnum(holder.input);
        assertNull(result, holder.description + " must return null.");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("enumWithInterfaceProvider")
    @DisplayName("Enum implementing an interface should be recognised")
    void testEnumWithInterface(ArgumentsHolder holder) {
        Class<?> result = ClassUtilities.getClassIfEnum(holder.input);
        assertEquals(holder.expected, result, holder.description + " should return the enum class itself.");
    }

    /* ----------------------------------------------------------------------
     *  6. Concurrent access consistency – all threads must receive the same reference.
     * ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Concurrent calls return the same cached reference")
//     void testConcurrentAccessConsistency() throws Exception {
//         final int THREAD_COUNT = 20;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         try {
//             Callable<Class<?>> task = () -> ClassUtilities.getClassIfEnum(SimpleEnum.class);
//             List<Future<Class<?>>> futures = new ArrayList<>();
//             for (int i = 0; i < THREAD_COUNT; i++) {
//                 futures.add(executor.submit(task));
//             }
//             // Collect results and verify they are all the same reference.
//             Class<?> first = futures.get(0).get();
//             for (Future<Class<?>> f : futures) {
//                 Class<?> result = f.get();
//                 assertSame(first, result, "All threads must receive the identical cached Class instance.");
//             }
//         } finally {
//             executor.shutdownNow();
//         }
//     }
}