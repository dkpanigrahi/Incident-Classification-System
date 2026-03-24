package com.deepak.incidentclassifier.service;

import com.deepak.incidentclassifier.domain.Topic;
import com.deepak.incidentclassifier.repository.TopicRepository;
import com.deepak.incidentclassifier.web.dto.TopicRequest;
import com.deepak.incidentclassifier.web.dto.TopicResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicRepository topicRepository;

    @Transactional
    public TopicResponse createTopic(TopicRequest request) {
        log.info("Creating new topic: {}", request.getTitle());
        Topic topic = Topic.builder()
            .title(request.getTitle())
            .keywords(request.getKeywords())
            .build();
        
        Topic saved = topicRepository.save(topic);
        return mapToResponse(saved);
    }

    public List<TopicResponse> getAllTopics() {
        return topicRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<Topic> getAllTopicEntities() {
        return topicRepository.findAll();
    }

    private TopicResponse mapToResponse(Topic topic) {
        return TopicResponse.builder()
                .id(topic.getId())
                .title(topic.getTitle())
                .keywords(topic.getKeywords())
                .build();
    }
}
