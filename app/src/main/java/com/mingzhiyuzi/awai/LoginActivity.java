package com.mingzhiyuzi.awai;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.mingzhiyuzi.awai.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {


    private ActivityLoginBinding binding;
    private TextInputEditText phoneEditText;
    private TextInputEditText passwordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initView();
        initListeners();

    }

    private void initView() {
        phoneEditText = binding.phoneEditText;
        passwordEditText = binding.passwordEditText;
    }

    private void initListeners() {
        binding.loginButton.setOnClickListener(v ->  login());
    }

    // region login
    private void login() {

        //清空错误状态
        binding.phoneInputLayout.setError(null);
        binding.passwordInputLayout.setError(null);

        String phone = getInputText(phoneEditText).trim();
        String password = getInputText(passwordEditText).trim();
        if(phone.isEmpty()){
            binding.phoneInputLayout.setError(getString(R.string.login_phone_empty));
            return;
        }
        if(password.isEmpty()){
            binding.passwordInputLayout.setError(getString(R.string.login_password_empty));
            return;
        }
        if(!phone.matches("\\d{11}")){
            binding.phoneInputLayout.setError(getString(R.string.login_phone_invalid));
        }else if(password.length() < 6){
            binding.passwordInputLayout.setError(getString(R.string.login_password_too_short));
        }else {
            // 登录成功，防止重复点击
            binding.loginButton.setEnabled(false);
            // 跳转主页
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private String getInputText(TextInputEditText editText) {
        Editable text = editText.getText();
        return text == null ? "" : text.toString();
    }
    // endregion

}
