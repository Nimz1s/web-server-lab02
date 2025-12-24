package ua.volyn.vcolnuft;

import com.fasterxml.jackson.core.JsonProcessingException;
import kong.unirest.*;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class HttpDemoClient {

    public static void main(String[] args) throws IOException {

        // Конфігурація Unirest
        Unirest.config()
                .connectTimeout(5000)
                .setObjectMapper(new ObjectMapper() {
                    final com.fasterxml.jackson.databind.ObjectMapper mapper =
                            new com.fasterxml.jackson.databind.ObjectMapper();

                    public String writeValue(Object value) {
                        try {
                            return mapper.writeValueAsString(value);
                        } catch (JsonProcessingException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    public <T> T readValue(String value, Class<T> valueType) {
                        try {
                            return mapper.readValue(value, valueType);
                        } catch (JsonProcessingException e) {
                            throw new RuntimeException(e);
                        }
                    }
                })
                .setDefaultHeader("Accept", "application/json");

        // ---------- GET ----------
        HttpResponse<Post[]> getResponse = Unirest
                .get("https://jsonplaceholder.typicode.com/posts")
                .asObject(Post[].class);

        List<Post> posts = List.of(getResponse.getBody());

        System.out.println("Отримані назви постів:");
        posts.stream()
                .limit(5)
                .map(Post::title)
                .forEach(System.out::println);

        // ---------- POST ----------
        Post newPost = new Post(1, null,
                "Lab work post",
                "This post was created via Unirest");

        HttpResponse<Post> postResponse = Unirest
                .post("https://jsonplaceholder.typicode.com/posts")
                .body(newPost)
                .asObject(Post.class);

        System.out.println("\nВідповідь POST:");
        System.out.println(postResponse.getBody());

        // ---------- Збереження у CSV ----------
        try (FileWriter writer = new FileWriter("posts.csv")) {
            writer.write("id,title\n");
            for (Post post : posts) {
                writer.write(post.id() + ",\"" + post.title() + "\"\n");
            }
        }

        System.out.println("\nДані збережено у файл posts.csv");
    }
}
