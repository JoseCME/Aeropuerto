package com.jossecm.aeropuerto;

public class UserRecord {
    private long id;
    private String nombre;
    private String apellido;
    private String nacionalidad;
    private String pasaporte;
    private boolean tieneFoto;
    private boolean tieneHuella;
    private boolean tieneRetina;
    private long tiempoRegistro; // en milisegundos
    private String fechaRegistro;
    private boolean esBorrador;

    public UserRecord() {}

    public UserRecord(String nombre, String apellido, String nacionalidad, String pasaporte) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.nacionalidad = nacionalidad;
        this.pasaporte = pasaporte;
        this.tieneFoto = false;
        this.tieneHuella = false;
        this.tieneRetina = false;
        this.esBorrador = false;
    }

    // Getters y Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getNacionalidad() { return nacionalidad; }
    public void setNacionalidad(String nacionalidad) { this.nacionalidad = nacionalidad; }

    public String getPasaporte() { return pasaporte; }
    public void setPasaporte(String pasaporte) { this.pasaporte = pasaporte; }

    public boolean isTieneFoto() { return tieneFoto; }
    public void setTieneFoto(boolean tieneFoto) { this.tieneFoto = tieneFoto; }

    public boolean isTieneHuella() { return tieneHuella; }
    public void setTieneHuella(boolean tieneHuella) { this.tieneHuella = tieneHuella; }

    public boolean isTieneRetina() { return tieneRetina; }
    public void setTieneRetina(boolean tieneRetina) { this.tieneRetina = tieneRetina; }

    public long getTiempoRegistro() { return tiempoRegistro; }
    public void setTiempoRegistro(long tiempoRegistro) { this.tiempoRegistro = tiempoRegistro; }

    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public boolean isEsBorrador() { return esBorrador; }
    public void setEsBorrador(boolean esBorrador) { this.esBorrador = esBorrador; }

    public String getTiempoFormateado() {
        long segundos = tiempoRegistro / 1000;
        long minutos = segundos / 60;
        segundos = segundos % 60;

        if (minutos > 0) {
            return String.format("%d:%02d min", minutos, segundos);
        } else {
            return String.format("%d seg", segundos);
        }
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }
}
