package mg.itu.consumer;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

import java.nio.charset.StandardCharsets;

/**
 * CONSUMER : ecoute la queue RabbitMQ et genere le QR code de chaque patient annonce.
 *
 * Arguments (tous facultatifs, dans cet ordre) :
 *   [0] hote RabbitMQ         (defaut : localhost)
 *   [1] nom de la queue       (defaut : patient.cree)
 *   [2] debut de l'url du QR  (defaut : http://localhost:8080/cabinet/patient/fiche?id=)
 *   [3] dossier cdn           (defaut : /usr/local/cdn)
 */
public class Main {

    public static void main(String[] args) throws Exception {

        String hote     = args.length > 0 ? args[0] : "localhost";
        String nomQueue = args.length > 1 ? args[1] : "patient.cree";
        String urlQr    = args.length > 2 ? args[2] : "http://localhost:8080/cabinet/patient/fiche?id=";
        String cdnDir   = args.length > 3 ? args[3] : "/usr/local/cdn";

        QrCodeService qr = new QrCodeService(cdnDir, urlQr);

        // 1 : connexion et channel (comme dans PatientProducer.demarrer)
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(hote);
        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();

        // 2 : meme declaration que le producer (durable = true), sinon erreur PRECONDITION_FAILED
        channel.queueDeclare(nomQueue, true, false, false, null);

        // 3 : un seul message a la fois : pas de nouveau message avant d'avoir confirme le precedent
        channel.basicQos(1);

        System.out.println("[Consumer] en attente de messages sur la queue '" + nomQueue + "' (Ctrl+C pour arreter)");

        // 4 : ce qu'on fait a CHAQUE message recu
        DeliverCallback onMessage = (consumerTag, delivery) -> {
            long tag = delivery.getEnvelope().getDeliveryTag();
            String texte = new String(delivery.getBody(), StandardCharsets.UTF_8);
            System.out.println("[Consumer] message recu : '" + texte + "'");

            try {
                int id = Integer.parseInt(texte.trim());

                if (qr.existe(id)) {
                    System.out.println("[Consumer] patient " + id + " : QR code deja present, ignore");
                } else {
                    qr.generer(id);
                    System.out.println("[Consumer] patient " + id + " : QR code cree -> " + qr.chemin(id));
                }

                // confirmation APRES le succes : sinon RabbitMQ garde le message
                channel.basicAck(tag, false);

            } catch (Exception e) {
                // message illisible ou erreur de generation : on le refuse SANS le remettre dans la queue,
                // sinon il reviendrait en boucle (le programme autonome rattrapera les QR manquants)
                System.err.println("[Consumer] echec pour '" + texte + "' : " + e);
                channel.basicNack(tag, false, false);
            }
        };

        // 5 : abonnement. autoAck = false : c'est nous qui confirmons (basicAck) quand c'est fini.
        //     Le programme reste ensuite en vie tout seul et attend les messages.
        channel.basicConsume(nomQueue, false, onMessage, consumerTag -> { });
    }
}