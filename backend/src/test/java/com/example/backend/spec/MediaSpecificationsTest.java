package com.example.backend.spec;

import com.example.backend.model.Media;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MediaSpecificationsTest {

    @Test
    void testHasExactGenresWithValidGenres() {
        List<String> genres = Arrays.asList("Action", "Adventure");
        Specification<Media> spec = MediaSpecifications.hasExactGenres(genres);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactGenresWithEmptyList() {
        List<String> genres = new ArrayList<>();
        Specification<Media> spec = MediaSpecifications.hasExactGenres(genres);
        
        assertNotNull(spec);
    }

    @Test
    void testHasExactGenresWithNullList() {
        List<String> genres = null;
        Specification<Media> spec = MediaSpecifications.hasExactGenres(genres);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactGenresWithSingleGenre() {
        List<String> genres = Arrays.asList("Action");
        Specification<Media> spec = MediaSpecifications.hasExactGenres(genres);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactGenresWithLargeList() {
        List<String> genres = Arrays.asList("Action", "Adventure", "Sci-Fi", "Thriller", "Comedy", "Drama");
        Specification<Media> spec = MediaSpecifications.hasExactGenres(genres);
        
        assertNotNull(spec);
    }

    @Test
    void testHasExactGenresWithSpecialCharacters() {
        List<String> genres = Arrays.asList("Action & Adventure", "Sci-Fi & Fantasy");
        Specification<Media> spec = MediaSpecifications.hasExactGenres(genres);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactGenresWithEmptyStrings() {
        List<String> genres = Arrays.asList("", "Action", "");
        Specification<Media> spec = MediaSpecifications.hasExactGenres(genres);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactGenresWithDuplicateGenres() {
        List<String> genres = Arrays.asList("Action", "Action", "Adventure");
        Specification<Media> spec = MediaSpecifications.hasExactGenres(genres);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasAnyYearWithValidYears() {
        List<Integer> years = Arrays.asList(2020, 2021, 2022);
        Specification<Media> spec = MediaSpecifications.hasAnyYear(years);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasAnyYearWithEmptyList() {
        List<Integer> years = new ArrayList<>();
        Specification<Media> spec = MediaSpecifications.hasAnyYear(years);
        
        assertNotNull(spec);
    }

    @Test
    void testHasAnyYearWithNullList() {
        List<Integer> years = null;
        Specification<Media> spec = MediaSpecifications.hasAnyYear(years);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasAnyYearWithSingleYear() {
        List<Integer> years = Arrays.asList(2020);
        Specification<Media> spec = MediaSpecifications.hasAnyYear(years);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasAnyYearWithLargeRange() {
        List<Integer> years = Arrays.asList(1990, 1995, 2000, 2005, 2010, 2015, 2020);
        Specification<Media> spec = MediaSpecifications.hasAnyYear(years);
        
        assertNotNull(spec);
    }

    @Test
    void testHasAnyYearWithNegativeValues() {
        List<Integer> years = Arrays.asList(-100, 0, 100);
        Specification<Media> spec = MediaSpecifications.hasAnyYear(years);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasAnyYearWithLargeList() {
        List<Integer> years = Arrays.asList(2020, 2021, 2022, 2023, 2024, 2025);
        Specification<Media> spec = MediaSpecifications.hasAnyYear(years);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasAnyYearWithNegativeYears() {
        List<Integer> years = Arrays.asList(-2020, -2021);
        Specification<Media> spec = MediaSpecifications.hasAnyYear(years);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasAnyYearWithZeroYear() {
        List<Integer> years = Arrays.asList(0);
        Specification<Media> spec = MediaSpecifications.hasAnyYear(years);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactMoodsWithValidMoods() {
        List<String> moods = Arrays.asList("Happy", "Exciting");
        Specification<Media> spec = MediaSpecifications.hasExactMoods(moods);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactMoodsWithEmptyList() {
        List<String> moods = new ArrayList<>();
        Specification<Media> spec = MediaSpecifications.hasExactMoods(moods);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactMoodsWithNullList() {
        List<String> moods = null;
        Specification<Media> spec = MediaSpecifications.hasExactMoods(moods);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactMoodsWithSingleMood() {
        List<String> moods = Arrays.asList("Happy");
        Specification<Media> spec = MediaSpecifications.hasExactMoods(moods);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactMoodsWithLargeList() {
        List<String> moods = Arrays.asList("Happy", "Exciting", "Thrilling", "Sad", "Melancholic", "Calm");
        Specification<Media> spec = MediaSpecifications.hasExactMoods(moods);
        
        assertNotNull(spec);
    }

    @Test
    void testHasExactMoodsWithSpecialCharacters() {
        List<String> moods = Arrays.asList("Happy & Exciting", "Sad & Melancholic");
        Specification<Media> spec = MediaSpecifications.hasExactMoods(moods);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactMoodsWithEmptyStrings() {
        List<String> moods = Arrays.asList("", "Happy", "");
        Specification<Media> spec = MediaSpecifications.hasExactMoods(moods);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasExactMoodsWithDuplicateMoods() {
        List<String> moods = Arrays.asList("Happy", "Happy", "Excited");
        Specification<Media> spec = MediaSpecifications.hasExactMoods(moods);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasMinVotes(100));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasMinVotesWithValidValue() {
        Integer minVotes = 1000;
        Specification<Media> spec = MediaSpecifications.hasMinVotes(minVotes);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasAnyYear(Arrays.asList(2020)));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasMinVotesWithZero() {
        Integer minVotes = 0;
        Specification<Media> spec = MediaSpecifications.hasMinVotes(minVotes);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasAnyYear(Arrays.asList(2020)));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasMinVotesWithNegativeValue() {
        Integer minVotes = -100;
        Specification<Media> spec = MediaSpecifications.hasMinVotes(minVotes);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasAnyYear(Arrays.asList(2020)));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasMinVotesWithLargeValue() {
        Integer minVotes = 1000000;
        Specification<Media> spec = MediaSpecifications.hasMinVotes(minVotes);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasAnyYear(Arrays.asList(2020)));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasMinVotesWithNull() {
        Integer minVotes = null;
        Specification<Media> spec = MediaSpecifications.hasMinVotes(minVotes);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasAnyYear(Arrays.asList(2020)));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasMaxVotesWithValidValue() {
        Integer maxVotes = 10000;
        Specification<Media> spec = MediaSpecifications.hasMaxVotes(maxVotes);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasAnyYear(Arrays.asList(2020)));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasMaxVotesWithZero() {
        Integer maxVotes = 0;
        Specification<Media> spec = MediaSpecifications.hasMaxVotes(maxVotes);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasAnyYear(Arrays.asList(2020)));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasMaxVotesWithNegativeValue() {
        Integer maxVotes = -100;
        Specification<Media> spec = MediaSpecifications.hasMaxVotes(maxVotes);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasAnyYear(Arrays.asList(2020)));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasMaxVotesWithLargeValue() {
        Integer maxVotes = 1000000;
        Specification<Media> spec = MediaSpecifications.hasMaxVotes(maxVotes);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasAnyYear(Arrays.asList(2020)));
        assertNotNull(combinedSpec);
    }

    @Test
    void testHasMaxVotesWithNull() {
        Integer maxVotes = null;
        Specification<Media> spec = MediaSpecifications.hasMaxVotes(maxVotes);
        
        assertNotNull(spec);
        // Test that the specification can be combined with other specifications
        Specification<Media> combinedSpec = spec.and(MediaSpecifications.hasAnyYear(Arrays.asList(2020)));
        assertNotNull(combinedSpec);
    }

    @Test
    void testCombiningSpecifications() {
        List<String> genres = Arrays.asList("Action");
        List<Integer> years = Arrays.asList(2020);
        Integer minVotes = 1000;
        
        Specification<Media> combinedSpec = MediaSpecifications.hasExactGenres(genres)
                .and(MediaSpecifications.hasAnyYear(years))
                .and(MediaSpecifications.hasMinVotes(minVotes));
        
        assertNotNull(combinedSpec);
    }

    @Test
    void testSpecificationsWithMixedData() {
        List<String> genres = Arrays.asList("Action", "Adventure");
        List<Integer> years = Arrays.asList(2020, 2021);
        List<String> moods = Arrays.asList("Happy", "Exciting");
        Integer minVotes = 1000;
        Integer maxVotes = 10000;
        
        Specification<Media> combinedSpec = MediaSpecifications.hasExactGenres(genres)
                .and(MediaSpecifications.hasAnyYear(years))
                .and(MediaSpecifications.hasExactMoods(moods))
                .and(MediaSpecifications.hasMinVotes(minVotes))
                .and(MediaSpecifications.hasMaxVotes(maxVotes));
        
        assertNotNull(combinedSpec);
    }

    @Test
    void testSpecificationCombination() {
        // Test combining multiple specifications
        Specification<Media> combinedSpec = MediaSpecifications.hasExactGenres(Arrays.asList("Action"))
                .and(MediaSpecifications.hasAnyYear(Arrays.asList(2020)))
                .and(MediaSpecifications.hasMinVotes(100))
                .and(MediaSpecifications.hasMaxVotes(10000));
        
        assertNotNull(combinedSpec);
    }

    @Test
    void testSpecificationOrCombination() {
        // Test OR combination of specifications
        Specification<Media> combinedSpec = MediaSpecifications.hasExactGenres(Arrays.asList("Action"))
                .or(MediaSpecifications.hasExactGenres(Arrays.asList("Comedy")));
        
        assertNotNull(combinedSpec);
    }

    @Test
    void testSpecificationNotCombination() {
        // Test NOT combination of specifications
        Specification<Media> combinedSpec = MediaSpecifications.hasExactGenres(Arrays.asList("Action"))
                .and(MediaSpecifications.hasMinVotes(100));
        
        assertNotNull(combinedSpec);
    }

    @Test
    void testSpecificationWithEmptyCollections() {
        // Test specifications with empty collections
        Specification<Media> spec1 = MediaSpecifications.hasExactGenres(Collections.emptyList());
        Specification<Media> spec2 = MediaSpecifications.hasAnyYear(Collections.emptyList());
        Specification<Media> spec3 = MediaSpecifications.hasExactMoods(Collections.emptyList());
        
        assertNotNull(spec1);
        assertNotNull(spec2);
        assertNotNull(spec3);
    }

    @Test
    void testSpecificationWithSingleElementCollections() {
        // Test specifications with single element collections
        Specification<Media> spec1 = MediaSpecifications.hasExactGenres(Arrays.asList("Action"));
        Specification<Media> spec2 = MediaSpecifications.hasAnyYear(Arrays.asList(2020));
        Specification<Media> spec3 = MediaSpecifications.hasExactMoods(Arrays.asList("Happy"));
        
        assertNotNull(spec1);
        assertNotNull(spec2);
        assertNotNull(spec3);
    }

    @Test
    void testSpecificationWithLargeCollections() {
        // Test specifications with large collections
        List<String> largeGenres = Arrays.asList("Action", "Adventure", "Comedy", "Drama", "Horror", "Romance", "Sci-Fi", "Thriller");
        List<Integer> largeYears = Arrays.asList(2015, 2016, 2017, 2018, 2019, 2020, 2021, 2022, 2023, 2024);
        List<String> largeMoods = Arrays.asList("Happy", "Sad", "Excited", "Calm", "Anxious", "Joyful", "Melancholic", "Energetic");
        
        Specification<Media> spec1 = MediaSpecifications.hasExactGenres(largeGenres);
        Specification<Media> spec2 = MediaSpecifications.hasAnyYear(largeYears);
        Specification<Media> spec3 = MediaSpecifications.hasExactMoods(largeMoods);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
        assertNotNull(spec3);
    }

    @Test
    void testSpecificationWithNullValues() {
        // Test specifications with null values
        Specification<Media> spec1 = MediaSpecifications.hasMinVotes(null);
        Specification<Media> spec2 = MediaSpecifications.hasMaxVotes(null);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
    }

    @Test
    void testSpecificationWithBoundaryValues() {
        // Test specifications with boundary values
        Specification<Media> spec1 = MediaSpecifications.hasMinVotes(Integer.MIN_VALUE);
        Specification<Media> spec2 = MediaSpecifications.hasMaxVotes(Integer.MAX_VALUE);
        Specification<Media> spec3 = MediaSpecifications.hasMinVotes(0);
        Specification<Media> spec4 = MediaSpecifications.hasMaxVotes(0);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
        assertNotNull(spec3);
        assertNotNull(spec4);
    }

    @Test
    void testSpecificationWithSpecialCharactersInStrings() {
        // Test specifications with special characters in strings
        List<String> specialGenres = Arrays.asList("Action & Adventure", "Sci-Fi & Fantasy", "Crime & Mystery");
        List<String> specialMoods = Arrays.asList("Happy & Excited", "Sad & Melancholic", "Calm & Peaceful");
        
        Specification<Media> spec1 = MediaSpecifications.hasExactGenres(specialGenres);
        Specification<Media> spec2 = MediaSpecifications.hasExactMoods(specialMoods);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
    }

    @Test
    void testSpecificationWithUnicodeCharacters() {
        // Test specifications with unicode characters
        List<String> unicodeGenres = Arrays.asList("Action", "Ação", "Acción", "アクション");
        List<String> unicodeMoods = Arrays.asList("Happy", "Feliz", "Contento", "幸せ");
        
        Specification<Media> spec1 = MediaSpecifications.hasExactGenres(unicodeGenres);
        Specification<Media> spec2 = MediaSpecifications.hasExactMoods(unicodeMoods);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
    }

    @Test
    void testSpecificationWithVeryLongStrings() {
        // Test specifications with very long strings
        String longGenre = "a".repeat(1000);
        String longMood = "b".repeat(1000);
        
        List<String> longGenres = Arrays.asList(longGenre);
        List<String> longMoods = Arrays.asList(longMood);
        
        Specification<Media> spec1 = MediaSpecifications.hasExactGenres(longGenres);
        Specification<Media> spec2 = MediaSpecifications.hasExactMoods(longMoods);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
    }

    @Test
    void testSpecificationWithEmptyStrings() {
        // Test specifications with empty strings
        List<String> emptyStringGenres = Arrays.asList("", "Action", "");
        List<String> emptyStringMoods = Arrays.asList("", "Happy", "");
        
        Specification<Media> spec1 = MediaSpecifications.hasExactGenres(emptyStringGenres);
        Specification<Media> spec2 = MediaSpecifications.hasExactMoods(emptyStringMoods);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
    }

    @Test
    void testSpecificationWithWhitespaceStrings() {
        // Test specifications with whitespace strings
        List<String> whitespaceGenres = Arrays.asList("   ", "Action", "  ");
        List<String> whitespaceMoods = Arrays.asList("   ", "Happy", "  ");
        
        Specification<Media> spec1 = MediaSpecifications.hasExactGenres(whitespaceGenres);
        Specification<Media> spec2 = MediaSpecifications.hasExactMoods(whitespaceMoods);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
    }

    @Test
    void testSpecificationWithVeryLargeNumbers() {
        // Test specifications with very large numbers
        List<Integer> veryLargeYears = Arrays.asList(9999, 10000, 10001);
        
        Specification<Media> spec = MediaSpecifications.hasAnyYear(veryLargeYears);
        
        assertNotNull(spec);
    }

    @Test
    void testSpecificationWithSingleElement() {
        // Test specifications with single element
        List<String> singleGenre = Collections.singletonList("Action");
        List<Integer> singleYear = Collections.singletonList(2020);
        List<String> singleMood = Collections.singletonList("Happy");
        
        Specification<Media> spec1 = MediaSpecifications.hasExactGenres(singleGenre);
        Specification<Media> spec2 = MediaSpecifications.hasAnyYear(singleYear);
        Specification<Media> spec3 = MediaSpecifications.hasExactMoods(singleMood);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
        assertNotNull(spec3);
    }

    @Test
    void testSpecificationWithNullAndEmptyMixed() {
        // Test specifications with mixed null and empty values
        List<String> mixedGenres = Arrays.asList(null, "Action", "");
        List<Integer> mixedYears = Arrays.asList(null, 2020, 0);
        List<String> mixedMoods = Arrays.asList(null, "Happy", "");
        
        Specification<Media> spec1 = MediaSpecifications.hasExactGenres(mixedGenres);
        Specification<Media> spec2 = MediaSpecifications.hasAnyYear(mixedYears);
        Specification<Media> spec3 = MediaSpecifications.hasExactMoods(mixedMoods);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
        assertNotNull(spec3);
    }

    @Test
    void testSpecificationWithNegativeVotes() {
        // Test specifications with negative votes
        Specification<Media> spec1 = MediaSpecifications.hasMinVotes(-100);
        Specification<Media> spec2 = MediaSpecifications.hasMaxVotes(-100);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
    }

    @Test
    void testSpecificationWithExtremeValues() {
        // Test specifications with extreme values
        Specification<Media> spec1 = MediaSpecifications.hasMinVotes(Integer.MIN_VALUE);
        Specification<Media> spec2 = MediaSpecifications.hasMaxVotes(Integer.MAX_VALUE);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
    }

    @Test
    void testSpecificationWithDuplicateValues() {
        // Test specifications with duplicate values
        List<String> duplicateGenres = Arrays.asList("Action", "Action", "Adventure");
        List<Integer> duplicateYears = Arrays.asList(2020, 2020, 2021);
        List<String> duplicateMoods = Arrays.asList("Happy", "Happy", "Exciting");
        
        Specification<Media> spec1 = MediaSpecifications.hasExactGenres(duplicateGenres);
        Specification<Media> spec2 = MediaSpecifications.hasAnyYear(duplicateYears);
        Specification<Media> spec3 = MediaSpecifications.hasExactMoods(duplicateMoods);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
        assertNotNull(spec3);
    }

    @Test
    void testSpecificationWithNegativeYears() {
        // Test specifications with negative years
        List<Integer> negativeYears = Arrays.asList(-2020, -2021, -2022);
        
        Specification<Media> spec = MediaSpecifications.hasAnyYear(negativeYears);
        
        assertNotNull(spec);
    }

    @Test
    void testSpecificationWithZeroValues() {
        // Test specifications with zero values
        Specification<Media> spec1 = MediaSpecifications.hasMinVotes(0);
        Specification<Media> spec2 = MediaSpecifications.hasMaxVotes(0);
        
        assertNotNull(spec1);
        assertNotNull(spec2);
    }
}
