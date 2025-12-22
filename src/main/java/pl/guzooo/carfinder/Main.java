package pl.guzooo.carfinder;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Main {

    private static final String URL_WOJEWODZTWA = "https://api.cepik.gov.pl/slowniki/wojewodztwa";
    private static final String URL = "https://api.cepik.gov.pl/pojazdy?data-od=20080101&data-do=20100101&filter[rok-produkcji]=1999&pokaz-wszystkie-pola=true&limit=500&tylko-zarejestrowane=false";
    public static void main(String[] args) {
        var result = new StepController<PojazdResponse.Item>("A", Main::unikalne)
                .process(Main::request)
                .process(items -> items.stream()
                        .filter(item -> item.attributes().marka() == null).toList())
                .process(Function.identity())
//                .process(items -> items.stream()
//                        .filter(item -> item.attributes().model() != null)
//                        .filter(item -> item.attributes().model().contains("ASTRA"))
//                        .filter(item -> !item.attributes().model().contains("1.6"))
//                        .filter(item -> !item.attributes().model().contains("1,6"))
//                        .filter(item -> !item.attributes().model().contains("1.4"))
//                        .filter(item -> !item.attributes().model().contains("1,4"))
//                        .filter(item -> !item.attributes().model().contains("1.2"))
//                        .filter(item -> !item.attributes().model().contains("-F"))
//                        .toList())
//                .process(items -> items.stream()
//                        .filter(item -> item.attributes().pojemnoscSkokowaSilnika() == null
//                                || item.attributes().pojemnoscSkokowaSilnika().equals("1998.0")
//                                || item.attributes().pojemnoscSkokowaSilnika().equals("1995.0"))
//                        .toList())
                .getResult();
        var a = 2;
    }

    private static void unikalne(List<PojazdResponse.Item> items, int etap){
        var sb = new StringBuilder()
                .append("\n")
                .append("~~~~~~~ etap ").append(etap).append(" ~~~~~~~\n")
                .append("Ogólnie ").append(items.size()).append(" pozycji\n");
        unikalne(sb, items, "Model", item -> item.attributes().model());
        unikalne(sb, items, "Pochodzenie:", item -> item.attributes().pochodzeniePojazdu());
        unikalne(sb, items, "Pojemnosc skokowa:", item -> item.attributes().pojemnoscSkokowaSilnika());
        unikalne(sb, items, "Marka", item -> item.attributes().marka());
        unikalne(sb, items, "Pierwsza rejestracja", item -> item.attributes().dataPierwszejRejestracji());
        unikalne(sb, items, "Pierwsza rejestracja w kraju", item -> item.attributes().dataOstatniejRejestracjiWKraju());
        unikalne(sb, items, "Ostatnia rejestracja", item -> item.attributes().dataOstatniejRejestracjiWKraju());
        unikalne(sb, items, "Rodzaj pojazdu", item -> item.attributes().rodzajPojazdu());
        unikalne(sb, items, "Podrodzaj pojazdu", item -> item.attributes().podrodzajPojazdu());
        System.out.println(sb);
    }

    private static void unikalne(StringBuilder sb, List<PojazdResponse.Item> items, String name, Function<PojazdResponse.Item, String> mapper){
        var result = items.stream()
                .map(mapper)
                .collect(Collectors.toSet());
        sb.append(name)
                .append(" (")
                .append(result.size())
                .append(") :\n")
                .append(result)
                .append("\n");
    }

    private static List<PojazdResponse.Item> request(List<PojazdResponse.Item> unused) {
        List<PojazdResponse.Item> all = new ArrayList<>();
        try {
            for(String key : getWojewodztwa()){
                all.addAll(getPojazdy(URL + "&wojewodztwo=" + key));
            }
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        return all;
    }

    private static List<String> getWojewodztwa() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_WOJEWODZTWA))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), WojewodztwaResponse.class)
                .data()
                .attributes()
                .recordy()
                .stream()
                .map(WojewodztwaResponse.Slownik::klucz)
                .toList();
    }

    private static List<PojazdResponse.Item> getPojazdy(String url) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ObjectMapper mapper = new ObjectMapper();
        var pojazdResponse = mapper.readValue(response.body(), PojazdResponse.class);
        System.out.println("kolejna strona p:" + pojazdResponse.meta().page() + " c: " + pojazdResponse.meta().count());
        if(pojazdResponse.data() == null) {
            System.err.println("Data jest nullem");
            System.err.println(response.body());
            return Collections.emptyList();
        }
        var all = new ArrayList<>(pojazdResponse.data());
        var next = pojazdResponse.links().next();
        if(next != null && !next.equals("null")){
            all.addAll(getPojazdy(pojazdResponse.links().next()));
        }
        return all;
    }
}