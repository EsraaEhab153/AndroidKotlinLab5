package com.example.androidkotlinlab5v2

import androidx.room.*

@Dao
interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)

    @Query("SELECT * FROM products_table")
    fun getAllStoredProducts(): List<Product>
}