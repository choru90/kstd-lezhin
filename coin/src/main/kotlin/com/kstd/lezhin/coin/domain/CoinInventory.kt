package com.kstd.lezhin.coin.domain

import jakarta.persistence.*

@Entity
@Table(name = "coin_inventory")
class CoinInventory(
    @Id val id: Long = 1,
    @Column(nullable = false) var total: Int = 900,
    @Column(nullable = false) var remaining: Int = 900
)
