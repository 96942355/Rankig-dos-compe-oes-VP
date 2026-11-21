package com.aistudio.santrirank.mcdfbx.data

import androidx.room.TypeConverter
import com.aistudio.santrirank.mcdfbx.model.NotaSantri
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SantriTypeConverters {

    @TypeConverter
    fun fromNotaList(value: String?): List<NotaSantri> {
        if (value == null || value.isEmpty()) return emptyList()
        val type = object : TypeToken<List<NotaSantri>>() {}.type
        return Gson().fromJson(value, type)
    }

    @TypeConverter
    fun toNotaList(list: List<NotaSantri>?): String {
        if (list == null || list.isEmpty()) return "[]"
        return Gson().toJson(list)
    }
}