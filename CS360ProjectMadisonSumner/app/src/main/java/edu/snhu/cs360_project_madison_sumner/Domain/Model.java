package edu.snhu.cs360_project_madison_sumner.Domain;

public class Model {
    protected int id;
    public int getId() {
        return id;
    }
    protected String createdAt;

    public String getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Model that = (Model) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

}
