package urgencies.fitxers;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;

import urgencies.llista.LlistaPacients;
import urgencies.llista.SalaPlenaException;
import urgencies.model.Altres;
import urgencies.model.Cardiologia;
import urgencies.model.Especialitat;
import urgencies.model.Ginecologia;
import urgencies.model.Pacient;
import urgencies.model.Traumatologia;

/**
 * Lectura i escriptura dels fitxers de l'aplicació.
 *
 * <p>Format del fitxer de text: una línia per pacient, amb els camps separats
 * per ';'. El primer camp és l'especialitat:</p>
 * <pre>
 * CARDIOLOGIA;codi;nom;edat;alergia;minuts
 * TRAUMATOLOGIA;codi;nom;edat;alergia;zona
 * GINECOLOGIA;codi;nom;edat;alergia;primerFill;diabetis
 * ALTRES;codi;nom;edat;alergia;descripcio
 * </pre>
 * <p>Les línies buides i les que comencen per '#' (comentaris) s'ignoren.
 * Les línies amb un format incorrecte se salten i la càrrega continua.</p>
 *
 * <p>Els mètodes no capturen les excepcions d'entrada/sortida: les llancen
 * perquè el programa principal mostri el missatge a l'usuari.</p>
 *
 * @author Persona A
 */
public class GestorFitxers {

    /** Separador de camps al fitxer de text. */
    public static final String SEPARADOR = ";";

    /**
     * Llegeix els pacients d'un fitxer de text i els afegeix a la llista.
     * Una línia mal escrita (camps que falten, un número incorrecte o una
     * especialitat que no existeix) no atura la càrrega: se salta i no
     * es compta.
     *
     * @param l         llista on s'afegeixen
     * @param nomFitxer ruta del fitxer
     * @return quants pacients s'han afegit
     * @throws IOException        si hi ha un error de lectura (per exemple,
     *                            si el fitxer no existeix)
     * @throws SalaPlenaException si la sala s'omple abans d'acabar el fitxer
     */
    public static int carregarText(LlistaPacients l, String nomFitxer)
            throws IOException, SalaPlenaException {
        int afegits = 0;
        BufferedReader lector = new BufferedReader(new FileReader(nomFitxer));
        try {
            String linia = lector.readLine();
            while (linia != null) {
                linia = linia.trim();
                if (!linia.isEmpty() && !linia.startsWith("#")) {
                    Pacient p = null;
                    try {
                        p = crearPacient(linia);
                    } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                        // Línia incorrecta: la saltem.
                        // IllegalArgumentException inclou NumberFormatException
                        // (n'és subclasse) i l'error de Especialitat.valueOf.
                        p = null;
                    }
                    if (p != null) {
                        l.afegir(p); // si la sala és plena, llança SalaPlenaException
                        afegits++;
                    }
                }
                linia = lector.readLine();
            }
        } finally {
            lector.close();
        }
        return afegits;
    }

    /**
     * Crea el pacient corresponent a una línia del fitxer de text.
     *
     * @param linia línia amb els camps separats per {@link #SEPARADOR}
     * @return el pacient creat
     * @throws NumberFormatException          si l'edat o els minuts no són enters
     * @throws ArrayIndexOutOfBoundsException si falten camps
     * @throws IllegalArgumentException       si l'especialitat no existeix
     */
    private static Pacient crearPacient(String linia) {
        String[] camps = linia.split(SEPARADOR);
        Especialitat e = Especialitat.valueOf(camps[0].trim().toUpperCase());
        String codi = camps[1].trim();
        String nom = camps[2].trim();
        int edat = Integer.parseInt(camps[3].trim());
        boolean alergia = Boolean.parseBoolean(camps[4].trim());

        Pacient p = null;
        switch (e) {
            case CARDIOLOGIA:
                p = new Cardiologia(codi, nom, edat, alergia,
                        Integer.parseInt(camps[5].trim()));
                break;
            case TRAUMATOLOGIA:
                p = new Traumatologia(codi, nom, edat, alergia, camps[5].trim());
                break;
            case GINECOLOGIA:
                p = new Ginecologia(codi, nom, edat, alergia,
                        Boolean.parseBoolean(camps[5].trim()),
                        Boolean.parseBoolean(camps[6].trim()));
                break;
            case ALTRES:
                p = new Altres(codi, nom, edat, alergia, camps[5].trim());
                break;
        }
        return p;
    }

    /**
     * Afegeix les dades d'un pacient al final d'un fitxer de text. S'escriu
     * en el mateix format que el fitxer de càrrega, amb el grau d'urgència
     * al final, de manera que el fitxer es pot tornar a llegir amb
     * {@link #carregarText(LlistaPacients, String)}.
     *
     * @param p         pacient que entra a tractament
     * @param nomFitxer ruta del fitxer
     * @throws IOException si hi ha un error d'escriptura
     */
    public static void guardarPacientText(Pacient p, String nomFitxer) throws IOException {
        // FileWriter(nom, true): obre el fitxer per afegir al final sense esborrar-lo
        PrintWriter escriptor = new PrintWriter(new FileWriter(nomFitxer, true));
        escriptor.println(aLinia(p) + SEPARADOR + p.getGrauUrgencia());
        escriptor.close();
    }

    /**
     * Converteix un pacient en una línia del fitxer de text.
     *
     * @param p pacient
     * @return la línia amb els camps separats per {@link #SEPARADOR}
     */
    private static String aLinia(Pacient p) {
        String linia = p.getEspecialitat() + SEPARADOR + p.getCodi() + SEPARADOR
                + p.getNom() + SEPARADOR + p.getEdat() + SEPARADOR + p.teAlergia();
        if (p instanceof Cardiologia) {
            linia += SEPARADOR + ((Cardiologia) p).getMinutsSimptomes();
        } else if (p instanceof Traumatologia) {
            linia += SEPARADOR + ((Traumatologia) p).getZonaLesio();
        } else if (p instanceof Ginecologia) {
            Ginecologia g = (Ginecologia) p;
            linia += SEPARADOR + g.esPrimerFill() + SEPARADOR + g.teDiabetisGestacional();
        } else if (p instanceof Altres) {
            linia += SEPARADOR + ((Altres) p).getDescripcio();
        }
        return linia;
    }

    /**
     * Guarda tota la llista en un fitxer serialitzat. Funciona perquè
     * {@link LlistaPacients} i {@link Pacient} implementen
     * {@link java.io.Serializable}.
     *
     * @param l         llista a guardar
     * @param nomFitxer ruta del fitxer
     * @throws IOException si hi ha un error d'escriptura
     */
    public static void guardarSerialitzat(LlistaPacients l, String nomFitxer) throws IOException {
        ObjectOutputStream sortida = new ObjectOutputStream(new FileOutputStream(nomFitxer));
        sortida.writeObject(l);
        sortida.close();
    }

    /**
     * Carrega una llista des d'un fitxer serialitzat.
     *
     * @param nomFitxer ruta del fitxer
     * @return la llista carregada
     * @throws IOException            si hi ha un error de lectura
     * @throws ClassNotFoundException si el fitxer no conté una llista vàlida
     */
    public static LlistaPacients carregarSerialitzat(String nomFitxer)
            throws IOException, ClassNotFoundException {
        ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(nomFitxer));
        LlistaPacients l = (LlistaPacients) entrada.readObject();
        entrada.close();
        return l;
    }
}

