package com.example.veggieexpress.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import com.example.veggieexpress.model.CartEntity;
import java.util.List;

@Dao
public interface CartDao {
    @Insert
    void insert(CartEntity cartItem);

    @Update
    void update(CartEntity cartItem);

    @Delete
    void delete(CartEntity cartItem);

    @Query("SELECT * FROM cart WHERE username = :username")
    List<CartEntity> getCartByUsername(String username);

    @Query("DELETE FROM cart WHERE username = :username")
    void clearCartByUsername(String username);

    @Query("DELETE FROM cart WHERE id = :id")
    void deleteCartItem(int id);
}
