package pl.guzooo.carfinder;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;


@JsonIgnoreProperties(ignoreUnknown = true)
public record PojazdResponse(List<Item> data, Meta meta, Links links){

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item (String id, Links links, Attributes attributes) implements Serializable {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Meta(int count, int limit, int page, String contentType){}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Links (String self, String next, String last) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Attributes (String marka,
                              String model,
                              @JsonProperty("rodzaj-paliwa") String rodzajPaliwa,
                              @JsonProperty("rok-produkcji") String rokProdukcji,
                              @JsonProperty("podrodzaj-pojazdu") String podrodzajPojazdu,
                              @JsonProperty("pochodzenie-pojazdu") String pochodzeniePojazdu,
                              @JsonProperty("data-pierwszej-rejestracji-w-kraju") String dataPierwszejRejestrajciWKraju,
                              @JsonProperty("pojemnosc-skokowa-silnika") String pojemnoscSkokowaSilnika,
                              @JsonProperty("moc-netto-silnika") String mocNettoSilnika,
                              @JsonProperty("masa-wlasna") String masaWlaska,
                              @JsonProperty("liczba-osi") String liczbaOsi,
                              @JsonProperty("liczba-miejsc-ogolem") String liczbaMiejscOgolem,
                              String wariant,
                              String wersja,
                              @JsonProperty("data-ostatniej-rejestracji-w-kraju") String dataOstatniejRejestracjiWKraju,
                              @JsonProperty("data-rejestracji-za-granica") String dataRejestracjiZaGranica,
                              @JsonProperty("data-pierwszej-rejestracji") String dataPierwszejRejestracji,
                              @JsonProperty("data-wyrejestrowania-pojazdu") String dataWyrejestrowaniaPojazdu,
                              @JsonProperty("przyczyna-wyrejestrowania-pojazdu") String przyczynaWyrejestrowaniaPojazdu,
                              @JsonProperty("rejestracja-wojewodztwo") String rejestracjaWojewodztwo,
                              @JsonProperty("rejestracja-gmina") String rejestracjaGmina,
                              @JsonProperty("rejestracja-powiat") String rejestracjaPowiat,
                              @JsonProperty("wlasciciel-wojewodztwo") String wlascicielWojewodztwo,
                              @JsonProperty("wlasciciel-gmina") String wlascicielGmina,
                              @JsonProperty("wlasciciel-powiat") String wlasciciePowiat,
                              @JsonProperty("rodzaj-pojazdu") String rodzajPojazdu){}
}
