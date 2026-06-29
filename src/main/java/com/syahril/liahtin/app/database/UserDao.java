package com.syahril.liahtin.app.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.syahril.liahtin.app.model.User;

@Dao
public interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    User login(String username, String password);

    @Insert
    void register(User user);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);
}
