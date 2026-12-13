import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_newInstance_Test {

    /**
     * Converter used by all tests – created fresh for each test method.
     */
    private Converter converter;

    /**
     * Holds reference to the private SUCCESSFUL_CONSTRUCTOR_CACHE so we can clear it between tests.
     */
    private static Field cacheField;

    class Inner {

        private final Outer outer;

        Inner() {
//             this.outer = Outer.this;
        }

        Outer getOuter() {
            return outer;
        }
    }

    // Class with two constructors – no‑arg and String
    public static class MultiCtor {

        private final String value;

        public MultiCtor() {
            this.value = "default";
        }

        public MultiCtor(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    // Class with a single int constructor (used for conversion tests)
    public static class ClassWithIntCtor {

        private final int value;

        public ClassWithIntCtor(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    // Class with two parameters (String, String) – used for partial args / null args tests
    public static class ClassWithTwoParams {

        private final String first;

        private final String second;

        public ClassWithTwoParams(String first, String second) {
            this.first = first;
            this.second = second;
        }

        public String getFirst() {
            return first;
        }

        public String getSecond() {
            return second;
        }
    }

    // Class with primitive int parameter (used for null‑argument failure)
    public static class ClassWithPrimitiveIntCtor {

        private final int value;

        public ClassWithPrimitiveIntCtor(int value) {
            this.value = value;
        }
    }

    // Class whose first constructor throws, second succeeds
    public static class ClassWithExceptionCtor {

        private boolean createdViaSecond = false;

        public ClassWithExceptionCtor() {
            throw new RuntimeException("First ctor fails");
        }

        public ClassWithExceptionCtor(String dummy) {
            this.createdViaSecond = true;
        }

        public boolean isCreatedViaSecondCtor() {
            return createdViaSecond;
        }
    }

    // ----------------------------------------------------------------------
    static class NoArg {

        public NoArg() {
        }
    }

    static class SingleArg {

        private final String value;

        public SingleArg(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    static class MultiArg {

        private final String text;

        private final int number;

        public MultiArg(String text, int number) {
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

        private final String value;

        private final int number;

        public Overloaded() {
            this("default", 0);
        }

        public Overloaded(String value) {
            this(value, 0);
        }

        public Overloaded(String value, int number) {
            this.value = value;
            this.number = number;
        }

        public String getValue() {
            return value;
        }

        public int getNumber() {
            return number;
        }
    }

    static class Outer {

        class Inner {

            private final Outer outer;

            Inner() {
                this.outer = Outer.this;
            }

            Outer getOuter() {
                return outer;
            }
        }

        static class StaticInner {

            public StaticInner() {
            }
        }
    }

//     class Inner {

        private final Outer outer;

        Inner() {
            this.outer = Outer.this;
        }

        Outer getOuter() {
            return outer;
        }
    }

    static class StaticInner {

        public StaticInner() {
        }
    }

//     class Inner {

        private final Outer outer;

        Inner() {
            this.outer = Outer.this;
        }

        Outer getOuter() {
            return outer;
        }
    }

//     static class StaticInner {

        public StaticInner() {
        }
    }

//     class Inner {

        private final Outer outer;

        Inner() {
            this.outer = Outer.this;
        }

        Outer getOuter() {
            return outer;
        }
    }

    // ----------------------------------------------------------------------
    static class ClassUtilitiesTestHelper {

        /**
         * Simple POJO with public no‑arg ctor
         */
        public static class SimplePojo {
        }

        /**
         * Class with two constructors – no‑arg and String
         */
        public static class MultiCtor {

            private final String value;

            public MultiCtor() {
                this.value = "default";
            }

            public MultiCtor(String value) {
                this.value = value;
            }

            public String getValue() {
                return value;
            }
        }

        /**
         * Class with only a private no‑arg constructor
         */
        public static class NoAccessibleCtor {

            private NoAccessibleCtor() {
            }
        }

        /**
         * Class with a private no‑arg constructor – used for unsafe allocation test
         */
        public static class PrivateNoArg {

            private PrivateNoArg() {
            }
        }

        /**
         * Class with a single int constructor (used for conversion tests)
         */
        public static class ClassWithIntCtor {

            private final int value;

            public ClassWithIntCtor(int value) {
                this.value = value;
            }

            public int getValue() {
                return value;
            }
        }

        /**
         * Class with two parameters (String, String) – used for partial args / null args tests
         */
        public static class ClassWithTwoParams {

            private final String first;

            private final String second;

            public ClassWithTwoParams(String first, String second) {
                this.first = first;
                this.second = second;
            }

            public String getFirst() {
                return first;
            }

            public String getSecond() {
                return second;
            }
        }

        /**
         * Class with primitive int parameter (used for null‑argument failure)
         */
        public static class ClassWithPrimitiveIntCtor {

            private final int value;

            public ClassWithPrimitiveIntCtor(int value) {
                this.value = value;
            }
        }

        /**
         * Class whose first constructor throws, second succeeds
         */
        public static class ClassWithExceptionCtor {

            private boolean createdViaSecond = false;

            public ClassWithExceptionCtor() {
                throw new RuntimeException("First ctor fails");
            }

            public ClassWithExceptionCtor(String dummy) {
                this.createdViaSecond = true;
            }

            public boolean isCreatedViaSecondCtor() {
                return createdViaSecond;
            }
        }

        /**
         * Simple enum for enum‑instantiation test
         */
        public enum SimpleEnum {

            ONE, TWO
        }

        /**
         * Abstract outer class with a non‑static inner class
         */
        public static abstract class AbstractOuter {

            public class Inner {
            }
        }

        /**
         * Dummy Converter that turns a String into an Integer (int primitive)
         */
//         public static class DummyStringToIntConverter extends Converter {

            public DummyStringToIntConverter() {
                super(new DefaultConverterOptions());
            }

            @Override
            public <T> T convert(Object source, Class<T> target) {
                if ((source instanceof String) && (target == Integer.class || target == int.class)) {
                    @SuppressWarnings("unchecked")
                    T result = (T) Integer.valueOf((String) source);
                    return result;
                }
                return super.convert(source, target);
            }
        }

        /**
         * Dummy Converter that always throws during conversion
         */
//         public static class DummyFailingConverter extends Converter {

            public DummyFailingConverter() {
                super(new DefaultConverterOptions());
            }

            @Override
            public <T> T convert(Object source, Class<T> target) {
                throw new RuntimeException("Conversion failed");
            }
        }
    }

    /**
     * Simple POJO with public no‑arg ctor
     */
    public static class SimplePojo {
    }

    /**
     * Class with two constructors – no‑arg and String
     */
//     public static class MultiCtor {

        private final String value;

        public MultiCtor() {
            this.value = "default";
        }

        public MultiCtor(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Class with only a private no‑arg constructor
     */
    public static class NoAccessibleCtor {

        private NoAccessibleCtor() {
        }
    }

    /**
     * Class with a private no‑arg constructor – used for unsafe allocation test
     */
    public static class PrivateNoArg {

        private PrivateNoArg() {
        }
    }

    /**
     * Class with a single int constructor (used for conversion tests)
     */
//     public static class ClassWithIntCtor {

        private final int value;

        public ClassWithIntCtor(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    /**
     * Class with two parameters (String, String) – used for partial args / null args tests
     */
//     public static class ClassWithTwoParams {

        private final String first;

        private final String second;

        public ClassWithTwoParams(String first, String second) {
            this.first = first;
            this.second = second;
        }

        public String getFirst() {
            return first;
        }

        public String getSecond() {
            return second;
        }
    }

    /**
     * Class with primitive int parameter (used for null‑argument failure)
     */
//     public static class ClassWithPrimitiveIntCtor {

        private final int value;

        public ClassWithPrimitiveIntCtor(int value) {
            this.value = value;
        }
    }

    /**
     * Class whose first constructor throws, second succeeds
     */
//     public static class ClassWithExceptionCtor {

        private boolean createdViaSecond = false;

        public ClassWithExceptionCtor() {
            throw new RuntimeException("First ctor fails");
        }

        public ClassWithExceptionCtor(String dummy) {
            this.createdViaSecond = true;
        }

        public boolean isCreatedViaSecondCtor() {
            return createdViaSecond;
        }
    }

    /**
     * Abstract outer class with a non‑static inner class
     */
    public static abstract class AbstractOuter {

        public class Inner {
        }
    }

//     public class Inner {
    }

    /**
     * Dummy Converter that turns a String into an Integer (int primitive)
     */
//     public static class DummyStringToIntConverter extends Converter {

        public DummyStringToIntConverter() {
            super(new DefaultConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            if ((source instanceof String) && (target == Integer.class || target == int.class)) {
                @SuppressWarnings("unchecked")
                T result = (T) Integer.valueOf((String) source);
                return result;
            }
            return super.convert(source, target);
        }
    }

    /**
     * Dummy Converter that always throws during conversion
     */
//     public static class DummyFailingConverter extends Converter {

        public DummyFailingConverter() {
            super(new DefaultConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new RuntimeException("Conversion failed");
        }
    }

    /**
     * Simple POJO with public no‑arg ctor
     */
//     public static class SimplePojo {
    }

    /**
     * Class with two constructors – no‑arg and String
     */
//     public static class MultiCtor {

        private final String value;

        public MultiCtor() {
            this.value = "default";
        }

        public MultiCtor(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Class with only a private no‑arg constructor
     */
//     public static class NoAccessibleCtor {

        private NoAccessibleCtor() {
        }
    }

    /**
     * Class with a private no‑arg constructor – used for unsafe allocation test
     */
//     public static class PrivateNoArg {

        private PrivateNoArg() {
        }
    }

    /**
     * Class with a single int constructor (used for conversion tests)
     */
//     public static class ClassWithIntCtor {

        private final int value;

        public ClassWithIntCtor(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    /**
     * Class with two parameters (String, String) – used for partial args / null args tests
     */
//     public static class ClassWithTwoParams {

        private final String first;

        private final String second;

        public ClassWithTwoParams(String first, String second) {
            this.first = first;
            this.second = second;
        }

        public String getFirst() {
            return first;
        }

        public String getSecond() {
            return second;
        }
    }

    /**
     * Class with primitive int parameter (used for null‑argument failure)
     */
//     public static class ClassWithPrimitiveIntCtor {

        private final int value;

        public ClassWithPrimitiveIntCtor(int value) {
            this.value = value;
        }
    }

    /**
     * Class whose first constructor throws, second succeeds
     */
//     public static class ClassWithExceptionCtor {

        private boolean createdViaSecond = false;

        public ClassWithExceptionCtor() {
            throw new RuntimeException("First ctor fails");
        }

        public ClassWithExceptionCtor(String dummy) {
            this.createdViaSecond = true;
        }

        public boolean isCreatedViaSecondCtor() {
            return createdViaSecond;
        }
    }

    /**
     * Abstract outer class with a non‑static inner class
     */
//     public static abstract class AbstractOuter {

        public class Inner {
        }
    }

//     public class Inner {
    }

//     public class Inner {
    }

    /**
     * Dummy Converter that turns a String into an Integer (int primitive)
     */
//     public static class DummyStringToIntConverter extends Converter {

        public DummyStringToIntConverter() {
            super(new DefaultConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            if ((source instanceof String) && (target == Integer.class || target == int.class)) {
                @SuppressWarnings("unchecked")
                T result = (T) Integer.valueOf((String) source);
                return result;
            }
            return super.convert(source, target);
        }
    }

    /**
     * Dummy Converter that always throws during conversion
     */
//     public static class DummyFailingConverter extends Converter {

        public DummyFailingConverter() {
            super(new DefaultConverterOptions());
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new RuntimeException("Conversion failed");
        }
    }

    // ----------------------------------------------------------------------
//     public static class MultiCtor {

        private final String value;

        public MultiCtor() {
            this.value = "default";
        }

        public MultiCtor(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

//     public static class ClassWithIntCtor {

        private final int value;

        public ClassWithIntCtor(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

//     public static class ClassWithTwoParams {

        private final String first;

        private final String second;

        public ClassWithTwoParams(String first, String second) {
            this.first = first;
            this.second = second;
        }

        public String getFirst() {
            return first;
        }

        public String getSecond() {
            return second;
        }
    }

//     public static class ClassWithPrimitiveIntCtor {

        private final int value;

        public ClassWithPrimitiveIntCtor(int value) {
            this.value = value;
        }
    }

//     public static class ClassWithExceptionCtor {

        private boolean createdViaSecond = false;

        public ClassWithExceptionCtor() {
            throw new RuntimeException("First ctor fails");
        }

        public ClassWithExceptionCtor(String dummy) {
            this.createdViaSecond = true;
        }

        public boolean isCreatedViaSecondCtor() {
            return createdViaSecond;
        }
    }

    // Class whose first constructor throws, second succeeds
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static cache field via reflection once.
//         cacheField = ClassUtilities.class.getDeclaredField("SUCCESSFUL_CONSTRUCTOR_CACHE");
        cacheField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default options are sufficient for the tests.
        converter = new Converter(new DefaultConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Clear the constructor cache to avoid cross‑test contamination.
        @SuppressWarnings("unchecked")
        Map<Class<?>, Constructor<?>> cache = (Map<Class<?>, Constructor<?>>) cacheField.get(null);
        cache.clear();
        // Reset unsafe flag to default (disabled) after each test.
//         ClassUtilities.setUseUnsafe(false);
    }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("newInstance throws when class argument is null")
//     void testNullClass() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, null, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Class cannot be null"));
//     }

//     @Test
//     @DisplayName("newInstance throws when trying to instantiate an interface")
//     void testInterfaceInstantiation() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, List.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Cannot instantiate interface"));
//     }

//     @Test
//     @DisplayName("newInstance throws when trying to instantiate an abstract class")
//     void testAbstractClassInstantiation() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, AbstractList.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Cannot instantiate abstract class"));
//     }

//     @Test
//     @DisplayName("Instantiate a class with a no‑arg constructor")
//     void testNoArgConstructor() {
//         Object instance = ClassUtilities.newInstance(converter, NoArg.class, Collections.emptyList());
//         assertNotNull(instance);
//         assertInstanceOf(NoArg.class, instance);
//     }

//     @Test
//     @DisplayName("Instantiate a class with a single‑arg constructor")
//     void testSingleArgConstructor() {
//         List<Object> args = Collections.singletonList("hello");
//         Object instance = ClassUtilities.newInstance(converter, SingleArg.class, args);
//         assertNotNull(instance);
//         assertInstanceOf(SingleArg.class, instance);
//         assertEquals("hello", ((SingleArg) instance).getValue());
//     }

//     @Test
//     @DisplayName("Instantiate a class with a multi‑arg constructor")
//     void testMultiArgConstructor() {
//         List<Object> args = Arrays.asList("text", 42);
//         Object instance = ClassUtilities.newInstance(converter, MultiArg.class, args);
//         assertNotNull(instance);
//         assertInstanceOf(MultiArg.class, instance);
//         MultiArg ma = (MultiArg) instance;
//         assertEquals("text", ma.getText());
//         assertEquals(42, ma.getNumber());
//     }

//     @Test
//     @DisplayName("Overloaded constructors – no args picks default")
//     void testOverloadedNoArgs() {
//         Object instance = ClassUtilities.newInstance(converter, Overloaded.class, Collections.emptyList());
//         assertInstanceOf(Overloaded.class, instance);
//         Overloaded o = (Overloaded) instance;
//         assertEquals("default", o.getValue());
//         assertEquals(0, o.getNumber());
//     }

//     @Test
//     @DisplayName("Overloaded constructors – single arg picks (String) ctor")
//     void testOverloadedSingleArg() {
//         List<Object> args = Collections.singletonList("provided");
//         Object instance = ClassUtilities.newInstance(converter, Overloaded.class, args);
//         assertInstanceOf(Overloaded.class, instance);
//         Overloaded o = (Overloaded) instance;
//         assertEquals("provided", o.getValue());
//         assertEquals(0, o.getNumber());
//     }

//     @Test
//     @DisplayName("Overloaded constructors – two args picks (String,int) ctor")
//     void testOverloadedTwoArgs() {
//         List<Object> args = Arrays.asList("provided", 7);
//         Object instance = ClassUtilities.newInstance(converter, Overloaded.class, args);
//         assertInstanceOf(Overloaded.class, instance);
//         Overloaded o = (Overloaded) instance;
//         assertEquals("provided", o.getValue());
//         assertEquals(7, o.getNumber());
//     }

//     @Test
//     @DisplayName("Instantiate a non‑static inner class (requires enclosing instance)")
//     void testInnerClassInstantiation() {
//         // Create outer via newInstance – this also validates recursive inner handling.
//         Outer outer = (Outer) ClassUtilities.newInstance(converter, Outer.class, Collections.emptyList());
//         assertNotNull(outer);
//         // Instantiate the inner class – the utility should automatically create the enclosing instance.
//         Object inner = ClassUtilities.newInstance(converter, Outer.Inner.class, Collections.emptyList());
//         assertNotNull(inner);
//         assertInstanceOf(Outer.Inner.class, inner);
//         assertSame(outer.getClass(), inner.getClass().getEnclosingClass());
//         Outer.Inner innerCasted = (Outer.Inner) inner;
//         assertNotNull(innerCasted.getOuter());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Second invocation uses cached constructor")
//     void testConstructorCacheReuse() throws Exception {
//         // First call – cache will be populated
//         Object first = ClassUtilities.newInstance(converter, SingleArg.class, Collections.singletonList("cached"));
//         assertInstanceOf(SingleArg.class, first);
//         // Access the private cache via reflection to verify entry exists
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, Constructor<?>> cache = (Map<Class<?>, Constructor<?>>) cacheField.get(null);
//         assertTrue(cache.containsKey(SingleArg.class), "Cache should contain SingleArg after first creation");
//         // Second call – should hit the cache
//         Object second = ClassUtilities.newInstance(converter, SingleArg.class, Collections.singletonList("cached"));
//         assertInstanceOf(SingleArg.class, second);
//         assertEquals("cached", ((SingleArg) second).getValue());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("SecurityChecker blocks prohibited classes")
//     void testSecurityBlockedClass() {
//         // Runtime is listed in SecurityChecker.SECURITY_BLOCKED_CLASSES
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, Runtime.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Cannot instantiate abstract class") || ex.getMessage().contains("SecurityException"));
//     }

//     @Test
//     @DisplayName("Instantiate a static inner class (no enclosing instance needed)")
//     void testStaticInnerClassInstantiation() {
//         Object instance = ClassUtilities.newInstance(converter, Outer.StaticInner.class, Collections.emptyList());
//         assertInstanceOf(Outer.StaticInner.class, instance);
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Cached constructor path works for SimplePojo")
//     void testCachedConstructorSuccess() throws Exception {
//         // First invocation populates the cache
//         Object first = ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.SimplePojo.class, Collections.emptyList());
//         assertInstanceOf(ClassUtilitiesTestHelper.SimplePojo.class, first);
//         // Verify cache entry
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, Constructor<?>> cache = (Map<Class<?>, Constructor<?>>) cacheField.get(null);
//         assertTrue(cache.containsKey(ClassUtilitiesTestHelper.SimplePojo.class));
//         // Second invocation should hit the cache (no exception expected)
//         Object second = ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.SimplePojo.class, Collections.emptyList());
//         assertInstanceOf(ClassUtilitiesTestHelper.SimplePojo.class, second);
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Multiple constructors – fallback to matching one")
//     void testMultipleConstructorsFallback() {
//         List<Object> args = Collections.singletonList("stringValue");
//         Object instance = ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.MultiCtor.class, args);
//         assertInstanceOf(ClassUtilitiesTestHelper.MultiCtor.class, instance);
//         assertEquals("stringValue", ((ClassUtilitiesTestHelper.MultiCtor) instance).getValue());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Instantiation fails when only private ctor and unsafe disabled")
//     void testInstantiationFailure() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.NoAccessibleCtor.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Null converter works for no‑arg constructor")
//     void testNullConverterValidClass() {
//         Object instance = ClassUtilities.newInstance(null, ClassUtilitiesTestHelper.SimplePojo.class, null);
//         assertInstanceOf(ClassUtilitiesTestHelper.SimplePojo.class, instance);
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Argument conversion via custom Converter")
//     void testArgumentConversion() {
//         Converter custom = new ClassUtilitiesTestHelper.DummyStringToIntConverter();
//         List<Object> args = Collections.singletonList("42");
//         Object instance = ClassUtilities.newInstance(custom, ClassUtilitiesTestHelper.ClassWithIntCtor.class, args);
//         assertInstanceOf(ClassUtilitiesTestHelper.ClassWithIntCtor.class, instance);
//         assertEquals(42, ((ClassUtilitiesTestHelper.ClassWithIntCtor) instance).getValue());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Partial arguments – allow nulls for missing parameters")
//     void testPartialArgumentsAllowNulls() {
//         List<Object> args = Collections.singletonList("onlyOne");
//         Object instance = ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.ClassWithTwoParams.class, args);
//         assertInstanceOf(ClassUtilitiesTestHelper.ClassWithTwoParams.class, instance);
//         ClassUtilitiesTestHelper.ClassWithTwoParams c = (ClassUtilitiesTestHelper.ClassWithTwoParams) instance;
//         assertEquals("onlyOne", c.getFirst());
//         assertNull(c.getSecond());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Unsafe instantiation creates instance with private ctor")
//     void testUnsafeInstantiation() {
//         // Enable unsafe allocation
//         ClassUtilities.setUseUnsafe(true);
//         Object instance = ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.PrivateNoArg.class, Collections.emptyList());
//         assertInstanceOf(ClassUtilitiesTestHelper.PrivateNoArg.class, instance);
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Fallback when constructor throws an exception")
//     void testConstructorExceptionFallback() {
//         Object instance = ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.ClassWithExceptionCtor.class, Collections.emptyList());
//         assertInstanceOf(ClassUtilitiesTestHelper.ClassWithExceptionCtor.class, instance);
//         assertTrue(((ClassUtilitiesTestHelper.ClassWithExceptionCtor) instance).isCreatedViaSecondCtor());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Extra arguments are ignored when matching a no‑arg constructor")
//     void testExcessArgumentsIgnored() {
//         List<Object> args = Arrays.asList(1, "extra", true);
//         Object instance = ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.SimplePojo.class, args);
//         assertInstanceOf(ClassUtilitiesTestHelper.SimplePojo.class, instance);
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Explicit null arguments are respected")
//     void testArgumentValuesContainNull() {
//         List<Object> args = Arrays.asList(null, "value");
//         Object instance = ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.ClassWithTwoParams.class, args);
//         assertInstanceOf(ClassUtilitiesTestHelper.ClassWithTwoParams.class, instance);
//         ClassUtilitiesTestHelper.ClassWithTwoParams c = (ClassUtilitiesTestHelper.ClassWithTwoParams) instance;
//         assertNull(c.getFirst());
//         assertEquals("value", c.getSecond());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Null converter causes failure when conversion is needed")
//     void testNullConverterWithConversionNeeded() {
//         List<Object> args = Collections.singletonList("42");
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(null, ClassUtilitiesTestHelper.ClassWithIntCtor.class, args));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Propagation of exception thrown by Converter")
//     void testArgumentConversionFailure() {
//         Converter failing = new ClassUtilitiesTestHelper.DummyFailingConverter();
//         List<Object> args = Collections.singletonList("42");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ClassUtilities.newInstance(failing, ClassUtilitiesTestHelper.ClassWithIntCtor.class, args));
//         assertEquals("Conversion failed", ex.getMessage());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Attempting to instantiate a primitive type fails")
//     void testPrimitiveClassInstantiation() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, int.class, null));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Attempting to instantiate an array type fails")
//     void testArrayClassInstantiation() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, String[].class, null));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Non‑static inner class with abstract outer class fails")
//     void testInnerClassOuterAbstract() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.AbstractOuter.Inner.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Cannot instantiate abstract class"));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Attempting to instantiate an enum fails")
//     void testEnumClassInstantiation() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.SimpleEnum.class, Collections.emptyList()));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("Null argument for primitive parameter leads to failure")
//     void testPrimitiveParameterNullArgument() {
//         List<Object> args = Collections.singletonList(null);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.newInstance(converter, ClassUtilitiesTestHelper.ClassWithPrimitiveIntCtor.class, args));
//         assertTrue(ex.getMessage().contains("Unable to instantiate"));
//     }
}