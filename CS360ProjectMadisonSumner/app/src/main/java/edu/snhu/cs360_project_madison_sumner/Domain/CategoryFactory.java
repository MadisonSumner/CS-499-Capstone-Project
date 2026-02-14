package edu.snhu.cs360_project_madison_sumner.Domain;

public class CategoryFactory {
    public static Category create(String name){
        return new Category(
                -1, //id -1 because it represents an item not persisted in the DB
                name,
                null // createdAt null because DB sets it
        );
    }
}
