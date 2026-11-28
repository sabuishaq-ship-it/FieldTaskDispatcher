package com.example.asiment1;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

public class AddTaskActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etLocation;
    private Spinner spinnerStatus;
    private ImageView ivPreview;
    private LinearLayout layoutPlaceholder;
    private Uri selectedImageUri;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    layoutPlaceholder.setVisibility(View.GONE);
                    Glide.with(this).load(uri).into(ivPreview);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        etTitle = findViewById(R.id.etTaskTitle);
        etLocation = findViewById(R.id.etTaskLocation);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        ivPreview = findViewById(R.id.ivPreview);
        layoutPlaceholder = findViewById(R.id.layoutPickPlaceholder);
        MaterialCardView cardImagePicker = findViewById(R.id.cardImagePicker);
        Button btnSave = findViewById(R.id.btnSaveTask);

        String[] statuses = {"Pending", "In Progress", "Completed"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, statuses);
        spinnerStatus.setAdapter(adapter);

        cardImagePicker.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        btnSave.setOnClickListener(v -> saveTask());
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();

        if (title.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Enter title and location", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedImageUri == null) {
            Toast.makeText(this, "Select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        TaskEntity task = new TaskEntity(title, location, status, selectedImageUri.toString());
        AppDatabase.getInstance(this).taskDao().insertTask(task);

        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}