package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.IpoNewsArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IpoNewsArticleRepository extends JpaRepository<IpoNewsArticle, Long> {
    
    List<IpoNewsArticle> findByIpoEventIdOrderByPublishedAtDesc(Long ipoEventId);
    
    @Query("SELECT n FROM IpoNewsArticle n WHERE n.ipoEvent.id = :ipoEventId " +
           "AND n.publishedAt >= :since ORDER BY n.publishedAt DESC")
    List<IpoNewsArticle> findRecentNewsByIpoId(@Param("ipoEventId") Long ipoEventId, 
                                               @Param("since") LocalDateTime since);
    
    List<IpoNewsArticle> findByIpoEventIdAndCategoryOrderByPublishedAtDesc(
            Long ipoEventId, IpoNewsArticle.ArticleCategory category);
}