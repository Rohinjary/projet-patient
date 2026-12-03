package mg.itu.autonome;

import java.util.List;
import java.util.Map;

/**
 * Programme autonome (pas de web) :
 *   1. recupere les patients via l'API getAll() du projet principal
 *   2. pour chaque patient SANS QR code, genere le QR code et le sauvegarde
 *
 * Arguments (tous facultatifs, dans cet ordre) :
 *   [0] url de l'API          (defaut : http://localhost:8080/cabinet/api/patient/list)
 *   [1] debut de l'url du QR  (defaut : http://localhost:77/patient/)
 *   [2] dossier cdn           (defaut : /usr/local/cdn)
 */
public class Main {

    public static void main(String[] args) {

        String apiUrl = args.length > 0 ? args[0] : "http://localhost:8080/cabinet/api/patient/list";
        String urlQr  = args.length > 1 ? args[1] : "http://localhost:77/patient/";
        String cdnDir = args.length > 2 ? args[2] : "/usr/local/cdn";

        try {
            System.out.println("API      : " + apiUrl);
            System.out.println("Dossier  : " + cdnDir);

            List<Map<String, Object>> patients = new PatientClient(apiUrl).getAll();
            System.out.println(patients.size() + " patient(s) recu(s)");

            QrCodeService qr = new QrCodeService(cdnDir, urlQr);
            int crees = 0;
            int ignores = 0;

            for (Map<String, Object> patient : patients) {
                int id = ((Number) patient.get("id")).intValue();

                if (qr.existe(id)) {
                    System.out.println("  patient " + id + " : QR code deja present, ignore");
                    ignores++;
                    continue;
                }

                qr.generer(id);
                System.out.println("  patient " + id + " : QR code cree -> " + qr.chemin(id)
                        + "  (contenu : " + qr.contenu(id) + ")");
                crees++;
            }

            System.out.println("Termine : " + crees + " cree(s), " + ignores + " ignore(s)");

        } catch (java.net.ConnectException e) {
            System.err.println("ERREUR : impossible de joindre l'API. Tomcat tourne-t-il ? (" + apiUrl + ")");
            System.exit(1);
        } catch (java.nio.file.AccessDeniedException e) {
            System.err.println("ERREUR : pas le droit d'ecrire dans " + e.getFile()
                    + "  -> sudo mkdir -p " + cdnDir + " && sudo chown $USER " + cdnDir);
            System.exit(1);
        } catch (Exception e) {
            System.err.println("ERREUR : " + e);
            System.exit(1);
        }
    }
}