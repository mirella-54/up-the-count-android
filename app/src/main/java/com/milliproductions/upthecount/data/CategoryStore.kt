package com.milliproductions.upthecount.data

import android.content.Context
import android.util.Log
import com.milliproductions.upthecount.models.Category
import com.google.gson.Gson
import java.io.InputStreamReader

class CategoryStore private constructor(context: Context) {

    var all: List<Category> = emptyList()
        private set

    var allTags: List<String> = emptyList()
        private set

    init {
        all = load(context)
        allTags = all.flatMap { it.tags }.toSet().sorted()
        Log.d("CategoryStore", "Successfully loaded ${all.size} categories total!")
    }

    private fun load(context: Context): List<Category> {
        val categories = mutableListOf<Category>()
        val gson = Gson()

        try {
            val files = context.assets.list("") ?: return emptyList()
            Log.d("CategoryStore", "Found ${files.size} total assets to scan.")

            for (fileName in files) {
                if (fileName.endsWith(".json")) {
                    try {
                        context.assets.open(fileName).use { inputStream ->
                            InputStreamReader(inputStream).use { reader ->
                                val category = gson.fromJson(reader, Category::class.java)
                                if (category != null) {
                                    // Make sure it has a valid ID or generate one
                                    categories.add(category)
                                    Log.d("CategoryStore", "Loaded: ${category.name} from $fileName")
                                }
                            }
                        }
                    } catch (jsonException: Exception) {
                        // 🔍 CRITICAL LOG: This will print EXACTLY why file #4 failed to parse!
                        Log.e("CategoryStore", "❌ FAILED TO PARSE FILE: $fileName. Error: ${jsonException.message}")
                        jsonException.printStackTrace()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("CategoryStore", "Error listing asset directory: ${e.message}")
            e.printStackTrace()
        }

        return categories
    }

    companion object {
        @Volatile
        private var INSTANCE: CategoryStore? = null

        fun initialize(context: Context): CategoryStore {
            return INSTANCE ?: synchronized(this) {
                val instance = CategoryStore(context)
                INSTANCE = instance
                instance
            }
        }

        val shared: CategoryStore
            get() = INSTANCE ?: throw IllegalStateException("CategoryStore must be initialized first!")
    }
}