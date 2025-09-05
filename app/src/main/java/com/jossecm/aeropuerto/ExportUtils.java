package com.jossecm.aeropuerto;

import android.content.Context;
import android.os.Environment;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExportUtils {

    private Context context;
    private DatabaseHelper databaseHelper;

    public ExportUtils(Context context) {
        this.context = context;
        this.databaseHelper = DatabaseHelper.getInstance(context);
    }

    public String exportToCSV() throws IOException {
        List<UserRecord> users = databaseHelper.getAllUsers();

        if (users.isEmpty()) {
            throw new IOException("No hay datos para exportar");
        }

        // Crear directorio si no existe
        File directory = new File(context.getExternalFilesDir(null), "exports");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Generar nombre de archivo con timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
        String timestamp = sdf.format(new Date());
        String fileName = "aeropuerto_registros_" + timestamp + ".csv";

        File file = new File(directory, fileName);
        FileWriter writer = new FileWriter(file);

        // Escribir encabezados
        writer.append("ID,Nombre,Apellido,Nacionalidad,Pasaporte,Tiene_Foto,Tiene_Huella,Tiene_Retina,Tiempo_Registro_ms,Tiempo_Formateado,Fecha_Registro\n");

        // Escribir datos
        for (UserRecord user : users) {
            writer.append(String.valueOf(user.getId())).append(",");
            writer.append("\"").append(user.getNombre()).append("\",");
            writer.append("\"").append(user.getApellido()).append("\",");
            writer.append("\"").append(user.getNacionalidad()).append("\",");
            writer.append("\"").append(user.getPasaporte()).append("\",");
            writer.append(user.isTieneFoto() ? "1" : "0").append(",");
            writer.append(user.isTieneHuella() ? "1" : "0").append(",");
            writer.append(user.isTieneRetina() ? "1" : "0").append(",");
            writer.append(String.valueOf(user.getTiempoRegistro())).append(",");
            writer.append("\"").append(user.getTiempoFormateado()).append("\",");
            writer.append("\"").append(user.getFechaRegistro()).append("\"");
            writer.append("\n");
        }

        writer.close();

        return "Datos exportados exitosamente: " + file.getAbsolutePath();
    }

    public String exportToJSON() throws IOException, JSONException {
        List<UserRecord> users = databaseHelper.getAllUsers();

        if (users.isEmpty()) {
            throw new IOException("No hay datos para exportar");
        }

        // Crear directorio si no existe
        File directory = new File(context.getExternalFilesDir(null), "exports");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Generar nombre de archivo con timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
        String timestamp = sdf.format(new Date());
        String fileName = "aeropuerto_registros_" + timestamp + ".json";

        File file = new File(directory, fileName);

        // Crear JSON
        JSONObject root = new JSONObject();
        root.put("export_date", new Date().toString());
        root.put("total_records", users.size());

        JSONArray usersArray = new JSONArray();

        for (UserRecord user : users) {
            JSONObject userJson = new JSONObject();
            userJson.put("id", user.getId());
            userJson.put("nombre", user.getNombre());
            userJson.put("apellido", user.getApellido());
            userJson.put("nacionalidad", user.getNacionalidad());
            userJson.put("pasaporte", user.getPasaporte());
            userJson.put("tiene_foto", user.isTieneFoto());
            userJson.put("tiene_huella", user.isTieneHuella());
            userJson.put("tiene_retina", user.isTieneRetina());
            userJson.put("tiempo_registro_ms", user.getTiempoRegistro());
            userJson.put("tiempo_formateado", user.getTiempoFormateado());
            userJson.put("fecha_registro", user.getFechaRegistro());

            usersArray.put(userJson);
        }

        root.put("registros", usersArray);

        // Agregar estadísticas
        JSONObject stats = new JSONObject();
        List<String> nationalities = databaseHelper.getDistinctNationalities();

        for (String nationality : nationalities) {
            double avgTime = databaseHelper.getAverageTimeByNationality(nationality);
            stats.put(nationality, avgTime);
        }

        root.put("estadisticas_por_nacionalidad", stats);

        // Escribir archivo
        FileWriter writer = new FileWriter(file);
        writer.write(root.toString(4)); // Formato con indentación
        writer.close();

        return "Datos exportados exitosamente: " + file.getAbsolutePath();
    }

    public JSONObject generateStatisticsReport() throws JSONException {
        List<UserRecord> users = databaseHelper.getAllUsers();
        List<String> nationalities = databaseHelper.getDistinctNationalities();

        JSONObject report = new JSONObject();

        // Estadísticas generales
        JSONObject general = new JSONObject();
        general.put("total_registros", users.size());

        if (!users.isEmpty()) {
            long totalTime = 0;
            long minTime = Long.MAX_VALUE;
            long maxTime = 0;

            // Calcular estadísticas usando bucles tradicionales
            for (UserRecord user : users) {
                totalTime += user.getTiempoRegistro();
                if (user.getTiempoRegistro() < minTime) {
                    minTime = user.getTiempoRegistro();
                }
                if (user.getTiempoRegistro() > maxTime) {
                    maxTime = user.getTiempoRegistro();
                }
            }

            general.put("tiempo_promedio_ms", (double)totalTime / users.size());
            general.put("tiempo_minimo_ms", minTime);
            general.put("tiempo_maximo_ms", maxTime);

            // Porcentajes de datos biométricos
            int withPhoto = 0, withFingerprint = 0, withRetina = 0;
            for (UserRecord user : users) {
                if (user.isTieneFoto()) withPhoto++;
                if (user.isTieneHuella()) withFingerprint++;
                if (user.isTieneRetina()) withRetina++;
            }

            JSONObject biometric = new JSONObject();
            biometric.put("porcentaje_foto", (withPhoto * 100.0 / users.size()));
            biometric.put("porcentaje_huella", (withFingerprint * 100.0 / users.size()));
            biometric.put("porcentaje_retina", (withRetina * 100.0 / users.size()));

            general.put("datos_biometricos", biometric);
        }

        report.put("estadisticas_generales", general);

        // Estadísticas por nacionalidad
        JSONObject byNationality = new JSONObject();
        for (String nationality : nationalities) {
            JSONObject nationalityStats = new JSONObject();
            List<UserRecord> nationalityUsers = databaseHelper.getUsersByNacionality(nationality);

            nationalityStats.put("total_usuarios", nationalityUsers.size());
            nationalityStats.put("tiempo_promedio_ms", databaseHelper.getAverageTimeByNationality(nationality));

            if (!nationalityUsers.isEmpty()) {
                long minTime = Long.MAX_VALUE;
                long maxTime = 0;

                for (UserRecord user : nationalityUsers) {
                    if (user.getTiempoRegistro() < minTime) {
                        minTime = user.getTiempoRegistro();
                    }
                    if (user.getTiempoRegistro() > maxTime) {
                        maxTime = user.getTiempoRegistro();
                    }
                }

                nationalityStats.put("tiempo_minimo_ms", minTime);
                nationalityStats.put("tiempo_maximo_ms", maxTime);
            }

            byNationality.put(nationality, nationalityStats);
        }

        report.put("estadisticas_por_nacionalidad", byNationality);

        return report;
    }
}
