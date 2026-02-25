package com.example.veggieexpress;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.veggieexpress.model.User;
import com.example.veggieexpress.model.Product;
import com.example.veggieexpress.model.CartEntity;
import com.example.veggieexpress.model.Order;
import com.example.veggieexpress.model.SplitBillEntity;
import com.example.veggieexpress.model.Feedback;
import com.example.veggieexpress.model.PurchaseHistoryEntity;
import com.example.veggieexpress.model.PurchaseStatsEntity;
import com.example.veggieexpress.model.Category;
import com.example.veggieexpress.dao.UserDao;
import com.example.veggieexpress.dao.ProductDao;
import com.example.veggieexpress.dao.CartDao;
import com.example.veggieexpress.dao.OrderDao;
import com.example.veggieexpress.dao.SplitBillDao;
import com.example.veggieexpress.dao.FeedbackDao;
import com.example.veggieexpress.dao.PurchaseHistoryDao;
import com.example.veggieexpress.dao.PurchaseStatsDao;
import com.example.veggieexpress.dao.CategoryDao;

@Database(entities = {
    User.class, 
    Product.class, 
    CartEntity.class, 
    Order.class, 
    SplitBillEntity.class,
    Feedback.class,
    PurchaseHistoryEntity.class,
    PurchaseStatsEntity.class,
    Category.class
}, version = 2)
public abstract class AppDatabase extends RoomDatabase {
    public abstract UserDao userDao();
    public abstract ProductDao productDao();
    public abstract CartDao cartDao();
    public abstract OrderDao orderDao();
    public abstract SplitBillDao splitBillDao();
    public abstract FeedbackDao feedbackDao();
    public abstract PurchaseHistoryDao purchaseHistoryDao();
    public abstract PurchaseStatsDao purchaseStatsDao();
    public abstract CategoryDao categoryDao();
}
