package com.deepak.incidentclassifier.repository;

import com.deepak.incidentclassifier.domain.ClassifiedText;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClassifiedTextRepository extends JpaRepository<ClassifiedText, Long> {
    
    List<ClassifiedText> findByDocumentId(Long documentId);

    @Query("SELECT COALESCE(t.title, 'UNCLASSIFIED') as topic, COUNT(c) as count " +
           "FROM ClassifiedText c LEFT JOIN c.assignedTopic t " +
           "GROUP BY t.title")
    List<Object[]> findTopicDistribution();
}
