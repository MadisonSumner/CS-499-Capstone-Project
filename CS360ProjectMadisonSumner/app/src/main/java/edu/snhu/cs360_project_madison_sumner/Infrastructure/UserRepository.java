package edu.snhu.cs360_project_madison_sumner.Infrastructure;

import android.content.Context;

import edu.snhu.cs360_project_madison_sumner.Domain.User;

public class UserRepository implements IUserRepository {
    private final UserDbContext userDbContext;
    public UserRepository(Context context) {
        this.userDbContext = new UserDbContext(context);
    }
    @Override
    public void AddUser() {

    }

    @Override
    public void HasUsernameAndPassword() {

    }
}
