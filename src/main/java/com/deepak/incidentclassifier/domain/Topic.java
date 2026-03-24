package com.deepak.incidentclassifier.domain;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "topics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String title;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "topic_keywords", joinColumns = @JoinColumn(name = "topic_id"))
    @Column(name = "keyword")
    private List<String> keywords;
}
