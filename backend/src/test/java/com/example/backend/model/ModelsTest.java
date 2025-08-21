package com.example.backend.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ModelsTest {

    @Test
    void testUserBuilder() {
        // Given
        Long id = 1L;
        String email = "test@example.com";
        String username = "Test User";
        String googleId = "google123";
        Instant createdAt = Instant.now();

        // When
        User user = User.builder()
                .id(id)
                .email(email)
                .username(username)
                .googleId(googleId)
                .createdAt(createdAt)
                .build();

        // Then
        assertNotNull(user);
        assertEquals(id, user.getId());
        assertEquals(email, user.getEmail());
        assertEquals(username, user.getUsername());
        assertEquals(googleId, user.getGoogleId());
        assertEquals(createdAt, user.getCreatedAt());
    }

    @Test
    void testUserBuilderWithNullValues() {
        // When
        User user = User.builder().build();

        // Then
        assertNotNull(user);
        assertNull(user.getId());
        assertNull(user.getEmail());
        assertNull(user.getUsername());
        assertNull(user.getGoogleId());
        assertNull(user.getCreatedAt());
    }

    @Test
    void testUserBuilderWithEmptyStrings() {
        // Given
        String email = "";
        String username = "";
        String googleId = "";

        // When
        User user = User.builder()
                .email(email)
                .username(username)
                .googleId(googleId)
                .build();

        // Then
        assertNotNull(user);
        assertEquals("", user.getEmail());
        assertEquals("", user.getUsername());
        assertEquals("", user.getGoogleId());
    }

    @Test
    void testUserBuilderWithSpecialCharacters() {
        // Given
        String email = "test+special@example.com";
        String username = "José María O'Connor-Smith";
        String googleId = "google_123";

        // When
        User user = User.builder()
                .email(email)
                .username(username)
                .googleId(googleId)
                .build();

        // Then
        assertNotNull(user);
        assertEquals(email, user.getEmail());
        assertEquals(username, user.getUsername());
        assertEquals(googleId, user.getGoogleId());
    }

    @Test
    void testUserSetters() {
        // Given
        User user = User.builder().build();
        Long id = 1L;
        String email = "test@example.com";
        String username = "Test User";
        String googleId = "google123";
        Instant createdAt = Instant.now();

        // When
        user.setId(id);
        user.setEmail(email);
        user.setUsername(username);
        user.setGoogleId(googleId);
        user.setCreatedAt(createdAt);

        // Then
        assertEquals(id, user.getId());
        assertEquals(email, user.getEmail());
        assertEquals(username, user.getUsername());
        assertEquals(googleId, user.getGoogleId());
        assertEquals(createdAt, user.getCreatedAt());
    }

    @Test
    void testUserEquality() {
        // Given
        User user1 = User.builder()
                .id(1L)
                .email("test@example.com")
                .username("Test User")
                .googleId("google123")
                .createdAt(Instant.now())
                .build();

        User user2 = User.builder()
                .id(1L)
                .email("test@example.com")
                .username("Test User")
                .googleId("google123")
                .createdAt(user1.getCreatedAt())
                .build();

        // Then
        // Since there's no @EqualsAndHashCode annotation, these use Object.equals()
        // which only compares object references, so they should NOT be equal
        assertNotEquals(user1, user2);
        assertNotEquals(user1.hashCode(), user2.hashCode());

        // But they should be equal to themselves
        assertEquals(user1, user1);
        assertEquals(user2, user2);
    }

    @Test
    void testUserToString() {
        // Given
        User user = User.builder()
                .id(1L)
                .email("test@example.com")
                .username("Test User")
                .googleId("google123")
                .createdAt(Instant.now())
                .build();

        // When
        String result = user.toString();

        // Then
        assertNotNull(result);
        // toString should not be null, but we can't predict the exact format
        // since it uses the default Object.toString() implementation
    }

    @Test
    void testMediaBuilder() {
        // Given
        String tconst = "tt0000001";
        String titleType = "movie";
        String primaryTitle = "Test Movie";
        Integer year = 2020;
        String genres = "[\"Action\"]";
        Integer numVotes = 1000;
        String plotSummary = "A test movie plot";
        String posterUrl = "poster.jpg";
        String predictedEmotions = "[\"Happy\", \"Excited\"]";

        // When
        Media media = Media.builder()
                .tconst(tconst)
                .titleType(titleType)
                .primaryTitle(primaryTitle)
                .year(year)
                .genres(genres)
                .numVotes(numVotes)
                .plotSummary(plotSummary)
                .posterUrl(posterUrl)
                .predictedEmotions(predictedEmotions)
                .build();

        // Then
        assertNotNull(media);
        assertEquals(tconst, media.getTconst());
        assertEquals(titleType, media.getTitleType());
        assertEquals(primaryTitle, media.getPrimaryTitle());
        assertEquals(year, media.getYear());
        assertEquals(genres, media.getGenres());
        assertEquals(numVotes, media.getNumVotes());
        assertEquals(plotSummary, media.getPlotSummary());
        assertEquals(posterUrl, media.getPosterUrl());
        assertEquals(predictedEmotions, media.getPredictedEmotions());
    }

    @Test
    void testMediaBuilderWithNullValues() {
        // When
        Media media = Media.builder().build();

        // Then
        assertNotNull(media);
        assertNull(media.getTconst());
        assertNull(media.getTitleType());
        assertNull(media.getPrimaryTitle());
        assertNull(media.getYear());
        assertNull(media.getGenres());
        assertNull(media.getNumVotes());
        assertNull(media.getPlotSummary());
        assertNull(media.getPosterUrl());
        assertNull(media.getPredictedEmotions());
    }

    @Test
    void testMediaBuilderWithEmptyStrings() {
        // Given
        String tconst = "";
        String titleType = "";
        String primaryTitle = "";
        String genres = "";
        String plotSummary = "";
        String posterUrl = "";
        String predictedEmotions = "";

        // When
        Media media = Media.builder()
                .tconst(tconst)
                .titleType(titleType)
                .primaryTitle(primaryTitle)
                .genres(genres)
                .plotSummary(plotSummary)
                .posterUrl(posterUrl)
                .predictedEmotions(predictedEmotions)
                .build();

        // Then
        assertNotNull(media);
        assertEquals("", media.getTconst());
        assertEquals("", media.getTitleType());
        assertEquals("", media.getPrimaryTitle());
        assertEquals("", media.getGenres());
        assertEquals("", media.getPlotSummary());
        assertEquals("", media.getPosterUrl());
        assertEquals("", media.getPredictedEmotions());
    }

    @Test
    void testMediaBuilderWithSpecialCharacters() {
        // Given
        String tconst = "tt0000001";
        String titleType = "movie";
        String primaryTitle = "Movie with Special Chars: !@#$%^&*()";
        String genres = "[\"Action\", \"Adventure\"]";
        String plotSummary = "Plot with special chars: !@#$%^&*()";
        String posterUrl = "poster.jpg";
        String predictedEmotions = "[\"Happy\", \"Excited\"]";

        // When
        Media media = Media.builder()
                .tconst(tconst)
                .titleType(titleType)
                .primaryTitle(primaryTitle)
                .genres(genres)
                .plotSummary(plotSummary)
                .posterUrl(posterUrl)
                .predictedEmotions(predictedEmotions)
                .build();

        // Then
        assertNotNull(media);
        assertEquals(primaryTitle, media.getPrimaryTitle());
        assertEquals(plotSummary, media.getPlotSummary());
    }

    @Test
    void testMediaSetters() {
        // Given
        Media media = Media.builder().build();
        String tconst = "tt0000001";
        String titleType = "movie";
        String primaryTitle = "Test Movie";
        Integer year = 2020;
        String genres = "[\"Action\"]";
        Integer numVotes = 1000;
        String plotSummary = "plot";
        String posterUrl = "poster.jpg";
        String predictedEmotions = "[\"Happy\"]";

        // When
        media.setTconst(tconst);
        media.setTitleType(titleType);
        media.setPrimaryTitle(primaryTitle);
        media.setYear(year);
        media.setGenres(genres);
        media.setNumVotes(numVotes);
        media.setPlotSummary(plotSummary);
        media.setPosterUrl(posterUrl);
        media.setPredictedEmotions(predictedEmotions);

        // Then
        assertEquals(tconst, media.getTconst());
        assertEquals(titleType, media.getTitleType());
        assertEquals(primaryTitle, media.getPrimaryTitle());
        assertEquals(year, media.getYear());
        assertEquals(genres, media.getGenres());
        assertEquals(numVotes, media.getNumVotes());
        assertEquals(plotSummary, media.getPlotSummary());
        assertEquals(posterUrl, media.getPosterUrl());
        assertEquals(predictedEmotions, media.getPredictedEmotions());
    }

    @Test
    void testMediaEquality() {
        // Given
        Media media1 = Media.builder()
                .tconst("tt0000001")
                .primaryTitle("Test Movie")
                .year(2020)
                .genres("[\"Action\"]")
                .numVotes(1000)
                .plotSummary("plot")
                .posterUrl("poster.jpg")
                .predictedEmotions("[\"Happy\"]")
                .build();

        Media media2 = Media.builder()
                .tconst("tt0000001")
                .primaryTitle("Test Movie")
                .year(2020)
                .genres("[\"Action\"]")
                .numVotes(1000)
                .plotSummary("plot")
                .posterUrl("poster.jpg")
                .predictedEmotions("[\"Happy\"]")
                .build();

        // Then
        // Since there's no @EqualsAndHashCode annotation, these use Object.equals()
        // which only compares object references, so they should NOT be equal
        assertNotEquals(media1, media2);
        assertNotEquals(media1.hashCode(), media2.hashCode());

        // But they should be equal to themselves
        assertEquals(media1, media1);
        assertEquals(media2, media2);
    }

    @Test
    void testMediaToString() {
        // Given
        Media media = Media.builder()
                .tconst("tt0000001")
                .primaryTitle("Test Movie")
                .year(2020)
                .genres("[\"Action\"]")
                .numVotes(1000)
                .plotSummary("plot")
                .posterUrl("poster.jpg")
                .predictedEmotions("[\"Happy\"]")
                .build();

        // When
        String result = media.toString();

        // Then
        assertNotNull(result);
        // toString should not be null, but we can't predict the exact format
        // since it uses the default Object.toString() implementation
    }

    @Test
    void testLikeIdBuilder() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";

        // When
        LikeId likeId = LikeId.builder()
                .userId(userId)
                .mediaId(mediaId)
                .build();

        // Then
        assertNotNull(likeId);
        assertEquals(userId, likeId.getUserId());
        assertEquals(mediaId, likeId.getMediaId());
    }

    @Test
    void testLikeIdWithNullValues() {
        // When
        LikeId likeId = LikeId.builder().build();

        // Then
        assertNotNull(likeId);
        assertNull(likeId.getUserId());
        assertNull(likeId.getMediaId());
    }

    @Test
    void testLikeIdSetters() {
        // Given
        LikeId likeId = LikeId.builder().build();
        Long userId = 1L;
        String mediaId = "tt0000001";

        // When
        likeId.setUserId(userId);
        likeId.setMediaId(mediaId);

        // Then
        assertEquals(userId, likeId.getUserId());
        assertEquals(mediaId, likeId.getMediaId());
    }

    @Test
    void testLikeIdEquality() {
        // Given
        LikeId id1 = LikeId.builder()
                .userId(1L)
                .mediaId("tt0000001")
                .build();

        LikeId id2 = LikeId.builder()
                .userId(1L)
                .mediaId("tt0000001")
                .build();

        // Then
        // Since there's no @EqualsAndHashCode annotation, these use Object.equals()
        // which only compares object references, so they should NOT be equal
        assertNotEquals(id1, id2);
        assertNotEquals(id1.hashCode(), id2.hashCode());

        // But they should be equal to themselves
        assertEquals(id1, id1);
        assertEquals(id2, id2);
    }

    @Test
    void testLikeIdToString() {
        // Given
        LikeId likeId = LikeId.builder()
                .userId(1L)
                .mediaId("tt0000001")
                .build();

        // When
        String result = likeId.toString();

        // Then
        assertNotNull(result);
        // toString should not be null, but we can't predict the exact format
        // since it uses the default Object.toString() implementation
    }

    @Test
    void testLikeBuilder() {
        // Given
        Long userId = 1L;
        String tconst = "tt0000001";
        LikeId likeId = new LikeId(userId, tconst);
        Instant createdAt = Instant.now();

        // When
        Like like = Like.builder()
                .id(likeId)
                .createdAt(createdAt)
                .build();

        // Then
        assertNotNull(like);
        assertEquals(likeId, like.getId());
        assertEquals(createdAt, like.getCreatedAt());
    }

    @Test
    void testLikeWithNullValues() {
        // When
        Like like = Like.builder().build();

        // Then
        assertNotNull(like);
        assertNull(like.getId());
        assertNull(like.getCreatedAt());
    }

    @Test
    void testLikeSetters() {
        // Given
        Like like = Like.builder().build();
        LikeId likeId = new LikeId(1L, "tt0000001");
        Instant createdAt = Instant.now();

        // When
        like.setId(likeId);
        like.setCreatedAt(createdAt);

        // Then
        assertEquals(likeId, like.getId());
        assertEquals(createdAt, like.getCreatedAt());
    }

    @Test
    void testLikeEquality() {
        // Given
        LikeId id1 = new LikeId(1L, "tt0000001");
        LikeId id2 = new LikeId(1L, "tt0000001");

        Like like1 = Like.builder()
                .id(id1)
                .createdAt(Instant.now())
                .build();

        Like like2 = Like.builder()
                .id(id2)
                .createdAt(like1.getCreatedAt())
                .build();

        // Then
        // Since there's no @EqualsAndHashCode annotation, these use Object.equals()
        // which only compares object references, so they should NOT be equal
        assertNotEquals(like1, like2);
        assertNotEquals(like1.hashCode(), like2.hashCode());

        // But they should be equal to themselves
        assertEquals(like1, like1);
        assertEquals(like2, like2);
    }

    @Test
    void testLikeToString() {
        // Given
        Like like = Like.builder()
                .id(new LikeId(1L, "tt0000001"))
                .createdAt(Instant.now())
                .build();

        // When
        String result = like.toString();

        // Then
        assertNotNull(result);
        // toString should not be null, but we can't predict the exact format
        // since it uses the default Object.toString() implementation
    }

    @Test
    void testWatchlistBuilder() {
        // Given
        Long userId = 1L;
        String tconst = "tt0000001";
        WatchlistId watchlistId = new WatchlistId(userId, tconst);
        Integer position = 1;
        Instant createdAt = Instant.now();

        // When
        Watchlist watchlist = Watchlist.builder()
                .id(watchlistId)
                .position(position)
                .createdAt(createdAt)
                .build();

        // Then
        assertNotNull(watchlist);
        assertEquals(watchlistId, watchlist.getId());
        assertEquals(position, watchlist.getPosition());
        assertEquals(createdAt, watchlist.getCreatedAt());
    }

    @Test
    void testWatchlistWithNullValues() {
        // When
        Watchlist watchlist = Watchlist.builder().build();

        // Then
        assertNotNull(watchlist);
        assertNull(watchlist.getId());
        assertNull(watchlist.getPosition());
        assertNull(watchlist.getCreatedAt());
    }

    @Test
    void testWatchlistSetters() {
        // Given
        Watchlist watchlist = Watchlist.builder().build();
        WatchlistId id = new WatchlistId(1L, "tt0000001");
        Integer position = 1;
        Instant createdAt = Instant.now();

        // When
        watchlist.setId(id);
        watchlist.setPosition(position);
        watchlist.setCreatedAt(createdAt);

        // Then
        assertEquals(id, watchlist.getId());
        assertEquals(position, watchlist.getPosition());
        assertEquals(createdAt, watchlist.getCreatedAt());
    }

    @Test
    void testWatchlistEquality() {
        // Given
        WatchlistId id1 = new WatchlistId(1L, "tt0000001");
        WatchlistId id2 = new WatchlistId(1L, "tt0000001");

        Watchlist watchlist1 = Watchlist.builder()
                .id(id1)
                .position(1)
                .createdAt(Instant.now())
                .build();

        Watchlist watchlist2 = Watchlist.builder()
                .id(id2)
                .position(1)
                .createdAt(watchlist1.getCreatedAt())
                .build();

        // Then
        // Since there's no @EqualsAndHashCode annotation, these use Object.equals()
        // which only compares object references, so they should NOT be equal
        assertNotEquals(watchlist1, watchlist2);
        assertNotEquals(watchlist1.hashCode(), watchlist2.hashCode());

        // But they should be equal to themselves
        assertEquals(watchlist1, watchlist1);
        assertEquals(watchlist2, watchlist2);
    }

    @Test
    void testWatchlistToString() {
        // Given
        Watchlist watchlist = Watchlist.builder()
                .id(new WatchlistId(1L, "tt0000001"))
                .position(1)
                .createdAt(Instant.now())
                .build();

        // When
        String result = watchlist.toString();

        // Then
        assertNotNull(result);
        // toString should not be null, but we can't predict the exact format
        // since it uses the default Object.toString() implementation
    }

    @Test
    void testWatchlistIdBuilder() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";

        // When
        WatchlistId watchlistId = WatchlistId.builder()
                .userId(userId)
                .mediaId(mediaId)
                .build();

        // Then
        assertNotNull(watchlistId);
        assertEquals(userId, watchlistId.getUserId());
        assertEquals(mediaId, watchlistId.getMediaId());
    }

    @Test
    void testWatchlistIdWithNullValues() {
        // When
        WatchlistId watchlistId = WatchlistId.builder().build();

        // Then
        assertNotNull(watchlistId);
        assertNull(watchlistId.getUserId());
        assertNull(watchlistId.getMediaId());
    }

    @Test
    void testWatchlistIdSetters() {
        // Given
        WatchlistId watchlistId = WatchlistId.builder().build();
        Long userId = 1L;
        String mediaId = "tt0000001";

        // When
        watchlistId.setUserId(userId);
        watchlistId.setMediaId(mediaId);

        // Then
        assertEquals(userId, watchlistId.getUserId());
        assertEquals(mediaId, watchlistId.getMediaId());
    }

    @Test
    void testWatchlistIdEquality() {
        // Given
        WatchlistId id1 = WatchlistId.builder()
                .userId(1L)
                .mediaId("tt0000001")
                .build();

        WatchlistId id2 = WatchlistId.builder()
                .userId(1L)
                .mediaId("tt0000001")
                .build();

        // Then
        // Since there's no @EqualsAndHashCode annotation, these use Object.equals()
        // which only compares object references, so they should NOT be equal
        assertNotEquals(id1, id2);
        assertNotEquals(id1.hashCode(), id2.hashCode());

        // But they should be equal to themselves
        assertEquals(id1, id1);
        assertEquals(id2, id2);
    }

    @Test
    void testWatchlistIdToString() {
        // Given
        WatchlistId watchlistId = WatchlistId.builder()
                .userId(1L)
                .mediaId("tt0000001")
                .build();

        // When
        String result = watchlistId.toString();

        // Then
        assertNotNull(result);
        // toString should not be null, but we can't predict the exact format
        // since it uses the default Object.toString() implementation
    }

    @Test
    void testModelEquality() {
        // Test that different types are not equal
        User user = User.builder().id(1L).build();
        Media media = Media.builder().tconst("tt0000001").build();

        assertNotEquals(user, media);
        assertNotEquals(user.hashCode(), media.hashCode());
    }

    @Test
    void testModelToString() {
        // Test that toString methods work for all models
        User user = User.builder().id(1L).email("test@example.com").build();
        Media media = Media.builder().tconst("tt0000001").primaryTitle("Test").build();
        Like like = Like.builder().id(new LikeId(1L, "tt0000001")).build();
        Watchlist watchlist = Watchlist.builder().id(new WatchlistId(1L, "tt0000001")).build();

        assertNotNull(user.toString());
        assertNotNull(media.toString());
        assertNotNull(like.toString());
        assertNotNull(watchlist.toString());
    }

    @Test
    void testModelHashCode() {
        // Test that hashCode methods work for all models
        User user = User.builder().id(1L).email("test@example.com").build();
        Media media = Media.builder().tconst("tt0000001").primaryTitle("Test").build();
        Like like = Like.builder().id(new LikeId(1L, "tt0000001")).build();
        Watchlist watchlist = Watchlist.builder().id(new WatchlistId(1L, "tt0000001")).build();

        assertNotEquals(0, user.hashCode());
        assertNotEquals(0, media.hashCode());
        assertNotEquals(0, like.hashCode());
        assertNotEquals(0, watchlist.hashCode());
    }

    @Test
    void testEmbeddableIdsEquality() {
        // Test that embeddable IDs work correctly
        LikeId likeId1 = new LikeId(1L, "tt0000001");
        LikeId likeId2 = new LikeId(1L, "tt0000001");
        LikeId likeId3 = new LikeId(2L, "tt0000001");

        // Since there's no @EqualsAndHashCode annotation, these use Object.equals()
        // which only compares object references, so they should NOT be equal
        assertNotEquals(likeId1, likeId2);
        assertNotEquals(likeId1.hashCode(), likeId2.hashCode());
        assertNotEquals(likeId1, likeId3);
        assertNotEquals(likeId1.hashCode(), likeId3.hashCode());

        // But they should be equal to themselves
        assertEquals(likeId1, likeId1);
        assertEquals(likeId2, likeId2);
        assertEquals(likeId3, likeId3);
    }

    @Test
    void testEmbeddableIdsWithDifferentTypes() {
        // Test that different embeddable ID types are not equal
        LikeId likeId = new LikeId(1L, "tt0000001");
        WatchlistId watchlistId = new WatchlistId(1L, "tt0000001");

        assertNotEquals(likeId, watchlistId);
        assertNotEquals(likeId.hashCode(), watchlistId.hashCode());
    }
}
