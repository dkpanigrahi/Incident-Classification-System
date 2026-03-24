package com.deepak.incidentclassifier.service;

import com.deepak.incidentclassifier.domain.ClassifiedText;
import com.deepak.incidentclassifier.domain.Document;
import com.deepak.incidentclassifier.domain.Topic;
import com.deepak.incidentclassifier.repository.ClassifiedTextRepository;
import com.deepak.incidentclassifier.repository.DocumentRepository;
import com.deepak.incidentclassifier.service.dto.ClassificationOutcome;
import com.deepak.incidentclassifier.web.dto.ClassifiedTextResponse;
import com.deepak.incidentclassifier.web.dto.DocumentResponse;
import com.deepak.incidentclassifier.web.dto.DocumentResultResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.text.BreakIterator;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ClassifiedTextRepository classifiedTextRepository;
    private final TopicService topicService;
    private final ClassificationService classificationService;

    @Transactional
    public DocumentResultResponse processDocument(MultipartFile file, String rawText) {
        String textToProcess = extractText(file, rawText);

        Document document = Document.builder()
                .originalText(textToProcess)
                .build();
        document = documentRepository.save(document);

        List<String> sentences = splitIntoSentences(textToProcess);
        List<Topic> allTopics = topicService.getAllTopicEntities();
        List<ClassifiedText> classifiedTexts = new ArrayList<>();

        for (String sentence : sentences) {
            String trimmed = sentence.trim();
            if (trimmed.isEmpty()) continue;

            ClassificationOutcome outcome = classificationService.classifySentence(trimmed, allTopics);

            ClassifiedText classifiedText = ClassifiedText.builder()
                    .document(document)
                    .textChunk(trimmed)
                    .assignedTopic(outcome.getAssignedTopic())
                    .confidenceScore(outcome.getConfidenceScore())
                    .classificationSource(outcome.getClassificationSource())
                    .build();

            classifiedTexts.add(classifiedTextRepository.save(classifiedText));
        }

        return mapToResultResponse(document, classifiedTexts);
    }

    public DocumentResultResponse getDocumentResults(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));
        
        List<ClassifiedText> classifiedTexts = classifiedTextRepository.findByDocumentId(documentId);
        return mapToResultResponse(document, classifiedTexts);
    }

    private String extractText(MultipartFile file, String rawText) {
        if (file != null && !file.isEmpty()) {
            if ("application/pdf".equals(file.getContentType()) || 
                (file.getOriginalFilename() != null && file.getOriginalFilename().toLowerCase().endsWith(".pdf"))) {
                return extractTextFromPdf(file);
            } else {
                throw new IllegalArgumentException("Unsupported file type. Please upload a PDF.");
            }
        } else if (rawText != null && !rawText.trim().isEmpty()) {
            return rawText;
        } else {
            throw new IllegalArgumentException("Either PDF file or raw text must be provided.");
        }
    }

    private String extractTextFromPdf(MultipartFile file) {
        try (InputStream is = file.getInputStream();
             PDDocument pdfDocument = Loader.loadPDF(is.readAllBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(pdfDocument);

        } catch (IOException e) {
            log.error("Failed to parse PDF file", e);
            throw new RuntimeException("Failed to parse PDF file", e);
        }
    }

    private List<String> splitIntoSentences(String text) {
        List<String> sentences = new ArrayList<>();
        BreakIterator iterator = BreakIterator.getSentenceInstance(Locale.US);
        iterator.setText(text);
        int start = iterator.first();
        for (int end = iterator.next(); end != BreakIterator.DONE; start = end, end = iterator.next()) {
            String sentence = text.substring(start, end).trim();
            if (!sentence.isEmpty()) {
                sentences.add(sentence);
            }
        }
        return sentences;
    }

    private DocumentResultResponse mapToResultResponse(Document document, List<ClassifiedText> classifiedTexts) {
        DocumentResponse docInfo = DocumentResponse.builder()
                .id(document.getId())
                .originalText(document.getOriginalText())
                .createdAt(document.getCreatedAt() != null ? document.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)
                .build();

        List<ClassifiedTextResponse> textResponses = classifiedTexts.stream()
                .map(this::mapToClassifiedResponse)
                .collect(Collectors.toList());

        return DocumentResultResponse.builder()
                .document(docInfo)
                .classifiedTexts(textResponses)
                .build();
    }

    private ClassifiedTextResponse mapToClassifiedResponse(ClassifiedText ct) {
        return ClassifiedTextResponse.builder()
                .id(ct.getId())
                .textChunk(ct.getTextChunk())
                .assignedTopic(ct.getAssignedTopic() != null ? ct.getAssignedTopic().getTitle() : "UNCLASSIFIED")
                .confidenceScore(ct.getConfidenceScore())
                .classificationSource(ct.getClassificationSource().name())
                .build();
    }
}
