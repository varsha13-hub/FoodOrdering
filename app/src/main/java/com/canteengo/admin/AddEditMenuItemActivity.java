package com.canteengo.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.canteengo.R;
import com.canteengo.db.MenuItemEntity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.UUID;

public class AddEditMenuItemActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    
    private TextInputEditText etName, etDescription, etPrice, etCategory, etCounterNumber;
    private Switch switchAvailable;
    private ImageView ivItemImage;
    private Button btnSave, btnSelectImage;
    private ProgressBar progressBar;

    private Uri imageUri;
    private String existingImageUrl = null;
    private String itemId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_menu_item);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        etCategory = findViewById(R.id.etCategory);
        etCounterNumber = findViewById(R.id.etCounterNumber);
        switchAvailable = findViewById(R.id.switchAvailable);
        ivItemImage = findViewById(R.id.ivItemImage);
        btnSave = findViewById(R.id.btnSave);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        progressBar = findViewById(R.id.progressBar);

        itemId = getIntent().getStringExtra("ITEM_ID");

        if (itemId != null) {
            getSupportActionBar().setTitle("Edit Item");
            loadExistingItem();
        }

        btnSelectImage.setOnClickListener(v -> openFileChooser());
        btnSave.setOnClickListener(v -> saveItem());
    }

    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            imageUri = data.getData();
            Glide.with(this).load(imageUri).into(ivItemImage);
        }
    }

    private void loadExistingItem() {
        progressBar.setVisibility(View.VISIBLE);
        FirebaseFirestore.getInstance().collection("menu").document(itemId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    progressBar.setVisibility(View.GONE);
                    MenuItemEntity item = documentSnapshot.toObject(MenuItemEntity.class);
                    if (item != null) {
                        etName.setText(item.name);
                        etDescription.setText(item.description);
                        etPrice.setText(String.valueOf(item.price));
                        etCategory.setText(item.category);
                        etCounterNumber.setText(String.valueOf(item.counterNumber));
                        switchAvailable.setChecked(item.isAvailable);
                        existingImageUrl = item.imageUrl;

                        if (existingImageUrl != null && existingImageUrl.startsWith("http")) {
                            Glide.with(this).load(existingImageUrl).into(ivItemImage);
                        } else if (existingImageUrl != null) {
                            int resId = getResources().getIdentifier(existingImageUrl, "drawable", getPackageName());
                            if (resId != 0) ivItemImage.setImageResource(resId);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to load item", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveItem() {
        String name = etName.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String counterStr = etCounterNumber.getText().toString().trim();
        boolean isAvailable = switchAvailable.isChecked();

        if (name.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        int counter = counterStr.isEmpty() ? 1 : Integer.parseInt(counterStr);

        btnSave.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        if (imageUri != null) {
            uploadImageAndSave(name, desc, price, category, counter, isAvailable);
        } else {
            String imageUrlToSave = existingImageUrl != null ? existingImageUrl : "img_snack";
            saveToFirestore(name, desc, price, category, counter, isAvailable, imageUrlToSave);
        }
    }

    private void uploadImageAndSave(String name, String desc, double price, String category, int counter, boolean isAvailable) {
        String fileName = "menu_images/" + UUID.randomUUID().toString() + ".jpg";
        StorageReference fileReference = FirebaseStorage.getInstance().getReference(fileName);

        fileReference.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> fileReference.getDownloadUrl().addOnSuccessListener(uri -> {
                    saveToFirestore(name, desc, price, category, counter, isAvailable, uri.toString());
                }))
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Image Upload Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void saveToFirestore(String name, String desc, double price, String category, int counter, boolean isAvailable, String imageUrl) {
        String finalId = itemId != null ? itemId : UUID.randomUUID().toString();
        MenuItemEntity newItem = new MenuItemEntity(finalId, name, desc, price, category, imageUrl, isAvailable, counter);

        FirebaseFirestore.getInstance().collection("menu").document(finalId)
                .set(newItem)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Item Saved Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Save Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
