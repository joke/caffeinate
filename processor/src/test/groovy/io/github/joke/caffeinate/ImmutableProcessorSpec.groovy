package io.github.joke.caffeinate

import com.google.testing.compile.Compilation
import com.google.testing.compile.JavaFileObjects
import spock.lang.Specification

import static com.google.testing.compile.Compiler.javac

class ImmutableProcessorSpec extends Specification {

    def 'generates implementation for @Immutable interface'() {
        def source = JavaFileObjects.forSourceString('test.Person', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public interface Person {}
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(source)

        compilation.status() == Compilation.Status.SUCCESS
        compilation.generatedSourceFile('test.PersonImpl').present

        and:
        def generated = compilation.generatedSourceFile('test.PersonImpl')
            .get().getCharContent(true).toString()
        generated.contains('package test;')
        generated.contains('public class PersonImpl implements Person')
    }

    def 'fails when @Immutable applied to a class'() {
        def source = JavaFileObjects.forSourceString('test.Person', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public class Person {}
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(source)

        compilation.status() == Compilation.Status.FAILURE
        compilation.errors().any {
            it.getMessage(null).contains('@Immutable can only be applied to interfaces or abstract classes')
        }
    }

    def 'generates field, getter, and constructor for single getter method'() {
        def source = JavaFileObjects.forSourceString('test.Person', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public interface Person {
                String getFirstName();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(source)

        compilation.status() == Compilation.Status.SUCCESS

        and:
        def generated = compilation.generatedSourceFile('test.PersonImpl')
            .get().getCharContent(true).toString()
        generated.contains('private final String firstName')
        generated.contains('public PersonImpl(String firstName)')
        generated.contains('this.firstName = firstName')
        generated.contains('public String getFirstName()')
        generated.contains('return this.firstName')
    }

    def 'generates fields and constructor for multiple getter methods'() {
        def source = JavaFileObjects.forSourceString('test.Person', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public interface Person {
                String getFirstName();
                int getAge();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(source)

        compilation.status() == Compilation.Status.SUCCESS

        and:
        def generated = compilation.generatedSourceFile('test.PersonImpl')
            .get().getCharContent(true).toString()
        generated.contains('private final String firstName')
        generated.contains('private final int age')
        generated.contains('public String getFirstName()')
        generated.contains('public int getAge()')
        generated.contains('PersonImpl(String firstName, int age)')
    }

    def 'generates field from boolean is* getter'() {
        def source = JavaFileObjects.forSourceString('test.Status', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public interface Status {
                boolean isActive();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(source)

        compilation.status() == Compilation.Status.SUCCESS

        and:
        def generated = compilation.generatedSourceFile('test.StatusImpl')
            .get().getCharContent(true).toString()
        generated.contains('private final boolean active')
        generated.contains('public boolean isActive()')
        generated.contains('return this.active')
    }

    def 'fails when method has parameters'() {
        def source = JavaFileObjects.forSourceString('test.Person', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public interface Person {
                String getName(int x);
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(source)

        compilation.status() == Compilation.Status.FAILURE
        compilation.errors().any {
            it.getMessage(null).contains('must have no parameters')
        }
    }

    def 'fails when method returns void'() {
        def source = JavaFileObjects.forSourceString('test.Person', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public interface Person {
                void doSomething();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(source)

        compilation.status() == Compilation.Status.FAILURE
        compilation.errors().any {
            it.getMessage(null).contains('must not return void')
        }
    }

    def 'fails when method name does not follow get/is convention'() {
        def source = JavaFileObjects.forSourceString('test.Person', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public interface Person {
                String firstName();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(source)

        compilation.status() == Compilation.Status.FAILURE
        compilation.errors().any {
            it.getMessage(null).contains('must follow get*/is* naming convention')
        }
    }

    def 'fails when @Immutable applied to an enum'() {
        def source = JavaFileObjects.forSourceString('test.Color', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public enum Color { RED, GREEN, BLUE }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(source)

        compilation.status() == Compilation.Status.FAILURE
        compilation.errors().any {
            it.getMessage(null).contains('@Immutable can only be applied to interfaces or abstract classes')
        }
    }

    def 'generates field and getter for getter inherited from parent interface'() {
        def named = JavaFileObjects.forSourceString('test.Named', '''\
            package test;
            interface Named { String getName(); }
        ''')
        def source = JavaFileObjects.forSourceString('test.Person', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public interface Person extends Named {
                int getAge();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(named, source)

        compilation.status() == Compilation.Status.SUCCESS

        and:
        def generated = compilation.generatedSourceFile('test.PersonImpl')
            .get().getCharContent(true).toString()
        generated.contains('private final String name')
        generated.contains('private final int age')
        generated.contains('public String getName()')
        generated.contains('public int getAge()')
        generated.contains('PersonImpl(String name, int age)')
    }

    def 'collects abstract methods from multi-level interface hierarchy'() {
        def identifiable = JavaFileObjects.forSourceString('test.Identifiable', '''\
            package test;
            interface Identifiable { String getId(); }
        ''')
        def named = JavaFileObjects.forSourceString('test.Named', '''\
            package test;
            interface Named extends Identifiable { String getName(); }
        ''')
        def source = JavaFileObjects.forSourceString('test.Person', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public interface Person extends Named {
                int getAge();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(identifiable, named, source)

        compilation.status() == Compilation.Status.SUCCESS

        and:
        def generated = compilation.generatedSourceFile('test.PersonImpl')
            .get().getCharContent(true).toString()
        generated.contains('private final String id')
        generated.contains('private final String name')
        generated.contains('private final int age')
        generated.contains('public String getId()')
        generated.contains('public String getName()')
        generated.contains('public int getAge()')
        generated.contains('PersonImpl(String id, String name, int age)')
    }

    def 'generates implementation extending abstract class'() {
        def source = JavaFileObjects.forSourceString('test.AbstractEntity', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public abstract class AbstractEntity {
                public abstract String getId();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(source)

        compilation.status() == Compilation.Status.SUCCESS

        and:
        def generated = compilation.generatedSourceFile('test.AbstractEntityImpl')
            .get().getCharContent(true).toString()
        generated.contains('public class AbstractEntityImpl extends AbstractEntity')
        generated.contains('private final String id')
        generated.contains('public String getId()')
        generated.contains('AbstractEntityImpl(String id)')
        generated.contains('super()')
    }

    def 'collects abstract methods from abstract class hierarchy'() {
        def base = JavaFileObjects.forSourceString('test.Base', '''\
            package test;
            public abstract class Base {
                public abstract String getId();
            }
        ''')
        def source = JavaFileObjects.forSourceString('test.Entity', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public abstract class Entity extends Base {
                public abstract String getName();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(base, source)

        compilation.status() == Compilation.Status.SUCCESS

        and:
        def generated = compilation.generatedSourceFile('test.EntityImpl')
            .get().getCharContent(true).toString()
        generated.contains('public class EntityImpl extends Entity')
        generated.contains('private final String id')
        generated.contains('private final String name')
        generated.contains('EntityImpl(String id, String name)')
        generated.contains('super()')
    }

    def 'fails when @Immutable applied to abstract class with no no-args constructor'() {
        def source = JavaFileObjects.forSourceString('test.AbstractEntity', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public abstract class AbstractEntity {
                AbstractEntity(String id) {}
                public abstract String getId();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(source)

        compilation.status() == Compilation.Status.FAILURE
        compilation.errors().any {
            it.getMessage(null).contains('requires a no-args constructor')
        }
    }

    def 'propagates @Nullable to field, getter, and constructor parameter'() {
        def nullable = JavaFileObjects.forSourceString('test.Nullable', '''\
            package test;
            public @interface Nullable {}
        ''')
        def source = JavaFileObjects.forSourceString('test.Person', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public interface Person {
                @Nullable String getName();
                int getAge();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(nullable, source)

        compilation.status() == Compilation.Status.SUCCESS

        and:
        def generated = compilation.generatedSourceFile('test.PersonImpl')
            .get().getCharContent(true).toString()
        generated.count('@Nullable') == 3       // field + getter method + constructor param
        generated.contains('@Nullable String name')   // constructor param
        generated =~ /(?s)@Nullable\s+public String getName\(\)/   // getter method annotation
        !generated.contains('@Nullable int age')      // non-nullable property unaffected
    }

    def 'propagates @Nullable from inherited getter to field, getter, and constructor parameter'() {
        def nullable = JavaFileObjects.forSourceString('test.Nullable', '''\
            package test;
            public @interface Nullable {}
        ''')
        def named = JavaFileObjects.forSourceString('test.Named', '''\
            package test;
            interface Named { @Nullable String getName(); }
        ''')
        def source = JavaFileObjects.forSourceString('test.Person', '''\
            package test;
            import io.github.joke.caffeinate.Immutable;
            @Immutable
            public interface Person extends Named {
                int getAge();
            }
        ''')

        expect:
        def compilation = javac()
            .withProcessors(new CaffeinateProcessor())
            .compile(nullable, named, source)

        compilation.status() == Compilation.Status.SUCCESS

        and:
        def generated = compilation.generatedSourceFile('test.PersonImpl')
            .get().getCharContent(true).toString()
        generated.count('@Nullable') == 3       // field + getter method + constructor param
        generated.contains('@Nullable String name')
        generated =~ /(?s)@Nullable\s+public String getName\(\)/   // getter method annotation
        !generated.contains('@Nullable int age')
    }
}
