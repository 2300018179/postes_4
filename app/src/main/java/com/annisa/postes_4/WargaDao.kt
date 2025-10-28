package com.annisa.postes_4

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface WargaDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(warga: WargaEntity)

    @Update
    fun update(warga: WargaEntity)

    @Delete
    fun delete(warga: WargaEntity)

    @Query("SELECT * FROM warga ORDER BY id DESC")
    fun getAll(): LiveData<List<WargaEntity>>

    @Query("DELETE FROM warga")
    fun deleteAll()
}
