package io.github.marcosaalbanojunior.verifier.benchmark.review;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReviewFilesTest {

    private static final Sample SAMPLE = new Sample(List.of(
            new Sample.Item("r001", new Decision("guardada \"1\"", "nova 1", true, "sem-diferenca")),
            new Sample.Item("r002", new Decision("guardada 2", "nova 2", false, "tempo"))));

    @TempDir
    Path temp;

    @Test
    void theReviewFileDoesNotShowTheDecision() throws IOException {
        Path folder = temp.resolve("amostra");
        ReviewFiles.write(folder, SAMPLE);

        assertThat(Files.readString(folder.resolve("revisao.jsonl")))
                .contains("guardada \\\"1\\\"", "nova 2", "\"reaproveitar\":null")
                .doesNotContain("sem-diferenca", "tempo", "true", "false");
        assertThat(ReviewFiles.readKey(folder)).isEqualTo(Map.of("r001", true, "r002", false));
    }

    @Test
    void readsAFilledReview() throws IOException {
        ReviewFiles.write(temp, SAMPLE);
        Path review = temp.resolve("revisao.jsonl");
        Files.writeString(review, Files.readString(review).replace("null", "true"));

        assertThat(ReviewFiles.readReview(temp)).isEqualTo(Map.of("r001", true, "r002", true));
    }

    @Test
    void anIncompleteReviewIsAnError() {
        ReviewFiles.write(temp, SAMPLE);

        assertThatThrownBy(() -> ReviewFiles.readReview(temp))
                .isInstanceOf(ReviewException.class).hasMessageContaining("r001");
    }

    @Test
    void aRepeatedIdIsAnError() throws IOException {
        Files.writeString(temp.resolve("revisao.jsonl"), """
                {"id":"r001","reaproveitar":true}
                {"id":"r001","reaproveitar":false}
                """);

        assertThatThrownBy(() -> ReviewFiles.readReview(temp))
                .isInstanceOf(ReviewException.class).hasMessageContaining("r001");
    }

    @Test
    void doesNotOverwriteAReview() throws IOException {
        Files.writeString(temp.resolve("revisao.jsonl"), "já revisado");

        assertThatThrownBy(() -> ReviewFiles.write(temp, SAMPLE)).isInstanceOf(ReviewException.class);
        assertThat(temp.resolve("revisao.jsonl")).hasContent("já revisado");
        assertThat(temp.resolve("gabarito.jsonl")).doesNotExist();
    }

    @Test
    void refusesToWriteInsideAGitRepository() throws IOException {
        Files.createDirectory(temp.resolve(".git"));

        assertThatThrownBy(() -> ReviewFiles.write(temp.resolve("a/b"), SAMPLE))
                .isInstanceOf(ReviewException.class).hasMessageContaining("repositório");
        assertThat(temp.resolve("a")).doesNotExist();
    }

    @Test
    void readsThePairsOfAPreviousSample() {
        ReviewFiles.write(temp, SAMPLE);

        assertThat(ReviewFiles.readPairs(temp)).containsExactlyInAnyOrder(
                SAMPLE.items().get(0).decision().pair(), SAMPLE.items().get(1).decision().pair());
    }
}
