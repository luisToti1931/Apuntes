package es.escuelaarte.poblado.jdbc;

public class ResumenTaller {
    private final int id;
    private final String taller;
    private final int inscritos;

    public ResumenTaller(int id, String taller, int inscritos) {
        this.id = id;
        this.taller = taller;
        this.inscritos = inscritos;
    }

    public int getId() { return id; }
    public String getTaller() { return taller; }
    public int getInscritos() { return inscritos; }
    @Override public String toString() { return "id=" + id + ", taller=" + taller + ", inscritos=" + inscritos; }
}
