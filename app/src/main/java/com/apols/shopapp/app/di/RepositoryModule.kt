package com.apols.shopapp.app.di

import com.apols.shopapp.app.data.repository.CustomerRepository
import com.apols.shopapp.app.data.repository.CustomerRepositoryImpl
import com.apols.shopapp.app.data.repository.PaymentRepository
import com.apols.shopapp.app.data.repository.PaymentRepositoryImpl
import com.apols.shopapp.app.data.repository.ProductRepository
import com.apols.shopapp.app.data.repository.ProductRepositoryImpl
import com.apols.shopapp.app.data.repository.SalesRepository
import com.apols.shopapp.app.data.repository.SalesRepositoryImpl
import com.apols.shopapp.app.data.repository.SupplierRepository
import com.apols.shopapp.app.data.repository.SupplierRepositoryImpl
import org.koin.dsl.module

val repositoryModule = module {
    single<ProductRepository> { ProductRepositoryImpl(get()) }
    single<CustomerRepository> { CustomerRepositoryImpl(get()) }
    single<SupplierRepository> { SupplierRepositoryImpl(get(), get()) }
    single<PaymentRepository> { PaymentRepositoryImpl(get()) }
    single<SalesRepository> { SalesRepositoryImpl(get(), get(), get()) }
}
