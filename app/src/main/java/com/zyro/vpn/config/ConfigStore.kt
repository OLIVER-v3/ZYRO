package com.zyro.vpn.config

object ConfigStore {
    private val mutableItems = mutableListOf<ConfigItem>()
    val items: List<ConfigItem> get() = mutableItems.toList()
    fun add(item: ConfigItem) {
        if (mutableItems.none { it.raw == item.raw }) mutableItems.add(item)
    }
}
