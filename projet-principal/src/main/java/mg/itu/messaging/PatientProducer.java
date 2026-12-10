package mg.itu.messaging;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.MessageProperties;

import java.nio.charset.StandardCharsets;

public class PatientProducer {

    private String hote = "localhost";
    private String nomQueue;              // donne par Spring (property du bean)

    private Connection connection;
    private Channel channel;

    public void setHote(String hote) {
        this.hote = hote;
    }

    public void setNomQueue(String nomQueue) {
        this.nomQueue = nomQueue;
    }

    // appelee par Spring au demarrage de l'appli (init-method)
    public void demarrer() {
        try {
            // 1 : la ConnectionFactory, avec l'hote
            ConnectionFactory factory = new ConnectionFactory();
            factory.setHost(hote);
            factory.setConnectionTimeout(3000);   // 3 s max : on n'attend pas 60 s si RabbitMQ ne repond pas

            // 2 : la connexion, puis le channel
            connection = factory.newConnection();
            channel = connection.createChannel();

            // 3 : la queue (durable = true)
            channel.queueDeclare(nomQueue, true, false, false, null);

            System.out.println("[RabbitMQ] connecte, queue = " + nomQueue);
        } catch (Exception e) {
            // l'appli doit continuer a demarrer meme si RabbitMQ est eteint
            System.err.println("[RabbitMQ] impossible de se connecter : " + e.getMessage());
        }
    }

    // "synchronized" : plusieurs requetes web peuvent arriver en meme temps,
    // et un Channel ne supporte pas d'etre utilise par plusieurs threads a la fois
    public synchronized void publier(int idPatient) {

        // pas de connexion (RabbitMQ etait eteint au demarrage, ou la connexion est tombee) :
        // on nettoie, puis on retente une fois de se reconnecter
        if (channel == null || !channel.isOpen()) {
            fermer();
            demarrer();
        }

        // 4 : toujours pas de connexion -> on abandonne, sans faire planter l'enregistrement du patient
        if (channel == null) {
            System.err.println("[RabbitMQ] pas de connexion : le message du patient "
                    + idPatient + " n'a pas ete envoye");
            return;
        }

        try {
            // 5 : l'id en texte UTF-8, dans la queue, message persistant
            //     "" = exchange par defaut : le message va directement dans la queue du nom nomQueue
            channel.basicPublish("", nomQueue, MessageProperties.PERSISTENT_TEXT_PLAIN,
                    String.valueOf(idPatient).getBytes(StandardCharsets.UTF_8));

            System.out.println("[RabbitMQ] message envoye : patient " + idPatient);
        } catch (Exception e) {
            System.err.println("[RabbitMQ] echec de l'envoi pour le patient " + idPatient
                    + " : " + e.getMessage());
        }
    }

    // appelee par Spring a l'arret de l'appli (destroy-method)
    public synchronized void fermer() {
        // 6 : channel puis connexion ; chacun dans son try, pour que la connexion
        //     soit fermee meme si la fermeture du channel echoue
        try {
            if (channel != null) {
                channel.close();
            }
        } catch (Exception e) {
            System.err.println("[RabbitMQ] erreur a la fermeture du channel : " + e.getMessage());
        }
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (Exception e) {
            System.err.println("[RabbitMQ] erreur a la fermeture de la connexion : " + e.getMessage());
        }
        channel = null;
        connection = null;
    }
}