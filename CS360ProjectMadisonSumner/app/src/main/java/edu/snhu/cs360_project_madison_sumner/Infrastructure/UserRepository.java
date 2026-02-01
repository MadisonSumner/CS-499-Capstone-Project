package edu.snhu.cs360_project_madison_sumner.Infrastructure;

import android.content.Context;
// !NM This repository is implemented with the minimum amount of changes
// while it definitely requires maturing I will address this at a later time
public class UserRepository implements IUserRepository {
    private final UserDbContext userDbContext;
    public UserRepository(Context context) {
        this.userDbContext = new UserDbContext(context);
    }

    //TODO: Hash passwords
    @Override
    public boolean AddUser(String username, String password) {
        return this.userDbContext.insertNewUser(username, password);
    }

    @Override
    public boolean HasUsernameAndPassword(String username, String password) {
        return this.userDbContext.HasUsernameAndPassword(username, password);
    }
}
