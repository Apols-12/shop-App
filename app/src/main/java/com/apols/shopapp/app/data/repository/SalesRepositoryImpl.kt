package com.apols.shopapp.app.data.repository

import com.apols.shopapp.app.data.local.dao.CustomerDao
import com.apols.shopapp.app.data.local.dao.ProductDao
import com.apols.shopapp.app.data.local.dao.SaleDao
import com.apols.shopapp.app.data.local.entity.SaleEntity
import com.apols.shopapp.app.data.local.entity.SaleItemEntity
import com.apols.shopapp.app.data.local.entity.toDomain
import com.apols.shopapp.app.domain.model.Sale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import kotlin.math.floor
import kotlin.time.Clock
import kotlin.time.Instant

class SalesRepositoryImpl(
    private val saleDao: SaleDao,
    private val productDao: ProductDao,
    private val customerDao: CustomerDao
) : SalesRepository {

    override fun observeAll(): Flow<List<Sale>> =
        saleDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeForCustomer(customerId: Long): Flow<List<Sale>> =
        saleDao.observeForCustomer(customerId).map { list -> list.map { it.toDomain() } }

    override suspend fun checkout(sale: Sale): Long {
        val saleEntity = SaleEntity(
            customerId = sale.customerId,
            totalAmount = sale.totalAmount,
            amountPaid = sale.amountPaid,
            timestamp = sale.timestamp
        )
        val itemEntities = sale.items.map {
            SaleItemEntity(
                saleId = 0,
                productId = it.productId,
                productName = it.productName,
                quantity = it.quantity,
                unitPrice = it.unitPrice
            )
        }

        val saleId = saleDao.insertSaleWithItems(saleEntity, itemEntities)

        // Decrement stock for every line item sold
        sale.items.forEach { item ->
            productDao.adjustStock(item.productId, -item.quantity)
        }

        // Any unpaid balance goes on the customer's tab; award loyalty points on the paid amount
        if (sale.customerId != null) {
            if (sale.balanceDue > 0) {
                customerDao.adjustDue(sale.customerId, sale.balanceDue)
            }
            val pointsEarned = floor(sale.amountPaid / 100.0).toInt()
            if (pointsEarned > 0) {
                customerDao.addLoyaltyPoints(sale.customerId, pointsEarned)
            }
        }

        return saleId
    }
}
