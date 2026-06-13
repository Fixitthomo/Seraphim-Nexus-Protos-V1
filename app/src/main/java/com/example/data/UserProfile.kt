package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val wisdomLevel: Float = 0.5f,
    val compassionLevel: Float = 0.5f,
    val justiceLevel: Float = 0.5f,
    val interactionHistory: String = "[]", // JSON string of history
    val customScripts: String = "[]", // JSON string of scripts
    val timestamp: Long = System.currentTimeMillis()
)

data class PythonScriptBlock(
    val id: String,
    val name: String,
    val code: String,
    val connectedTo: List<String> = emptyList(),
    val x: Float = 0f,
    val y: Float = 0f
)

object Converters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val scriptListType = Types.newParameterizedType(List::class.java, PythonScriptBlock::class.java)
    val scriptAdapter: JsonAdapter<List<PythonScriptBlock>> = moshi.adapter(scriptListType)
}
