package com.example.minicalculator;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    EditText edtSo1, edtSo2;
    Button btnCong, btnTru, btnNhan, btnChia;
    TextView tvKetQua;
    TextView tvLichSu;
    List<String> historyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        historyList = new ArrayList<>();
        anhXa();
        btnCong.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tinhToan("+");
            }
        });
        btnTru.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tinhToan("-");
            }
        });
        btnNhan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tinhToan("*");
            }
        });
        btnChia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tinhToan("/");
            }
        });
    }
    private void anhXa() {
        edtSo1 = findViewById(R.id.edtSo1);
        edtSo2 = findViewById(R.id.edtSo2);
        btnCong = findViewById(R.id.btnCong);
        btnTru = findViewById(R.id.btnTru);
        btnNhan = findViewById(R.id.btnNhan);
        btnChia = findViewById(R.id.btnChia);
        tvKetQua = findViewById(R.id.tvKetQua);
        tvLichSu = findViewById(R.id.tvLichSu);
    }
    private void tinhToan(String phepToan) {
        String strSo1 = edtSo1.getText().toString();
        String strSo2 = edtSo2.getText().toString();
        if (strSo1.isEmpty() || strSo2.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ cả hai số", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double so1 = Double.parseDouble(strSo1);
            double so2 = Double.parseDouble(strSo2);
            double ketQua = 0;
            switch (phepToan) {
                case "+":
                    ketQua = so1 + so2;
                    break;
                case "-":
                    ketQua = so1 - so2;
                    break;
                case "*":
                    ketQua = so1 * so2;
                    break;
                case "/":
                    if (so2 == 0) {
                        Toast.makeText(this, "Lỗi: Không thể chia cho 0!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ketQua = so1 / so2;
                    break;
            }
            tvKetQua.setText("Kết quả: " + ketQua);
            String log = so1 + " " + phepToan + " " + so2 + " = " + ketQua;
            historyList.add(0, log);
            capNhatLichSuUI();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Định dạng số không hợp lệ", Toast.LENGTH_SHORT).show();
        }
    }
    private void capNhatLichSuUI() {
        StringBuilder sb = new StringBuilder();
        for (String item : historyList) {
            sb.append(item).append("\n");

        tvLichSu.setText(sb.toString());
    }
}
}