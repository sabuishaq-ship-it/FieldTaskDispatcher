package com.example.asiment1;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class TaskEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String location;
    public String status;
    public String imageUri;

    public TaskEntity(String title, String location, String status, String imageUri) {
        this.title = title;
        this.location = location;
        this.status = status;
        this.imageUri = imageUri;
    }
}