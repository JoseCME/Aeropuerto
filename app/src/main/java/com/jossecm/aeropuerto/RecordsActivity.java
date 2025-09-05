package com.jossecm.aeropuerto;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class RecordsActivity extends AppCompatActivity {

    private ListView listViewRecords;
    private TextView tvNoRecords;
    private DatabaseHelper databaseHelper;
    private List<UserRecord> userRecords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        initViews();
        loadRecords();
    }

    private void initViews() {
        listViewRecords = findViewById(R.id.listViewRecords);
        tvNoRecords = findViewById(R.id.tvNoRecords);

        databaseHelper = DatabaseHelper.getInstance(this);
    }

    private void loadRecords() {
        userRecords = databaseHelper.getAllUsers();

        if (userRecords.isEmpty()) {
            listViewRecords.setVisibility(View.GONE);
            tvNoRecords.setVisibility(View.VISIBLE);
        } else {
            listViewRecords.setVisibility(View.VISIBLE);
            tvNoRecords.setVisibility(View.GONE);

            UserRecordsAdapter adapter = new UserRecordsAdapter();
            listViewRecords.setAdapter(adapter);
        }
    }

    private class UserRecordsAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return userRecords.size();
        }

        @Override
        public UserRecord getItem(int position) {
            return userRecords.get(position);
        }

        @Override
        public long getItemId(int position) {
            return userRecords.get(position).getId();
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = LayoutInflater.from(RecordsActivity.this).inflate(R.layout.item_user_record, parent, false);
            }

            UserRecord user = getItem(position);

            TextView tvName = view.findViewById(R.id.tvUserName);
            TextView tvNationality = view.findViewById(R.id.tvUserNationality);
            TextView tvPassport = view.findViewById(R.id.tvUserPassport);
            TextView tvTime = view.findViewById(R.id.tvUserTime);
            TextView tvDate = view.findViewById(R.id.tvUserDate);
            TextView tvBiometric = view.findViewById(R.id.tvBiometricData);

            tvName.setText(user.getNombreCompleto());
            tvNationality.setText("Nacionalidad: " + user.getNacionalidad());
            tvPassport.setText("Pasaporte: " + user.getPasaporte());
            tvTime.setText("Tiempo: " + user.getTiempoFormateado());
            tvDate.setText("Fecha: " + user.getFechaRegistro());

            // Mostrar datos biométricos capturados
            StringBuilder biometric = new StringBuilder("Biométricos: ");
            if (user.isTieneFoto()) biometric.append("Foto ");
            if (user.isTieneHuella()) biometric.append("Huella ");
            if (user.isTieneRetina()) biometric.append("Retina ");

            if (biometric.toString().equals("Biométricos: ")) {
                biometric.append("Ninguno");
            }

            tvBiometric.setText(biometric.toString());

            return view;
        }
    }
}
