package pl.guzooo.carfinder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WojewodztwaResponse (Data data){

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(Attributes attributes){}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Attributes(@JsonProperty("dostepne-rekordy-slownika") List<Slownik> recordy){}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Slownik(@JsonProperty("klucz-slownika") String klucz){}
}
