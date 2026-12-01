package com.example.mapped.data.repository

import com.example.mapped.data.model.Plan
import com.example.mapped.data.network.ApiService
import com.example.mapped.data.local.HistoryDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class PlansRepository(
    private val apiService: ApiService,
    private val historyDataStore: HistoryDataStore
) {

    // Получение всех планов
    suspend fun fetchPlans(): ApiResult<List<Plan>> {
        return try {
            val plans = apiService.fetchPlans()
            if (plans.isNotEmpty()) {
                ApiResult.Success(plans)
            } else {
                ApiResult.Error("Нет данных о производственных планах")
            }
        } catch (e: Exception) {
            ApiResult.Error("Ошибка загрузки: ${e.message}")
        }
    }

    // Поиск планов по названию
    suspend fun searchPlans(query: String): ApiResult<List<Plan>> {
        return try {
            val allPlans = apiService.fetchPlans()
            val filtered = if (query.isBlank()) {
                allPlans
            } else {
                allPlans.filter { plan ->
                    plan.title.contains(query, ignoreCase = true) ||
                            plan.description.contains(query, ignoreCase = true)
                }
            }

            if (filtered.isNotEmpty()) {
                // Сохраняем запрос в историю, если есть результаты
                if (query.isNotBlank()) {
                    historyDataStore.addQuery(query)
                }
                ApiResult.Success(filtered)
            } else {
                ApiResult.Error("По запросу \"$query\" ничего не найдено")
            }
        } catch (e: Exception) {
            ApiResult.Error("Ошибка поиска: ${e.message}")
        }
    }

    // Получение конкретного плана по ID
    suspend fun getPlanById(planId: Int): ApiResult<Plan> {
        return try {
            val plans = apiService.fetchPlans()
            val plan = plans.find { it.id == planId }
            if (plan != null) {
                ApiResult.Success(plan)
            } else {
                ApiResult.Error("План с ID $planId не найден")
            }
        } catch (e: Exception) {
            ApiResult.Error("Ошибка: ${e.message}")
        }
    }

    // Обновление процента выполнения (если API поддерживает)
    suspend fun updateCompletionPercent(planId: Int, newPercent: Int): ApiResult<Unit> {
        return try {
            // Здесь должен быть вызов API для обновления
            // apiService.updatePlan(planId, newPercent)
            // Пока заглушка
            if (newPercent in 0..100) {
                ApiResult.Success(Unit)
            } else {
                ApiResult.Error("Некорректный процент выполнения")
            }
        } catch (e: Exception) {
            ApiResult.Error("Ошибка обновления: ${e.message}")
        }
    }

    // Получение планов с Flow (реактивный подход)
    fun fetchPlansFlow(): Flow<ApiResult<List<Plan>>> = flow {
        emit(ApiResult.Loading)
        val result = fetchPlans()
        emit(result)
    }

    // Кэширование планов (опционально)
    private var cachedPlans: List<Plan>? = null
    private var lastCacheTime: Long = 0
    private val CACHE_DURATION = 60_000L // 1 минута

    suspend fun fetchPlansWithCache(): ApiResult<List<Plan>> {
        val now = System.currentTimeMillis()
        if (cachedPlans != null && (now - lastCacheTime) < CACHE_DURATION) {
            return ApiResult.Success(cachedPlans!!)
        }

        val result = fetchPlans()
        if (result is ApiResult.Success) {
            cachedPlans = result.data
            lastCacheTime = now
        }
        return result
    }

    fun clearCache() {
        cachedPlans = null
        lastCacheTime = 0
    }
}