package com.deepak.incidentclassifier.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "classified_texts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassifiedText {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String textChunk;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_topic_id")
    private Topic assignedTopic;

    @Column(nullable = false)
    private Double confidenceScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClassificationSource classificationSource;
}
