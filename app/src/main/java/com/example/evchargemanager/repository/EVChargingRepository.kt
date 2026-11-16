package com.example.evchargemanager.repository

class EVChargingRepository {

    private var chargingLimit = 80

    fun getChargingLimit(): Int {
        return chargingLimit
    }

    fun updateChargingLimit(newLimit: Int) {
        chargingLimit = newLimit
    }
}