package com.example.asiment1;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTitle, etLocation;
    private Spinner spinnerStatus;
    private ImageView ivPreview;
    private Uri imageUri;

    private AppDatabase db;
    private ExecutorService executor;
    private Handler handler;

    private final ActivityResultLauncher<String[]> pickImage =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    imageUri = uri;
                    Glide.with(this).load(uri).into(ivPreview);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        db = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();
        handler = new Handler(Looper.getMainLooper());

        etTitle = findViewById(R.id.etTitle);
        etLocation = findViewById(R.id.etLocation);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        ivPreview = findViewById(R.id.ivTaskImage);
        Button btnPick = findViewById(R.id.btnSelectImage);
        Button btnSave = findViewById(R.id.btnSave);

        String[] items = {"Pending", "In Progress", "Completed"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, items);
        spinnerStatus.setAdapter(spinnerAdapter);

        btnPick.setOnClickListener(v -> pickImage.launch(new String[]{"image/*"}));
        btnSave.setOnClickListener(v -> addTask());
    }

    private void addTask() {
        String title = etTitle.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();

        if (title.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Enter title and location", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUri == null) {
            Toast.makeText(this, "Select an image first", Toast.LENGTH_SHORT).show();
            return;
        }

        TaskEntity task = new TaskEntity(title, location, status, imageUri.toString());

        executor.execute(() -> {
            db.taskDao().insert(task);
            handler.post(() -> {
                Toast.makeText(AddTaskActivity.this, "Saved", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdown();
        }
    }
}