package com.jossecm.aeropuerto;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class FormActivity extends AppCompatActivity {

    private EditText etNombre, etApellido, etNacionalidad, etPasaporte;
    private CheckBox cbFoto, cbHuella, cbRetina;
    private TextView tvTimer;
    private Button btnSave, btnCancel;

    private long startTime;
    private Handler timerHandler;
    private Runnable timerRunnable;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        initViews();
        setupTimer();
        setupButtons();
        setupBackPressedCallback();

        databaseHelper = DatabaseHelper.getInstance(this);

        // Iniciar cronómetro automáticamente
        startTimer();
    }

    private void initViews() {
        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etNacionalidad = findViewById(R.id.etNacionalidad);
        etPasaporte = findViewById(R.id.etPasaporte);

        cbFoto = findViewById(R.id.cbFoto);
        cbHuella = findViewById(R.id.cbHuella);
        cbRetina = findViewById(R.id.cbRetina);

        tvTimer = findViewById(R.id.tvTimer);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupTimer() {
        startTime = System.currentTimeMillis();
        timerHandler = new Handler(Looper.getMainLooper());

        timerRunnable = new Runnable() {
            @Override
            public void run() {
                long elapsedTime = System.currentTimeMillis() - startTime;
                updateTimerDisplay(elapsedTime);
                timerHandler.postDelayed(this, 100); // Actualizar cada 100ms
            }
        };
    }

    private void startTimer() {
        timerHandler.post(timerRunnable);
    }

    private void stopTimer() {
        timerHandler.removeCallbacks(timerRunnable);
    }

    private void updateTimerDisplay(long elapsedTime) {
        long seconds = elapsedTime / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        long milliseconds = (elapsedTime % 1000) / 100;

        String timeString = String.format("%02d:%02d.%01d", minutes, seconds, milliseconds);
        tvTimer.setText(timeString);
    }

    private void setupButtons() {
        btnSave.setOnClickListener(v -> saveRegistration());
        btnCancel.setOnClickListener(v -> cancelRegistration());
    }

    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                cancelRegistration();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    private void saveRegistration() {
        // Validar campos obligatorios
        if (!validateRequiredFields()) {
            return;
        }

        // Calcular tiempo total
        long totalTime = System.currentTimeMillis() - startTime;
        stopTimer();

        // Crear registro de usuario
        UserRecord user = new UserRecord();
        user.setNombre(etNombre.getText().toString().trim());
        user.setApellido(etApellido.getText().toString().trim());
        user.setNacionalidad(etNacionalidad.getText().toString().trim());
        user.setPasaporte(etPasaporte.getText().toString().trim());
        user.setTieneFoto(cbFoto.isChecked());
        user.setTieneHuella(cbHuella.isChecked());
        user.setTieneRetina(cbRetina.isChecked());
        user.setTiempoRegistro(totalTime);
        user.setEsBorrador(false);

        // Guardar en base de datos
        long result = databaseHelper.insertUser(user);

        if (result != -1) {
            Toast.makeText(this, getString(R.string.registration_saved) +
                    " (Tiempo: " + formatTime(totalTime) + ")", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show();
            startTimer(); // Reanudar cronómetro si falló
        }
    }

    private void cancelRegistration() {
        stopTimer();
        Toast.makeText(this, R.string.registration_cancelled, Toast.LENGTH_SHORT).show();
        finish();
    }

    private boolean validateRequiredFields() {
        boolean isValid = true;

        if (TextUtils.isEmpty(etNombre.getText().toString().trim())) {
            etNombre.setError(getString(R.string.error_empty_field));
            isValid = false;
        }

        if (TextUtils.isEmpty(etApellido.getText().toString().trim())) {
            etApellido.setError(getString(R.string.error_empty_field));
            isValid = false;
        }

        if (TextUtils.isEmpty(etNacionalidad.getText().toString().trim())) {
            etNacionalidad.setError(getString(R.string.error_empty_field));
            isValid = false;
        }

        if (TextUtils.isEmpty(etPasaporte.getText().toString().trim())) {
            etPasaporte.setError(getString(R.string.error_empty_field));
            isValid = false;
        }

        return isValid;
    }

    private String formatTime(long timeInMillis) {
        long seconds = timeInMillis / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;

        if (minutes > 0) {
            return String.format("%d:%02d min", minutes, seconds);
        } else {
            return String.format("%d seg", seconds);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
    }
}
