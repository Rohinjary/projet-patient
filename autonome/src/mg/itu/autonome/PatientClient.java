package mg.itu.autonome;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Appelle l'API getAll() du projet principal (HTTP) et rend la liste des patients. */
public class PatientClient {

    private final String apiUrl;

    public PatientClient(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getAll() throws Exception {

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        HttpRequest requete = HttpRequest.newBuilder(URI.create(apiUrl))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> reponse = client.send(
                requete, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (reponse.statusCode() != 200) {
            throw new IllegalStateException(
                    "L'API a repondu " + reponse.statusCode() + " pour " + apiUrl);
        }

        Object json = JsonParser.parse(reponse.body());
        if (!(json instanceof List)) {
            throw new IllegalStateException("L'API n'a pas renvoye un tableau JSON");
        }
        return (List<Map<String, Object>>) json;
    }
}