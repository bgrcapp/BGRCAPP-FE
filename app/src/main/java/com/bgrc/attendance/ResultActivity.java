package com.bgrc.attendance;

import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 결과 표시 화면
 */
public class ResultActivity extends AppCompatActivity {
    
    private TextView tvResultTitle;
    private TextView tvUserName;
    private TextView tvResultMessage;
    private TextView tvCountdown;
    private ImageView ivResultIcon;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        
        // 뷰 초기화 (가로/세로 모드 호환)
        tvResultTitle = findViewById(R.id.tvResultTitle);
        tvUserName = findViewById(R.id.tvUserName);
        tvResultMessage = findViewById(R.id.tvResultMessage);
        tvCountdown = findViewById(R.id.tvCountdown);
        ivResultIcon = findViewById(R.id.ivResultIcon);
        
        // Intent 데이터 받기
        boolean success = getIntent().getBooleanExtra("success", false);
        String message = getIntent().getStringExtra("message");
        String name = getIntent().getStringExtra("name");
        
        if (success) {
            // 성공 화면
            if (tvResultTitle != null) tvResultTitle.setText("환영합니다!");
            if (tvUserName != null) tvUserName.setText(name + "님");
            if (tvResultMessage != null) {
                tvResultMessage.setText(message == null || message.trim().isEmpty()
                        ? "입장이 확인되었습니다.\n맛있게 드세요!"
                        : message);
            }
            if (ivResultIcon != null) ivResultIcon.setImageResource(R.drawable.ic_check);
            AppLogStore.append(this, "INFO", "QR 성공 결과 화면 표시: " + name, null);
        } else {
            // 실패 화면
            if (tvResultTitle != null) tvResultTitle.setText("오류");
            if (tvUserName != null) tvUserName.setText("");
            if (tvResultMessage != null) tvResultMessage.setText(message);
            if (ivResultIcon != null) ivResultIcon.setImageResource(R.drawable.ic_error);
        }
        
        if (tvCountdown != null) {
            tvCountdown.setText("3초 후 자동으로 돌아갑니다");
        }
        
        // 3초 후 자동 종료
        new Handler().postDelayed(this::finish, 3000);
    }
}
