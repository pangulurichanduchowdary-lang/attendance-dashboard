package model;

public class Student extends Person {

    public Student(String id, String name) {
        super(id, name);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Student)) return false;
        Student s = (Student) obj;
        return this.id.equals(s.id);
    }
}
