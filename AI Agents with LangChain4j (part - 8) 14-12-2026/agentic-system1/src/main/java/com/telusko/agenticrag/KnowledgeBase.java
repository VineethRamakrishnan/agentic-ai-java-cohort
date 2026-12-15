package com.telusko.agenticrag;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.List;

public class KnowledgeBase
{
    private final EmbeddingModel embeddingModel;

    private final EmbeddingStore<TextSegment> embeddingStore;
    public KnowledgeBase()
    {
        embeddingModel = OpenAiEmbeddingModel.builder()

                .apiKey(System.getenv("OPENAI_API_KEY"))

                .modelName("text-embedding-3-small")

                .build();
        embeddingStore = new InMemoryEmbeddingStore<>();
        seedKnowledgeBase();
    }

    private void seedKnowledgeBase()
    {
        List<String> documents = List.of(

                """
                Source: REFUND_POLICY

                Students may request a refund within
                7 days of purchasing a recorded course,
                subject to eligibility verification.
                """,

                """
                Source: COURSE_ACCESS_POLICY

                Recorded courses provide 12 months
                of access from the date of purchase.
                """,

                """
                Source: CERTIFICATE_POLICY

                Students receive a course completion
                certificate after completing at least
                80 percent of the course content.
                """,

                """
                Source: LIVE_CLASS_POLICY

                Live classes are conducted on weekends.
                Recordings are made available within
                48 hours after the session.
                """,

                """
                Source: TECHNICAL_SUPPORT_POLICY

                Students can contact technical support
                for account access and course-related issues.
                The expected response time is 24 hours.
                """
        );

        for(String document:documents)
        {
            TextSegment segment = TextSegment.from(document);
            var embedding = embeddingModel
                    .embed(segment)
                    .content();
            embeddingStore.add(embedding, segment);
        }
        System.out.println("Knowledge base initialized.");
    }
    public EmbeddingModel getEmbeddingModel() {

        return embeddingModel;
    }

    public EmbeddingStore<TextSegment> getEmbeddingStore() {

        return embeddingStore;
    }
}
