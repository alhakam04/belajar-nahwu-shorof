package id.nahwusorof.app;

/** Satu kosakata hasil parsing JSON. */
public class Kosakata {
    final int id;
    final String arab;
    final String arti;
    final String jenis;

    Kosakata(int id, String arab, String arti, String jenis) {
        this.id = id;
        this.arab = arab;
        this.arti = arti;
        this.jenis = jenis;
    }
}
