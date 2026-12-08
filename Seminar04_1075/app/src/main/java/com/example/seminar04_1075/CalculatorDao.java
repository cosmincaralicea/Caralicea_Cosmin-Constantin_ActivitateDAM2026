package com.example.seminar04_1075;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CalculatorDao {

    @Insert
    void insert(Calculator calculator);

    @Query("SELECT * FROM calculatoare")
    List<Calculator> getAll();

    @Query("SELECT * FROM calculatoare WHERE model = :model LIMIT 1")
    Calculator getByModel(String model);

    @Update
    void update(Calculator calculator);

    @Delete
    void delete(Calculator calculator);

    @Query("DELETE FROM calculatoare WHERE pret > :pretMaxim")
    void deleteScumpe(double pretMaxim);
}