package com.abhim5yu.fontbox.data.repository

import com.abhim5yu.fontbox.data.local.CollectionDao
import com.abhim5yu.fontbox.data.local.CollectionEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CollectionRepository @Inject constructor(
    private val dao: CollectionDao
) {
    val collections: Flow<List<CollectionEntity>> = dao.observeAll()

    suspend fun create(name: String): CollectionEntity {
        val entity = CollectionEntity(id = UUID.randomUUID().toString(), name = name)
        dao.upsert(entity)
        return entity
    }

    suspend fun rename(id: String, newName: String) {
        val existing = dao.getById(id) ?: return
        dao.upsert(existing.copy(name = newName))
    }

    suspend fun delete(id: String) = dao.delete(id)

    suspend fun addFont(collectionId: String, fontId: String) {
        val existing = dao.getById(collectionId) ?: return
        if (fontId !in existing.fontIds) dao.upsert(existing.copy(fontIds = existing.fontIds + fontId))
    }

    suspend fun removeFont(collectionId: String, fontId: String) {
        val existing = dao.getById(collectionId) ?: return
        dao.upsert(existing.copy(fontIds = existing.fontIds - fontId))
    }

    suspend fun get(id: String): CollectionEntity? = dao.getById(id)
}
