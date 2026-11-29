package cl.duoc.ExamenDoo.model;

public abstract class Equipo {

    private int id;
    private String codigo;
    private String nombre;
    private String marca;
    private double tarifaBaseDiaria;
    private int vecesArrendado;
    protected Equipo(String codigo, String nombre, String marca, double tarifaBaseDiaria) {
        setCodigo(codigo);
        setNombre(nombre);
        setMarca(marca);
        setTarifaBaseDiaria(tarifaBaseDiaria);
        this.vecesArrendado = 0;
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public double getTarifaBaseDiaria() {
        return tarifaBaseDiaria;
    }

    public void setTarifaBaseDiaria(double tarifaBaseDiaria) {
        if (!(tarifaBaseDiaria > 0)) {
            throw new IllegalArgumentException("La tarifa base diaria debe ser mayor que 0.");
        }
        this.tarifaBaseDiaria = tarifaBaseDiaria;
    }

    public int getVecesArrendado() {
        return vecesArrendado;
    }

    public void setVecesArrendado(int vecesArrendado) {
        if (vecesArrendado < 0) {
            throw new IllegalArgumentException("Las veces arrendado no pueden ser negativas.");
        }
        this.vecesArrendado = vecesArrendado;
    }

    /** @return tipo del equipo: "Eléctrico" o "Combustión". */
    public abstract String getTipo();

    /** @return tarifa diaria final, en pesos (CLP). */
    public abstract double calcularTarifaFinal();
}