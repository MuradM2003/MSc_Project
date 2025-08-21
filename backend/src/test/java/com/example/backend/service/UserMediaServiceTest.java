package com.example.backend.service;

import com.example.backend.dto.LikeViewDTO;
import com.example.backend.dto.WatchlistViewDTO;
import com.example.backend.model.Like;
import com.example.backend.model.LikeId;
import com.example.backend.model.Media;
import com.example.backend.model.User;
import com.example.backend.model.Watchlist;
import com.example.backend.model.WatchlistId;
import com.example.backend.repository.LikeRepository;
import com.example.backend.repository.MediaRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.WatchlistRepository;
import com.example.backend.util.AuthUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserMediaServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private LikeRepository likeRepository;

    @Mock
    private WatchlistRepository watchlistRepository;

    private UserMediaService userMediaService;
    private MockedStatic<AuthUser> mockedAuthUser;

    @BeforeEach
    void setUp() {
        userMediaService = new UserMediaService(userRepository, mediaRepository, likeRepository, watchlistRepository);
        mockedAuthUser = mockStatic(AuthUser.class);
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        if (mockedAuthUser != null) {
            mockedAuthUser.close();
        }
    }

    @Test
    void testListLikesView() {
        // Given
        Long userId = 1L;
        User user = User.builder().id(userId).build();
        Media media1 = Media.builder().tconst("tt0000001").primaryTitle("Movie 1").build();
        Media media2 = Media.builder().tconst("tt0000002").primaryTitle("Movie 2").build();
        
        Like like1 = Like.builder().id(new LikeId(userId, "tt0000001")).user(user).media(media1).createdAt(Instant.now()).build();
        Like like2 = Like.builder().id(new LikeId(userId, "tt0000002")).user(user).media(media2).createdAt(Instant.now()).build();
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(likeRepository.findWithMediaByUserId(userId)).thenReturn(Arrays.asList(like1, like2));

        // When
        List<LikeViewDTO> result = userMediaService.listLikesView();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("tt0000001", result.get(0).media().tconst());
        assertEquals("tt0000002", result.get(1).media().tconst());
        
        verify(likeRepository).findWithMediaByUserId(userId);
    }

    @Test
    void testListLikesViewWithUserNotFound() {
        // Given
        Long userId = 999L;
        mockedAuthUser.when(AuthUser::id).thenReturn(null);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            userMediaService.listLikesView();
        });
        
        verify(likeRepository, never()).findWithMediaByUserId(any());
    }

    @Test
    void testListLikesViewWithNoLikes() {
        // Given
        Long userId = 1L;
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(likeRepository.findWithMediaByUserId(userId)).thenReturn(Collections.emptyList());

        // When
        List<LikeViewDTO> result = userMediaService.listLikesView();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(likeRepository).findWithMediaByUserId(userId);
    }

    @Test
    void testListLikesViewWithMediaNotFound() {
        // Given
        Long userId = 1L;
        User user = User.builder().id(userId).build();
        Media media1 = Media.builder().tconst("tt0000001").primaryTitle("Movie 1").build();
        
        Like like1 = Like.builder().id(new LikeId(userId, "tt0000001")).user(user).media(media1).createdAt(Instant.now()).build();
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(likeRepository.findWithMediaByUserId(userId)).thenReturn(Arrays.asList(like1));

        // When
        List<LikeViewDTO> result = userMediaService.listLikesView();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("tt0000001", result.get(0).media().tconst());
        
        verify(likeRepository).findWithMediaByUserId(userId);
    }

    @Test
    void testListWatchlistView() {
        // Given
        Long userId = 1L;
        User user = User.builder().id(userId).build();
        Media media1 = Media.builder().tconst("tt0000001").primaryTitle("Movie 1").build();
        Media media2 = Media.builder().tconst("tt0000002").primaryTitle("Movie 2").build();
        
        Watchlist watchlist1 = Watchlist.builder()
            .id(new WatchlistId(userId, "tt0000001"))
            .user(user)
            .media(media1)
            .position(1)
            .createdAt(Instant.now())
            .build();
        Watchlist watchlist2 = Watchlist.builder()
            .id(new WatchlistId(userId, "tt0000002"))
            .user(user)
            .media(media2)
            .position(2)
            .createdAt(Instant.now())
            .build();
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(watchlistRepository.findWithMediaByUserIdOrderByPositionAsc(userId)).thenReturn(Arrays.asList(watchlist1, watchlist2));

        // When
        List<WatchlistViewDTO> result = userMediaService.listWatchlistView();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("tt0000001", result.get(0).media().tconst());
        assertEquals(1, result.get(0).position());
        assertEquals("tt0000002", result.get(1).media().tconst());
        assertEquals(2, result.get(1).position());
        
        verify(watchlistRepository).findWithMediaByUserIdOrderByPositionAsc(userId);
    }

    @Test
    void testListWatchlistViewWithUserNotFound() {
        // Given
        Long userId = 999L;
        mockedAuthUser.when(AuthUser::id).thenReturn(null);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            userMediaService.listWatchlistView();
        });
        
        verify(watchlistRepository, never()).findWithMediaByUserIdOrderByPositionAsc(any());
    }

    @Test
    void testListWatchlistViewWithNoItems() {
        // Given
        Long userId = 1L;
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(watchlistRepository.findWithMediaByUserIdOrderByPositionAsc(userId)).thenReturn(Collections.emptyList());

        // When
        List<WatchlistViewDTO> result = userMediaService.listWatchlistView();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(watchlistRepository).findWithMediaByUserIdOrderByPositionAsc(userId);
    }

    @Test
    void testListWatchlistViewWithMediaNotFound() {
        // Given
        Long userId = 1L;
        User user = User.builder().id(userId).build();
        Media media = Media.builder().tconst("tt0000001").primaryTitle("Movie 1").build();
        
        Watchlist watchlist1 = Watchlist.builder()
                .id(new WatchlistId(userId, "tt0000001"))
                .user(user)
                .media(media)
                .position(1)
                .createdAt(Instant.now())
                .build();
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(watchlistRepository.findWithMediaByUserIdOrderByPositionAsc(userId)).thenReturn(Arrays.asList(watchlist1));

        // When
        List<WatchlistViewDTO> result = userMediaService.listWatchlistView();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("tt0000001", result.get(0).media().tconst());
        assertEquals(1, result.get(0).position());
        
        verify(watchlistRepository).findWithMediaByUserIdOrderByPositionAsc(userId);
    }

    @Test
    void testLikeWithNewLike() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";
        User user = User.builder().id(userId).build();
        Media media = Media.builder().tconst(mediaId).primaryTitle("Movie 1").build();
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(mediaRepository.findById(mediaId)).thenReturn(Optional.of(media));
        when(likeRepository.existsById(any(LikeId.class))).thenReturn(false);

        // When
        userMediaService.like(mediaId);

        // Then
        verify(likeRepository).existsById(any(LikeId.class));
        verify(likeRepository).save(any(Like.class));
    }

    @Test
    void testLikeWithExistingLike() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";
        User user = User.builder().id(userId).build();
        Media media = Media.builder().tconst(mediaId).primaryTitle("Movie 1").build();
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(mediaRepository.findById(mediaId)).thenReturn(Optional.of(media));
        when(likeRepository.existsById(any(LikeId.class))).thenReturn(true);

        // When
        userMediaService.like(mediaId);

        // Then
        verify(likeRepository).existsById(any(LikeId.class));
        verify(likeRepository, never()).save(any(Like.class));
    }

    @Test
    void testLikeWithUserNotFound() {
        // Given
        Long userId = 999L;
        String mediaId = "tt0000001";
        mockedAuthUser.when(AuthUser::id).thenReturn(null);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            userMediaService.like(mediaId);
        });
        
        verify(likeRepository, never()).existsById(any());
    }

    @Test
    void testLikeWithMediaNotFound() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(mediaRepository.findById(mediaId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(java.util.NoSuchElementException.class, () -> {
            userMediaService.like(mediaId);
        });
        
        verify(mediaRepository).findById(mediaId);
        verify(likeRepository, never()).existsById(any());
    }

    @Test
    void testAddToWatchlistWithNewItem() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";
        User user = User.builder().id(userId).build();
        Media media = Media.builder().tconst(mediaId).primaryTitle("Movie 1").build();
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(mediaRepository.findById(mediaId)).thenReturn(Optional.of(media));
        when(watchlistRepository.existsByIdUserIdAndIdMediaId(userId, mediaId)).thenReturn(false);
        when(watchlistRepository.countByIdUserId(userId)).thenReturn(0);

        // When
        userMediaService.addToWatchlist(mediaId);

        // Then
        verify(watchlistRepository).existsByIdUserIdAndIdMediaId(userId, mediaId);
        verify(watchlistRepository).save(any(Watchlist.class));
    }

    @Test
    void testAddToWatchlistWithExistingItem() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(watchlistRepository.existsByIdUserIdAndIdMediaId(userId, mediaId)).thenReturn(true);

        // When
        userMediaService.addToWatchlist(mediaId);

        // Then
        verify(watchlistRepository).existsByIdUserIdAndIdMediaId(userId, mediaId);
        verify(watchlistRepository, never()).save(any(Watchlist.class));
    }

    @Test
    void testAddToWatchlistWithUserNotFound() {
        // Given
        Long userId = 999L;
        String mediaId = "tt0000001";
        mockedAuthUser.when(AuthUser::id).thenReturn(null);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            userMediaService.addToWatchlist(mediaId);
        });
        
        verify(watchlistRepository, never()).existsByIdUserIdAndIdMediaId(any(), any());
    }

    @Test
    void testAddToWatchlistWithMediaNotFound() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(watchlistRepository.existsByIdUserIdAndIdMediaId(userId, mediaId)).thenReturn(false);
        when(mediaRepository.findById(mediaId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(java.util.NoSuchElementException.class, () -> {
            userMediaService.addToWatchlist(mediaId);
        });
        
        verify(watchlistRepository).existsByIdUserIdAndIdMediaId(userId, mediaId);
        verify(mediaRepository).findById(mediaId);
        verify(watchlistRepository, never()).save(any(Watchlist.class));
    }

    @Test
    void testRemoveFromWatchlistWithValidData() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";
        User user = User.builder().id(userId).build();
        Watchlist watchlistItem = Watchlist.builder()
                .id(new WatchlistId(userId, mediaId))
                .user(user)
                .media(Media.builder().tconst(mediaId).build())
                .position(1)
                .createdAt(Instant.now())
                .build();
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(watchlistRepository.findByIdUserIdOrderByPositionAsc(userId)).thenReturn(Arrays.asList(watchlistItem));

        // When
        userMediaService.removeFromWatchlist(mediaId);

        // Then
        verify(watchlistRepository).deleteById(any(WatchlistId.class));
        verify(watchlistRepository).findByIdUserIdOrderByPositionAsc(userId);
        verify(watchlistRepository).saveAll(anyList());
    }

    @Test
    void testRemoveFromWatchlistWithUserNotFound() {
        // Given
        Long userId = 999L;
        String mediaId = "tt0000001";
        mockedAuthUser.when(AuthUser::id).thenReturn(null);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            userMediaService.removeFromWatchlist(mediaId);
        });
        
        verify(userRepository, never()).findById(any());
        verify(watchlistRepository, never()).deleteById(any());
    }

    @Test
    void testRemoveFromWatchlistWithNoItems() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";
        User user = User.builder().id(userId).build();
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(watchlistRepository.findByIdUserIdOrderByPositionAsc(userId)).thenReturn(Collections.emptyList());

        // When
        userMediaService.removeFromWatchlist(mediaId);

        // Then
        verify(watchlistRepository).deleteById(any(WatchlistId.class));
        verify(watchlistRepository).findByIdUserIdOrderByPositionAsc(userId);
        verify(watchlistRepository).saveAll(anyList());
    }

    @Test
    void testRemoveFromWatchlistWithMultipleItems() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";
        User user = User.builder().id(userId).build();
        Watchlist item1 = Watchlist.builder()
                .id(new WatchlistId(userId, "tt0000001"))
                .user(user)
                .media(Media.builder().tconst("tt0000001").build())
                .position(1)
                .createdAt(Instant.now())
                .build();
        Watchlist item2 = Watchlist.builder()
                .id(new WatchlistId(userId, "tt0000002"))
                .user(user)
                .media(Media.builder().tconst("tt0000002").build())
                .position(2)
                .createdAt(Instant.now())
                .build();
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(watchlistRepository.findByIdUserIdOrderByPositionAsc(userId)).thenReturn(Arrays.asList(item1, item2));

        // When
        userMediaService.removeFromWatchlist(mediaId);

        // Then
        verify(watchlistRepository).deleteById(any(WatchlistId.class));
        verify(watchlistRepository).findByIdUserIdOrderByPositionAsc(userId);
        verify(watchlistRepository).saveAll(anyList());
    }

    @Test
    void testReorderWatchlistWithValidData() {
        // Given
        Long userId = 1L;
        List<String> mediaIds = Arrays.asList("tt0000002", "tt0000001", "tt0000003");
        User user = User.builder().id(userId).build();
        Watchlist item1 = Watchlist.builder()
                .id(new WatchlistId(userId, "tt0000001"))
                .user(user)
                .media(Media.builder().tconst("tt0000001").build())
                .position(1)
                .createdAt(Instant.now())
                .build();
        Watchlist item2 = Watchlist.builder()
                .id(new WatchlistId(userId, "tt0000002"))
                .user(user)
                .media(Media.builder().tconst("tt0000002").build())
                .position(2)
                .createdAt(Instant.now())
                .build();
        Watchlist item3 = Watchlist.builder()
                .id(new WatchlistId(userId, "tt0000003"))
                .user(user)
                .media(Media.builder().tconst("tt0000003").build())
                .position(3)
                .createdAt(Instant.now())
                .build();
        
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);
        when(watchlistRepository.findByIdUserIdOrderByPositionAsc(userId)).thenReturn(Arrays.asList(item1, item2, item3));

        // When
        userMediaService.reorderWatchlist(mediaIds);

        // Then
        verify(watchlistRepository).findByIdUserIdOrderByPositionAsc(userId);
        verify(watchlistRepository, times(2)).saveAll(anyList());
        verify(watchlistRepository).flush();
    }

    @Test
    void testReorderWatchlistWithEmptyList() {
        // Given
        Long userId = 1L;
        List<String> mediaIds = Collections.emptyList();
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            userMediaService.reorderWatchlist(mediaIds);
        });
        
        verify(watchlistRepository, never()).findByIdUserIdOrderByPositionAsc(any());
    }

    @Test
    void testReorderWatchlistWithNullList() {
        // Given
        Long userId = 1L;
        List<String> mediaIds = null;
        mockedAuthUser.when(AuthUser::id).thenReturn(userId);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            userMediaService.reorderWatchlist(mediaIds);
        });
        
        verify(watchlistRepository, never()).findByIdUserIdOrderByPositionAsc(any());
    }

    @Test
    void testConstructor() {
        // When & Then
        assertDoesNotThrow(() -> new UserMediaService(userRepository, mediaRepository, likeRepository, watchlistRepository));
        assertNotNull(userMediaService);
    }
}
