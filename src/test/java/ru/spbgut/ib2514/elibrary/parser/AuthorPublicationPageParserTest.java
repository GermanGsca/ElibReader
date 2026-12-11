package ru.spbgut.ib2514.elibrary.parser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.spbgut.ib2514.elibrary.FixtureLoader;
import ru.spbgut.ib2514.elibrary.model.AuthorPublicationPage;
import ru.spbgut.ib2514.elibrary.model.Publication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты разбора HTML-страницы со списком публикаций автора.
 */
class AuthorPublicationPageParserTest {

    private final AuthorPublicationPageParser parser = new AuthorPublicationPageParser();

    @Test
    @DisplayName("Из страницы извлекаются ФИО автора и общее число публикаций")
    void shouldExtractAuthorNameAndTotal() {
        AuthorPublicationPage page = parser.parse("1001", FixtureLoader.load("author_small.html"));

        assertEquals("Иванов Иван Иванович", page.authorName());
        assertEquals(4, page.totalFound());
        assertEquals(4, page.publications().size());
    }

    @Test
    @DisplayName("Из строки таблицы извлекаются все поля публикации")
    void shouldExtractPublicationFields() {
        AuthorPublicationPage page = parser.parse("1001", FixtureLoader.load("author_small.html"));
        Publication publication = page.publications().get(0);

        assertEquals(1001L, publication.id());
        assertEquals("АЛГОРИТМЫ ОБРАБОТКИ ДАННЫХ", publication.title());
        assertEquals("Иванов И.И.", publication.authors());
        assertTrue(publication.source().contains("Вестник связи"));
        assertEquals(5, publication.citationCount());
    }

    @Test
    @DisplayName("Число цитирований извлекается для каждой публикации")
    void shouldExtractCitationCounts() {
        AuthorPublicationPage page = parser.parse("1001", FixtureLoader.load("author_small.html"));

        assertEquals(2, page.publications().stream().filter(Publication::hasNoCitations).count());
        assertEquals(5, page.publications().get(0).citationCount());
        assertEquals(3, page.publications().get(1).citationCount());
    }

    @Test
    @DisplayName("Место издания очищается от названия и авторов")
    void shouldCleanSourceFromTitleAndAuthors() {
        AuthorPublicationPage page = parser.parse("1001", FixtureLoader.load("author_small.html"));
        String source = page.publications().get(1).source();

        assertTrue(source.contains("Труды конференции"));
        assertTrue(!source.contains("МОДЕЛЬ ЗАЩИЩЁННОГО КАНАЛА СВЯЗИ"));
        assertTrue(!source.contains("Иванов И.И."));
    }

    @Test
    @DisplayName("Страница без публикаций разбирается без ошибок")
    void shouldParseEmptyPage() {
        AuthorPublicationPage page = parser.parse("1002", FixtureLoader.load("author_empty.html"));

        assertEquals("Петров Петр Петрович", page.authorName());
        assertEquals(0, page.totalFound());
        assertTrue(page.publications().isEmpty());
    }

    @Test
    @DisplayName("Реальная страница eLibrary разбирается полностью")
    void shouldParseRealElibraryPage() {
        AuthorPublicationPage page = parser.parse("100000", FixtureLoader.load("author_100000.html"));

        assertEquals("Ходанович Марина Александровна", page.authorName());
        assertEquals(26, page.totalFound());
        assertEquals(26, page.publications().size());
        assertTrue(page.publications().stream()
                .allMatch(publication -> publication.id() > 0));
        assertTrue(page.publications().stream()
                .noneMatch(publication -> publication.title().isEmpty()));
    }
}
