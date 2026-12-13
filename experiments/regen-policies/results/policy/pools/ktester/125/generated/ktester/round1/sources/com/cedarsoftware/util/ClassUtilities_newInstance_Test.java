import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_newInstance_Test {

    private Converter converter;

    class Inner {

        private final String note = "inner of abstract";

        public String getNote() {
            return note;
        }
    }

    class PrivateZero {

        private PrivateZero() {
        }
    }

//     class PrivateZero {

        private PrivateZero() {
        }
    }

    /* -------------------------------------------------------------
    Test fixtures – simple classes used by the tests below
    -------------------------------------------------------------
     */
    interface SampleInterface {
    }

    static abstract class AbstractSample {
    }

    static class NoArg {

        public NoArg() {
        }
    }

    static class OneArg {

        private final String value;

        public OneArg(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    static class TwoArgs {

        private final String text;

        private final int number;

        public TwoArgs(String text, int number) {
            this.text = text;
            this.number = number;
        }

        public String getText() {
            return text;
        }

        public int getNumber() {
            return number;
        }
    }

    static class Overloaded {

        private final String s;

        private final int i;

        public Overloaded() {
            this("default", 0);
        }

        public Overloaded(String s) {
            this(s, 0);
        }

        public Overloaded(String s, int i) {
            this.s = s;
            this.i = i;
        }

        public String getS() {
            return s;
        }

        public int getI() {
            return i;
        }
    }

    private static class PrivateCtor {

        private final String payload;

        private PrivateCtor(String payload) {
            this.payload = payload;
        }

        public String getPayload() {
            return payload;
        }
    }

    // Non‑static inner class – used to verify the special inner‑class handling
    class InnerClass {

        private final String note;

        InnerClass() {
            this.note = "inner";
        }

        public String getNote() {
            return note;
        }
    }

    // -----------------------------------------------------------------
    static class MultiCtor {

        private final String s;

        private final int i;

        public MultiCtor() {
            this("default", 0);
        }

        public MultiCtor(String s) {
            this(s, 0);
        }

        public MultiCtor(String s, int i) {
            this.s = s;
            this.i = i;
        }

        public String getS() {
            return s;
        }

        public int getI() {
            return i;
        }
    }

    // -----------------------------------------------------------------
    static class FailingCtor {

        private final String value;

        public FailingCtor(String value) {
            if (value != null) {
                throw new IllegalArgumentException("non‑null not allowed");
            }
            this.value = "fallback";
        }

        public String getValue() {
            return value;
        }
    }

    // -----------------------------------------------------------------
    static class NoAccessibleCtor {

        private NoAccessibleCtor() {
            throw new IllegalStateException("cannot instantiate");
        }
    }

    // -----------------------------------------------------------------
    static abstract class AbstractOuter {

        class Inner {

            private final String note = "inner of abstract";

            public String getNote() {
                return note;
            }
        }
    }

//     class Inner {

        private final String note = "inner of abstract";

        public String getNote() {
            return note;
        }
    }

//     class Inner {

        private final String note = "inner of abstract";

        public String getNote() {
            return note;
        }
    }

//     class Inner {

        private final String note = "inner of abstract";

        public String getNote() {
            return note;
        }
    }

//     class PrivateZero {

        private PrivateZero() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The real Converter is cheap to construct; we use the default options
        this.converter = new Converter(new DefaultConverterOptions());
        // Ensure unsafe instantiation is enabled for tests that rely on it.
//         ClassUtilities.setUseUnsafe(true);
    }

    @AfterEach
    void tearDown() {
        // Reset unsafe flag to default (enabled) after each test.
//         ClassUtilities.setUseUnsafe(true);
    }

    /* -------------------------------------------------------------
    Security checks – parameterized (group: SecurityCheckAdditional)
    -------------------------------------------------------------
     */
    static Stream<Class<?>> prohibitedClasses() {
        return Stream.of(ProcessBuilder.class, Process.class, ClassLoader.class, Constructor.class, Method.class, Field.class, MethodHandle.class);
    }

    /* -------------------------------------------------------------
    Tests for argument validation & security checks
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("newInstance(null, …) → IllegalArgumentException")
//     void testNullClass() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, null, Collections.emptyList()));
//         assertEquals("Class cannot be null", ex.getMessage());
//     }

//     @Test
//     @DisplayName("newInstance(interface, …) → IllegalArgumentException")
//     void testInterface() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, SampleInterface.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Cannot instantiate interface"));
//     }

//     @Test
//     @DisplayName("newInstance(abstract class, …) → IllegalArgumentException")
//     void testAbstractClass() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, AbstractSample.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Cannot instantiate abstract class"));
//     }

//     @Test
//     @DisplayName("Security check – ProcessBuilder is blocked")
//     void testSecurityCheck() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, ProcessBuilder.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("json-io does not allow instantiation of"));
//         assertTrue(ex.getMessage().contains(ProcessBuilder.class.getName()));
//     }

    /* -------------------------------------------------------------
    Basic constructor selection tests
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Instantiate class with no‑arg constructor")
//     void testNoArgConstructor() {
//         Object obj = ClassUtilities.newInstance(converter, ClassUtilities_newInstance_Test.NoArg.class, Collections.emptyList());
//         assertInstanceOf(ClassUtilities_newInstance_Test.NoArg.class, obj);
//     }

//     @Test
//     @DisplayName("Instantiate class with single argument – value is passed through")
//     void testSingleArgConstructor() {
//         String expected = "hello";
//         Object obj = ClassUtilities.newInstance(converter, ClassUtilities_newInstance_Test.OneArg.class, Collections.singletonList(expected));
//         assertInstanceOf(ClassUtilities_newInstance_Test.OneArg.class, obj);
//         assertEquals(expected, ((OneArg) obj).getValue());
//     }

//     @Test
//     @DisplayName("Instantiate class with two arguments – correct ordering")
//     void testTwoArgConstructor() {
//         List<Object> args = Arrays.asList("text", 42);
//         Object obj = ClassUtilities.newInstance(converter, ClassUtilities_newInstance_Test.TwoArgs.class, args);
//         assertInstanceOf(ClassUtilities_newInstance_Test.TwoArgs.class, obj);
//         TwoArgs ta = (TwoArgs) obj;
//         assertEquals("text", ta.getText());
//         assertEquals(42, ta.getNumber());
//     }

//     @Test
//     @DisplayName("Overloaded constructors – most specific match is chosen")
//     void testOverloadedConstructorSelection() {
//         // Provide only a single String argument – should match the (String) ctor,
//         // not the no‑arg or (String,int) overloads.
//         Object obj = ClassUtilities.newInstance(converter, ClassUtilities_newInstance_Test.Overloaded.class, Collections.singletonList("onlyString"));
//         assertInstanceOf(ClassUtilities_newInstance_Test.Overloaded.class, obj);
//         Overloaded o = (Overloaded) obj;
//         assertEquals("onlyString", o.getS());
//         assertEquals(0, o.getI());
//     }

//     @Test
//     @DisplayName("Private constructor – reflection should make it accessible")
//     void testPrivateConstructor() {
//         Object obj = ClassUtilities.newInstance(converter, ClassUtilities_newInstance_Test.PrivateCtor.class, Collections.singletonList("secret"));
//         assertInstanceOf(ClassUtilities_newInstance_Test.PrivateCtor.class, obj);
//         assertEquals("secret", ((PrivateCtor) obj).getPayload());
//     }

    /* -------------------------------------------------------------
    Conversion via the supplied Converter
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Argument conversion – String → int using Converter")
//     void testArgumentConversion() {
//         // TwoArgs expects (String, int). We pass a String for the int parameter;
//         // the Converter should turn "7" into the primitive int 7.
//         List<Object> args = Arrays.asList("numAsString", "7");
//         Object obj = ClassUtilities.newInstance(converter, ClassUtilities_newInstance_Test.TwoArgs.class, args);
//         assertInstanceOf(ClassUtilities_newInstance_Test.TwoArgs.class, obj);
//         TwoArgs ta = (TwoArgs) obj;
//         assertEquals("numAsString", ta.getText());
//         assertEquals(7, ta.getNumber());
//     }

    /* -------------------------------------------------------------
    Inner class handling – non‑static inner class requires an
    enclosing instance which the method should create recursively.
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Inner class instantiation – enclosing instance is created automatically")
//     void testNonStaticInnerClass() {
//         // The inner class type is obtained via reflection on the test class.
//         Class<?> innerClass = ClassUtilities_newInstance_Test.InnerClass.class;
//         Object innerInstance = ClassUtilities.newInstance(converter, innerClass, Collections.emptyList());
//         assertNotNull(innerInstance);
//         // Verify that the created object is indeed an instance of the inner class
//         assertTrue(innerClass.isInstance(innerInstance));
//         // Use reflection to call its getter (no direct compile‑time access)
//         try {
//             Method method = innerClass.getMethod("getNote");
//             String note = (String) method.invoke(innerInstance);
//             assertEquals("inner", note);
//         } catch (Exception e) {
//             fail("Failed to invoke getNote on inner class instance", e);
//         }
//     }

    /* -------------------------------------------------------------
    Fallback unsafe instantiation – exercised by a class with
    only private constructors and no accessible ones.
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Fallback unsafe instantiation when no constructor matches")
//     void testUnsafeFallback() {
//         // A class with only a private zero‑arg constructor; the normal
//         // reflection path will succeed, but we also verify that the method
//         // does not throw when the constructor cannot be used.
//         class PrivateZero {
// 
//             private PrivateZero() {
//             }
//         }
//         Object instance = assertDoesNotThrow(() -> ClassUtilities.newInstance(converter, PrivateZero.class, Collections.emptyList()));
//         assertNotNull(instance);
//         assertTrue(instance.getClass() == PrivateZero.class);
//     }

    /* -------------------------------------------------------------
    Interface handling (group: InterfaceClass)
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("newInstance(interface, …) → IllegalArgumentException")
//     void testInterfaceClass() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, List.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Cannot instantiate interface"));
//     }

//     @ParameterizedTest(name = "Security check – {0} is prohibited")
//     @MethodSource("prohibitedClasses")
//     void testSecurityChecks(Class<?> prohibited) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, prohibited, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("json-io does not allow instantiation of"));
//         assertTrue(ex.getMessage().contains(prohibited.getName()));
//     }

    /* -------------------------------------------------------------
    Special ProcessImpl check (group: ProcessImplSecurity)
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Security check – ProcessImpl is prohibited")
//     void testProcessImplSecurity() throws ClassNotFoundException {
//         Class<?> procImpl = Class.forName("java.lang.ProcessImpl");
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, procImpl, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("json-io does not allow instantiation of: java.lang.ProcessImpl"));
//     }

    /* -------------------------------------------------------------
    Constructor selection – exact match (group: ConstructorSelection)
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("MultiCtor – two‑arg constructor is preferred over others")
//     void testMultiCtorTwoArgs() {
//         Object obj = ClassUtilities.newInstance(converter, ClassUtilities_newInstance_Test.MultiCtor.class, Arrays.asList("test", 42));
//         assertInstanceOf(ClassUtilities_newInstance_Test.MultiCtor.class, obj);
//         MultiCtor mc = (MultiCtor) obj;
//         assertEquals("test", mc.getS());
//         assertEquals(42, mc.getI());
//     }

//     @Test
//     @DisplayName("MultiCtor – no arguments fall back to no‑arg constructor")
//     void testMultiCtorNoArgs() {
//         Object obj = ClassUtilities.newInstance(converter, ClassUtilities_newInstance_Test.MultiCtor.class, Collections.emptyList());
//         assertInstanceOf(ClassUtilities_newInstance_Test.MultiCtor.class, obj);
//         MultiCtor mc = (MultiCtor) obj;
//         assertEquals("default", mc.getS());
//         assertEquals(0, mc.getI());
//     }

    /* -------------------------------------------------------------
    Constructor failure fallback (group: ConstructorFailureFallback)
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("FailingCtor – non‑null argument fails, null succeeds")
//     void testConstructorFailureFallback() {
//         // Provide a non‑null argument first – the constructor will throw.
//         // The algorithm should retry with a null argument and succeed.
//         Object obj = ClassUtilities.newInstance(converter, ClassUtilities_newInstance_Test.FailingCtor.class, Collections.singletonList("non‑null"));
//         assertInstanceOf(ClassUtilities_newInstance_Test.FailingCtor.class, obj);
//         assertEquals("fallback", ((FailingCtor) obj).getValue());
//     }

    /* -------------------------------------------------------------
    Unsafe fallback when all constructors fail (group: UnsafeFallbackAndFinalException)
    -------------------------------------------------------------
     */
    @Test
    @DisplayName("NoAccessibleCtor – all constructors fail and unsafe is disabled → IllegalArgumentException")
    void testUnsafeFallbackAndFinalException() {
        // Disable unsafe instantiation so the fallback path returns null.
//         ClassUtilities.setUseUnsafe(false);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, NoAccessibleCtor.class, Collections.emptyList()));
        assertTrue(ex.getMessage().contains("Unable to instantiate"));
        // Re‑enable unsafe for other tests (handled in @AfterEach)
    }

    /* -------------------------------------------------------------
    Null argumentValues handling (group: NullArgumentValues)
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("null argumentValues is treated as empty list")
//     void testNullArgumentValues() {
//         Object obj = ClassUtilities.newInstance(converter, ClassUtilities_newInstance_Test.NoArg.class, null);
//         assertInstanceOf(ClassUtilities_newInstance_Test.NoArg.class, obj);
//     }

    /* -------------------------------------------------------------
    Null converter handling (group: NullConverter)
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("null converter → NullPointerException")
//     void testNullConverter() {
//         // The Converter is used inside matchArgumentsToParameters; a null reference will cause NPE.
//         assertThrows(NullPointerException.class, () -> ClassUtilities.newInstance(null, OneArg.class, Collections.singletonList("value")));
//     }

    /* -------------------------------------------------------------
    Primitive class handling (group: PrimitiveClass)
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Primitive type (int) cannot be instantiated")
//     void testPrimitiveClass() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, int.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Unable to instantiate: int"));
//     }

    /* -------------------------------------------------------------
    Array class handling (group: ArrayClass)
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Array class cannot be instantiated")
//     void testArrayClass() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, String[].class, Collections.emptyList()));
//         // The internal name for a String array is "[Ljava.lang.String;"
//         assertTrue(ex.getMessage().contains("Unable to instantiate: [Ljava.lang.String;"));
//     }

    /* -------------------------------------------------------------
    Inner class with abstract enclosing class (group: InnerClassEnclosingAbstract)
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Non‑static inner class whose enclosing class is abstract → IllegalArgumentException")
//     void testInnerClassEnclosingAbstract() {
//         // Obtain the inner class via reflection.
//         Class<?> inner = null;
//         for (Class<?> c : ClassUtilities_newInstance_Test.AbstractOuter.class.getDeclaredClasses()) {
//             if ("Inner".equals(c.getSimpleName())) {
//                 inner = c;
//                 break;
//             }
//         }
//         assertNotNull(inner, "Inner class not found");
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, inner, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

    /* -------------------------------------------------------------
    Additional sanity test – ensure inner class handling still works for a normal case
    -------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Non‑static inner class (normal) is instantiated correctly")
//     void testNormalInnerClassInstantiation() {
//         // The test class already defines a non‑static inner class; reuse it.
//         Class<?> innerClass = ClassUtilities_newInstance_Test.InnerClass.class;
//         Object innerInstance = ClassUtilities.newInstance(converter, innerClass, Collections.emptyList());
//         assertNotNull(innerInstance);
//         assertTrue(innerClass.isInstance(innerInstance));
//         // Invoke getter via reflection.
//         try {
//             Method method = innerClass.getMethod("getNote");
//             String note = (String) method.invoke(innerInstance);
//             assertEquals("inner", note);
//         } catch (Exception e) {
//             fail("Reflection on inner class failed", e);
//         }
//     }
}