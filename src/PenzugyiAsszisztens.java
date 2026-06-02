import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class PenzugyiAsszisztens {

    static class Tranzakcio {
        double osszeg;
        LocalDate datum;
        String kategoria;
        String megjegyzes;
        boolean bevetel;

        public Tranzakcio(double osszeg, LocalDate datum, String kategoria,
                          String megjegyzes, boolean bevetel) {
            this.osszeg = osszeg;
            this.datum = datum;
            this.kategoria = kategoria;
            this.megjegyzes = megjegyzes;
            this.bevetel = bevetel;
        }
    }

    private static final Scanner sc = new Scanner(System.in);
    private static final ArrayList<Tranzakcio> tranzakciok = new ArrayList<>();
    private static final HashMap<String, Double> limitek = new HashMap<>();

    // ANSI színek
    public static final String PIROS = "\u001B[31m";
    public static final String ZOLD = "\u001B[32m";
    public static final String RESET = "\u001B[0m";

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n===== SZEMÉLYES PÉNZÜGYI ASSZISZTENS =====");
            System.out.println("1. Tranzakció hozzáadása");
            System.out.println("2. Havi limit beállítása");
            System.out.println("3. Havi összesítés");
            System.out.println("4. ASCII diagram");
            System.out.println("5. Kilépés");
            System.out.print("Választás: ");

            int valasztas = Integer.parseInt(sc.nextLine());

            switch (valasztas) {
                case 1:
                    tranzakcioHozzaadas();
                    break;
                case 2:
                    limitBeallitas();
                    break;
                case 3:
                    haviOsszesites();
                    break;
                case 4:
                    asciiDiagram();
                    break;
                case 5:
                    System.out.println("Kilépés...");
                    return;
                default:
                    System.out.println("Hibás menüpont!");
            }
        }
    }

    private static void tranzakcioHozzaadas() {

        System.out.print("Bevétel vagy kiadás? (b/k): ");
        String tipus = sc.nextLine();

        boolean bevetel = tipus.equalsIgnoreCase("b");

        System.out.print("Összeg (Ft): ");
        double osszeg = Double.parseDouble(sc.nextLine());

        System.out.print("Kategória: ");
        String kategoria = sc.nextLine();

        System.out.print("Megjegyzés: ");
        String megjegyzes = sc.nextLine();

        LocalDate datum = LocalDate.now();

        tranzakciok.add(
                new Tranzakcio(
                        osszeg,
                        datum,
                        kategoria,
                        megjegyzes,
                        bevetel
                )
        );

        System.out.println("Tranzakció sikeresen rögzítve!");

        if (!bevetel) {
            ellenorizLimit(kategoria);
        }
    }

    private static void limitBeallitas() {

        System.out.print("Kategória: ");
        String kategoria = sc.nextLine();

        System.out.print("Havi limit (Ft): ");
        double limit = Double.parseDouble(sc.nextLine());

        limitek.put(kategoria, limit);

        System.out.println("Limit beállítva!");
    }

    private static void ellenorizLimit(String kategoria) {

        if (!limitek.containsKey(kategoria)) {
            return;
        }

        double kiadas = 0;

        for (Tranzakcio t : tranzakciok) {
            if (!t.bevetel &&
                    t.kategoria.equalsIgnoreCase(kategoria) &&
                    t.datum.getMonth() == LocalDate.now().getMonth()) {

                kiadas += t.osszeg;
            }
        }

        double limit = limitek.get(kategoria);

        if (kiadas > limit) {
            System.out.println(
                    PIROS +
                            "FIGYELEM! Túllépted a(z) "
                            + kategoria +
                            " kategória limitjét! (" +
                            kiadas + " / " + limit + " Ft)"
                            + RESET
            );
        }
    }

    private static void haviOsszesites() {

        Month aktualisHonap = LocalDate.now().getMonth();

        double bevetel = 0;
        double kiadas = 0;

        for (Tranzakcio t : tranzakciok) {

            if (t.datum.getMonth() == aktualisHonap) {

                if (t.bevetel) {
                    bevetel += t.osszeg;
                } else {
                    kiadas += t.osszeg;
                }
            }
        }

        System.out.println("\n===== HAVI RIPORT =====");
        System.out.println(ZOLD + "Bevétel: " + bevetel + " Ft" + RESET);
        System.out.println(PIROS + "Kiadás: " + kiadas + " Ft" + RESET);
        System.out.println("Egyenleg: " + (bevetel - kiadas) + " Ft");
    }

    private static void asciiDiagram() {

        HashMap<String, Double> kategoriak = new HashMap<>();
        double total = 0;

        for (Tranzakcio t : tranzakciok) {

            if (!t.bevetel) {

                kategoriak.put(
                        t.kategoria,
                        kategoriak.getOrDefault(t.kategoria, 0.0)
                                + t.osszeg
                );

                total += t.osszeg;
            }
        }

        if (total == 0) {
            System.out.println("Nincs kiadás.");
            return;
        }

        System.out.println("\n===== KIADÁSI DIAGRAM =====");

        for (String kat : kategoriak.keySet()) {

            double ertek = kategoriak.get(kat);

            int szazalek = (int)((ertek / total) * 100);

            int hashek = szazalek / 10;

            System.out.printf("%-15s [", kat);

            for (int i = 0; i < hashek; i++) {
                System.out.print("#");
            }

            for (int i = hashek; i < 10; i++) {
                System.out.print(".");
            }

            System.out.println("] " + szazalek + "%");
        }
    }
}