package com.example.mygallery;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageSwitcher;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.ViewSwitcher;
import java.lang.reflect.Field;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private ImageSwitcher imageSwitcher;
    private GridView gridView;
    private Button btnAddImage;
    private ImageAdapter imageAdapter;

    private Integer[] imageIds;

    private ActivityResultLauncher<String> requestPermissionLauncher;
    private ActivityResultLauncher<Intent> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        loadImagesFromDrawable();
        imageSwitcher = findViewById(R.id.imageSwitcher);
        gridView = findViewById(R.id.gridView);
        btnAddImage = findViewById(R.id.btnAddImage);
        if (imageIds == null || imageIds.length == 0) {
            Log.e("MainActivity", "Không tìm thấy ảnh nào với tiền tố 'pic_'");
        }
        imageAdapter = new ImageAdapter(this, (imageIds != null) ? imageIds : new Integer[0]);
        gridView.setAdapter(imageAdapter);

        imageSwitcher.setFactory(new ViewSwitcher.ViewFactory() {
            @Override
            public View makeView() {
                ImageView imageView = new ImageView(getApplicationContext());
                imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                imageView.setLayoutParams(new ImageSwitcher.LayoutParams(
                        ImageSwitcher.LayoutParams.MATCH_PARENT,
                        ImageSwitcher.LayoutParams.MATCH_PARENT));
                return imageView;
            }
        });
        Animation in = AnimationUtils.loadAnimation(this, R.anim.slide_in_right);
        Animation out = AnimationUtils.loadAnimation(this, R.anim.slide_out_left);
        imageSwitcher.setInAnimation(in);
        imageSwitcher.setOutAnimation(out);
        if (imageAdapter.getCount() > 0) {
            setSwitcherImage(0);
        }
        gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                setSwitcherImage(position);
            }
        });
        registerLaunchers();
        btnAddImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkPermissionAndOpenGallery();
            }
        });
    }
    private void setSwitcherImage(int position) {
        Object item = imageAdapter.getItem(position);
        if (item instanceof Integer) {
            imageSwitcher.setImageResource((Integer) item);
        } else if (item instanceof Uri) {
            imageSwitcher.setImageURI((Uri) item);
        }
    }
    private void registerLaunchers() {
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        openGallery();
                    } else {
                        Toast.makeText(this, "Bạn cần cấp quyền để thêm ảnh", Toast.LENGTH_SHORT).show();
                    }
                });
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            imageAdapter.addImage(selectedImageUri);
                            setSwitcherImage(imageAdapter.getCount() - 1);
                        }
                    }
                });
    }
    private void checkPermissionAndOpenGallery() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            requestPermissionLauncher.launch(permission);
        }
    }
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        pickImageLauncher.launch(intent);
    }
    private void loadImagesFromDrawable() {
        ArrayList<Integer> imageList = new ArrayList<>();
        Field[] drawableFields = R.drawable.class.getDeclaredFields();

        for (Field field : drawableFields) {
            try {
                if (field.getName().startsWith("pic_")) {
                    int resId = field.getInt(null);
                    imageList.add(resId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        imageIds = imageList.toArray(new Integer[0]);
    }
}