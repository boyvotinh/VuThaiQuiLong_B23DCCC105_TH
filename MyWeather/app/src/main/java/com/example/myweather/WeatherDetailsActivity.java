package com.example.myweather;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class WeatherDetailsActivity extends AppCompatActivity {

    TextView tvCityName, tvTemperature, tvHumidity, tvStatus;
    ImageView ivWeatherIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_details);

        tvCityName = findViewById(R.id.tvCityName);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvStatus = findViewById(R.id.tvStatus);
        ivWeatherIcon = findViewById(R.id.ivWeatherIcon);
        // 1. Nhận Intent và lấy tên thành phố
        Intent intent = getIntent();
        String cityName = intent.getStringExtra("CITY_NAME");
        // 2. Hiển thị tên thành phố
        tvCityName.setText(cityName);
        // 3. Gọi API để lấy dữ liệu thời tiết thật
        fetchWeatherData(cityName);
    }

    private void fetchWeatherData(String cityName) {
        String encodedCityName;
        try {
            //Mã hóa tên thành phố để xử lý dấu và khoảng trắng
            encodedCityName = URLEncoder.encode(cityName, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            // Nếu có lỗi, thông báo và dừng lại
            Toast.makeText(this, "Lỗi định dạng tên thành phố!", Toast.LENGTH_SHORT).show();
            return;
        }
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" +
                encodedCityName + "&appid=" + BuildConfig.API_KEY + "&units=metric&lang=vi";
        // Khởi tạo RequestQueue (hàng đợi request)
        RequestQueue queue = Volley.newRequestQueue(this);
        // Tạo một request JSON
        @SuppressLint("SetTextI18n") JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    // Xử lý khi API trả về thành công (response)
                    try {
                        // Lấy đối tượng "main" từ JSON
                        JSONObject main = response.getJSONObject("main");
                        String temp = main.getString("temp");
                        String humidity = main.getString("humidity");

                        // Lấy mảng "weather" (thường chỉ có 1 phần tử)
                        JSONArray weatherArray = response.getJSONArray("weather");
                        JSONObject weather = weatherArray.getJSONObject(0);
                        String description = weather.getString("description"); // Mô tả (ví dụ: "mây cụm")
                        String iconCode = weather.getString("icon"); // Mã icon (ví dụ: "04d")

                        // Cập nhật UI
                        tvTemperature.setText("Nhiệt độ: " + temp + "°C");
                        tvHumidity.setText("Độ ẩm: " + humidity + "%");
                        // Viết hoa chữ cái đầu của mô tả
                        tvStatus.setText(description.substring(0, 1).toUpperCase() + description.substring(1));

                        // Dùng Glide để tải ảnh icon từ URL của OpenWeatherMap
                        String iconUrl = "https://openweathermap.org/img/wn/" + iconCode + "@2x.png";
                        Glide.with(this).load(iconUrl).into(ivWeatherIcon);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Lỗi khi phân tích dữ liệu!", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    // Xử lý khi có lỗi (ví dụ: không tìm thấy thành phố, lỗi mạng)
                    Log.e("MyWeather", "Volley Error: " + error.toString());
                    if (error.networkResponse != null && error.networkResponse.statusCode == 404) {
                        Toast.makeText(this, "Không tìm thấy thành phố!", Toast.LENGTH_SHORT).show();
                        tvStatus.setText("Không tìm thấy thành phố");
                    } else {
                        Toast.makeText(this, "Lỗi kết nối mạng!", Toast.LENGTH_SHORT).show();
                        tvStatus.setText("Lỗi kết nối");
                    }
                }
        );

        // Thêm request vào hàng đợi để thực thi
        queue.add(jsonObjectRequest);
    }
}