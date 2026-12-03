package mg.itu.autonome;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

/** Genere le QR code d'un patient et le range dans  <cdn>/patient/<id>/qrcode/<id>-qrcode.jpg */
public class QrCodeService {

    private static final int TAILLE = 300;   // pixels

    private final String cdnDir;       // ex: /usr/local/cdn
    private final String urlBase;      // ex: http://localhost:77/patient/   (l'id est ajoute a la fin)

    public QrCodeService(String cdnDir, String urlBase) {
        this.cdnDir = cdnDir;
        this.urlBase = urlBase;
    }

    /** /usr/local/cdn/patient/3/qrcode/3-qrcode.jpg */
    public Path chemin(int id) {
        return Paths.get(cdnDir, "patient", String.valueOf(id), "qrcode", id + "-qrcode.jpg");
    }

    public boolean existe(int id) {
        return Files.exists(chemin(id));
    }

    /** Contenu du QR code : url + id (ex: http://localhost:77/patient/3). */
    public String contenu(int id) {
        return urlBase + id;
    }

    public void generer(int id) throws Exception {

        Path fichier = chemin(id);
        Files.createDirectories(fichier.getParent());   // cree patient/<id>/qrcode/ s'il manque

        Map<EncodeHintType, Object> options = new HashMap<>();
        options.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        options.put(EncodeHintType.MARGIN, 2);

        BitMatrix matrice = new QRCodeWriter()
                .encode(contenu(id), BarcodeFormat.QR_CODE, TAILLE, TAILLE, options);

        // matrice de points noirs/blancs -> image
        BufferedImage image = new BufferedImage(
                matrice.getWidth(), matrice.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < matrice.getWidth(); x++) {
            for (int y = 0; y < matrice.getHeight(); y++) {
                image.setRGB(x, y, matrice.get(x, y) ? 0x000000 : 0xFFFFFF);
            }
        }

        // on ecrit d'abord dans un fichier temporaire : un fichier a moitie ecrit
        // ne sera jamais pris pour un QR code "deja existant"
        Path temporaire = fichier.resolveSibling(fichier.getFileName() + ".tmp");
        if (!ImageIO.write(image, "jpg", temporaire.toFile())) {
            throw new IllegalStateException("Impossible d'ecrire l'image JPEG");
        }
        Files.move(temporaire, fichier, StandardCopyOption.REPLACE_EXISTING);
    }
}