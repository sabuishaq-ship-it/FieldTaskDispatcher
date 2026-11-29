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
    private ImageView ivTaskImage;
    private Uri selectedImageUri;

    private AppDatabase db;
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    // اختيار الصورة من الجهاز
    private final ActivityResultLauncher<String[]> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    // حفظ صلاحية قراءة الصورة حتى بعد إغلاق التطبيق
                    getContentResolver().takePersistableUriPermission(
                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                    selectedImageUri = uri;
                    Glide.with(this).load(uri).into(ivTaskImage);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        db = AppDatabase.getInstance(this);

        etTitle = findViewById(R.id.etTitle);
        etLocation = findViewById(R.id.etLocation);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        ivTaskImage = findViewById(R.id.ivTaskImage);
        Button btnSelectImage = findViewById(R.id.btnSelectImage);
        Button btnSave = findViewById(R.id.btnSave);

        String[] statusOptions = {"Pending", "In Progress", "Completed"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, statusOptions);
        spinnerStatus.setAdapter(spinnerAdapter);

        btnSelectImage.setOnClickListener(v -> imagePickerLauncher.launch(new String[]{"image/*"}));
        btnSave.setOnClickListener(v -> saveNewTask());
    }

    private void saveNewTask() {
        String title = etTitle.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();

        if (title.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Please fill title and location", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedImageUri == null) {
            Toast.makeText(this, "Please choose an image", Toast.LENGTH_SHORT).show();
            return;
        }

        TaskEntity newTask = new TaskEntity(title, location, status, selectedImageUri.toString());

        // الإضافة في الخلفية ثم العودة للشاشة السابقة
        databaseExecutor.execute(() -> {
            db.taskDao().insert(newTask);
            mainThreadHandler.post(() -> {
                Toast.makeText(AddTaskActivity.this, "Task saved successfully", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        databaseExecutor.shutdown();
    }
}