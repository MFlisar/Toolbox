package com.michaelflisar.toolbox.room.dao

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.RawQuery
import androidx.room.RoomDatabase
import androidx.room.RoomRawQuery
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import androidx.room.execSQL
import com.michaelflisar.toolbox.room.RoomQueryUtil
import com.michaelflisar.toolbox.room.RoomUtil
import com.michaelflisar.toolbox.room.interfaces.IRoomEntity

/**
 * public because of @RawQuery functions, but should not be used directly
 */
abstract class BaseDaoInternal<ID : Number, Entity : IRoomEntity<ID, Entity>> {

    @Delete
    abstract suspend fun _delete(items: List<Entity>): Int

    @Insert
    abstract suspend fun _insert(items: List<Entity>): List<Long>

    @Insert
    abstract suspend fun _insert(item: Entity): Long

    @Update
    abstract suspend fun _update(items: List<Entity>): Int

    @Upsert
    abstract suspend fun _upsert(items: List<Entity>): List<Long>

    @Upsert
    abstract suspend fun _upsert(item: Entity): Long

    @RawQuery
    abstract suspend fun _rawList(query: RoomRawQuery): List<Entity>

    @RawQuery
    abstract suspend fun _rawItem(query: RoomRawQuery): Entity

    @RawQuery
    abstract suspend fun _rawItemOrNull(query: RoomRawQuery): Entity?

    @RawQuery
    abstract suspend fun _rawInt(query: RoomRawQuery): Int

}

abstract class BaseDao<ID : Number, Entity : IRoomEntity<ID, Entity>>(
    val id: DaoID<ID>,
    val tableName: String,
    val columnId: String,
    val sortAll: String? = null,
) : BaseDaoInternal<ID, Entity>() {

    // -----------------
    // Count
    // -----------------

    suspend fun count() = _rawInt(RoomQueryUtil.count(tableName))

    // -----------------
    // GET
    // -----------------

    suspend fun loadAll() = _rawList(RoomQueryUtil.loadAll(tableName, sortAll))

    suspend fun load(id: ID): Entity =
        _rawItem(RoomQueryUtil.load(tableName, columnId, id))

    suspend fun tryLoad(id: ID): Entity? =
        _rawItemOrNull(RoomQueryUtil.load(tableName, columnId, id))

    // -----------------
    // DELETE
    // -----------------

    @Delete
    abstract suspend fun delete(item: Entity): Int

    @Transaction
    open suspend fun delete(items: List<Entity>): Int =
        RoomUtil.runQueryInChunksAndReturnCount(items) { _delete(it) }

    suspend fun deleteById(database: RoomDatabase, id: ID): Int {
        return RoomUtil.runInTransaction(database) { transactor ->
            val query = RoomQueryUtil.delete(tableName, columnId, id)
            transactor.execSQL(query.sql)
            RoomUtil.selectChanges(transactor)
        }
    }

    suspend fun deleteByIds(database: RoomDatabase, ids: List<ID>): Int {
        return RoomUtil.runInTransaction(database) { transactor ->
            RoomUtil.runQueryInChunksAndReturnCount(ids) {
                val query = RoomQueryUtil.deleteAllIn(tableName, columnId, it)
                transactor.execSQL(query.sql)
                RoomUtil.selectChanges(transactor)
            }
        }
    }

    suspend fun deleteAll() = _rawInt(RoomQueryUtil.deleteAll(tableName))

    // -----------------
    // UPDATE
    // -----------------

    @Update
    abstract suspend fun update(item: Entity): Int

    @Transaction
    open suspend fun update(items: List<Entity>): Int =
        RoomUtil.runQueryInChunksAndReturnCount(items) { _update(it) }

    // -----------------
    // UPSERT
    // -----------------

    private fun copyWithUpsertId(item: Entity, rowId: Long): Entity =
        item.copyWithId(if (rowId == -1L) item.id else id.fromRowId(rowId))

    suspend fun upsert(item: Entity): Entity =
        copyWithUpsertId(item, _upsert(item))

    @Transaction
    open suspend fun upsert(items: List<Entity>): List<Entity> {
        return RoomUtil.runQueryInChunks(items) { items ->
            val newIds = _upsert(items)
            newIds.mapIndexed { index, newId ->
                copyWithUpsertId(items[index], newId)
            }
        }
    }

    // -----------------
    // INSERT
    // -----------------

    suspend fun insert(item: Entity): Entity =
        item.copyWithId(id.fromRowId(_insert(item)))

    suspend fun insert(items: List<Entity>): List<Entity> {
        return RoomUtil.runQueryInChunks(items) { items ->
            val newIds = _insert(items)
            newIds.mapIndexed { index, newId ->
                items[index].copyWithId(id.fromRowId(newId))
            }
        }
    }

}