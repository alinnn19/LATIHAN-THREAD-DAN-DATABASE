public class Pasien {
    private final int id;
    private final String nama;
    private final int umur;
    private final String keluhan;

    public Pasien(int id, String nama, int umur, String keluhan) {
        this.id = id;
        this.nama = nama;
        this.umur = umur;
        this.keluhan = keluhan;
    }

    public int getId()         { return id; }
    public String getNama()    { return nama; }
    public int getUmur()       { return umur; }
    public String getKeluhan() { return keluhan; }
}
