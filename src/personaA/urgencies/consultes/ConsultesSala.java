package urgencies.consultes;

import urgencies.llista.LlistaPacients;
import urgencies.model.Cardiologia;
import urgencies.model.Especialitat;
import urgencies.model.Ginecologia;
import urgencies.model.Pacient;

/**
 * Consultes sobre els pacients de la sala d'espera. Cada mètode recorre la
 * llista amb {@link LlistaPacients#getNElem()} i
 * {@link LlistaPacients#getPacient(int)} i retorna un valor numèric.
 * Cap mètode escriu per pantalla: ho fa el programa principal.
 *
 * @author Persona A
 */
public class ConsultesSala {

    /**
     * Compta quants pacients hi ha d'una especialitat.
     *
     * @param sala llista de pacients
     * @param e    especialitat
     * @return quants pacients hi ha d'aquesta especialitat
     */
    public static int comptarEspecialitat(LlistaPacients sala, Especialitat e) {
        int comptador = 0;
        for (int i = 0; i < sala.getNElem(); i++) {
            if (sala.getPacient(i).getEspecialitat() == e) {
                comptador++;
            }
        }
        return comptador;
    }

    /**
     * Busca el grau d'urgència més alt dels pacients d'una especialitat.
     * Només es tenen en compte els pacients que ja han passat el cribratge,
     * perquè els altres encara no tenen grau.
     *
     * @param sala llista de pacients
     * @param e    especialitat
     * @return el grau més alt d'aquesta especialitat, o -1 si no n'hi ha cap
     *         de cribrat
     */
    public static double grauMaximEspecialitat(LlistaPacients sala, Especialitat e) {
        double maxim = -1;
        for (int i = 0; i < sala.getNElem(); i++) {
            Pacient p = sala.getPacient(i);
            if (p.getEspecialitat() == e && p.estaCribrat()
                    && p.getGrauUrgencia() > maxim) {
                maxim = p.getGrauUrgencia();
            }
        }
        return maxim;
    }

    /**
     * Compta quants pacients tenen al·lèrgia a algun medicament.
     *
     * @param sala llista de pacients
     * @return quants pacients tenen al·lèrgies
     */
    public static int comptarAlergics(LlistaPacients sala) {
        int comptador = 0;
        for (int i = 0; i < sala.getNElem(); i++) {
            if (sala.getPacient(i).teAlergia()) {
                comptador++;
            }
        }
        return comptador;
    }

    /**
     * Compta les pacients de ginecologia amb diabetis gestacional. Cal
     * {@code instanceof} i càsting perquè el mètode
     * {@code teDiabetisGestacional()} només existeix a {@link Ginecologia}.
     *
     * @param sala llista de pacients
     * @return quantes dones tenen diabetis gestacional
     */
    public static int comptarDiabetisGestacional(LlistaPacients sala) {
        int comptador = 0;
        for (int i = 0; i < sala.getNElem(); i++) {
            Pacient p = sala.getPacient(i);
            if (p instanceof Ginecologia) {
                Ginecologia g = (Ginecologia) p;
                if (g.teDiabetisGestacional()) {
                    comptador++;
                }
            }
        }
        return comptador;
    }

    /**
     * Compta els pacients de cardiologia que porten més de {@code minuts}
     * minuts amb símptomes (estrictament més).
     *
     * @param sala   llista de pacients
     * @param minuts límit de minuts
     * @return quants pacients de cardiologia porten més d'aquests minuts amb símptomes
     */
    public static int comptarCardiologiaMesDe(LlistaPacients sala, int minuts) {
        int comptador = 0;
        for (int i = 0; i < sala.getNElem(); i++) {
            Pacient p = sala.getPacient(i);
            if (p instanceof Cardiologia) {
                Cardiologia c = (Cardiologia) p;
                if (c.getMinutsSimptomes() > minuts) {
                    comptador++;
                }
            }
        }
        return comptador;
    }
}
