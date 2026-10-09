package com.apols.shopapp.app.data.local.dao

import androidx.room.*
import com.apols.shopapp.app.data.local.entity.SupplierEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplierDao {
    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    fun observeAll(): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM suppliers WHERE id = :id")
    suspend fun getById(id: Long): SupplierEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(supplier: SupplierEntity): Long

    @Delete
    suspend fun delete(supplier: SupplierEntity)

    @Query("UPDATE suppliers SET payableBalance = payableBalance + :delta WHERE id = :supplierId")
    suspend fun adjustBalance(supplierId: Long, delta: Double)
}
