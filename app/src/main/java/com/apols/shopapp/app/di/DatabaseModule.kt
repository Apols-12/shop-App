package com.apols.shopapp.app.di

import androidx.room.Room
import com.apols.shopapp.app.data.local.AppDatabase
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(get(), AppDatabase::class.java, AppDatabase.DB_NAME)
            .fallbackToDestructiveMigration(false)
            .build()
    }

    single { get<AppDatabase>().productDao() }
    single { get<AppDatabase>().customerDao() }
    single { get<AppDatabase>().supplierDao() }
    single { get<AppDatabase>().purchaseDao() }
    single { get<AppDatabase>().saleDao() }
    single { get<AppDatabase>().paymentDao() }
}
