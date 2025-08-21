package com.example.backend.model;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ModelsIntegrationTest {

    @Test
    void testUserModelIntegration() {
        // Test User model with all methods
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setUsername("Test User");
        user.setGoogleId("google123");
        user.setCreatedAt(Instant.now());

        assertEquals(1L, user.getId());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("Test User", user.getUsername());
        assertEquals("google123", user.getGoogleId());
        assertNotNull(user.getCreatedAt());

        // Test builder pattern
        User builtUser = User.builder()
                .id(2L)
                .email("built@example.com")
                .username("Built User")
                .googleId("google456")
                .createdAt(Instant.now())
                .build();

        assertEquals(2L, builtUser.getId());
        assertEquals("built@example.com", builtUser.getEmail());
        assertEquals("Built User", builtUser.getUsername());
        assertEquals("google456", builtUser.getGoogleId());
        assertNotNull(builtUser.getCreatedAt());
    }

    @Test
    void testMediaModelIntegration() {
        // Test Media model with all methods
        Media media = new Media();
        media.setTconst("tt0000001");
        media.setTitleType("movie");
        media.setPrimaryTitle("Test Movie");
        media.setYear(2020);
        media.setGenres("[\"Action\"]");
        media.setNumVotes(1000);
        media.setPlotSummary("A test movie plot");
        media.setPosterUrl("poster.jpg");
        media.setPredictedEmotions("[\"Happy\"]");

        assertEquals("tt0000001", media.getTconst());
        assertEquals("movie", media.getTitleType());
        assertEquals("Test Movie", media.getPrimaryTitle());
        assertEquals(2020, media.getYear());
        assertEquals("[\"Action\"]", media.getGenres());
        assertEquals(1000, media.getNumVotes());
        assertEquals("A test movie plot", media.getPlotSummary());
        assertEquals("poster.jpg", media.getPosterUrl());
        assertEquals("[\"Happy\"]", media.getPredictedEmotions());

        // Test builder pattern
        Media builtMedia = Media.builder()
                .tconst("tt0000002")
                .titleType("tvSeries")
                .primaryTitle("Test TV Series")
                .year(2021)
                .genres("[\"Drama\"]")
                .numVotes(2000)
                .plotSummary("A test TV series plot")
                .posterUrl("series_poster.jpg")
                .predictedEmotions("[\"Excited\"]")
                .build();

        assertEquals("tt0000002", builtMedia.getTconst());
        assertEquals("tvSeries", builtMedia.getTitleType());
        assertEquals("Test TV Series", builtMedia.getPrimaryTitle());
        assertEquals(2021, builtMedia.getYear());
        assertEquals("[\"Drama\"]", builtMedia.getGenres());
        assertEquals(2000, builtMedia.getNumVotes());
        assertEquals("A test TV series plot", builtMedia.getPlotSummary());
        assertEquals("series_poster.jpg", builtMedia.getPosterUrl());
        assertEquals("[\"Excited\"]", builtMedia.getPredictedEmotions());
    }

    @Test
    void testLikeModelIntegration() {
        // Test LikeId
        LikeId likeId = new LikeId(1L, "tt0000001");
        assertEquals(1L, likeId.getUserId());
        assertEquals("tt0000001", likeId.getMediaId());

        // Test Like model
        Like like = new Like();
        like.setId(likeId);
        like.setCreatedAt(Instant.now());

        assertEquals(likeId, like.getId());
        assertNotNull(like.getCreatedAt());

        // Test builder pattern
        Like builtLike = Like.builder()
                .id(new LikeId(2L, "tt0000002"))
                .createdAt(Instant.now())
                .build();

        assertEquals(2L, builtLike.getId().getUserId());
        assertEquals("tt0000002", builtLike.getId().getMediaId());
        assertNotNull(builtLike.getCreatedAt());
    }

    @Test
    void testWatchlistModelIntegration() {
        // Test WatchlistId
        WatchlistId watchlistId = new WatchlistId(1L, "tt0000001");
        assertEquals(1L, watchlistId.getUserId());
        assertEquals("tt0000001", watchlistId.getMediaId());

        // Test Watchlist model
        Watchlist watchlist = new Watchlist();
        watchlist.setId(watchlistId);
        watchlist.setPosition(1);
        watchlist.setCreatedAt(Instant.now());

        assertEquals(watchlistId, watchlist.getId());
        assertEquals(1, watchlist.getPosition());
        assertNotNull(watchlist.getCreatedAt());

        // Test builder pattern
        Watchlist builtWatchlist = Watchlist.builder()
                .id(new WatchlistId(2L, "tt0000002"))
                .position(2)
                .createdAt(Instant.now())
                .build();

        assertEquals(2L, builtWatchlist.getId().getUserId());
        assertEquals("tt0000002", builtWatchlist.getId().getMediaId());
        assertEquals(2, builtWatchlist.getPosition());
        assertNotNull(builtWatchlist.getCreatedAt());
    }

    @Test
    void testModelRelationships() {
        // Test relationships between models
        User user = User.builder()
                .id(1L)
                .email("test@example.com")
                .username("Test User")
                .googleId("google123")
                .createdAt(Instant.now())
                .build();

        Media media = Media.builder()
                .tconst("tt0000001")
                .primaryTitle("Test Movie")
                .year(2020)
                .build();

        Like like = Like.builder()
                .id(new LikeId(user.getId(), media.getTconst()))
                .createdAt(Instant.now())
                .build();

        Watchlist watchlist = Watchlist.builder()
                .id(new WatchlistId(user.getId(), media.getTconst()))
                .position(1)
                .createdAt(Instant.now())
                .build();

        // Verify relationships
        assertEquals(user.getId(), like.getId().getUserId());
        assertEquals(media.getTconst(), like.getId().getMediaId());
        assertEquals(user.getId(), watchlist.getId().getUserId());
        assertEquals(media.getTconst(), watchlist.getId().getMediaId());
    }

    @Test
    void testModelEdgeCases() {
        // Test edge cases and boundary conditions
        
        // User with null values
        User nullUser = new User();
        assertNull(nullUser.getId());
        assertNull(nullUser.getEmail());
        assertNull(nullUser.getUsername());
        assertNull(nullUser.getGoogleId());
        assertNull(nullUser.getCreatedAt());

        // Media with null values
        Media nullMedia = new Media();
        assertNull(nullMedia.getTconst());
        assertNull(nullMedia.getTitleType());
        assertNull(nullMedia.getPrimaryTitle());
        assertNull(nullMedia.getYear());
        assertNull(nullMedia.getGenres());
        assertNull(nullMedia.getNumVotes());
        assertNull(nullMedia.getPlotSummary());
        assertNull(nullMedia.getPosterUrl());
        assertNull(nullMedia.getPredictedEmotions());

        // Like with null values
        Like nullLike = new Like();
        assertNull(nullLike.getId());
        assertNull(nullLike.getCreatedAt());

        // Watchlist with null values
        Watchlist nullWatchlist = new Watchlist();
        assertNull(nullWatchlist.getId());
        assertNull(nullWatchlist.getPosition());
        assertNull(nullWatchlist.getCreatedAt());
    }

    @Test
    void testModelToStringMethods() {
        // Test toString methods for all models
        User user = User.builder()
                .id(1L)
                .email("test@example.com")
                .username("Test User")
                .build();

        Media media = Media.builder()
                .tconst("tt0000001")
                .primaryTitle("Test Movie")
                .build();

        Like like = Like.builder()
                .id(new LikeId(1L, "tt0000001"))
                .build();

        Watchlist watchlist = Watchlist.builder()
                .id(new WatchlistId(1L, "tt0000001"))
                .build();

        // Verify toString methods work and return non-null values
        assertNotNull(user.toString());
        assertNotNull(media.toString());
        assertNotNull(like.toString());
        assertNotNull(watchlist.toString());

        // Verify toString methods return non-empty strings
        assertFalse(user.toString().isEmpty());
        assertFalse(media.toString().isEmpty());
        assertFalse(like.toString().isEmpty());
        assertFalse(watchlist.toString().isEmpty());
    }

    @Test
    void testModelHashCodeMethods() {
        // Test hashCode methods for all models
        User user1 = User.builder().id(1L).build();
        User user2 = User.builder().id(2L).build();

        Media media1 = Media.builder().tconst("tt0000001").build();
        Media media2 = Media.builder().tconst("tt0000002").build();

        Like like1 = Like.builder().id(new LikeId(1L, "tt0000001")).build();
        Like like2 = Like.builder().id(new LikeId(2L, "tt0000002")).build();

        Watchlist watchlist1 = Watchlist.builder().id(new WatchlistId(1L, "tt0000001")).build();
        Watchlist watchlist2 = Watchlist.builder().id(new WatchlistId(2L, "tt0000002")).build();

        // Verify hashCode methods work and return non-zero values
        assertNotEquals(0, user1.hashCode());
        assertNotEquals(0, user2.hashCode());
        assertNotEquals(0, media1.hashCode());
        assertNotEquals(0, media2.hashCode());
        assertNotEquals(0, like1.hashCode());
        assertNotEquals(0, like2.hashCode());
        assertNotEquals(0, watchlist1.hashCode());
        assertNotEquals(0, watchlist2.hashCode());

        // Verify different objects have different hashCodes
        assertNotEquals(user1.hashCode(), user2.hashCode());
        assertNotEquals(media1.hashCode(), media2.hashCode());
        assertNotEquals(like1.hashCode(), like2.hashCode());
        assertNotEquals(watchlist1.hashCode(), watchlist2.hashCode());
    }
}
