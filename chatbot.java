import java.net.http.*;
import java.net.URI;
import java.util.Scanner;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class chatbot {
    public static void main(String[] args) {
        
        String clauAPI = System.getenv("OPENAI_API_KEY");
        if (clauAPI == null) {
        throw new IllegalStateException("No se encontró la variable de entorno OPENAI_API_KEY");
        }
        String url = "https://api.openai.com/v1/chat/completions";
        String model = "gpt-3.5-turbo";
        String missatgeSistema = "Ets un assistent simpàtic i educat.";

        Scanner teclat = new Scanner(System.in);
        List<String[]> historial = new ArrayList<>();
        historial.add(new String[]{"system", missatgeSistema});

        System.out.println("=== Xat amb ChatGPT ===");
        System.out.println("Escriu 'sortir' per acabar.");
        System.out.println("-------------------------------");

        while (true) {
            System.out.print("Tu: ");
            String pregunta = teclat.nextLine();

            if (pregunta.equalsIgnoreCase("sortir")) {
                System.out.println("Adéu!");
                break;
            }

            historial.add(new String[]{"user", pregunta});

            try {
                String resposta = enviarPeticio(clauAPI, url, model, historial);
                System.out.println("ChatGPT: " + resposta);
                historial.add(new String[]{"assistant", resposta});
            } catch (Exception e) {
                System.out.println("Error en connectar amb l'API: " + e.getMessage());
            }
        }

        teclat.close();
    }

    public static String enviarPeticio(String clauAPI, String url, String model, List<String[]> historial)
            throws IOException, InterruptedException {

        StringBuilder missatgesJson = new StringBuilder("[");
        for (int i = 0; i < historial.size(); i++) {
            String[] parella = historial.get(i);
            missatgesJson.append(String.format("{\"role\": \"%s\", \"content\": \"%s\"}", parella[0], parella[1]));
            if (i < historial.size() - 1) missatgesJson.append(",");
        }
        missatgesJson.append("]");

        String json = String.format("""
        {
          "model": "%s",
          "messages": %s
        }
        """, model, missatgesJson.toString());

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest peticio = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + clauAPI)
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> resposta = client.send(peticio, HttpResponse.BodyHandlers.ofString());
        String cos = resposta.body();

        if (!cos.contains("\"content\":")) {
            return "No s'ha pogut obtenir resposta. Resposta de l'API:\n" + cos;
        }

        int inici = cos.indexOf("\"content\":") + 11;
        int primeraCometa = cos.indexOf("\"", inici);
        int fi = cos.indexOf("\"", primeraCometa + 1);
        return cos.substring(primeraCometa + 1, fi);
    }
}
