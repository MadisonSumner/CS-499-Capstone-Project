package edu.snhu.cs360_project_madison_sumner.Domain;

public class User extends Model{
    private String username;
    public User(int id, String username)
    {
        this.id = id;
        this.username = username;
    }

    public String getUsername()
    {
        return username;
    }
}
