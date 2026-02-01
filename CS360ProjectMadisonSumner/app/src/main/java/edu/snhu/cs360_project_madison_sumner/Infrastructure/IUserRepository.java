package edu.snhu.cs360_project_madison_sumner.Infrastructure;

public interface IUserRepository {

    boolean AddUser(String username, String password);

    boolean HasUsernameAndPassword(String username, String password);
}
