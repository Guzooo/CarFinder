package pl.guzooo.carfinder;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class StepController<T> {

    private final ExecutorService executorService = Executors.newCachedThreadPool();
    private final String filePrefix;
    private final BiConsumer<List<T>, Integer> afterProcess;
    private int stepNumber;
    private List<T> currentList;
    private List<Future<?>> taski = new ArrayList<>();

    public StepController(String filePrefix, BiConsumer<List<T>, Integer> afterProcess) {
        this.filePrefix = filePrefix;
        this.afterProcess = afterProcess;
    }

    public StepController<T> process(Function<List<T>, List<T>> function){
        if(fileExists()){
            return this;
        }
        if(currentList == null && stepNumber != 0) {
            currentList = loadPrevStepItems();
        }
        var start = Instant.now();
        var result = function.apply(currentList);
        var end = Instant.now();
        currentList = result;
        var fileName = fileName();
        var currentStep = stepNumber;
        newTask(() -> save(result, fileName), "Zapisano plik " + currentStep);
        newTask(() -> afterProcess.accept(result, currentStep), "Dodatkowe przetwarzanie " + currentStep);
        System.out.println("Zakończono synchroniczny krok nr " + currentStep
                + " czas operacji: " + (Duration.between(start, end).toMillis() / 1000.0));
        stepNumber++;
        return this;
    }

    public List<T> getResult(){
        newTask(() -> taski.forEach(future -> {
            try {
                future.get();
            } catch (Exception e){
                System.err.println("Problem z zakończeniem operacji");
                e.printStackTrace(System.err);
            }
        }), "Czekam na wątki w tle");
        return currentList;
    }

    private boolean fileExists() {
        return Files.exists(Path.of(fileName()));
    }

    private void save(List<T> items, String fileName) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(items);
        } catch (IOException e) {
            e.printStackTrace(System.err);
            throw new RuntimeException("Błąd podczas zapisu pliku: " + fileName, e);
        }
    }

    private List<T> loadPrevStepItems() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(prevFileName()))) {
            return (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace(System.err);
            throw new RuntimeException("Błąd podczas odczytu pliku: " + prevFileName());
        }
    }

    private String prevFileName() {
        return filePrefix + "_" + (stepNumber - 1);
    }
    private String fileName(){
        return filePrefix + "_" + stepNumber;
    }

    private void newTask(Runnable task, String info){
        var future = executorService.submit(() -> {
            var start = Instant.now();
            task.run();
            var end = Instant.now();
            var seconds = Duration.between(start, end).toMillis() / 1000.0;
            System.out.printf("%s, zajęło to %.2f s\n", info, seconds);
        });
        taski.add(future);
    }
}
