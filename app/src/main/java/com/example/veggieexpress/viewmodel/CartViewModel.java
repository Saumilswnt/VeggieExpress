package com.example.veggieexpress.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.veggieexpress.model.CartEntity;
import com.example.veggieexpress.repository.CartRepository;
import java.util.List;

public class CartViewModel extends AndroidViewModel {
    private CartRepository cartRepository;

    public CartViewModel(@NonNull Application application) {
        super(application);
        cartRepository = CartRepository.getInstance(application);
    }

    public void insert(CartEntity cartItem) {
        cartRepository.insert(cartItem);
    }

    public void update(CartEntity cartItem) {
        cartRepository.update(cartItem);
    }

    public void deleteCartItem(int id) {
        cartRepository.deleteCartItem(id);
    }

    public void clearCartByUsername(String username) {
        cartRepository.clearCartByUsername(username);
    }

    public LiveData<List<CartEntity>> getCartByUsername(String username) {
        return cartRepository.getCartByUsername(username);
    }
}