package edu.snhu.cs360_project_madison_sumner.Domain;

public class Category extends Model{
    private String name;
    public Category(int id, String name, String createdAt)
    {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
    }

    public String getName()
    {
        return name;
    }

    public DomainResult<Category> setName(String newName) {
        if(newName.isEmpty())
            return DomainResult.failure("Name cannot be blank");
        this.name = newName;
        return DomainResult.success(this);
    }
}
