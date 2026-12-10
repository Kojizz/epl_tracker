package com.epltracker.apifootball;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет реальные ответы API-Football, сохранённые в test resources.
 * Тест не ходит в сеть и не требует ключа: он фиксирует контракт данных.
 */
class ApiFootballSampleContractTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void leagues_should_describe_premier_league_for_2024() throws Exception {
        JsonNode root = read("leagues.json");
        assertNoApiErrors(root);

        JsonNode response = root.path("response");
        assertThat(response.isArray()).isTrue();
        assertThat(response.size()).isEqualTo(1);

        JsonNode league = response.path(0).path("league");
        assertThat(league.path("id").asInt()).isEqualTo(39);
        assertThat(league.path("name").asText()).isEqualTo("Premier League");

        boolean hasSeason2024 = StreamSupport.stream(response.path(0).path("seasons").spliterator(), false)
                .anyMatch(season -> season.path("year").asInt() == 2024);
        assertThat(hasSeason2024).as("season 2024").isTrue();
    }

    @Test
    void teams_should_contain_twenty_premier_league_clubs() throws Exception {
        JsonNode root = read("teams.json");
        assertNoApiErrors(root);

        JsonNode response = root.path("response");
        assertThat(response.size()).isEqualTo(20);
        response.forEach(entry -> {
            assertThat(entry.path("team").path("id").asInt()).isPositive();
            assertThat(entry.path("team").path("name").asText()).isNotBlank();
        });
    }

    @Test
    void standings_should_contain_twenty_rows() throws Exception {
        JsonNode root = read("standings.json");
        assertNoApiErrors(root);

        JsonNode rows = root.path("response").path(0).path("league").path("standings").path(0);
        assertThat(rows.isArray()).isTrue();
        assertThat(rows.size()).isEqualTo(20);
        rows.forEach(row -> {
            assertThat(row.path("rank").asInt()).isPositive();
            assertThat(row.path("team").path("id").asInt()).isPositive();
            assertThat(row.path("points").isNumber()).isTrue();
            assertThat(row.path("all").path("played").isNumber()).isTrue();
        });
    }

    @Test
    void fixtures_should_contain_match_identity_and_teams() throws Exception {
        JsonNode root = read("fixtures.json");
        assertNoApiErrors(root);

        JsonNode response = root.path("response");
        assertThat(response.size()).isPositive();
        response.forEach(fixture -> {
            assertThat(fixture.path("fixture").path("id").asInt()).isPositive();
            assertThat(fixture.path("fixture").path("date").asText()).isNotBlank();
            assertThat(fixture.path("fixture").path("status").path("short").asText()).isNotBlank();
            assertThat(fixture.path("teams").path("home").path("id").asInt()).isPositive();
            assertThat(fixture.path("teams").path("away").path("id").asInt()).isPositive();
        });
    }

    @Test
    void players_should_contain_paging_and_at_least_one_player() throws Exception {
        JsonNode root = read("players.json");
        assertNoApiErrors(root);

        JsonNode paging = root.path("paging");
        assertThat(paging.path("current").asInt()).isEqualTo(1);
        assertThat(paging.path("total").asInt()).isPositive();

        JsonNode response = root.path("response");
        assertThat(response.size()).isPositive();
        response.forEach(entry -> {
            assertThat(entry.path("player").path("id").asInt()).isPositive();
            assertThat(entry.path("statistics").isArray()).isTrue();
        });
    }

    private JsonNode read(String fileName) throws Exception {
        try (InputStream input = getClass().getResourceAsStream("/apifootball/" + fileName)) {
            assertThat(input).as("resource /apifootball/%s", fileName).isNotNull();
            return MAPPER.readTree(input);
        }
    }

    private void assertNoApiErrors(JsonNode root) {
        JsonNode errors = root.path("errors");
        assertThat(errors.isMissingNode()).as("errors node").isFalse();
        assertThat(errors.size()).as("API errors: %s", errors).isZero();
    }
}
