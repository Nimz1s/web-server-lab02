package ua.volyn.vcolnuft;

public record Post(
        Integer userId,
        Integer id,
        String title,
        String body
) {
}