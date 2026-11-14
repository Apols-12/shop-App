package com.apols.shopapp.app.di

import com.apols.shopapp.app.presentation.customer.CustomerDetailViewModel
import com.apols.shopapp.app.presentation.customer.CustomerViewModel
import com.apols.shopapp.app.presentation.home.HomeViewModel
import com.apols.shopapp.app.presentation.inventory.InventoryViewModel
import com.apols.shopapp.app.presentation.sales.SellProductViewModel
import com.apols.shopapp.app.presentation.statistic.StatisticViewModel
import com.apols.shopapp.app.presentation.statistic.StatisticViewModel1
import com.apols.shopapp.app.presentation.supplier.SupplierViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { HomeViewModel(get(), get(), get(), get()) }
    viewModel { InventoryViewModel(get()) }
    viewModel { CustomerViewModel(get()) }
    viewModel { StatisticViewModel(get(), get()) }
    viewModel { StatisticViewModel1(get(), get()) }
    viewModel { CustomerDetailViewModel(get(), get()) }
    viewModel { SupplierViewModel(get(), get()) }
    viewModel { SellProductViewModel(get(), get(), get()) }
}
