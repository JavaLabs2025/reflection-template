** описание сгенерировано на основе реализации
# Java Reflection — генератор объектов

## Обзор

Генератор случайных значений по `Class<?>`: примитивы, строки, перечисления,
массивы, коллекции, пользовательские классы, интерфейсы и абстрактные классы.
Работает с новыми классами без специальных веток по именам.

---

## `@Generatable`

Аннотация **обозначает валидатор для сгенерированного объекта** — правило
бизнес-логики, которому должен удовлетворять результат.

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.CONSTRUCTOR)
public @interface Generatable {
    Class<? extends Validator> validator() default Validator.class;
}
```

validator — класс, реализующий Validator. Генератор создаёт его
экземпляр и вызывает isValid(candidate) после каждой попытки генерации.
Если isValid вернул false — генератор повторяет попытку (retry).

Validator.class (значение по умолчанию) — валидатор не задан,
проверка не выполняется, объект возвращается с первой попытки.

@Target(CONSTRUCTOR) — аннотация ставится на конструктор класса,
который должен создавать валидный объект. Генератор ищет @Generatable
на конструкторах запрошенного класса.

@Retention(RUNTIME) — аннотация доступна через рефлексию
(Constructor.getAnnotation(Generatable.class)).

 ## Семантика
Генератор находит конструктор с @Generatable.

Создаёт экземпляр validator (через конструктор без параметров).

В цикле до MAX_ATTEMPTS (10):

генерирует объект (generateOnce);

если validator == null или validator.isValid(candidate) → возвращает;

иначе — следующая попытка.

Если попытки исчерпаны — GenerationException (нефатальная).

````java
@Generatable(validator = TriangleValidator.class)
public Triangle(double a, double b, double c) {
    this.a = a; this.b = b; this.c = c;
}

public class TriangleValidator implements Validator {
    @Override
    public boolean isValid(Object obj) {
        if (!(obj instanceof Triangle t)) return false;
        double a = t.getSideA(), b = t.getSideB(), c = t.getSideC();
        return a > 0 && b > 0 && c > 0
            && a + b > c && a + c > b && b + c > a;
    }
}
````

## Интерфейсы, абстрактные классы и реализации
@Generatable не используется для резолва реализаций интерфейсов и
абстрактных классов. Для Shape.class генератор ищет все неабстрактные
реализации в пакете интерфейса (через ImplementationResolver) и выбирает
случайную. Валидатор, если он есть на конструкторе выбранной реализации,
применяется к ней.

@Generatable на классе не учитывается резолвером — только на
конструкторе.

Новый класс, реализующий Shape, автоматически попадает в резолв
(без аннотации), но валидатор к нему применится только если он помечен
@Generatable(validator = ...) на конструкторе.

## GenerationException
Исключение генерации. Несёт флаг fatal, определяющий, имеет ли смысл
повторная попытка.

````java
public class GenerationException extends Exception {
    private final boolean fatal;
    public boolean isFatal() { return fatal; }
    public static GenerationException fatal(String msg) { ... }
    public static GenerationException fatal(String msg, Throwable cause) { ... }
}
````

## Не поддерживается
JAR-файлы при сканировании: ImplementationResolver обходит только
директории (file:). Классы в JAR не находятся. Ограничение осознанное —
для учебного проекта классы в build/classes.

Системные интерфейсы (java.*, javax.*, jdk.*): generateImplementation
бросает GenerationException.fatal — резолв реализаций системных типов
не выполняется. List/Map обрабатываются до резолвера отдельными
ветками.

TypeVariable (List<T> в объявлении class Holder<T>) — fatal:
конкретный T неизвестен.

GenericArrayType (T[]) — fatal.

Параметризованные типы, кроме List/Map (Optional<String>,
Set<String>, Function<A,B>) — fatal("unsupported parameterized type").

Рекурсивные классы без базового случая (BinaryTreeNode с полями
left/right того же типа, class A { A next; }) — GenerationException.fatal
по превышению MAX_DEPTH = 10. Осознанное ограничение: генератор не
знает, где «лист», и уходит в рекурсию до лимита.

final-поля при конструкторе без параметров: не заполняются
(Field.set на final в Java 17+ может кинуть IllegalAccessException).
Остаются значения из конструктора (или дефолтные).

Классы без конструкторов (интерфейсы, примитивы, массивы) — до них
не доходит: обрабатываются раньше. Если всё же — fatal("no constructors").

Валидатор без конструктора без параметров — fatal("cannot instantiate validator").

Object.class — генерируется как new Object() (конструктор без
параметров, полей нет). Не считается контейнером.

## Глубина рекурсии
MAX_DEPTH = 10. Считается для контейнерных типов (массивы, коллекции,
Map, пользовательские классы, интерфейсы/абстрактные). Примитивы, String,
enum — листья, глубину не увеличивают. При превышении —
GenerationException.fatal.

Retry
MAX_ATTEMPTS = 10. Применяется в generateValueOfType для нефатальных
ошибок: невалидный объект (validator.isValid == false), InvocationTargetException
от конструктора. Фатальные — пробрасываются сразу.