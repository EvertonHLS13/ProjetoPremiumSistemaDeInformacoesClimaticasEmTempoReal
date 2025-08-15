import org.json.JSONObject;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;



public class ProjetoSistemaDeInformacoesClimaticasEmTempoReal {

    public static void main (String [] args){
      Scanner scanner = new Scanner(System.in); // Ler do teclado
      System.out.print("Digite o nome da cidade: ");
      String cidade = scanner.nextLine(); // Lê a cidade do teclado

        try {
             String dadosClimaticos = getDadosClimaticos(cidade); //Primeiro método: retorna um JSON (Com os dados climáticos na String)

            // Código 1006 significa localização não é encontrada.
            if (dadosClimaticos.contains("\"code\":1006")){ //\"code\":1006 representa "code":1006
                System.out.println("Localização não encontrada. Por favor, tente novamente.");
            } else {
                imprimirDadosClimaticos(dadosClimaticos); // Segundo método

            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }

    public static String getDadosClimaticos (String cidade) throws Exception {
         String apikey = Files.readString(Paths.get("api-key.txt")).trim(); // trim remove o espaço

         String formataNomeCidade = URLEncoder.encode(cidade, StandardCharsets.UTF_8); //Formata o espaço digitado pelo usuário idpedente do idioma Unicode(UTF_8)
         String apiUrl = "http://api.weatherapi.com/v1/current.json?key=" +apikey + "&q=" + formataNomeCidade;
         HttpRequest request = HttpRequest.newBuilder() // Começa a construção de uma nova solicitação HTTP
                 .uri(URI.create(apiUrl)) // Este método define o URI da solicitação HTTP.
                 .build(); // Finaliza a contrução da solicitação HTTP.

         // Criar objeto enviar solicitações HTTP e receber respostas HTTP, para acessar o site da WeatherAPI
         HttpClient client = HttpClient.newHttpClient();

         // Agora vamos enviar requisições HTTP e receber respostas HTTP, comunicar com o site da API Meteorologica.
        HttpResponse<String> reponse = client.send(request, HttpResponse.BodyHandlers.ofString()); // BodyHandlers : diz ao cliente como lidar com a resposta

        return reponse.body(); // retorna os dados meteorológicos obtidos no site da API (WeatherAPI)

    }

    // Método para imprimir os dados meterológicos de forma organizada
    public static void imprimirDadosClimaticos(String dados){
       //System.out.println("Dados originais (JSON) obtidos no site meteorológico: " + dados);

       JSONObject dadosJson = new JSONObject(dados);
       JSONObject informacoesMeteorologicas = dadosJson.getJSONObject("current");

        // Extrai os dados da localização
        String cidade = dadosJson.getJSONObject("location").getString("name"); // Nome da localização
        String pais = dadosJson.getJSONObject("location").getString("country");

        // Extrai os dados adicionais
        String condicaoTempo = informacoesMeteorologicas.getJSONObject("condition").getString("text");
        int umidade = informacoesMeteorologicas.getInt("humidity");
        float velocidadeVento = informacoesMeteorologicas.getFloat("wind_kph");
        float pressaoAtmosferica = informacoesMeteorologicas.getFloat("pressure_mb");
        float sensacaoTermica = informacoesMeteorologicas.getFloat("feelslike_c");
        float temperaturaAtual = informacoesMeteorologicas.getFloat("temp_c");

        // Extrai a data e hora da String retornada pela API
        String dataHoraString = informacoesMeteorologicas.getString("last_updated");

        // Imprime as informações atuais
        System.out.println("Infomações Meteorológicas para " + cidade + ", " + pais);
        System.out.println("Data e hora: " + dataHoraString);
        System.out.println("Temperatura Atual: " + temperaturaAtual + "ºC");
        System.out.println("Sensação Térmica: " + sensacaoTermica + "ºC");
        System.out.println("Condição do Tempo: " + condicaoTempo );
        System.out.println("Umidade: " + umidade + "%");
        System.out.println("Velocidade do Vento: " + velocidadeVento + " km/h");
        System.out.println("Pressão Atmosférica: " + pressaoAtmosferica + " mb"); // Medir pressão

    }

}
