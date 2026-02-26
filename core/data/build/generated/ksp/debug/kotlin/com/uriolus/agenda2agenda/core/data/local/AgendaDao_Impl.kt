package com.uriolus.agenda2agenda.core.`data`.local

import android.database.Cursor
import androidx.room.CoroutinesRoom
import androidx.room.EntityInsertionAdapter
import androidx.room.RoomDatabase
import androidx.room.RoomSQLiteQuery
import androidx.room.RoomSQLiteQuery.Companion.acquire
import androidx.room.SharedSQLiteStatement
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.query
import androidx.sqlite.db.SupportSQLiteStatement
import java.lang.Class
import java.util.ArrayList
import java.util.concurrent.Callable
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.jvm.JvmStatic
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION"])
public class AgendaDao_Impl(
  __db: RoomDatabase,
) : AgendaDao {
  private val __db: RoomDatabase

  private val __insertionAdapterOfAgendaEventEntity: EntityInsertionAdapter<AgendaEventEntity>

  private val __preparedStmtOfUpdateNote: SharedSQLiteStatement

  private val __preparedStmtOfDeleteEventsByUrl: SharedSQLiteStatement
  init {
    this.__db = __db
    this.__insertionAdapterOfAgendaEventEntity = object :
        EntityInsertionAdapter<AgendaEventEntity>(__db) {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `agenda_events` (`id`,`title`,`description`,`startTime`,`endTime`,`sourceUrl`,`notes`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SupportSQLiteStatement, entity: AgendaEventEntity) {
        statement.bindString(1, entity.id)
        statement.bindString(2, entity.title)
        statement.bindString(3, entity.description)
        statement.bindString(4, entity.startTime)
        statement.bindString(5, entity.endTime)
        statement.bindString(6, entity.sourceUrl)
        statement.bindString(7, entity.notes)
      }
    }
    this.__preparedStmtOfUpdateNote = object : SharedSQLiteStatement(__db) {
      public override fun createQuery(): String {
        val _query: String = "UPDATE agenda_events SET notes = ? WHERE id = ?"
        return _query
      }
    }
    this.__preparedStmtOfDeleteEventsByUrl = object : SharedSQLiteStatement(__db) {
      public override fun createQuery(): String {
        val _query: String = "DELETE FROM agenda_events WHERE sourceUrl = ?"
        return _query
      }
    }
  }

  public override suspend fun insertEvents(events: List<AgendaEventEntity>): List<Long> =
      CoroutinesRoom.execute(__db, true, object : Callable<List<Long>> {
    public override fun call(): List<Long> {
      __db.beginTransaction()
      try {
        val _result: List<Long> =
            __insertionAdapterOfAgendaEventEntity.insertAndReturnIdsList(events)
        __db.setTransactionSuccessful()
        return _result
      } finally {
        __db.endTransaction()
      }
    }
  })

  public override suspend fun updateNote(eventId: String, note: String): Int =
      CoroutinesRoom.execute(__db, true, object : Callable<Int> {
    public override fun call(): Int {
      val _stmt: SupportSQLiteStatement = __preparedStmtOfUpdateNote.acquire()
      var _argIndex: Int = 1
      _stmt.bindString(_argIndex, note)
      _argIndex = 2
      _stmt.bindString(_argIndex, eventId)
      try {
        __db.beginTransaction()
        try {
          val _result: Int = _stmt.executeUpdateDelete()
          __db.setTransactionSuccessful()
          return _result
        } finally {
          __db.endTransaction()
        }
      } finally {
        __preparedStmtOfUpdateNote.release(_stmt)
      }
    }
  })

  public override suspend fun deleteEventsByUrl(url: String): Int = CoroutinesRoom.execute(__db,
      true, object : Callable<Int> {
    public override fun call(): Int {
      val _stmt: SupportSQLiteStatement = __preparedStmtOfDeleteEventsByUrl.acquire()
      var _argIndex: Int = 1
      _stmt.bindString(_argIndex, url)
      try {
        __db.beginTransaction()
        try {
          val _result: Int = _stmt.executeUpdateDelete()
          __db.setTransactionSuccessful()
          return _result
        } finally {
          __db.endTransaction()
        }
      } finally {
        __preparedStmtOfDeleteEventsByUrl.release(_stmt)
      }
    }
  })

  public override fun getAllEvents(): Flow<List<AgendaEventEntity>> {
    val _sql: String = "SELECT * FROM agenda_events"
    val _statement: RoomSQLiteQuery = acquire(_sql, 0)
    return CoroutinesRoom.createFlow(__db, false, arrayOf("agenda_events"), object :
        Callable<List<AgendaEventEntity>> {
      public override fun call(): List<AgendaEventEntity> {
        val _cursor: Cursor = query(__db, _statement, false, null)
        try {
          val _cursorIndexOfId: Int = getColumnIndexOrThrow(_cursor, "id")
          val _cursorIndexOfTitle: Int = getColumnIndexOrThrow(_cursor, "title")
          val _cursorIndexOfDescription: Int = getColumnIndexOrThrow(_cursor, "description")
          val _cursorIndexOfStartTime: Int = getColumnIndexOrThrow(_cursor, "startTime")
          val _cursorIndexOfEndTime: Int = getColumnIndexOrThrow(_cursor, "endTime")
          val _cursorIndexOfSourceUrl: Int = getColumnIndexOrThrow(_cursor, "sourceUrl")
          val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_cursor, "notes")
          val _result: MutableList<AgendaEventEntity> =
              ArrayList<AgendaEventEntity>(_cursor.getCount())
          while (_cursor.moveToNext()) {
            val _item: AgendaEventEntity
            val _tmpId: String
            _tmpId = _cursor.getString(_cursorIndexOfId)
            val _tmpTitle: String
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle)
            val _tmpDescription: String
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription)
            val _tmpStartTime: String
            _tmpStartTime = _cursor.getString(_cursorIndexOfStartTime)
            val _tmpEndTime: String
            _tmpEndTime = _cursor.getString(_cursorIndexOfEndTime)
            val _tmpSourceUrl: String
            _tmpSourceUrl = _cursor.getString(_cursorIndexOfSourceUrl)
            val _tmpNotes: String
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes)
            _item =
                AgendaEventEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpStartTime,_tmpEndTime,_tmpSourceUrl,_tmpNotes)
            _result.add(_item)
          }
          return _result
        } finally {
          _cursor.close()
        }
      }

      protected fun finalize() {
        _statement.release()
      }
    })
  }

  public override fun getEventsByUrl(url: String): List<AgendaEventEntity> {
    val _sql: String = "SELECT * FROM agenda_events WHERE sourceUrl = ?"
    val _statement: RoomSQLiteQuery = acquire(_sql, 1)
    var _argIndex: Int = 1
    _statement.bindString(_argIndex, url)
    __db.assertNotSuspendingTransaction()
    val _cursor: Cursor = query(__db, _statement, false, null)
    try {
      val _cursorIndexOfId: Int = getColumnIndexOrThrow(_cursor, "id")
      val _cursorIndexOfTitle: Int = getColumnIndexOrThrow(_cursor, "title")
      val _cursorIndexOfDescription: Int = getColumnIndexOrThrow(_cursor, "description")
      val _cursorIndexOfStartTime: Int = getColumnIndexOrThrow(_cursor, "startTime")
      val _cursorIndexOfEndTime: Int = getColumnIndexOrThrow(_cursor, "endTime")
      val _cursorIndexOfSourceUrl: Int = getColumnIndexOrThrow(_cursor, "sourceUrl")
      val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_cursor, "notes")
      val _result: MutableList<AgendaEventEntity> = ArrayList<AgendaEventEntity>(_cursor.getCount())
      while (_cursor.moveToNext()) {
        val _item: AgendaEventEntity
        val _tmpId: String
        _tmpId = _cursor.getString(_cursorIndexOfId)
        val _tmpTitle: String
        _tmpTitle = _cursor.getString(_cursorIndexOfTitle)
        val _tmpDescription: String
        _tmpDescription = _cursor.getString(_cursorIndexOfDescription)
        val _tmpStartTime: String
        _tmpStartTime = _cursor.getString(_cursorIndexOfStartTime)
        val _tmpEndTime: String
        _tmpEndTime = _cursor.getString(_cursorIndexOfEndTime)
        val _tmpSourceUrl: String
        _tmpSourceUrl = _cursor.getString(_cursorIndexOfSourceUrl)
        val _tmpNotes: String
        _tmpNotes = _cursor.getString(_cursorIndexOfNotes)
        _item =
            AgendaEventEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpStartTime,_tmpEndTime,_tmpSourceUrl,_tmpNotes)
        _result.add(_item)
      }
      return _result
    } finally {
      _cursor.close()
      _statement.release()
    }
  }

  public companion object {
    @JvmStatic
    public fun getRequiredConverters(): List<Class<*>> = emptyList()
  }
}
