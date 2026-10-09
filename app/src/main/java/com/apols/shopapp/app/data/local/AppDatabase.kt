package com.apols.shopapp.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.apols.shopapp.app.data.local.dao.CustomerDao
import com.apols.shopapp.app.data.local.dao.PaymentDao
import com.apols.shopapp.app.data.local.dao.ProductDao
import com.apols.shopapp.app.data.local.dao.PurchaseDao
import com.apols.shopapp.app.data.local.dao.SaleDao
import com.apols.shopapp.app.data.local.dao.SupplierDao
import com.apols.shopapp.app.data.local.entity.CustomerEntity
import com.apols.shopapp.app.data.local.entity.PaymentEntity
import com.apols.shopapp.app.data.local.entity.ProductEntity
import com.apols.shopapp.app.data.local.entity.PurchaseEntity
import com.apols.shopapp.app.data.local.entity.SaleEntity
import com.apols.shopapp.app.data.local.entity.SaleItemEntity
import com.apols.shopapp.app.data.local.entity.SupplierEntity

@Database(
    entities = [
        ProductEntity::class,
        CustomerEntity::class,
        SupplierEntity::class,
        PurchaseEntity::class,
        PaymentEntity::class,
        SaleEntity::class,
        SaleItemEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao
    abstract fun supplierDao(): SupplierDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun saleDao(): SaleDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        const val DB_NAME = "shop_manager.db"
    }
}
