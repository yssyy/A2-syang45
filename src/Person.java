package src;

/**
 * Base class for people in the theme park.
 *
 * @author Shiyuan Yang
 */
public abstract class Person {
    private int id;
    private String name;
    private int age;

    /**
     * Creates a Person with an ID, name, and age.
     *
     * @param id   positive numeric ID
     * @param name person's name
     * @param age  person's age
     */
    public Person(int id, String name, int age) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive number.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 0 and 120.");
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Person other = (Person) obj;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "ID: " + id + ", Name: " + name + ", Age: " + age;
    }
}