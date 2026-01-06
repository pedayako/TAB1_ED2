import java.util.*;
import java.io.*;
import com.google.gson.*;

public class CommitGenerator {
    private static final String[] AUTHORS = {"dev1", "dev2", "dev3", "dev4", "dev5"};
    private static final String[] MESSAGES = {
        "Adiciona feature X",
        "Remove feature Y",
        "Corrige bug em X",
        "Refatora código",
        "Atualiza documentação",
        "Adiciona testes unitários",
        "Melhora performance",
        "Corrige vulnerabilidade"
    };

    public static List<Commit> generateCommits(int size) {
        List<Commit> commits = new ArrayList<>();
        Random random = new Random(42); // Seed fixo para reprodutibilidade
        long baseTime = System.currentTimeMillis();
        
        // Gera commits com alta probabilidade de timestamps duplicados
        for (int i = 0; i < size; i++) {
            String id = "commit_" + i;
            String author = AUTHORS[random.nextInt(AUTHORS.length)];
            String message = MESSAGES[random.nextInt(MESSAGES.length)];
            
            // 30% de chance de ter timestamp duplicado
            long timestamp;
            if (i > 0 && random.nextDouble() < 0.3) {
                timestamp = commits.get(random.nextInt(i)).getTimestamp();
            } else {
                timestamp = baseTime + (random.nextInt(size / 10) * 1000L);
            }

            commits.add(new Commit(id, author, message, timestamp, i));
        }
        return commits;
    }

    public static void saveToJSON(List<Commit> commits, String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(commits, writer);
            System.out.println("✓ Arquivo salvo: " + filename);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<Commit> loadFromJSON(String filename) {
        try (FileReader reader = new FileReader(filename)) {
            Gson gson = new Gson();
            Commit[] commits = gson.fromJson(reader, Commit[].class);
            return Arrays.asList(commits);
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
