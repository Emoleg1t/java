// Польза: общий код лежит в одном месте, а разные типы сотрудников его переиспользуют
class Employee {
    protected String name;
    protected double baseSalary;

    Employee(String name, double baseSalary) {
        this.name = name;
        this.baseSalary = baseSalary;
    }

    double salary() {
        return baseSalary;
    }

    void printInfo() {
        System.out.println(name + " получает " + salary());
    }
}

class Manager extends Employee {
    Manager(String name, double baseSalary) {
        super(name, baseSalary);
    }

    @Override
    double salary() {
        return baseSalary * 1.5;
    }
}

class Intern extends Employee {
    Intern(String name, double baseSalary) {
        super(name, baseSalary);
    }

    @Override
    double salary() {
        return baseSalary * 0.5;
    }
}

// Вред: Square наследует Rectangle, но при этом ломает то, что ожидает код от прямоугольника
class Rectangle {
    protected int width;
    protected int height;

    void setWidth(int w) { width = w; }
    void setHeight(int h) { height = h; }
    int area() { return width * height; }
}

class Square extends Rectangle {
    @Override
    void setWidth(int w) {
        width = w;
        height = w;
    }

    @Override
    void setHeight(int h) {
        width = h;
        height = h;
    }
}

class Test {
    // метод рассчитан на обычный прямоугольник
    static void stretch(Rectangle r) {
        r.setWidth(5);
        r.setHeight(4);
        System.out.println("площадь: " + r.area()); // для прямоугольника ожидаем 20
    }
}