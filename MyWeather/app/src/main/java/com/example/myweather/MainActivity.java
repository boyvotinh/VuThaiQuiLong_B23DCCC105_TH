package com.example.myweather;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText etCityName;
    Button btnViewWeather;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCityName = findViewById(R.id.etCityName);
        btnViewWeather = findViewById(R.id.btnViewWeather);

        btnViewWeather.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String cityName = etCityName.getText().toString();

                if (cityName.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Vui lòng nhập tên thành phố", Toast.LENGTH_SHORT).show();
                } else {
                    // Tạo Intent để chuyển sang WeatherDetailsActivity
                    Intent intent = new Intent(MainActivity.this, WeatherDetailsActivity.class);
                    // Đưa dữ liệu (tên thành phố) vào Intent
                    intent.putExtra("CITY_NAME", cityName);
                    startActivity(intent);
                }
            }
        });
    }

    // --- Bắt đầu phần Menu Giới thiệu ---
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate (Nạp) file menu_main.xml vào menu của Activity
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Xử lý khi item menu được chọn
        if (item.getItemId() == R.id.menu_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Giới thiệu ứng dụng")
                .setMessage("MyWeather v1.0\nBài thực hành Android\nSinh viên: [Tên của bạn]")
                .setPositiveButton("Đóng", (dialog, which) -> dialog.dismiss())
                .show();
    }
    // --- Kết thúc phần Menu Giới thiệu ---
}