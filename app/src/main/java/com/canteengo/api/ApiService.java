package com.canteengo.api;

import com.canteengo.db.MenuItemEntity;
import com.canteengo.db.OrderEntity;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

/**
 * API Service interface for future backend integration.
 * Currently unused, but positioned for seamless migration from MockMenuData.
 */
public interface ApiService {

    @GET("api/menu/items")
    Call<List<MenuItemEntity>> getMenuItems();

    @POST("api/orders/place")
    Call<Void> placeOrder(@Body OrderEntity order);
}
